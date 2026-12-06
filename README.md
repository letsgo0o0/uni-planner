# 대학생 시간표 & 학점 관리 프로그램 (uni-planner)

> 문제해결및실습: JAVA 기말 프로젝트 · Java 콘솔 프로그램
>
> 📄 [프로젝트 개요 발표자료(PDF)](docs/presentation.pdf) · 🧪 [테스트 기록](TEST.md)

수강한 과목을 학기별로 등록하면 **시간 겹침을 자동으로 검사**하고, **재수강까지 반영한 학점(GPA)**, **졸업 요건 진행률**, **목표 학점을 위해 남은 학기에 받아야 할 평균**을 계산해 주는 프로그램입니다.

## 1. 문제 정의와 목표

**문제**
- 수강 신청 기간마다 과목 시간이 겹치는지 일일이 손으로 확인해야 합니다.
- 학교 포털은 이번 학기 성적만 보여 주기 쉬워서, **재수강을 반영한 누적 평점**이나 **졸업까지 남은 학점**을 한눈에 보기 어렵습니다.
- "졸업할 때 평점 3.5를 넘기려면 앞으로 평균 몇 점을 받아야 하지?"를 매번 계산기로 따져야 합니다.

**목표**
- 학기별 과목을 한곳에서 관리하고(등록·조회·수정·삭제), 등록할 때 시간 겹침을 자동으로 막는다.
- 재수강·P/NP·F 규칙을 반영해 학기별·누적 평점을 정확하게 계산한다.
- 졸업 요건 대비 진행률과 목표 평점 달성 조건을 바로 보여 준다.
- 데이터를 파일에 저장해서 다음에 실행해도 그대로 이어서 쓸 수 있게 한다.

## 2. 주요 기능

| 메뉴 | 기능 | 설명 |
|---|---|---|
| 1 | **과목 등록** | 학기, 전공/교양, 세부 구분, 과목명, 학점, 수업 시간(여러 개), 성적 입력. **같은 학기 과목과 시간이 겹치면 어떤 과목과 겹치는지 알려 주고 다시 입력**받음. 예전 학기에 들은 과목이면 재수강 안내 |
| 2 | **과목 조회·검색** | 전체(학기 순) / 학기별 / 과목명 검색(부분 일치) |
| 3 | **과목 수정** | 과목명, 학점, 성적, 세부 구분, 수업 시간 수정 (수업 시간을 바꾸면 겹침 다시 검사) |
| 4 | **과목 삭제** | 한 번 더 확인(y/n) 후 삭제 |
| 5 | **시간표 보기** | 학기를 고르면 교시×요일 격자에 과목 기호(Ａ, Ｂ, Ｃ…)를 표시하고, 표 아래에 기호별 과목명과 수업 시간을 출력 |
| 6 | **학점(GPA) 계산** | 학기별 신청·취득 학점과 평점, 재수강을 반영한 누적 평점 (4.5 만점) |
| 7 | **졸업 요건 확인** | 총·전공·교양 학점 진행률(%)과 부족한 학점. 졸업 요건 값 변경 가능 |
| 8 | **목표 학점 계산** | 목표 평점을 넣으면 남은 학점에서 받아야 할 평균 평점을 계산 (불가능하면 최대로 올릴 수 있는 평점 안내) |
| 9 | **저장** | `courses.csv`(과목), `requirement.txt`(졸업 요건)에 저장. 실행할 때 자동으로 불러오고, 저장하지 않고 끝내려 하면 저장할지 물어봄 |

**입력 도중 취소**: 어느 입력 칸에서든 `q`를 입력하면 지금 하던 작업을 취소하고 메뉴로 돌아갑니다. 각 기능은 입력을 모두 받은 뒤에 데이터를 바꾸므로, 중간에 취소해도 데이터는 그대로입니다. (그래서 과목명으로 `q` 한 글자는 쓸 수 없습니다)

