package uniplanner;

import java.util.ArrayList;
import java.util.NoSuchElementException;

// 메뉴를 보여주고 사용자 입력을 받아 기능을 실행하는 클래스
public class ConsoleUI {
    private InputReader input = new InputReader(); // 키보드 입력 담당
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
            try {
                int menu = input.readInt("메뉴 선택 >> ", 0, 9);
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
                        if (modified && input.readYesNo("저장하지 않은 변경 사항이 있습니다. 저장할까요? (y/n) >> "))
                            saveData();
                        System.out.println("프로그램을 종료합니다.");
                        input.close();
                        return;
                }
            } catch (InputCancelledException e) { // 입력 도중 q를 누름
                // 각 기능은 입력을 모두 받은 뒤에 데이터를 바꾸므로, 중간에 취소해도 데이터는 그대로
                System.out.println();
                System.out.println("입력을 취소하고 메뉴로 돌아갑니다.");
            } catch (NoSuchElementException e) { // 입력이 끊김 (콘솔에서 Ctrl+Z 또는 Ctrl+D)
                // 더 이상 입력을 받을 수 없으므로 오류로 멈추지 않고 안내 후 종료
                System.out.println();
                System.out.println("입력이 끝나서 프로그램을 종료합니다.");
                if (modified)
                    System.out.println("(저장하지 않은 변경 사항은 파일에 반영되지 않았습니다)");
                return;
            }
        }
    }

    private void printMenu() {
        System.out.println();
        // 두 칸으로 출력. 왼쪽 칸은 한글과 전각 공백(　)만으로 8글자를 채워서
        // 글자마다 폭이 다른 글꼴에서도 오른쪽 칸의 시작 위치가 맞음
        System.out.println("------------------- 메뉴 -------------------");
        System.out.println("  1. 과목　등록　　　  2. 과목 조회·검색");
        System.out.println("  3. 과목　수정　　　  4. 과목 삭제");
        System.out.println("  5. 시간표　보기　　  6. 학점(GPA) 계산");
        System.out.println("  7. 졸업　요건　확인  8. 목표 학점 계산");
        System.out.println("  9. 저장　　　　　　  0. 종료");
        System.out.println("--------------------------------------------");
        System.out.println("  (입력 도중 " + InputReader.CANCEL_KEY + "를 누르면 취소하고 메뉴로 돌아갑니다)");
        System.out.println();
    }

    // ===================== 1. 과목 등록 =====================
    private void addCourse() {
        System.out.println("[과목 등록]");
        String semester = input.readSemester();
        int category = input.readInt("구분 (1.전공  2.교양) >> ", 1, 2);
        String detail = input.readDetail(category);

        String name = readNewName(semester, null);
        if (name == null) {
            System.out.println("등록을 취소했습니다.");
            return;
        }
        printRetakeNotice(semester, name);

        int credit = input.readInt("학점 (1~4) >> ", 1, 4);
        ArrayList<TimeSlot> times = readTimesWithoutConflict(semester, null);
        if (times == null) {
            System.out.println("등록을 취소했습니다.");
            return;
        }

        String grade = input.readGrade();

        Course course;
        if (category == 1)
            course = new MajorCourse(name, credit, semester, grade, detail);
        else
            course = new GeneralCourse(name, credit, semester, grade, detail);
        for (int i = 0; i < times.size(); i++)
            course.addTime(times.get(i));

        manager.addCourse(course);
        modified = true;
        System.out.println(); // 완료 메시지를 눈에 띄게 한 줄 띄움
        System.out.println("등록 완료: " + course);
    }

    // 같은 학기에 없는 과목명을 입력받음. 중복이면 다시 입력할지 묻고, 그만두면 null
    // exclude: 중복 검사에서 뺄 과목 (수정할 때 자기 자신)
    private String readNewName(String semester, Course exclude) {
        while (true) {
            String name = input.readName();
            Course same = manager.findCourse(semester, name);
            if (same == null || same == exclude)
                return name;
            System.out.println("오류: " + semester + " 학기에 '" + name + "' 과목이 이미 있습니다.");
            if (!input.readYesNo("다른 과목명으로 다시 입력할까요? (y/n) >> "))
                return null;
        }
    }

    // 다른 학기에 같은 이름의 과목이 있으면 재수강 안내 출력
    private void printRetakeNotice(String semester, String name) {
        ArrayList<Course> all = manager.getAllCourses();
        String before = "";
        for (int i = 0; i < all.size(); i++) {
            Course c = all.get(i);
            if (c.getName().equals(name) && !c.getSemester().equals(semester))
                before += (before.length() > 0 ? ", " : "") + c.getSemester();
        }
        if (before.length() > 0)
            System.out.println("※ " + before + " 학기에 들은 과목입니다. 재수강으로 처리되어 누적 평점에는 가장 최근 성적만 반영됩니다.");
    }

    // 같은 학기 다른 과목과 겹치지 않는 수업 시간을 입력받음. 겹치면 다시 입력할지 묻고, 그만두면 null
    // exclude: 겹침 검사에서 뺄 과목 (수정할 때 자기 자신)
    private ArrayList<TimeSlot> readTimesWithoutConflict(String semester, Course exclude) {
        while (true) {
            ArrayList<TimeSlot> times = input.readTimes();
            Course conflict = manager.findConflict(semester, times, exclude);
            if (conflict == null)
                return times;
            System.out.println("오류: '" + conflict.getName() + "' (" + conflict.getTimeString() + ") 과목과 시간이 겹칩니다.");
            if (!input.readYesNo("수업 시간을 다시 입력할까요? (y/n) >> "))
                return null;
        }
    }

    // ===================== 2. 과목 조회·검색 =====================
    private void showCourses() {
        if (manager.isEmpty()) {
            System.out.println("등록된 과목이 없습니다. 먼저 과목을 등록하세요.");
            return;
        }
        System.out.println("[과목 조회·검색]");
        int choice = input.readInt("1.전체 보기  2.학기별 보기  3.과목명 검색  0.돌아가기 >> ", 0, 3);
        if (choice == 1) {
            ArrayList<String> semesters = manager.getSemesters();
            for (int i = 0; i < semesters.size(); i++)
                printSemester(semesters.get(i));
        } else if (choice == 2) {
            String semester = selectSemester();
            if (semester != null)
                printSemester(semester);
        } else if (choice == 3) {
            String keyword = input.readLine("검색어 >> ");
            if (keyword.length() == 0) { // 빈 검색어는 모든 과목과 일치하므로 막음
                System.out.println("검색어를 입력하세요.");
                return;
            }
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

        System.out.println(); // 과목 목록과 수정 내용을 구분하기 위해 한 줄 띄움
        System.out.println("선택한 과목: " + course);
        int choice = input.readInt("수정할 항목 (1.과목명 2.학점 3.성적 4.세부구분 5.수업시간 0.취소) >> ", 0, 5);
        System.out.println();
        switch (choice) {
            case 1:
                String name = readNewName(course.getSemester(), course);
                if (name == null) {
                    System.out.println("수정을 취소했습니다.");
                    return;
                }
                course.setName(name);
                printRetakeNotice(course.getSemester(), name); // 이름을 바꿔서 재수강이 되는 경우 안내
                break;
            case 2:
                course.setCredit(input.readInt("학점 (1~4) >> ", 1, 4));
                break;
            case 3:
                course.setGrade(input.readGrade());
                break;
            case 4:
                if (course instanceof MajorCourse) { // 실제 객체가 전공 과목이면
                    MajorCourse major = (MajorCourse) course; // 다운캐스팅
                    major.setMajorType(input.readDetail(1));
                } else {
                    GeneralCourse general = (GeneralCourse) course;
                    general.setArea(input.readDetail(2));
                }
                break;
            case 5:
                ArrayList<TimeSlot> times = readTimesWithoutConflict(course.getSemester(), course);
                if (times == null) {
                    System.out.println("수정을 취소했습니다.");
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
        System.out.println(); // 완료 메시지를 눈에 띄게 한 줄 띄움
        System.out.println("수정 완료: " + course);
    }

    // ===================== 4. 과목 삭제 =====================
    private void deleteCourse() {
        System.out.println("[과목 삭제]");
        Course course = selectCourse();
        if (course == null)
            return;

        System.out.println("선택한 과목: " + course);
        if (input.readYesNo("정말 삭제할까요? (y/n) >> ")) {
            manager.removeCourse(course);
            modified = true;
            System.out.println(); // 완료 메시지를 눈에 띄게 한 줄 띄움
            System.out.println("'" + course.getName() + "' 과목을 삭제했습니다.");
        } else {
            System.out.println("삭제를 취소했습니다.");
        }
    }

    // ===================== 5. 시간표 보기 =====================
    // 격자 시간표: 칸에는 과목 기호(Ａ, Ｂ, Ｃ, ...)를 넣고, 표 아래에 기호가 어떤 과목인지 설명
    // 표 안의 글자는 모두 한글 또는 전각 문자(한글과 폭이 같은 문자)라서 콘솔 글꼴과 관계없이 세로줄이 맞음
    private void showTimetable() {
        System.out.println("[시간표 보기]");
        String semester = selectSemester();
        if (semester == null)
            return;

        // 수업 시간이 있는 과목에만 기호를 붙임 (0번째 과목 Ａ, 1번째 Ｂ, ...)
        ArrayList<Course> list = manager.getCourses(semester);
        ArrayList<Course> timed = new ArrayList<Course>();  // 시간이 있는 과목
        ArrayList<Course> noTime = new ArrayList<Course>(); // 시간이 없는 과목
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getTimes().size() > 0)
                timed.add(list.get(i));
            else
                noTime.add(list.get(i));
        }

        // 2차원 배열에 과목 기호 채우기: table[교시-1][요일 번호], 수업이 없으면 0
        char[][] table = new char[TimeSlot.MAX_PERIOD][TimeSlot.DAYS.length()];
        for (int i = 0; i < timed.size(); i++) {
            char symbol = (char) ('Ａ' + i); // 전각 영문 대문자 (Ａ의 문자 코드 + i)
            ArrayList<TimeSlot> times = timed.get(i).getTimes();
            for (int j = 0; j < times.size(); j++) {
                TimeSlot slot = times.get(j);
                int day = TimeSlot.DAYS.indexOf(slot.getDay()); // 월=0, 화=1, ... 금=4
                for (int p = slot.getStartPeriod(); p <= slot.getEndPeriod(); p++)
                    table[p - 1][day] = symbol;
            }
        }

        // 표 출력
        System.out.println("<" + semester + " 학기 시간표>");
        String header = "　|";
        String line = "－|";
        for (int d = 0; d < TimeSlot.DAYS.length(); d++) {
            header += "　" + TimeSlot.DAYS.charAt(d) + "　|";
            line += "－－－|"; // 교차점도 세로줄과 같은 '|'를 써야 위치가 맞음
        }
        System.out.println(header);
        System.out.println(line);
        for (int p = 0; p < TimeSlot.MAX_PERIOD; p++) {
            String row = (char) ('１' + p) + "|"; // 전각 숫자 １~９
            for (int d = 0; d < TimeSlot.DAYS.length(); d++) {
                if (table[p][d] == 0) // 수업이 없는 칸
                    row += "　　　|";
                else
                    row += "　" + table[p][d] + "　|";
            }
            System.out.println(row);
        }
        System.out.println(line);

        // 기호 설명
        for (int i = 0; i < timed.size(); i++) {
            Course c = timed.get(i);
            System.out.println("  " + (char) ('A' + i) + " = " + c.getName() + " : " + c.getTimeString());
        }
        if (noTime.size() > 0) { // 시간이 없는 과목은 한 줄에 쉼표로 이어서 출력
            String names = "";
            for (int i = 0; i < noTime.size(); i++) {
                if (i > 0)
                    names += ", ";
                names += noTime.get(i).getName();
            }
            System.out.println("  ※ 시간이 없는 과목(온라인 강의 등) : " + names);
        }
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
                    + gpa.getSemesterEarnedCredit(list) + "학점, ";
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
            System.out.println("  ※ 재수강한 과목 " + retake + "개는 가장 최근 성적만 누적에 반영하고, 이전 학기의 취득 학점에서는 뺐습니다.");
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
        // 이미 학점을 딴 과목을 재수강 중이면 졸업 학점이 늘어나지 않으므로 제외
        int inProgress = 0;
        ArrayList<Course> all = manager.getAllCourses();
        for (int i = 0; i < all.size(); i++) {
            Course c = all.get(i);
            if (!c.hasGrade() && !isEarnedBefore(effective, c.getName()))
                inProgress += c.getCredit();
        }
        if (inProgress > 0)
            System.out.println("  ※ 수강 중인 " + inProgress + "학점을 모두 이수하면 총 " + (total + inProgress) + "학점이 됩니다.");

        if (total >= requirement.getTotalCredit() && major >= requirement.getMajorCredit()
                && general >= requirement.getGeneralCredit())
            System.out.println("  축하합니다! 졸업 요건을 모두 충족했습니다.");

        int choice = input.readInt("1.졸업 요건 변경  0.돌아가기 >> ", 0, 1);
        if (choice == 1)
            changeRequirement();
    }

    // 같은 이름의 과목을 이미 이수했는지 검사 (재수강 중인 과목 판별용)
    private boolean isEarnedBefore(ArrayList<Course> effective, String name) {
        for (int i = 0; i < effective.size(); i++) {
            Course c = effective.get(i);
            if (c.getName().equals(name) && GradeTable.isEarned(c.getGrade()))
                return true;
        }
        return false;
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
        int total = input.readInt("총 학점 (1~200) >> ", 1, 200);
        int major = input.readInt("전공 학점 (0~" + total + ") >> ", 0, total);
        int general = input.readInt("교양 학점 (0~" + (total - major) + ") >> ", 0, total - major);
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

        double target = input.readDouble("목표 평점 (0.0~4.5) >> ", 0.0, 4.5);
        double need = gpa.calcRequiredAverage(target, remaining);

        if (need <= 0) {
            System.out.println("  지금 성적만으로도 목표 " + target + "을(를) 달성할 수 있습니다.");
        } else if (need > 4.5) {
            double max = (current * gpaCredit + 4.5 * remaining) / (gpaCredit + remaining); // 남은 학점을 모두 A+ 받을 때
            System.out.println("  남은 학점을 모두 A+(4.5)로 받아도 목표에 닿을 수 없습니다.");
            System.out.println("  최대로 올릴 수 있는 평점은 " + GpaCalculator.round2(max) + "입니다.");
        } else {
            System.out.println("  남은 " + remaining + "학점에서 평균 " + GpaCalculator.round2(need) + " 이상을 받아야 합니다.");
        }
        System.out.println("  ※ 남은 과목이 모두 평점에 반영되는(P/NP가 아닌) 과목이라고 가정한 계산입니다.");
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
        int n = input.readInt("학기 번호 (0.취소) >> ", 0, semesters.size());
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
        int n = input.readInt("과목 번호 (0.취소) >> ", 0, list.size());
        if (n == 0)
            return null;
        return list.get(n - 1);
    }
}
