package uniplanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;

// 학기별 과목 목록을 관리하는 클래스 (등록, 조회, 검색, 삭제, 시간 겹침 검사)
public class CourseManager {
    // 학기 -> 그 학기의 과목 목록 (예: "2026-2" -> [자바프로그래밍, 글쓰기])
    private HashMap<String, ArrayList<Course>> courseMap = new HashMap<String, ArrayList<Course>>();

    // 학기 형식이 올바른지 검사 (예: "2026-1", "2026-2")
    public static boolean isValidSemester(String semester) {
        if (semester.length() != 6 || semester.charAt(4) != '-')
            return false;
        char term = semester.charAt(5);
        if (term != '1' && term != '2')
            return false;
        try {
            int year = Integer.parseInt(semester.substring(0, 4));
            return year >= 2000 && year <= 2100;
        } catch (NumberFormatException e) { // 연도 자리에 숫자가 아닌 글자가 있음
            return false;
        }
    }

    // 과목 등록
    public void addCourse(Course course) {
        ArrayList<Course> list = courseMap.get(course.getSemester());
        if (list == null) { // 처음 등록하는 학기면 목록을 새로 만듦
            list = new ArrayList<Course>();
            courseMap.put(course.getSemester(), list);
        }
        list.add(course);
    }

    // 과목 삭제. 삭제했으면 true
    public boolean removeCourse(Course course) {
        ArrayList<Course> list = courseMap.get(course.getSemester());
        if (list == null)
            return false;
        boolean removed = list.remove(course);
        if (list.size() == 0) // 학기에 과목이 하나도 없으면 학기도 지움
            courseMap.remove(course.getSemester());
        return removed;
    }

    // 학기와 과목명으로 과목 찾기. 없으면 null
    public Course findCourse(String semester, String name) {
        ArrayList<Course> list = courseMap.get(semester);
        if (list == null)
            return null;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getName().equals(name))
                return list.get(i);
        }
        return null;
    }

    // 같은 학기에서 주어진 수업 시간들과 겹치는 과목 찾기. 없으면 null
    // exclude: 검사에서 뺄 과목 (수정할 때 자기 자신과 비교하지 않도록). 없으면 null
    public Course findConflict(String semester, ArrayList<TimeSlot> times, Course exclude) {
        ArrayList<Course> list = courseMap.get(semester);
        if (list == null)
            return null;
        for (int i = 0; i < list.size(); i++) {
            Course c = list.get(i);
            if (c == exclude)
                continue;
            ArrayList<TimeSlot> others = c.getTimes();
            for (int j = 0; j < others.size(); j++) {
                for (int k = 0; k < times.size(); k++) {
                    if (others.get(j).overlaps(times.get(k)))
                        return c;
                }
            }
        }
        return null;
    }

    // 등록된 학기 목록을 순서대로 정렬해서 리턴
    public ArrayList<String> getSemesters() {
        ArrayList<String> semesters = new ArrayList<String>();
        Iterator<String> it = courseMap.keySet().iterator();
        while (it.hasNext())
            semesters.add(it.next());
        Collections.sort(semesters); // "2025-2" < "2026-1" < "2026-2"
        return semesters;
    }

    // 한 학기의 과목 목록. 없는 학기면 null
    public ArrayList<Course> getCourses(String semester) {
        return courseMap.get(semester);
    }

    // 전체 과목을 학기 순서대로 리턴
    public ArrayList<Course> getAllCourses() {
        ArrayList<Course> all = new ArrayList<Course>();
        ArrayList<String> semesters = getSemesters();
        for (int i = 0; i < semesters.size(); i++)
            all.addAll(courseMap.get(semesters.get(i)));
        return all;
    }

    // 과목명에 검색어가 들어간 과목들 리턴
    public ArrayList<Course> search(String keyword) {
        ArrayList<Course> result = new ArrayList<Course>();
        ArrayList<Course> all = getAllCourses();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getName().contains(keyword))
                result.add(all.get(i));
        }
        return result;
    }

    // 등록된 과목 수
    public int getCourseCount() {
        return getAllCourses().size();
    }

    public boolean isEmpty() {
        return courseMap.isEmpty();
    }
}