**학점 계산 규칙**
- 성적: A+ 4.5, A0 4.0, B+ 3.5, B0 3.0, C+ 2.5, C0 2.0, D+ 1.5, D0 1.0, F 0.0, P/NP (수강 중이면 `-`)
- 평점 = (평점 × 학점)의 합 ÷ 학점의 합
- **P/NP와 수강 중인 과목**은 평점 계산에서 제외. P는 취득 학점에는 포함
- **F**는 평점에는 0점으로 포함, 취득 학점에서는 제외
- **재수강**: 같은 과목을 여러 번 들으면 성적이 나온 기록 중 **가장 최근 학기 성적만** 누적에 반영

## 3. 실행 화면

샘플 데이터(`courses.csv`, 4개 학기 21과목)로 실행한 화면입니다.

<details open>
<summary><b>시작 화면과 메뉴</b></summary>

```
========================================
   대학생 시간표 & 학점 관리 프로그램
========================================
저장된 과목 21개를 불러왔습니다.

------------------- 메뉴 -------------------
  1. 과목　등록　　　  2. 과목 조회·검색
  3. 과목　수정　　　  4. 과목 삭제
  5. 시간표　보기　　  6. 학점(GPA) 계산
  7. 졸업　요건　확인  8. 목표 학점 계산
  9. 저장　　　　　　  0. 종료
--------------------------------------------
  (입력 도중 q를 누르면 취소하고 메뉴로 돌아갑니다)

메뉴 선택 >>
```
</details>

<details open>
<summary><b>5. 시간표 보기</b></summary>

```
<2026-2 학기 시간표>
　|　월　|　화　|　수　|　목　|　금　|
－|－－－|－－－|－－－|－－－|－－－|
１|　　　|　Ｂ　|　　　|　Ｃ　|　Ｃ　|
２|　　　|　Ｂ　|　　　|　Ｃ　|　Ｃ　|
３|　Ａ　|　Ｂ　|　Ａ　|　　　|　　　|
４|　Ａ　|　　　|　Ａ　|　　　|　　　|
５|　　　|　Ｄ　|　　　|　Ｄ　|　　　|
６|　　　|　Ｄ　|　Ｅ　|　Ｄ　|　　　|
７|　　　|　　　|　Ｅ　|　　　|　　　|
８|　　　|　　　|　　　|　　　|　　　|
９|　　　|　　　|　　　|　　　|　　　|
－|－－－|－－－|－－－|－－－|－－－|
  A = 자바프로그래밍 : 월 3-4교시, 수 3-4교시
  B = 운영체제 : 화 1-3교시
  C = 데이터베이스 : 목 1-2교시, 금 1-2교시
  D = 웹프로그래밍 : 화 5-6교시, 목 5-6교시
  E = AI와 사회 : 수 6-7교시
  ※ 시간이 없는 과목(온라인 강의 등) : 온라인특강
```
표 안에는 한글과 전각 문자(한글과 폭이 같은 `　`, `Ａ`, `１` 등)만 써서, 명령 프롬프트와 Eclipse 콘솔 모두에서 세로줄이 맞습니다.
</details>

<details open>
<summary><b>6. 학점(GPA) 계산</b></summary>

```
[학점(GPA) 계산]  (4.5 만점)
<학기별>
  2025-1 : 신청 13학점, 취득 13학점, 평점 3.18
  2025-2 : 신청 14학점, 취득 11학점, 평점 3.14
  2026-1 : 신청 13학점, 취득 13학점, 평점 4.0
  2026-2 : 신청 15학점, 취득 0학점, 평점 없음 (수강 중이거나 P/NP 과목만 있음)
<누적>
  취득 학점 : 34학점 (전공 21, 교양 13)
  누적 평점 : 3.51 / 4.5
  ※ 재수강한 과목 1개는 가장 최근 성적만 누적에 반영했습니다.
```
</details>

