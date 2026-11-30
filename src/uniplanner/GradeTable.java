package uniplanner;

import java.util.HashMap;

// 성적과 평점(4.5 만점)을 관리하는 클래스
public class GradeTable {
    public static final String NO_GRADE = "-"; // 아직 성적이 없는(수강 중인) 과목

    // 성적 -> 평점 (GPA에 들어가는 성적만 저장)
    private static HashMap<String, Double> table = createTable();

    private static HashMap<String, Double> createTable() {
        HashMap<String, Double> map = new HashMap<String, Double>();
        map.put("A+", 4.5);
        map.put("A0", 4.0);
        map.put("B+", 3.5);
        map.put("B0", 3.0);
        map.put("C+", 2.5);
        map.put("C0", 2.0);
        map.put("D+", 1.5);
        map.put("D0", 1.0);
        map.put("F", 0.0);
        return map;
    }

    // 성적에 해당하는 평점 리턴. GPA에 들어가지 않는 성적(P, NP, -)이면 null 리턴
    public static Double getPoint(String grade) {
        return table.get(grade);
    }

    // 입력 가능한 성적인지 검사
    public static boolean isValid(String grade) {
        return table.containsKey(grade) || grade.equals("P") || grade.equals("NP")
                || grade.equals(NO_GRADE);
    }

    // 학점을 딴 것으로 인정되는 성적인지 검사 (F, NP, 수강 중은 인정 안 됨)
    public static boolean isEarned(String grade) {
        return isValid(grade) && !grade.equals("F") && !grade.equals("NP")
                && !grade.equals(NO_GRADE);
    }

    // 사용자에게 보여줄 입력 가능한 성적 목록
    public static String getGradeList() {
        return "A+, A0, B+, B0, C+, C0, D+, D0, F, P, NP (수강 중이면 " + NO_GRADE + ")";
    }
}
