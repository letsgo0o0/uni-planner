package uniplanner;

// 수업 시간 하나 (예: 월요일 3~4교시)
public class TimeSlot {
    public static final int MAX_PERIOD = 9; // 하루 최대 교시
    public static final String DAYS = "월화수목금"; // 수업이 있는 요일

    private String day;      // 요일 ("월" ~ "금")
    private int startPeriod; // 시작 교시
    private int endPeriod;   // 끝 교시

    public TimeSlot(String day, int startPeriod, int endPeriod) {
        this.day = day;
        this.startPeriod = startPeriod;
        this.endPeriod = endPeriod;
    }

    public String getDay() { return day; }
    public int getStartPeriod() { return startPeriod; }
    public int getEndPeriod() { return endPeriod; }

    // 요일 문자열이 올바른지 검사 (한 글자이고 월~금 중 하나)
    public static boolean isValidDay(String day) {
        return day.length() == 1 && DAYS.contains(day);
    }

    // 교시 범위가 올바른지 검사
    public static boolean isValidPeriod(int start, int end) {
        return start >= 1 && end <= MAX_PERIOD && start <= end;
    }

    // 다른 수업 시간과 겹치는지 검사
    public boolean overlaps(TimeSlot other) {
        if (!day.equals(other.day)) // 요일이 다르면 겹치지 않음
            return false;
        // 한쪽이 끝나기 전에 다른 쪽이 시작하면 겹침
        return startPeriod <= other.endPeriod && other.startPeriod <= endPeriod;
    }

    // 파일 저장용 문자열 (예: "월-3-4")
    public String toFileString() {
        return day + "-" + startPeriod + "-" + endPeriod;
    }

    // 파일에 저장된 문자열(예: "월-3-4")을 TimeSlot 객체로 바꿈. 형식이 틀리면 null 리턴
    public static TimeSlot parse(String text) {
        String[] parts = text.split("-");
        if (parts.length != 3)
            return null;
        try {
            int start = Integer.parseInt(parts[1]);
            int end = Integer.parseInt(parts[2]);
            if (!isValidDay(parts[0]) || !isValidPeriod(start, end))
                return null;
            return new TimeSlot(parts[0], start, end);
        } catch (NumberFormatException e) { // 교시 자리에 숫자가 아닌 글자가 있음
            return null;
        }
    }

    @Override
    public String toString() {
        if (startPeriod == endPeriod)
            return day + " " + startPeriod + "교시";
        return day + " " + startPeriod + "-" + endPeriod + "교시";
    }
}