<details open>
<summary><b>7. 졸업 요건 확인 / 8. 목표 학점 계산</b></summary>

```
[졸업 요건 확인]  기준: 총 130학점 / 전공 72학점 / 교양 36학점
  총 학점 : 34 / 130학점 (26%) ■■□□□□□□□□ 96학점 부족
  전공 : 21 / 72학점 (29%) ■■□□□□□□□□ 51학점 부족
  교양 : 13 / 36학점 (36%) ■■■□□□□□□□ 23학점 부족
  ※ 수강 중인 15학점을 모두 이수하면 총 49학점이 됩니다.

[목표 학점 계산]
  현재 누적 평점 : 3.51 (평점에 들어간 34학점 기준)
  졸업까지 남은 학점 : 130 - 34 = 96학점
목표 평점 (0.0~4.5) >> 3.8
  남은 96학점에서 평균 3.9 이상을 받아야 합니다.
```
</details>

<details>
<summary><b>1. 과목 등록 중 시간 겹침과 잘못된 입력 처리 (펼치기)</b></summary>

```
[과목 등록]
학기 (예: 2026-2) >> 2026-3
학기는 '연도-학기' 형식으로 입력하세요. (예: 2026-1, 2026-2)
학기 (예: 2026-2) >> 2026-2
구분 (1.전공  2.교양) >> 1
전공 구분 (1.전공필수  2.전공선택) >> 1
과목명 >> 자바프로그래밍
오류: 2026-2 학기에 '자바프로그래밍' 과목이 이미 있습니다.
다른 과목명으로 다시 입력할까요? (y/n) >> y
과목명 >> 네트워크
학점 (1~4) >> 9
1~4 사이의 숫자를 입력하세요.
학점 (1~4) >> 3
수업 시간을 '요일 시작교시 끝교시' 형식으로 입력하세요. (예: 월 3 4)
다 입력했으면 엔터만 누르세요. (시간이 없는 과목은 바로 엔터)
수업 시간 1 >> 토 1 2
요일은 월~금 중 하나로 입력하세요.
수업 시간 1 >> 월 4 5
수업 시간 2 >>
오류: '자바프로그래밍' (월 3-4교시, 수 3-4교시) 과목과 시간이 겹칩니다.
수업 시간을 다시 입력할까요? (y/n) >> y
수업 시간을 '요일 시작교시 끝교시' 형식으로 입력하세요. (예: 월 3 4)
다 입력했으면 엔터만 누르세요. (시간이 없는 과목은 바로 엔터)
수업 시간 1 >> 금 5 6
수업 시간 2 >>
성적 [A+, A0, B+, B0, C+, C0, D+, D0, F, P, NP (수강 중이면 -)] >> -
등록 완료: [전공필수] 네트워크 (3학점) 성적: 수강 중 | 금 5-6교시
```
</details>

<details>
<summary><b>입력 도중 q로 취소 (펼치기)</b></summary>

```
[과목 등록]
학기 (예: 2026-2) >> 2026-2
구분 (1.전공  2.교양) >> 1
전공 구분 (1.전공필수  2.전공선택) >> 1
과목명 >> 네트워크
학점 (1~4) >> 3
수업 시간을 '요일 시작교시 끝교시' 형식으로 입력하세요. (예: 월 3 4)
다 입력했으면 엔터만 누르세요. (시간이 없는 과목은 바로 엔터)
수업 시간 1 >> q

입력을 취소하고 메뉴로 돌아갑니다.
```
</details>

더 많은 실행 화면과 테스트 결과는 [TEST.md](TEST.md)에 있습니다.

## 4. 개발 환경과 필요한 것

