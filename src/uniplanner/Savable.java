package uniplanner;

// 파일에 저장할 수 있는 객체가 지켜야 하는 규격
public interface Savable {
    // 객체의 정보를 파일에 쓸 한 줄 문자열로 만들어 리턴
    String toFileString();
}
