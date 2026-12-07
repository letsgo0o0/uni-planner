package uniplanner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

// 학점(GPA)과 이수 학점을 계산하는 클래스
public class GpaCalculator {
    private CourseManager manager;

    public GpaCalculator(CourseManager manager) {
        this.manager = manager;
    }

    // 누적 계산에 반영할 과목 목록 (재수강 처리)
    // 같은 과목을 여러 번 들었으면, 성적이 나온 기록 중 가장 최근 학기 것만 반영
    public ArrayList<Course> getEffectiveCourses() {
        HashMap<String, Course> latest = new HashMap<String, Course>(); // 과목명 -> 가장 최근 기록
        ArrayList<Course> all = manager.getAllCourses(); // 학기 순서대로 정렬되어 있음
        for (int i = 0; i < all.size(); i++) {
            Course c = all.get(i);
            if (c.hasGrade())
                latest.put(c.getName(), c); // 나중 학기가 앞의 기록을 덮어씀
        }

        ArrayList<Course> result = new ArrayList<Course>();
        Iterator<String> it = latest.keySet().iterator();
        while (it.hasNext())
            result.add(latest.get(it.next()));
        return result;
    }

    // 재수강 때문에 누적 계산에서 빠진 기록 수
    public int getRetakeCount() {
        int graded = 0;
        ArrayList<Course> all = manager.getAllCourses();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).hasGrade())
                graded++;
        }
        return graded - getEffectiveCourses().size();
    }

    // GPA 계산에 들어가는 학점의 합 (P, NP, 수강 중 제외)
    public int getGpaCredit(ArrayList<Course> list) {
        int sum = 0;
        for (int i = 0; i < list.size(); i++) {
            if (GradeTable.getPoint(list.get(i).getGrade()) != null)
                sum += list.get(i).getCredit();
        }
        return sum;
    }

    // 평점 계산 = (평점 x 학점)의 합 / 학점의 합. GPA에 들어가는 과목이 없으면 0
    public double calcGpa(ArrayList<Course> list) {
        double sum = 0;
        int credit = 0;
        for (int i = 0; i < list.size(); i++) {
            Course c = list.get(i);
            Double point = GradeTable.getPoint(c.getGrade());
            if (point == null) // P, NP, 수강 중이면 GPA에서 제외
                continue;
            sum += point * c.getCredit();
            credit += c.getCredit();
        }
        if (credit == 0)
            return 0;
        return sum / credit;
    }

    // 취득 학점 (F, NP, 수강 중 제외)
    public int getEarnedCredit(ArrayList<Course> list) {
        int sum = 0;
        for (int i = 0; i < list.size(); i++) {
            if (GradeTable.isEarned(list.get(i).getGrade()))
                sum += list.get(i).getCredit();
        }
        return sum;
    }

    // 학기별 취득 학점: 나중 학기에 재수강해서 누적에서 빠진 기록은 제외
    // (그래서 학기별 취득 학점을 모두 더하면 누적 취득 학점과 같음)
    public int getSemesterEarnedCredit(ArrayList<Course> list) {
        ArrayList<Course> effective = getEffectiveCourses();
        int sum = 0;
        for (int i = 0; i < list.size(); i++) {
            Course c = list.get(i);
            if (GradeTable.isEarned(c.getGrade()) && effective.contains(c))
                sum += c.getCredit();
        }
        return sum;
    }

    // 구분("전공" 또는 "교양")별 취득 학점
    public int getEarnedCredit(ArrayList<Course> list, String category) {
        int sum = 0;
        for (int i = 0; i < list.size(); i++) {
            Course c = list.get(i);
            if (c.getCategory().equals(category) && GradeTable.isEarned(c.getGrade()))
                sum += c.getCredit();
        }
        return sum;
    }

    // 신청 학점 (성적과 관계없이 그 목록의 학점 합)
    public int getTotalCredit(ArrayList<Course> list) {
        int sum = 0;
        for (int i = 0; i < list.size(); i++)
            sum += list.get(i).getCredit();
        return sum;
    }

    // 목표 GPA를 맞추려면 남은 학점에서 받아야 하는 평균 평점
    // (목표 x 전체 학점 - 현재 GPA x 지금까지 학점) / 남은 학점
    public double calcRequiredAverage(double target, int remainingCredit) {
        ArrayList<Course> list = getEffectiveCourses();
        int gpaCredit = getGpaCredit(list);
        double current = calcGpa(list);
        return (target * (gpaCredit + remainingCredit) - current * gpaCredit) / remainingCredit;
    }

    // 소수점 둘째 자리까지 반올림 (예: 3.8571 -> 3.86)
    public static double round2(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
