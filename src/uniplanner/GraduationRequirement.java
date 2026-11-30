package uniplanner;

// 졸업 요건 (총 학점, 전공 학점, 교양 학점)
public class GraduationRequirement implements Savable {
    // 기본값 (파일이 없을 때 사용)
    public static final int DEFAULT_TOTAL = 130;
    public static final int DEFAULT_MAJOR = 72;
    public static final int DEFAULT_GENERAL = 36;

    private int totalCredit;   // 졸업에 필요한 총 학점
    private int majorCredit;   // 그중 전공 학점
    private int generalCredit; // 그중 교양 학점

    public GraduationRequirement() {
        this(DEFAULT_TOTAL, DEFAULT_MAJOR, DEFAULT_GENERAL);
    }

    public GraduationRequirement(int totalCredit, int majorCredit, int generalCredit) {
        this.totalCredit = totalCredit;
        this.majorCredit = majorCredit;
        this.generalCredit = generalCredit;
    }

    public int getTotalCredit() { return totalCredit; }
    public int getMajorCredit() { return majorCredit; }
    public int getGeneralCredit() { return generalCredit; }

    // 세 값을 한꺼번에 변경
    public void setCredits(int totalCredit, int majorCredit, int generalCredit) {
        this.totalCredit = totalCredit;
        this.majorCredit = majorCredit;
        this.generalCredit = generalCredit;
    }

    // 올바른 요건인지 검사 (총 학점이 1 이상, 전공 + 교양이 총 학점을 넘지 않음)
    public static boolean isValid(int total, int major, int general) {
        return total >= 1 && major >= 0 && general >= 0 && major + general <= total;
    }

    // 달성률(%) 계산. 100%를 넘으면 100
    public static int getPercent(int earned, int required) {
        if (required == 0)
            return 100;
        int percent = earned * 100 / required;
        return percent > 100 ? 100 : percent;
    }

    // 파일 저장용 한 줄 (예: "130,72,36")
    @Override
    public String toFileString() {
        return totalCredit + "," + majorCredit + "," + generalCredit;
    }

    // 파일의 한 줄을 객체로 바꿈. 형식이 틀리면 null 리턴
    public static GraduationRequirement parse(String line) {
        String[] parts = line.split(",");
        if (parts.length != 3)
            return null;
        try {
            int total = Integer.parseInt(parts[0].trim());
            int major = Integer.parseInt(parts[1].trim());
            int general = Integer.parseInt(parts[2].trim());
            if (!isValid(total, major, general))
                return null;
            return new GraduationRequirement(total, major, general);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return "총 " + totalCredit + "학점 / 전공 " + majorCredit + "학점 / 교양 " + generalCredit + "학점";
    }
}
