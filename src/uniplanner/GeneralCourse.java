package uniplanner;

// 교양 과목
public class GeneralCourse extends Course {
    private String area; // "기초교양", "균형교양", "자유교양"

    public GeneralCourse(String name, int credit, String semester, String grade, String area) {
        super(name, credit, semester, grade);
        this.area = area;
    }

    // 입력 가능한 교양 영역인지 검사
    public static boolean isValidArea(String area) {
        return area.equals("기초교양") || area.equals("균형교양") || area.equals("자유교양");
    }

    public void setArea(String area) { this.area = area; }

    @Override
    public String getCategory() {
        return "교양";
    }

    @Override
    public String getDetail() {
        return area;
    }
}