| 항목 | 내용 |
|---|---|
| 언어 | Java (**JDK 17 이상**이면 실행 가능. 개발: JDK 21 / Eclipse 내장 JDK 25, 컴파일 준수 수준 17) |
| IDE | Eclipse IDE 2026-12 (명령 프롬프트로도 실행 가능) |
| 외부 라이브러리 | 없음 (Java 표준 라이브러리만 사용) |
| 데이터 파일 | `courses.csv`, `requirement.txt` (프로젝트 폴더 바로 아래, UTF-8). **샘플 데이터가 들어 있고, 없어도 빈 상태로 실행됩니다** |

## 5. 실행 방법

먼저 저장소를 내려받습니다.
```
git clone https://github.com/letsgo0o0/uni-planner.git
```
(또는 GitHub 페이지의 **Code → Download ZIP** 후 압축 풀기)

### 방법 1. Eclipse
1. **File → Import → General → Existing Projects into Workspace** → Next
2. **Select root directory**에 내려받은 `uni-planner` 폴더 선택 → Finish
3. `src/uniplanner/Main.java` 오른쪽 클릭 → **Run As → Java Application**
4. 아래 **Console** 창을 한 번 클릭한 뒤 메뉴 번호를 입력

### 방법 2. 명령 프롬프트 (Windows)
`uni-planner` 폴더에서 실행합니다. (데이터 파일을 이 폴더에서 찾습니다)
```
cd uni-planner
javac -encoding UTF-8 -d bin src\uniplanner\*.java
java -cp bin uniplanner.Main
```
macOS / Linux 터미널에서는 `src/uniplanner/*.java`처럼 `/`를 사용합니다.

> `-encoding UTF-8`은 소스 코드의 한글 주석·문자열을 올바르게 읽기 위한 옵션입니다. (JDK 17은 윈도우에서 기본 인코딩이 MS949라서 필요)

### 사용 예시
1. 실행하면 샘플 과목 21개를 자동으로 불러옵니다.
2. `5` → `4`를 입력하면 2026-2 학기 시간표가 나옵니다.
3. `6`(학점 계산), `7`(졸업 요건), `8`(목표 학점, 예: `3.8` 입력)로 계산 결과를 확인합니다.
4. `1`로 과목을 등록해 봅니다. 수업 시간에 `월 4 5`를 넣으면 자바프로그래밍과 겹친다는 안내가 나옵니다. 입력하다가 그만두고 싶으면 `q`를 누르면 됩니다.
5. `0`을 누르면 저장할지 묻습니다. `y`면 `courses.csv`에 저장되고, 다음 실행 때 그대로 불러옵니다.

샘플 데이터로 되돌리려면 GitHub의 `courses.csv`를 다시 받으면 됩니다.

## 6. 프로그램 구조

```
uni-planner
├─ src/uniplanner
│   ├─ Main.java                  프로그램 시작점
│   ├─ ConsoleUI.java             메뉴 출력과 기능 흐름
│   ├─ InputReader.java           키보드 입력, 잘못된 입력이면 다시 묻기, q면 취소
│   ├─ InputCancelledException.java  입력 도중 취소를 알리는 예외
│   ├─ Savable.java               (인터페이스) 파일에 저장할 수 있는 객체의 규격
│   ├─ Course.java                (추상 클래스) 과목 공통 정보
│   ├─ MajorCourse.java           전공 과목 (전공필수/전공선택)
│   ├─ GeneralCourse.java         교양 과목 (기초/균형/자유교양)
│   ├─ TimeSlot.java              수업 시간 하나 (요일 + 교시), 겹침 검사
│   ├─ GradeTable.java            성적 → 평점 변환표
│   ├─ CourseManager.java         학기별 과목 목록 관리, 시간 겹침 검사
│   ├─ GpaCalculator.java         평점·취득 학점·재수강·목표 학점 계산
│   ├─ GraduationRequirement.java 졸업 요건
│   └─ FileManager.java           파일 저장·불러오기
├─ courses.csv                    과목 데이터 (샘플)
├─ requirement.txt                졸업 요건 데이터
├─ TEST.md                        테스트 기록
└─ docs/                          발표자료(PDF), 실행 화면, 전체 테스트 로그
```

