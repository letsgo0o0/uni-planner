package uniplanner;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;

// 과목 데이터를 파일에 저장하고 불러오는 클래스
public class FileManager {
    public static final String COURSE_FILE = "courses.csv"; // 과목 데이터 파일
    public static final String REQUIREMENT_FILE = "requirement.txt"; // 졸업 요건 파일
    private static final String REQUIREMENT_HEADER = "총학점,전공학점,교양학점";
    private static final String HEADER = "학기,구분,과목명,학점,세부구분,성적,수업시간"; // 파일 첫 줄
    private static final String ENCODING = "UTF-8"; // 어느 컴퓨터에서 열어도 한글이 깨지지 않도록 지정
    private static final char BOM = '\uFEFF'; // 엑셀 등이 UTF-8 파일 맨 앞에 붙이는 보이지 않는 표시 문자

    // 불러오다가 건너뛴 줄들의 오류 메시지
    private ArrayList<String> errors = new ArrayList<String>();

    public ArrayList<String> getErrors() {
        return errors;
    }

    // 과목 데이터 파일이 있는지 검사
    public boolean courseFileExists() {
        File file = new File(COURSE_FILE);
        return file.exists();
    }

    // 모든 과목을 파일에 저장. 성공하면 true
    public boolean saveCourses(CourseManager manager) {
        try {
            OutputStreamWriter out = new OutputStreamWriter(new FileOutputStream(COURSE_FILE), ENCODING);
            out.write(HEADER + "\n");
            ArrayList<Course> all = manager.getAllCourses();
            for (int i = 0; i < all.size(); i++)
                out.write(all.get(i).toFileString() + "\n");
            out.close();
            return true;
        } catch (IOException e) { // 파일을 쓸 수 없음 (권한 없음, 다른 프로그램이 사용 중 등)
            return false;
        }
    }

