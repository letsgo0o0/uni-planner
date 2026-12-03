package uniplanner;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.StringTokenizer;

// 키보드 입력을 받고, 올바른 값이 들어올 때까지 다시 묻는 클래스
// (입력 검사는 여기서, 메뉴와 기능 실행은 ConsoleUI에서 담당)
public class InputReader {
    public static final String CANCEL_KEY = "q"; // 어느 입력 칸에서든 이 글자를 입력하면 취소
    private Scanner scanner = createScanner();

    // 콘솔과 같은 문자 인코딩으로 키보드 입력을 읽는 Scanner 만들기
    // JDK 18부터 기본 인코딩이 UTF-8로 바뀌어서, 윈도우 명령 프롬프트(MS949)에서 입력한 한글이 깨지는 문제를 막음
    private static Scanner createScanner() {
        String encoding = System.getProperty("stdout.encoding"); // 콘솔 출력 인코딩 (JDK 19 이상에서 제공)
        if (encoding == null) // JDK 17 등: 기본 인코딩이 콘솔과 같으므로 그대로 사용
            return new Scanner(System.in);
        try {
            return new Scanner(System.in, encoding);
        } catch (IllegalArgumentException e) { // 지원하지 않는 인코딩 이름
            return new Scanner(System.in);
        }
    }

    public void close() {
        scanner.close();
    }

    // 한 줄 입력 (앞뒤 공백 제거). q(또는 Q)를 입력하면 취소 예외 발생
    // 모든 입력 메소드가 이 메소드를 거치므로, 어느 입력 칸에서든 취소할 수 있음
    public String readLine(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(CANCEL_KEY))
            throw new InputCancelledException();
        return input;
    }

    // min ~ max 범위의 정수를 입력받을 때까지 반복
    public int readInt(String prompt, int min, int max) {
        while (true) {
            String input = readLine(prompt);
            try {
                int n = Integer.parseInt(input);
                if (n >= min && n <= max)
                    return n;
                System.out.println(min + "~" + max + " 사이의 숫자를 입력하세요.");
            } catch (NumberFormatException e) { // 숫자가 아닌 입력
                System.out.println("숫자를 입력하세요.");
            }
        }
    }

    // min ~ max 범위의 실수를 입력받을 때까지 반복
    public double readDouble(String prompt, double min, double max) {
        while (true) {
            String input = readLine(prompt);
            try {
                double d = Double.parseDouble(input);
                if (d >= min && d <= max)
                    return d;
                System.out.println(min + "~" + max + " 사이의 숫자를 입력하세요.");
            } catch (NumberFormatException e) {
                System.out.println("숫자를 입력하세요. (예: 3.5)");
            }
        }
    }

    // y 또는 n을 입력받음
    public boolean readYesNo(String prompt) {
        while (true) {
            String input = readLine(prompt).toLowerCase();
            if (input.equals("y"))
                return true;
            if (input.equals("n"))
                return false;
            System.out.println("y 또는 n을 입력하세요.");
        }
    }

    // 학기 입력 (예: 2026-2)
    public String readSemester() {
        while (true) {
            String semester = readLine("학기 (예: 2026-2) >> ");
            if (CourseManager.isValidSemester(semester))
                return semester;
            System.out.println("학기는 '연도-학기' 형식으로 입력하세요. (예: 2026-1, 2026-2)");
        }
    }

    // 과목명 입력 (빈칸, 쉼표 불가)
    public String readName() {
        while (true) {
            String name = readLine("과목명 >> ");
            if (name.length() == 0)
                System.out.println("과목명을 입력하세요.");
            else if (name.contains(","))
                System.out.println("과목명에는 쉼표(,)를 쓸 수 없습니다.");
            else
                return name;
        }
    }

    // 세부 구분 입력 (category 1: 전공, 2: 교양)
    public String readDetail(int category) {
        if (category == 1) {
            int n = readInt("전공 구분 (1.전공필수  2.전공선택) >> ", 1, 2);
            return n == 1 ? "전공필수" : "전공선택";
        }
        int n = readInt("교양 영역 (1.기초교양  2.균형교양  3.자유교양) >> ", 1, 3);
        if (n == 1)
            return "기초교양";
        else if (n == 2)
            return "균형교양";
        return "자유교양";
    }

    // 성적 입력 (소문자로 입력해도 대문자로 바꿈)
    public String readGrade() {
        while (true) {
            String grade = readLine("성적 [" + GradeTable.getGradeList() + "] >> ").toUpperCase();
            if (GradeTable.isValid(grade))
                return grade;
            System.out.println("올바르지 않은 성적입니다.");
        }
    }

    // 수업 시간 여러 개 입력 (예: "월 3 4"), 엔터만 누르면 입력 끝
    public ArrayList<TimeSlot> readTimes() {
        ArrayList<TimeSlot> times = new ArrayList<TimeSlot>();
        System.out.println("수업 시간을 '요일 시작교시 끝교시' 형식으로 입력하세요. (예: 월 3 4)");
        System.out.println("다 입력했으면 엔터만 누르세요. (시간이 없는 과목은 바로 엔터)");
        while (true) {
            String line = readLine("수업 시간 " + (times.size() + 1) + " >> ");
            if (line.length() == 0)
                return times;

            StringTokenizer st = new StringTokenizer(line, " ");
            if (st.countTokens() != 3) {
                System.out.println("형식이 올바르지 않습니다. (예: 월 3 4)");
                continue;
            }
            String day = st.nextToken();
            int start, end;
            try {
                start = Integer.parseInt(st.nextToken());
                end = Integer.parseInt(st.nextToken());
            } catch (NumberFormatException e) {
                System.out.println("교시는 숫자로 입력하세요. (예: 월 3 4)");
                continue;
            }
            if (!TimeSlot.isValidDay(day)) {
                System.out.println("요일은 월~금 중 하나로 입력하세요.");
                continue;
            }
            if (!TimeSlot.isValidPeriod(start, end)) {
                System.out.println("교시는 1~" + TimeSlot.MAX_PERIOD + " 사이이고, 시작 교시가 끝 교시보다 클 수 없습니다.");
                continue;
            }

            TimeSlot slot = new TimeSlot(day, start, end);
            boolean overlap = false;
            for (int i = 0; i < times.size(); i++) { // 방금 입력한 시간끼리 겹치는지 검사
                if (times.get(i).overlaps(slot))
                    overlap = true;
            }
            if (overlap) {
                System.out.println("앞에서 입력한 수업 시간과 겹칩니다.");
                continue;
            }
            times.add(slot);
        }
    }
}