### 클래스 관계

```mermaid
classDiagram
    direction LR
    class Savable {
        <<interface>>
        +toFileString() String
    }
    class Course {
        <<abstract>>
        -name
        -credit
        -semester
        -grade
        -times : ArrayList
        +getCategory()* String
        +getDetail()* String
        +toFileString() String
    }
    class MajorCourse {
        -majorType
    }
    class GeneralCourse {
        -area
    }
    class GraduationRequirement {
        -totalCredit
        -majorCredit
        -generalCredit
        +toFileString() String
    }
    class TimeSlot {
        -day
        -startPeriod
        -endPeriod
        +overlaps(TimeSlot) boolean
    }
    class CourseManager {
        -courseMap : HashMap
        +addCourse(Course)
        +removeCourse(Course) boolean
        +findConflict() Course
    }

    Savable <|.. Course
    Savable <|.. GraduationRequirement
    Course <|-- MajorCourse
    Course <|-- GeneralCourse
    Course o-- TimeSlot
    CourseManager o-- Course
    ConsoleUI --> InputReader
    InputReader ..> InputCancelledException : throw
    RuntimeException <|-- InputCancelledException
    ConsoleUI --> CourseManager
    ConsoleUI --> GpaCalculator
    ConsoleUI --> FileManager
    ConsoleUI --> GraduationRequirement
    GpaCalculator --> CourseManager
    GpaCalculator ..> GradeTable
    Main --> ConsoleUI
```

**역할 분리**: 화면(`ConsoleUI`), 입력 검사와 취소(`InputReader`), 데이터 관리(`CourseManager`), 계산(`GpaCalculator`), 파일 처리(`FileManager`)를 각각 다른 클래스가 맡습니다. 데이터·계산·파일 클래스는 화면에 아무것도 출력하지 않고, 결과나 오류 목록만 돌려줍니다.

## 7. 수업에서 배운 내용의 적용

| 개념 | 적용한 곳 |
|---|---|
| 클래스·생성자·접근 지정자 | 모든 필드는 `private` + getter/setter. `GraduationRequirement`의 기본 생성자가 `this(130, 72, 36)` 호출 |
| `static`, `final` 상수 | `GradeTable`의 변환표와 메소드, `TimeSlot.MAX_PERIOD`, 입력 검사용 `isValid…()` 메소드 |
| 상속·`super()` | `Course` → `MajorCourse`, `GeneralCourse` |
| 추상 클래스·추상 메소드 | `Course`의 `getCategory()`, `getDetail()` |
| **다형성** | `Course` 변수 하나로 전공·교양 과목을 함께 다루고, `toString()`·`toFileString()`은 같은 코드로 과목 종류에 맞는 결과를 냄 |
| 업캐스팅·`instanceof`·다운캐스팅 | 등록 시 `Course course = new MajorCourse(…)`, 세부 구분 수정 시 실제 종류를 확인하고 하위 클래스로 변환 |
| 인터페이스 | `Savable`을 `Course`와 `GraduationRequirement`가 구현 → 서로 다른 객체를 같은 규격으로 저장 |
| 메소드 오버로딩 | `GpaCalculator.getEarnedCredit(list)` / `getEarnedCredit(list, 구분)` |
| `Object` 메소드 오버라이딩 | `Course`, `TimeSlot`, `GraduationRequirement`의 `toString()` |
| 제네릭·컬렉션 | `HashMap<String, ArrayList<Course>>`(학기별 과목), `ArrayList`, `Iterator`, `Collections.sort()`(학기 정렬). 재수강은 `HashMap<과목명, Course>`에 학기 순으로 넣어 최근 기록이 덮어쓰게 해서 처리 |
| 2차원 배열·문자 코드 | 시간표: `char[교시][요일]`에 과목 기호를 채워 격자로 출력. 기호는 `(char)('Ａ' + i)`처럼 문자 코드 계산으로 만듦 |
| 문자열 처리 | `split()`, `StringTokenizer`(수업 시간 입력), `contains()`(검색), `trim()`, `toUpperCase()` |
| Wrapper 클래스 | `Integer.parseInt()`, `Double.parseDouble()`, 평점이 없으면 `null`을 돌려주는 `Double` |
| 예외 처리 | `NumberFormatException`(숫자 입력·파일 숫자), `IOException`(파일), `NoSuchElementException`(입력이 끊겼을 때 안내 후 종료), 잘못된 값은 `null`/`false`로 돌려주고 확인 후 안내 |
| 사용자 정의 예외 | `InputCancelledException extends RuntimeException`: 어느 입력 칸에서든 `q`를 받으면 `InputReader`가 throw하고, `ConsoleUI`의 메뉴 반복문 한 곳에서 catch해서 메뉴로 돌아감 |
| 파일 입출력 | `File.exists()`, `BufferedReader` + `InputStreamReader`, `OutputStreamWriter` (UTF-8 지정) |

