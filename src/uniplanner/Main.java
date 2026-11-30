package uniplanner;

import java.util.ArrayList;

// 3-1단계 확인용 테스트 코드 (3-2단계에서 메뉴 코드로 바꿀 예정)
public class Main {
    public static void main(String[] args) {
        CourseManager manager = new CourseManager();

        System.out.println("===== 1. 학기 형식 검사 =====");
        System.out.println("2026-2 : " + CourseManager.isValidSemester("2026-2")); // true
        System.out.println("2026-3 : " + CourseManager.isValidSemester("2026-3")); // false
        System.out.println("26-2 : " + CourseManager.isValidSemester("26-2"));     // false
        System.out.println("abcd-1 : " + CourseManager.isValidSemester("abcd-1")); // false

        System.out.println("\n===== 2. 과목 등록 (학기 순서를 섞어서 등록) =====");
        Course java = new MajorCourse("자바프로그래밍", 3, "2026-2", "A+", "전공필수");
        java.addTime(new TimeSlot("월", 3, 4));
        Course writing = new GeneralCourse("글쓰기", 2, "2025-1", "B+", "기초교양");
        writing.addTime(new TimeSlot("화", 1, 2));
        Course cpp = new MajorCourse("C프로그래밍", 3, "2025-2", "A0", "전공필수");
        cpp.addTime(new TimeSlot("수", 1, 3));
        manager.addCourse(java);
        manager.addCourse(writing);
        manager.addCourse(cpp);
        System.out.println("등록된 과목 수 : " + manager.getCourseCount()); // 3
        System.out.println("학기 목록 (정렬됨) : " + manager.getSemesters());

        System.out.println("\n===== 3. 시간 겹침 검사 =====");
        ArrayList<TimeSlot> newTimes = new ArrayList<TimeSlot>();
        newTimes.add(new TimeSlot("월", 4, 5));
        Course conflict = manager.findConflict("2026-2", newTimes, null);
        if (conflict == null)
            System.out.println("월 4-5교시 : 겹치는 과목 없음");
        else
            System.out.println("월 4-5교시 : '" + conflict.getName() + "'과(와) 겹침");
        conflict = manager.findConflict("2026-2", newTimes, java); // 자기 자신은 빼고 검사 (수정할 때)
        System.out.println("자바프로그래밍을 빼고 검사 : " + (conflict == null ? "겹치는 과목 없음" : conflict.getName()));

        System.out.println("\n===== 4. 과목 찾기 / 검색 =====");
        System.out.println("2026-2 자바프로그래밍 : " + manager.findCourse("2026-2", "자바프로그래밍"));
        System.out.println("2026-2 없는과목 : " + manager.findCourse("2026-2", "없는과목")); // null
        System.out.println("'프로그래밍' 검색 결과 : " + manager.search("프로그래밍").size() + "개");

        System.out.println("\n===== 5. 전체 과목 (학기 순서) =====");
        ArrayList<Course> all = manager.getAllCourses();
        for (int i = 0; i < all.size(); i++)
            System.out.println(all.get(i).getSemester() + " " + all.get(i));

        System.out.println("\n===== 6. 과목 삭제 =====");
        System.out.println("글쓰기 삭제 : " + manager.removeCourse(writing)); // true
        System.out.println("다시 삭제 : " + manager.removeCourse(writing));   // false
        System.out.println("학기 목록 : " + manager.getSemesters()); // 2025-1 사라짐
    }
}
