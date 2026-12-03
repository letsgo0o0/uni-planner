package uniplanner;

// 사용자가 입력 도중 q를 눌러 취소했을 때 발생시키는 예외
// InputReader에서 throw하고, ConsoleUI의 메뉴 반복문에서 catch해서 메뉴로 돌아감
public class InputCancelledException extends RuntimeException {
    private static final long serialVersionUID = 1L; // 예외 클래스(직렬화 가능 클래스)에 권장되는 버전 번호

    public InputCancelledException() {
        super("사용자가 입력을 취소했습니다.");
    }
}
