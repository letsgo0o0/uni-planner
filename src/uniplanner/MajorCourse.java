package uniplanner;

// 전공 과목
public class MajorCourse extends Course {
    private String majorType; // "전공필수" 또는 "전공선택"

    public MajorCourse(String name, int credit, String semester, String grade, String majorType) {
        super(name, credit, semester, grade);
        this.majorType = majorType;
    }

    // 입력 가능한 전공 세부 구분인지 검사
    public static boolean isValidType(String type) {
        return type.equals("전공필수") || type.equals("전공선택");
    }

    public void setMajorType(String majorType) { this.majorType = majorType; }

    @Override
    public String getCategory() {
        return "전공";
    }

    @Override
    public String getDetail() {
        return majorType;
    }
}
