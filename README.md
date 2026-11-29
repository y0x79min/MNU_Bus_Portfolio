# 목포대학교 통학버스 예약·운행 시스템

2021년 11월부터 2022년 1월경까지 수정된 후기 Android 앱과 Java 서버를 정리한 포트폴리오용 소스입니다. 초기 학생 앱도 함께 보관했습니다.

| 폴더 | 구성 |
| --- | --- |
| [MNU_Bus](MNU_Bus) | 초기 학생용 Android 앱. 로그인, 날짜·지역 선택, 예약 화면을 구성했습니다. |
| [MNU_BUS_USER](MNU_BUS_USER) | 후기 학생용 Android 앱. 날짜·노선·정류장 선택, 예약 확인·취소, 지도 조회를 제공합니다. |
| [MNU_BUS_DRIVER](MNU_BUS_DRIVER) | 기사용 Android 앱. 운행 시작·종료, GPS 전송, 예약 인원 확인 기능을 담당합니다. |
| [MNU_BUS_Server](MNU_BUS_Server) | 별도 Java 서버. TCP 요청을 처리하고 JDBC로 MariaDB의 사용자·노선·예약 정보를 읽고 저장합니다. |

## 요청 흐름

- [예약 화면](MNU_BUS_USER/app/src/main/java/com/example/mnu_bus_user/Reservation_User_Form.java)은 날짜와 등교·하교 구분, 노선, 정류장을 서버로 보냅니다. [서버](MNU_BUS_Server/src/server/bus/mnu/Server.java)는 같은 날짜·방향의 중복 예약을 확인한 뒤, 사용자별 예약과 해당 정류장 집계를 함께 갱신합니다.
- [기사 운행 화면](MNU_BUS_DRIVER/app/src/main/java/com/example/mnu_bus_driver/Busing_DRIVER_Form.java)은 GPS 좌표를 보냅니다. 서버는 날짜·노선에 연결된 마지막 위치를 메모리에 두고, 정류장별 예약 인원과 총인원을 반환합니다. 학생은 [지도 화면](MNU_BUS_USER/app/src/main/java/com/example/mnu_bus_user/Map.java)에서 마지막 위치를 요청합니다.
- 앱은 Java 객체 스트림으로 요청과 응답 문자열을 주고받습니다. 초기 앱의 일부 명령은 후기 서버와 형식이 다릅니다.

## 개발 설정

- Android 프로젝트는 각 폴더에서 별도로 엽니다. 원본 Gradle Wrapper와 SDK 설정을 보관했습니다. 앱 기본 접속 주소는 Android 에뮬레이터의 호스트 주소인 `10.0.2.2`이며, Gradle 속성 `busServerHost`로 바꿀 수 있습니다. 후기 학생 앱의 지도 키는 Gradle 속성 `mapsApiKey`로 전달합니다. 개인 값은 로컬 Gradle 설정에 저장합니다.
- 서버는 Java 8 소스 기준입니다. 실행에는 MariaDB JDBC 드라이버와 스키마가 필요합니다. 접속 URL은 `MNU_BUS_JDBC_URL` 환경변수로 읽고 계정·비밀번호는 시작할 때 입력받습니다.
- DB 스키마와 데이터, 배포 APK, 기존 서버 주소와 지도 키는 이 소스에 포함하지 않았습니다. 객체 스트림과 당시 입력 검증을 사용하는 코드는 통제된 개발 환경에서 검토용으로 사용합니다.