    // 파일에서 과목들을 읽어 manager에 등록. 불러온 과목 수를 리턴, 파일을 읽지 못하면 -1
    public int loadCourses(CourseManager manager) {
        errors.clear();
        int count = 0;
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(new FileInputStream(COURSE_FILE), ENCODING));
            String line;
            int lineNumber = 0;
            while ((line = in.readLine()) != null) { // 한 줄씩 끝까지 읽기
                lineNumber++;
                line = removeBom(line).trim();
                if (line.length() == 0 || line.equals(HEADER)) // 빈 줄과 첫 줄(제목)은 건너뜀
                    continue;

                Course course = parseCourse(line, lineNumber);
                if (course == null) // 형식이 틀린 줄 (오류 메시지는 parseCourse에서 저장)
                    continue;

                if (manager.findCourse(course.getSemester(), course.getName()) != null) {
                    errors.add(lineNumber + "번째 줄: 같은 학기에 같은 과목이 이미 있습니다.");
                    continue;
                }
                Course conflict = manager.findConflict(course.getSemester(), course.getTimes(), null);
                if (conflict != null) {
                    errors.add(lineNumber + "번째 줄: '" + conflict.getName() + "' 과목과 시간이 겹칩니다.");
                    continue;
                }
                manager.addCourse(course);
                count++;
            }
            in.close();
            return count;
        } catch (IOException e) { // 파일을 읽을 수 없음
            return -1;
        }
    }

    // 졸업 요건 파일이 있는지 검사
    public boolean requirementFileExists() {
        File file = new File(REQUIREMENT_FILE);
        return file.exists();
    }

    // 졸업 요건 저장. 성공하면 true
    public boolean saveRequirement(GraduationRequirement requirement) {
        try {
            OutputStreamWriter out = new OutputStreamWriter(new FileOutputStream(REQUIREMENT_FILE), ENCODING);
            out.write(REQUIREMENT_HEADER + "\n");
            out.write(requirement.toFileString() + "\n");
            out.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // 졸업 요건 불러오기. 파일이 없거나 형식이 틀리면 null
    public GraduationRequirement loadRequirement() {
        File file = new File(REQUIREMENT_FILE);
        if (!file.exists())
            return null;
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(new FileInputStream(REQUIREMENT_FILE), ENCODING));
            GraduationRequirement result = null;
            String line;
            while ((line = in.readLine()) != null) {
                line = removeBom(line).trim();
                if (line.length() == 0 || line.equals(REQUIREMENT_HEADER))
                    continue;
                result = GraduationRequirement.parse(line); // 형식이 틀리면 null
                break;
            }
            in.close();
            return result;
        } catch (IOException e) {
            return null;
        }
    }

    // 줄 맨 앞에 BOM이 있으면 떼어냄 (엑셀에서 'CSV UTF-8'로 저장한 파일도 읽을 수 있도록)
    private String removeBom(String line) {
        if (line.length() > 0 && line.charAt(0) == BOM)
            return line.substring(1);
        return line;
    }

    // 파일의 한 줄을 Course 객체로 바꿈. 형식이 틀리면 오류 메시지를 저장하고 null 리턴
    // 형식: 학기,구분,과목명,학점,세부구분,성적,수업시간
    private Course parseCourse(String line, int lineNumber) {
        String[] parts = line.split(",");
        String head = lineNumber + "번째 줄: ";
        if (parts.length != 7) {
            errors.add(head + "항목 개수가 7개가 아닙니다.");
            return null;
        }
        String semester = parts[0].trim();
        String category = parts[1].trim();
        String name = parts[2].trim();
        String detail = parts[4].trim();
        String grade = parts[5].trim().toUpperCase(); // 직접 고친 파일에 소문자(a+)가 있어도 인정
        String timeText = parts[6].trim();

        if (!CourseManager.isValidSemester(semester)) {
            errors.add(head + "학기 형식이 올바르지 않습니다. (" + semester + ")");
            return null;
        }
        if (name.length() == 0) {
            errors.add(head + "과목명이 비어 있습니다.");
            return null;
        }

        int credit;
        try {
            credit = Integer.parseInt(parts[3].trim());
        } catch (NumberFormatException e) {
            errors.add(head + "학점이 숫자가 아닙니다. (" + parts[3] + ")");
            return null;
        }
        if (credit < 1 || credit > 4) {
            errors.add(head + "학점은 1~4 사이여야 합니다. (" + credit + ")");
            return null;
        }
        if (!GradeTable.isValid(grade)) {
            errors.add(head + "올바르지 않은 성적입니다. (" + grade + ")");
            return null;
        }

        Course course;
        if (category.equals("전공") && MajorCourse.isValidType(detail)) {
            course = new MajorCourse(name, credit, semester, grade, detail);
        } else if (category.equals("교양") && GeneralCourse.isValidArea(detail)) {
            course = new GeneralCourse(name, credit, semester, grade, detail);
        } else {
            errors.add(head + "구분 또는 세부구분이 올바르지 않습니다. (" + category + ", " + detail + ")");
            return null;
        }

        if (!timeText.equals("-")) { // "-"이면 수업 시간이 없는 과목
            String[] slots = timeText.split("/");
            for (int i = 0; i < slots.length; i++) {
                TimeSlot slot = TimeSlot.parse(slots[i]);
                if (slot == null) {
                    errors.add(head + "수업 시간 형식이 올바르지 않습니다. (" + slots[i] + ")");
                    return null;
                }
                ArrayList<TimeSlot> before = course.getTimes();
                for (int j = 0; j < before.size(); j++) { // 같은 과목의 수업 시간끼리 겹치는지 검사
                    if (before.get(j).overlaps(slot)) {
                        errors.add(head + "같은 과목의 수업 시간끼리 겹칩니다. (" + timeText + ")");
                        return null;
                    }
                }
                course.addTime(slot);
            }
        }
        return course;
    }
}
