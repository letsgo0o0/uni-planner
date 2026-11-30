package uniplanner;

import java.util.ArrayList;

// 모든 과목의 공통 정보를 담는 추상 클래스
public abstract class Course implements Savable {
    private String name;      // 과목명
    private int credit;       // 학점
    private String semester;  // 학기 (예: "2026-2")
    private String grade;     // 성적 (예: "A+", 수강 중이면 "-")
    private ArrayList<TimeSlot> times = new ArrayList<TimeSlot>(); // 수업 시간들

    public Course(String name, int credit, String semester, String grade) {
        this.name = name;
        this.credit = credit;
        this.semester = semester;
        this.grade = grade;
    }

    // 과목 구분 ("전공" 또는 "교양") - 하위 클래스에서 구현
    public abstract String getCategory();

    // 세부 구분 (예: "전공필수", "기초교양") - 하위 클래스에서 구현
    public abstract String getDetail();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCredit() { return credit; }
    public void setCredit(int credit) { this.credit = credit; }

    public String getSemester() { return semester; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public ArrayList<TimeSlot> getTimes() { return times; }

    public void addTime(TimeSlot slot) { times.add(slot); }
    public void clearTimes() { times.clear(); }

    // 성적이 입력되었는지 검사
    public boolean hasGrade() {
        return !grade.equals(GradeTable.NO_GRADE);
    }

    // 이 과목과 시간이 겹치는 다른 과목인지 검사
    public boolean isTimeConflict(Course other) {
        for (int i = 0; i < times.size(); i++) {
            for (int j = 0; j < other.times.size(); j++) {
                if (times.get(i).overlaps(other.times.get(j)))
                    return true;
            }
        }
        return false;
    }

    // 수업 시간들을 보기 좋은 문자열로 (예: "월 3-4교시, 수 3-4교시")
    public String getTimeString() {
        if (times.size() == 0)
            return "시간 없음";
        String result = "";
        for (int i = 0; i < times.size(); i++) {
            if (i > 0)
                result += ", ";
            result += times.get(i).toString();
        }
        return result;
    }

    // 파일 저장용 한 줄 (학기,구분,과목명,학점,세부구분,성적,수업시간)
    @Override
    public String toFileString() {
        String timeText = "";
        if (times.size() == 0)
            timeText = "-";
        for (int i = 0; i < times.size(); i++) {
            if (i > 0)
                timeText += "/";
            timeText += times.get(i).toFileString();
        }
        return semester + "," + getCategory() + "," + name + "," + credit + ","
                + getDetail() + "," + grade + "," + timeText;
    }

    @Override
    public String toString() {
        String gradeText = hasGrade() ? grade : "수강 중";
        return "[" + getDetail() + "] " + name + " (" + credit + "학점) 성적: " + gradeText
                + " | " + getTimeString();
    }
}
