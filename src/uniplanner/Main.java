package uniplanner;

// 2단계 확인용 테스트 코드 (3단계에서 메뉴 코드로 바꿀 예정)
public class Main {
    public static void main(String[] args) {
        System.out.println("===== 1. 과목 만들기 (상속, 업캐스팅) =====");
        Course java = new MajorCourse("자바프로그래밍", 3, "2026-2", "A+", "전공필수");
        java.addTime(new TimeSlot("월", 3, 4));
        java.addTime(new TimeSlot("수", 3, 4));

        Course writing = new GeneralCourse("글쓰기", 2, "2026-2", "-", "기초교양");
        writing.addTime(new TimeSlot("화", 1, 2));

        Course data = new MajorCourse("자료구조", 3, "2026-2", "B+", "전공선택");
        data.addTime(new TimeSlot("월", 4, 5));

        System.out.println(java);    // toString() 자동 호출
        System.out.println(writing);
        System.out.println(data);

        System.out.println("\n===== 2. 추상 메소드 (다형성) =====");
        System.out.println(java.getName() + " -> " + java.getCategory());
        System.out.println(writing.getName() + " -> " + writing.getCategory());

        System.out.println("\n===== 3. 시간 겹침 검사 =====");
        System.out.println("자바프로그래밍 vs 글쓰기 : " + java.isTimeConflict(writing)); // false
        System.out.println("자바프로그래밍 vs 자료구조 : " + java.isTimeConflict(data));  // true (월 4교시)

        System.out.println("\n===== 4. 성적표 (GradeTable) =====");
        System.out.println("A+ 평점 : " + GradeTable.getPoint("A+"));
        System.out.println("P 평점 : " + GradeTable.getPoint("P")); // null (GPA 제외)
        System.out.println("A++ 는 올바른 성적? " + GradeTable.isValid("A++"));
        System.out.println("F 는 학점 인정? " + GradeTable.isEarned("F"));
        System.out.println("입력 가능 : " + GradeTable.getGradeList());

        System.out.println("\n===== 5. 입력값 검사 =====");
        System.out.println("'토' 요일 가능? " + TimeSlot.isValidDay("토"));
        System.out.println("5~3교시 가능? " + TimeSlot.isValidPeriod(5, 3));
        System.out.println("'전공필수' 가능? " + MajorCourse.isValidType("전공필수"));

        System.out.println("\n===== 6. 파일 저장용 문자열 (인터페이스) =====");
        System.out.println(java.toFileString());
        System.out.println(writing.toFileString());
    }
}
