package uniplanner;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.StringTokenizer;

// 메뉴를 보여주고 사용자 입력을 받아 기능을 실행하는 클래스
public class ConsoleUI {
    private Scanner scanner = new Scanner(System.in);
    private CourseManager manager = new CourseManager();
    private FileManager fileManager = new FileManager();
    private GpaCalculator gpa = new GpaCalculator(manager);
    private GraduationRequirement requirement = new GraduationRequirement(); // 처음엔 기본값
    private boolean modified = false; // 저장하지 않은 변경 사항이 있는지

    // 프로그램 실행 (메뉴 반복)
    public void run() {
        System.out.println("========================================");
        System.out.println("   대학생 시간표 & 학점 관리 프로그램");
        System.out.println("========================================");
        loadData();

        while (true) {
            printMenu();
            int menu = readInt("메뉴 선택 >> ", 0, 9);
            System.out.println();
            switch (menu) {
                case 1: addCourse(); break;
                case 2: showCourses(); break;
                case 3: editCourse(); break;
                case 4: deleteCourse(); break;
                case 5: showTimetable(); break;
                case 6: showGpa(); break;
                case 7: showGraduation(); break;
                case 8: calcTarget(); break;
                case 9: saveData(); break;
                case 0:
                    if (modified && readYesNo("저장하지 않은 변경 사항이 있습니다. 저장할까요? (y/n) >> "))
                        saveData();
                    System.out.println("프로그램을 종료합니다.");
                    scanner.close();
                    return;
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("---------------- 메뉴 ----------------");
        System.out.println(" 1. 과목 등록        2. 과목 조회·검색");
        System.out.println(" 3. 과목 수정        4. 과목 삭제");
        System.out.println(" 5. 시간표 보기      6. 학점(GPA) 계산");
        System.out.println(" 7. 졸업 요건 확인   8. 목표 학점 계산");
        System.out.println(" 9. 저장             0. 종료");
        System.out.println("--------------------------------------");
    }

    // ===================== 1. 과목 등록 =====================
    private void addCourse() {
        System.out.println("[과목 등록]");
        String semester = readSemester();
        int category = readInt("구분 (1.전공  2.교양) >> ", 1, 2);
        String detail = readDetail(category);
        String name = readName();

        if (manager.findCourse(semester, name) != null) { // 같은 학기에 같은 과목이 이미 있음
            System.out.println("오류: " + semester + " 학기에 '" + name + "' 과목이 이미 있습니다.");
            return;
        }

        int credit = readInt("학점 (1~4) >> ", 1, 4);
        ArrayList<TimeSlot> times = readTimes();

        Course conflict = manager.findConflict(semester, times, null);
        if (conflict != null) { // 같은 학기 다른 과목과 시간이 겹침
            System.out.println("오류: '" + conflict.getName() + "' (" + conflict.getTimeString()
                    + ") 과목과 시간이 겹칩니다. 등록을 취소합니다.");
            return;
        }

        String grade = readGrade();

        Course course;
        if (category == 1)
            course = new MajorCourse(name, credit, semester, grade, detail);
        else
            course = new GeneralCourse(name, credit, semester, grade, detail);
        for (int i = 0; i < times.size(); i++)
            course.addTime(times.get(i));

        manager.addCourse(course);
        modified = true;
        System.out.println("등록 완료: " + course);
    }

    // ===================== 2. 과목 조회·검색 =====================
    private void showCourses() {
        if (manager.isEmpty()) {
            System.out.println("등록된 과목이 없습니다. 먼저 과목을 등록하세요.");
            return;
        }
        System.out.println("[과목 조회·검색]");
        int choice = readInt("1.전체 보기  2.학기별 보기  3.과목명 검색  0.돌아가기 >> ", 0, 3);
        if (choice == 1) {
            ArrayList<String> semesters = manager.getSemesters();
            for (int i = 0; i < semesters.size(); i++)
                printSemester(semesters.get(i));
        } else if (choice == 2) {
            String semester = selectSemester();
            if (semester != null)
                printSemester(semester);
        } else if (choice == 3) {
            String keyword = readLine("검색어 >> ");
            ArrayList<Course> result = manager.search(keyword);
            if (result.size() == 0) {
                System.out.println("'" + keyword + "'이(가) 들어간 과목이 없습니다.");
                return;
            }
            System.out.println("검색 결과 " + result.size() + "개");
            for (int i = 0; i < result.size(); i++)
                System.out.println("  " + result.get(i).getSemester() + "  " + result.get(i));
        }
    }

    // 한 학기의 과목 목록 출력
    private void printSemester(String semester) {
        ArrayList<Course> list = manager.getCourses(semester);
        int totalCredit = 0;
        for (int i = 0; i < list.size(); i++)
            totalCredit += list.get(i).getCredit();
        System.out.println("<" + semester + " 학기> " + list.size() + "과목, " + totalCredit + "학점");
        for (int i = 0; i < list.size(); i++)
            System.out.println("  " + (i + 1) + ". " + list.get(i));
    }

    // ===================== 3. 과목 수정 =====================
    private void editCourse() {
        System.out.println("[과목 수정]");
        Course course = selectCourse();
        if (course == null)
            return;

        System.out.println("선택한 과목: " + course);
        int choice = readInt("수정할 항목 (1.과목명 2.학점 3.성적 4.세부구분 5.수업시간 0.취소) >> ", 0, 5);
        switch (choice) {
            case 1:
                String name = readName();
                Course same = manager.findCourse(course.getSemester(), name);
                if (same != null && same != course) {
                    System.out.println("오류: 같은 학기에 '" + name + "' 과목이 이미 있습니다.");
                    return;
                }
                course.setName(name);
                break;
            case 2:
                course.setCredit(readInt("학점 (1~4) >> ", 1, 4));
                break;
            case 3:
                course.setGrade(readGrade());
                break;
            case 4:
                if (course instanceof MajorCourse) { // 실제 객체가 전공 과목이면
                    MajorCourse major = (MajorCourse) course; // 다운캐스팅
                    major.setMajorType(readDetail(1));
                } else {
                    GeneralCourse general = (GeneralCourse) course;
                    general.setArea(readDetail(2));
                }
                break;
            case 5:
                ArrayList<TimeSlot> times = readTimes();
                Course conflict = manager.findConflict(course.getSemester(), times, course);
                if (conflict != null) {
                    System.out.println("오류: '" + conflict.getName() + "' (" + conflict.getTimeString()
                            + ") 과목과 시간이 겹칩니다. 수정을 취소합니다.");
                    return;
                }
                course.clearTimes();
                for (int i = 0; i < times.size(); i++)
                    course.addTime(times.get(i));
                break;
            case 0:
                System.out.println("수정을 취소했습니다.");
                return;
        }
        modified = true;
        System.out.println("수정 완료: " + course);
    }

    // ===================== 4. 과목 삭제 =====================
    private void deleteCourse() {
        System.out.println("[과목 삭제]");
        Course course = selectCourse();
        if (course == null)
            return;

        System.out.println("선택한 과목: " + course);
        if (readYesNo("정말 삭제할까요? (y/n) >> ")) {
            manager.removeCourse(course);
            modified = true;
            System.out.println("'" + course.getName() + "' 과목을 삭제했습니다.");
        } else {
            System.out.println("삭제를 취소했습니다.");
        }
    }

    // ===================== 5. 시간표 보기 =====================
    // 표(격자)는 콘솔 글꼴에 따라 줄이 어긋나므로, 요일별 목록으로 출력 (어떤 글꼴에서도 똑같이 보임)
    private void showTimetable() {
        System.out.println("[시간표 보기]");
        String semester = selectSemester();
        if (semester == null)
            return;

        // 2차원 배열에 과목 채우기: table[교시-1][요일 번호], 수업이 없으면 null
        Course[][] table = new Course[TimeSlot.MAX_PERIOD][TimeSlot.DAYS.length()];
        ArrayList<Course> list = manager.getCourses(semester);
        ArrayList<Course> noTime = new ArrayList<Course>(); // 수업 시간이 없는 과목
        for (int i = 0; i < list.size(); i++) {
            Course c = list.get(i);
            ArrayList<TimeSlot> times = c.getTimes();
            if (times.size() == 0)
                noTime.add(c);
            for (int j = 0; j < times.size(); j++) {
                TimeSlot slot = times.get(j);
                int day = TimeSlot.DAYS.indexOf(slot.getDay()); // 월=0, 화=1, ... 금=4
                for (int p = slot.getStartPeriod(); p <= slot.getEndPeriod(); p++)
                    table[p - 1][day] = c;
            }
        }

        // 요일마다 위에서 아래로 훑으면서, 같은 과목이 이어지는 교시를 하나로 묶어 출력
        System.out.println("<" + semester + " 학기 시간표>");
        for (int d = 0; d < TimeSlot.DAYS.length(); d++) {
            String text = "";
            int p = 0;
            while (p < TimeSlot.MAX_PERIOD) {
                Course c = table[p][d];
                if (c == null) { // 빈 교시
                    p++;
                    continue;
                }
                int start = p;
                while (p + 1 < TimeSlot.MAX_PERIOD && table[p + 1][d] == c) // 같은 과목이 이어지는 동안
                    p++;
                if (text.length() > 0)
                    text += "  /  ";
                if (start == p)
                    text += (start + 1) + "교시 " + c.getName();
                else
                    text += (start + 1) + "-" + (p + 1) + "교시 " + c.getName();
                p++;
            }
            if (text.length() == 0)
                text = "수업 없음";
            System.out.println("  " + TimeSlot.DAYS.charAt(d) + " | " + text);
        }
        for (int i = 0; i < noTime.size(); i++)
            System.out.println("  ※ 시간이 없는 과목: " + noTime.get(i).getName());
    }

    // ===================== 6. 학점(GPA) 계산 =====================
    private void showGpa() {
        if (manager.isEmpty()) {
            System.out.println("등록된 과목이 없습니다. 먼저 과목을 등록하세요.");
            return;
        }
        System.out.println("[학점(GPA) 계산]  (4.5 만점)");
        System.out.println("<학기별>");
        ArrayList<String> semesters = manager.getSemesters();
        for (int i = 0; i < semesters.size(); i++) {
            ArrayList<Course> list = manager.getCourses(semesters.get(i));
            String text = "  " + semesters.get(i) + " : 신청 " + gpa.getTotalCredit(list) + "학점, 취득 "
                    + gpa.getEarnedCredit(list) + "학점, ";
            if (gpa.getGpaCredit(list) == 0)
                text += "평점 없음 (수강 중이거나 P/NP 과목만 있음)";
            else
                text += "평점 " + GpaCalculator.round2(gpa.calcGpa(list));
            System.out.println(text);
        }

        ArrayList<Course> effective = gpa.getEffectiveCourses(); // 재수강 처리된 목록
        System.out.println("<누적>");
        System.out.println("  취득 학점 : " + gpa.getEarnedCredit(effective) + "학점 (전공 "
                + gpa.getEarnedCredit(effective, "전공") + ", 교양 " + gpa.getEarnedCredit(effective, "교양") + ")");
        if (gpa.getGpaCredit(effective) == 0)
            System.out.println("  누적 평점 : 아직 계산할 성적이 없습니다.");
        else
            System.out.println("  누적 평점 : " + GpaCalculator.round2(gpa.calcGpa(effective)) + " / 4.5");
        int retake = gpa.getRetakeCount();
        if (retake > 0)
            System.out.println("  ※ 재수강한 과목 " + retake + "개는 가장 최근 성적만 누적에 반영했습니다.");
    }

    // ===================== 7. 졸업 요건 확인 =====================
    private void showGraduation() {
        ArrayList<Course> effective = gpa.getEffectiveCourses(); // 재수강 처리된 목록
        int major = gpa.getEarnedCredit(effective, "전공");
        int general = gpa.getEarnedCredit(effective, "교양");
        int total = major + general;

        System.out.println("[졸업 요건 확인]  기준: " + requirement);
        printProgress("총 학점", total, requirement.getTotalCredit());
        printProgress("전공", major, requirement.getMajorCredit());
        printProgress("교양", general, requirement.getGeneralCredit());

        // 수강 중인 과목(성적 없음)의 학점
        int inProgress = 0;
        ArrayList<Course> all = manager.getAllCourses();
        for (int i = 0; i < all.size(); i++) {
            if (!all.get(i).hasGrade())
                inProgress += all.get(i).getCredit();
        }
        if (inProgress > 0)
            System.out.println("  ※ 수강 중인 " + inProgress + "학점을 모두 이수하면 총 " + (total + inProgress) + "학점이 됩니다.");

        if (total >= requirement.getTotalCredit() && major >= requirement.getMajorCredit()
                && general >= requirement.getGeneralCredit())
            System.out.println("  축하합니다! 졸업 요건을 모두 충족했습니다.");

        int choice = readInt("1.졸업 요건 변경  0.돌아가기 >> ", 0, 1);
        if (choice == 1)
            changeRequirement();
    }

    // 항목 하나의 진행률 출력 (예: "전공 : 48 / 72학점 (66%) ■■■■■■□□□□ 24학점 부족")
    private void printProgress(String label, int earned, int required) {
        int percent = GraduationRequirement.getPercent(earned, required);
        String bar = "";
        for (int i = 0; i < 10; i++)
            bar += (i < percent / 10) ? "■" : "□"; // 10%마다 한 칸
        String text = "  " + label + " : " + earned + " / " + required + "학점 (" + percent + "%) " + bar;
        if (earned >= required)
            text += " 충족";
        else
            text += " " + (required - earned) + "학점 부족";
        System.out.println(text);
    }

    // 졸업 요건 변경
    private void changeRequirement() {
        System.out.println("새 졸업 요건을 입력하세요. (전공 + 교양은 총 학점을 넘을 수 없습니다)");
        int total = readInt("총 학점 (1~200) >> ", 1, 200);
        int major = readInt("전공 학점 (0~" + total + ") >> ", 0, total);
        int general = readInt("교양 학점 (0~" + (total - major) + ") >> ", 0, total - major);
        requirement.setCredits(total, major, general);
        modified = true;
        System.out.println("졸업 요건을 변경했습니다: " + requirement);
    }

    // ===================== 8. 목표 학점 계산 =====================
    private void calcTarget() {
        ArrayList<Course> effective = gpa.getEffectiveCourses();
        int earned = gpa.getEarnedCredit(effective);
        int gpaCredit = gpa.getGpaCredit(effective);
        double current = gpa.calcGpa(effective);
        int remaining = requirement.getTotalCredit() - earned; // 졸업까지 남은 학점

        System.out.println("[목표 학점 계산]");
        if (gpaCredit == 0)
            System.out.println("  현재 누적 평점 : 아직 성적이 없습니다.");
        else
            System.out.println("  현재 누적 평점 : " + GpaCalculator.round2(current) + " (평점에 들어간 " + gpaCredit + "학점 기준)");
        System.out.println("  졸업까지 남은 학점 : " + requirement.getTotalCredit() + " - " + earned + " = " + remaining + "학점");
        if (remaining <= 0) {
            System.out.println("  졸업 학점을 이미 모두 채워서 계산할 수 없습니다.");
            return;
        }

        double target = readDouble("목표 평점 (0.0~4.5) >> ", 0.0, 4.5);
        double need = gpa.calcRequiredAverage(target, remaining);

        if (need <= 0) {
            System.out.println("  지금 성적만으로도 목표 " + target + "을(를) 달성할 수 있습니다.");
        } else if (need > 4.5) {
            double max = (current * gpaCredit + 4.5 * remaining) / (gpaCredit + remaining); // 남은 학점을 모두 A+ 받을 때
            System.out.println("  남은 학점을 모두 A+(4.5)로 받아도 목표에 닿을 수 없습니다.");
            System.out.println("  최대로 올릴 수 있는 평점은 " + GpaCalculator.round2(max) + "입니다.");
        } else {
            System.out.println("  남은 " + remaining + "학점에서 평균 " + GpaCalculator.round2(need) + " 이상을 받아야 합니다.");
            System.out.println("  (모든 과목을 " + findGradeAtLeast(need) + " 이상 받으면 달성할 수 있어요)");
        }
        System.out.println("  ※ 남은 과목이 모두 평점에 반영되는(P/NP가 아닌) 과목이라고 가정한 계산입니다.");
    }

    // 평점이 value 이상인 성적 중 가장 낮은 성적 (예: 3.2 -> "B+")
    private String findGradeAtLeast(double value) {
        String[] grades = { "D0", "D+", "C0", "C+", "B0", "B+", "A0", "A+" }; // 낮은 성적부터
        for (int i = 0; i < grades.length; i++) {
            if (GradeTable.getPoint(grades[i]) >= value)
                return grades[i];
        }
        return "A+";
    }

    // ===================== 파일 불러오기 / 저장 =====================

    // 프로그램 시작 시 저장된 졸업 요건과 과목 불러오기
    private void loadData() {
        if (fileManager.requirementFileExists()) {
            GraduationRequirement loaded = fileManager.loadRequirement();
            if (loaded == null)
                System.out.println("졸업 요건 파일이 올바르지 않아 기본값(" + requirement + ")을 사용합니다.");
            else
                requirement = loaded;
        }

        if (!fileManager.courseFileExists()) {
            System.out.println("저장된 데이터가 없습니다. 새로 시작합니다.");
            return;
        }
        int count = fileManager.loadCourses(manager);
        if (count == -1) {
            System.out.println("오류: " + FileManager.COURSE_FILE + " 파일을 읽을 수 없습니다. 빈 상태로 시작합니다.");
            return;
        }
        System.out.println("저장된 과목 " + count + "개를 불러왔습니다.");

        ArrayList<String> errors = fileManager.getErrors();
        if (errors.size() > 0) {
            System.out.println("다음 줄은 형식이 올바르지 않아 건너뛰었습니다.");
            for (int i = 0; i < errors.size(); i++)
                System.out.println("  - " + errors.get(i));
        }
    }

    // 9. 저장
    private void saveData() {
        if (fileManager.saveCourses(manager) && fileManager.saveRequirement(requirement)) {
            modified = false;
            System.out.println("과목 " + manager.getCourseCount() + "개를 " + FileManager.COURSE_FILE + "에, 졸업 요건을 "
                    + FileManager.REQUIREMENT_FILE + "에 저장했습니다.");
        } else {
            System.out.println("오류: 파일을 저장하지 못했습니다. 파일이 다른 프로그램에서 열려 있는지 확인하세요.");
        }
    }

    // ===================== 과목·학기 선택 =====================

    // 등록된 학기 중 하나를 번호로 선택. 취소하거나 학기가 없으면 null
    private String selectSemester() {
        ArrayList<String> semesters = manager.getSemesters();
        if (semesters.size() == 0) {
            System.out.println("등록된 과목이 없습니다.");
            return null;
        }
        for (int i = 0; i < semesters.size(); i++)
            System.out.println("  " + (i + 1) + ". " + semesters.get(i));
        int n = readInt("학기 번호 (0.취소) >> ", 0, semesters.size());
        if (n == 0)
            return null;
        return semesters.get(n - 1);
    }

    // 학기를 고른 뒤 과목을 번호로 선택. 취소하면 null
    private Course selectCourse() {
        String semester = selectSemester();
        if (semester == null)
            return null;
        printSemester(semester);
        ArrayList<Course> list = manager.getCourses(semester);
        int n = readInt("과목 번호 (0.취소) >> ", 0, list.size());
        if (n == 0)
            return null;
        return list.get(n - 1);
    }

    // ===================== 입력 도우미 =====================

    // 한 줄 입력 (앞뒤 공백 제거)
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // min ~ max 범위의 정수를 입력받을 때까지 반복
    private int readInt(String prompt, int min, int max) {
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
    private double readDouble(String prompt, double min, double max) {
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
    private boolean readYesNo(String prompt) {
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
    private String readSemester() {
        while (true) {
            String semester = readLine("학기 (예: 2026-2) >> ");
            if (CourseManager.isValidSemester(semester))
                return semester;
            System.out.println("학기는 '연도-학기' 형식으로 입력하세요. (예: 2026-1, 2026-2)");
        }
    }

    // 과목명 입력 (빈칸, 쉼표 불가)
    private String readName() {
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
    private String readDetail(int category) {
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
    private String readGrade() {
        while (true) {
            String grade = readLine("성적 [" + GradeTable.getGradeList() + "] >> ").toUpperCase();
            if (GradeTable.isValid(grade))
                return grade;
            System.out.println("올바르지 않은 성적입니다.");
        }
    }

    // 수업 시간 여러 개 입력 (예: "월 3 4"), 엔터만 누르면 입력 끝
    private ArrayList<TimeSlot> readTimes() {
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