## 8. 데이터 파일 형식

**courses.csv** (첫 줄은 제목)
```
학기,구분,과목명,학점,세부구분,성적,수업시간
2026-2,전공,자바프로그래밍,3,전공필수,-,월-3-4/수-3-4
2025-1,교양,대학영어,2,기초교양,P,금-1-2
2026-1,교양,봉사활동,1,자유교양,P,-
```
- 성적 `-`: 수강 중, 수업시간 `-`: 시간 없음, 수업 시간이 여러 개면 `/`로 구분
- 파일을 직접 고치다 형식이 틀린 줄이 생기면, 실행할 때 그 줄만 건너뛰고 **몇 번째 줄이 왜 틀렸는지** 알려 줍니다.
- 엑셀에서 열어 **'CSV UTF-8'** 형식으로 저장한 파일도 그대로 읽을 수 있습니다. (성적을 소문자로 적어도 대문자로 인정)

**requirement.txt**
```
총학점,전공학점,교양학점
130,72,36
```

## 9. 테스트

정상 동작 18개, 오류·예외 처리 24개(입력 도중 취소·입력 끊김 포함), 파일 입출력 12개 항목을 테스트했고, 테스트와 코드 점검 중 발견한 문제 18개를 수정했습니다. 자세한 내용은 **[TEST.md](TEST.md)** 를 보세요.

## 10. 개발 과정

| 단계 | 내용 |
|---|---|
| 1 | 개발 환경과 저장소 준비 |
| 2 | 기본 클래스: `Course` 상속 구조, `TimeSlot`, `GradeTable`, `Savable` |
| 3 | `CourseManager`, 콘솔 메뉴, 과목 등록·조회·수정·삭제, 시간 겹침 검사 |
| 4 | 파일 저장·불러오기 (UTF-8, 깨진 줄 건너뛰기) |
| 5 | 시간표, 학점 계산(재수강), 졸업 요건, 목표 학점 |
| 6 | 다듬기: `InputReader` 분리, 재입력, 재수강 안내, 메뉴 정리 |
| 7 | 전체 테스트와 테스트 기록 |
| 8 | 샘플 데이터, README, 명령 프롬프트 한글 입력 문제 수정 |
| 9 | 최종 점검 반영: 격자 시간표(전각 기호 + 설명), 입력 도중 `q`로 취소(사용자 정의 예외), 메뉴 두 칸 출력 |
| 10 | 최종 예외 점검: 입력이 끊길 때 정상 종료, 엑셀로 저장한 CSV(BOM) 읽기, 재수강 중인 과목의 예상 학점 계산 등 6건 수정 |

단계별 변경 내용은 [커밋 기록](https://github.com/letsgo0o0/uni-planner/commits/main)에서 볼 수 있습니다.
