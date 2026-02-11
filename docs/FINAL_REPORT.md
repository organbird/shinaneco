# ShinanEco 최종 결과 보고서

## 문서 정보

| 항목 | 내용 |
|------|------|
| 프로젝트명 | ShinanEco (스마트 인력 관리 시스템) |
| 문서 버전 | 1.2 |
| 작성일 | 2026-02-09 |
| 개발 기간 | 2026년 1월 ~ 2026년 2월 (약 4주) |
| 개발 인원 | 2명 (최선임 PM/기획/프론트엔드/테스트, 박제연 DB/백엔드) |

---

## 1. 프로젝트 개요

### 1.1 프로젝트 배경

외국인 근로자를 고용하는 농장, 공장 등의 사업장에서 인력 정보를 수기 또는 엑셀로 관리할 경우 다음과 같은 문제가 발생합니다:

- 근로자 정보의 분산 관리로 인한 비효율성
- 일정 배정 시 중복 배정 오류
- 수작업 급여 계산으로 인한 오류 발생
- 고객사별 결제 현황 파악 어려움

### 1.2 프로젝트 목적

**ShinanEco**는 다음 목적을 달성하기 위해 개발되었습니다:

- 외국인 근로자 정보의 체계적인 관리
- 고객사 및 작업장 정보 통합 관리
- 근무 일정 배정의 자동화 및 중복 방지
- 출근 현황 및 급여의 자동 계산
- 결제 상태의 실시간 추적

### 1.3 프로젝트 범위

| 구분 | 포함 | 미포함 |
|------|------|--------|
| 사용자 관리 | 관리자/직원 계정, 권한 관리, 비밀번호 찾기 | 소셜 로그인 |
| 근로자 관리 | 등록, 수정, 삭제, 검색, Excel 내보내기 | 비자/체류 기간 관리 |
| 고객사 관리 | 등록, 수정, 다중 주소, 이용 통계 | 계약서 관리 |
| 스케줄 관리 | 일정 배정, 근로자 할당, 자동 비용 계산 | 자동 스케줄 생성 |
| 출근/급여 | 현황 조회, 자동 계산, Excel 내보내기 | 급여 이체, 명세서 출력 |
| UI/UX | 10가지 테마, 다크 모드 | 반응형 모바일 |

### 1.4 서비스 구성

| 서비스 | 설명 | URL |
|--------|------|-----|
| **ShinanEco** | 스마트 인력 관리 시스템 (Spring Boot) | http://localhost:8083 |

---

## 2. 시스템 아키텍처

### 2.1 전체 시스템 구성

```
+-------------------------------------------------------------+
|                    Client (Browser)                            |
|               Thymeleaf + JavaScript + CSS                    |
+----------------------------+----------------------------------+
                             | HTTP
                             v
+-------------------------------------------------------------+
|                  Spring Boot Application                      |
|                     (Port: 8083)                              |
|                                                               |
|  Controller -> Service -> Repository -> Entity                |
|                                                               |
|  Spring Security | QueryDSL | Email Service | Apache POI     |
+----------------------------+----------------------------------+
                             | JDBC
                             v
+-------------------------------------------------------------+
|                      MySQL 8.0                                |
|                   (shinan_eco_db)                              |
+-------------------------------------------------------------+
```

### 2.2 레이어 구조

| 레이어 | 설명 | 주요 기술 |
|--------|------|----------|
| **Presentation** | 사용자 인터페이스 | Thymeleaf, HTML5, CSS3, JavaScript |
| **Controller** | 요청/응답 처리 | Spring MVC, REST API |
| **Service** | 비즈니스 로직 | Spring Service, Transaction |
| **Repository** | 데이터 접근 | Spring Data JPA, QueryDSL |
| **Database** | 데이터 저장 | MySQL 8.0 |

### 2.3 핵심 기술 설계

#### 동적 검색 (QueryDSL)
```
검색 요청 -> BooleanBuilder 조건 생성 -> 국가/성별/키워드 AND 조합 -> 페이징 결과 반환
```
- 타입 안전한 동적 쿼리 빌더로 복합 검색 조건 처리
- 런타임 오류 없는 컴파일 타임 검증

#### 가용 근로자 필터링
```
스케줄 등록 요청 -> 날짜/시간 확인 -> 이미 배정된 근로자 제외 -> 가용 근로자 목록 반환
```
- 시간 중복 배정 방지 로직으로 데이터 무결성 보장

#### 자동 비용 계산
```
근로자 배정 -> 성별 일당 적용 -> (남성 수 x 남성일당) + (여성 수 x 여성일당) = 총비용
```

---

## 3. 기술 스택

### 3.1 Backend

| 기술 | 버전 | 용도 |
|------|------|------|
| Spring Boot | 3.5.7 | 메인 프레임워크 |
| Java | 17 (LTS) | 개발 언어 |
| Spring Security | 6.x | 인증/인가 |
| Spring Data JPA | 3.x | ORM |
| QueryDSL | 5.0.0 | 타입세이프 동적 쿼리 |
| Hibernate | 6.x | JPA 구현체 |
| Lombok | - | 보일러플레이트 코드 제거 |
| Spring Mail | 3.5.7 | 이메일 발송 (Gmail SMTP) |

### 3.2 Frontend

| 기술 | 버전 | 용도 |
|------|------|------|
| Thymeleaf | 3.x | 서버 사이드 템플릿 엔진 |
| HTML5 / CSS3 | - | 마크업/스타일 |
| JavaScript (ES6+) | - | 클라이언트 로직, AJAX |
| Font Awesome | 6.4.0 | 아이콘 라이브러리 |
| Noto Sans KR | - | 한국어 웹폰트 |
| CSS Variables | - | 테마 시스템 (10색상 + 다크 모드) |

### 3.3 Database & Infrastructure

| 기술 | 버전 | 용도 |
|------|------|------|
| MySQL | 8.0 | RDBMS |
| Maven | - | 빌드 도구 |
| Gmail SMTP | - | 이메일 발송 |
| Apache POI | - | Excel 파일 생성 |
| 파일 시스템 | - | 이미지 저장 (C:/shinanEco) |

---

## 4. 데이터베이스 설계

### 4.1 ERD 개요

```
+---------------+       +---------------+       +---------------+
|  tb_member    |       |  tb_country   |       |  tb_client    |
|---------------|       |---------------|       |---------------|
| id (PK)       |       | id (PK)       |       | id (PK)       |
| user_id       |       | name          |       | clientName    |
| password      |       +-------+-------+       | phoneNumber   |
| name, role    |               |               | details       |
| profileImg    |               |               +-------+-------+
+---------------+               |                       |
                         +------v--------+       +------v--------+
                         |  tb_person    |       |tb_work_address|
                         |---------------|       |---------------|
                         | id (PK)       |       | id (PK)       |
                         | country_id    |       | client_id     |
                         | passportNo    |       | address       |
                         | koreanNickname|       +---------------+
                         | gender        |
                         +-------+-------+
                                 |
                         +-------v-------+
                         | tb_schedule   |
                         |---------------|
                         | id (PK)       |
                         | client_id     |
                         | scheduleDate  |
                         | priceMale     |
                         | priceFemale   |
                         | paymentStatus |
                         +-------+-------+
                                 |
                       +---------v----------+
                       |tb_schedule_person  |
                       |-------------------|
                       | schedule_id (FK)   |
                       | person_id (FK)     |
                       +-------------------+
```

### 4.2 테이블 목록

| 테이블 | 설명 | 주요 컬럼 |
|--------|------|----------|
| tb_member | 관리자/직원 계정 | user_id, password, name, role, profileImg |
| tb_country | 국가 참조 데이터 | id, name |
| tb_person | 외국인 근로자 | passportNo, country_id, koreanNickname, gender |
| tb_client | 고객사/업체 | clientName, phoneNumber, details |
| tb_work_address | 작업 주소 | client_id, address |
| tb_schedule | 근무 일정 | scheduleDate, client_id, priceMale, priceFemale, paymentStatus |
| tb_schedule_person | 일정-근로자 매핑 | schedule_id, person_id |
| tb_notification | 알림 | member_id, title, message, read, createdAt |
| tb_saved_filter | 저장된 필터 | member_id, name, filterType, filterData |

---

## 5. 주요 기능 구현

### 5.1 인증 및 권한 관리

- Spring Security 기반 폼 로그인
- BCrypt 비밀번호 암호화 (강도: 10)
- 역할 기반 접근 제어 (ADMIN/USER)
- 이메일 기반 임시 비밀번호 발송 (Gmail SMTP)
- 30분 무활동 시 자동 세션 만료

| 역할 | 접근 가능 영역 |
|------|---------------|
| ADMIN | 모든 기능 (근로자, 고객사, 스케줄, 출근 관리) |
| USER | 마이페이지만 접근 가능 |
| Guest | 로그인, 회원가입, 비밀번호 찾기 |

### 5.2 외국인 근로자 관리

- 근로자 등록 (여권번호, 국적, 영문이름, 한국어 닉네임, 연락처, 주소)
- 여권번호 국가별 고유성 검증 (AJAX 실시간 중복 체크)
- 프로필 이미지 업로드 (UUID 파일명, 최대 10MB)
- QueryDSL 기반 동적 검색 (국가/성별/키워드 필터)
- 은행 계좌 정보 관리
- Excel 내보내기 기능

### 5.3 고객사 관리

- 고객사 등록 및 관리 (고객사명 + 연락처 중복 체크)
- 다중 작업 주소 관리 (동적 주소 추가/삭제)
- Native SQL 기반 이용 통계 자동 집계 (이용 횟수, 누적 비용, 미결제 금액)
- 스케줄 이력 조회 (기간별 필터)

### 5.4 스케줄(일정) 관리

- 근무 일정 등록 (날짜, 시간, 장소, 작업 유형)
- 근로자 다중 배정 (체크박스 선택)
- 가용 근로자 자동 필터링 (시간 중복 배정 방지)
- 성별별 일당 설정 (남성/여성 차등)
- 총비용 자동 계산 (남성 수 x 남성일당 + 여성 수 x 여성일당)
- 결제 상태 관리 (미결제/입금완료 토글)
- Excel 내보내기 기능

### 5.5 출근/급여 관리

- 기간별 출근 현황 조회
- 근로자별 총 근무 시간 자동 계산
- 성별 일당 기반 급여 자동 계산
- 근로자별 상세 근무 기록 조회
- Excel 내보내기 기능

### 5.6 대시보드

- 요약 카드: 이번 달 매출, 미수금, 이번 달 스케줄, 총 고객 수
- 주간 스케줄 캘린더
- 총 인원 현황 / 휴일 인원
- 일일 스케줄 테이블

### 5.7 테마 시스템

- 10가지 색상 테마 지원 (Green, Blue, Purple, Orange, Pink, Teal, Indigo, Red, Cyan, Amber)
- 다크 모드 / 라이트 모드 전환
- CSS 변수 기반 일관된 스타일링
- LocalStorage에 설정 저장 (브라우저 유지)

### 5.8 부가 기능

- **알림 시스템**: 실시간 알림, 읽음/미읽음 상태 관리
- **필터 저장**: 자주 사용하는 검색 조건 저장 및 빠른 적용
- **Excel 내보내기**: 근로자, 스케줄, 출근 현황 데이터 xlsx 다운로드

---

## 6. 화면 구성

### 6.1 로그인 화면

![로그인](../screenshot/01_login.png)

- 다크 퍼플/산 테마 배경의 모던한 로그인 UI
- "신안 에코 SHINAN ECO SYSTEM" 브랜딩
- Spring Security FormLogin 연동
- 비밀번호 찾기 모달 (이메일 임시 비밀번호 발송)

### 6.2 회원가입 화면

![회원가입](../screenshot/02_signup.png)

- 그린 테마의 회원가입 폼
- 이메일 ID, 비밀번호 (8자 이상), 이름, 연락처
- 생년월일 입력 시 나이 자동 계산
- 주소 검색 (우편번호), 은행 계좌 정보

### 6.3 대시보드

![대시보드](../screenshot/03_dashboard.png)

- 좌측 사이드바 네비게이션 (메인홈, 인력관리, 고객관리, 일정관리, 마이페이지)
- 요약 카드 4종 (이번 달 매출, 미수금, 이번 달 스케줄, 총 고객)
- 월간 캘린더 + 주간 스케줄 뷰
- 총 인원 현황, 휴일 인원
- 일일 스케줄 테이블 (날짜, 고객사, 시간, 작업, 배정인력)

### 6.4 인원 현황 (근로자 목록)

![인원현황](../screenshot/04_person_list.png)

- 근로자 리스트 테이블 (닉네임, 국가, 연락처, 숙소, 비고)
- 국가별 컬러 뱃지 (스리랑카, 태국, 베트남 등)
- 검색/필터 영역, Excel 내보내기 버튼
- 페이지네이션

### 6.5 인원 추가 (근로자 등록)

![인원추가](../screenshot/05_person_add.png)

- 근로자 등록 폼 (국적, 여권번호, 영문이름, 성별, 생년월일)
- 여권번호 중복확인 버튼
- 한국어 닉네임, 한국 주소, 은행 계좌 정보
- 여권 사진 업로드 영역

### 6.6 고객 관리 (고객사 목록)

![고객관리](../screenshot/06_client_list.png)

- 고객사 목록 테이블 (고객/회사명, 연락처, 월별이용현황, 총이용금액)
- 미입금 현황 표시 (미입금/입금 완료 뱃지)
- 검색, 날짜 범위 필터, 저장된 필터
- Excel 다운로드 버튼

### 6.7 고객 등록

![고객등록](../screenshot/07_client_add.png)

- 기본 정보 입력 (고객/회사명, 연락처, 비고/상세 내용)
- 연락처 중복확인 버튼
- 작업 주소 목록 (동적 추가/삭제)

### 6.8 근태 관리 (출근 현황)

![근태관리](../screenshot/08_attendance_list.png)

- 인력 근태 목록 (닉네임, 국가, 성별, 총 근무 시간, 총 급여(예상))
- 국가별 컬러 뱃지 (대한민국, 베트남, 스리랑카, 태국)
- 검색 필터 (이름, 국가, 성별, 숙소, 기간)
- 저장된 필터, Excel 다운로드
- 상세보기 버튼

### 6.9 일정 등록 (스케줄 등록)

![일정등록](../screenshot/09_schedule_register.png)

- 기본 작업 정보: 날짜, 고객명(검색), 작업 주소(선택), 작업 시간(+/- 버튼)
- 총 시간 예상 자동 계산 (예: 08:00~17:00 = 총 9시간)
- 작업 형태 (양파 작업, 마늘 파종 등)
- 인력 및 비용 산출: 직원 배정 팝업, 남/여 인원별 단가 설정
- 총 청구 금액 자동 계산
- 미입금/입금완료 상태 선택

### 6.10 마이페이지

![마이페이지](../screenshot/11_mypage.png)

- 기본 계정 정보: 프로필 사진, 이름, 아이디(이메일), 생년월일, 나이(자동 계산)
- 금융 정보 수정: 은행 선택, 계좌번호
- 연락처 수정
- 비밀번호 변경 섹션

---

## 7. API 설계

### 7.1 REST API 엔드포인트

| 모듈 | 메서드 | URL | 설명 |
|------|--------|-----|------|
| 회원 | POST | /api/members/join | 회원가입 |
| 회원 | POST | /login | 로그인 |
| 회원 | POST | /api/members/find-password | 비밀번호 찾기 |
| 회원 | PUT | /api/members/update | 프로필 수정 |
| 회원 | PUT | /api/members/change-password | 비밀번호 변경 |
| 근로자 | GET | /api/persons | 근로자 목록 (페이징) |
| 근로자 | GET | /api/persons/{id} | 근로자 상세 |
| 근로자 | POST | /api/persons | 근로자 등록 |
| 근로자 | PUT | /api/persons/{id} | 근로자 수정 |
| 근로자 | DELETE | /api/persons/{id} | 근로자 삭제 |
| 근로자 | GET | /api/persons/check-passport | 여권번호 중복확인 |
| 고객사 | GET | /api/clients | 고객사 목록 |
| 고객사 | POST | /api/clients | 고객사 등록 |
| 고객사 | PUT | /api/clients/{id} | 고객사 수정 |
| 고객사 | DELETE | /api/clients/{id} | 고객사 삭제 |
| 고객사 | GET | /api/clients/{id}/schedules | 스케줄 이력 |
| 스케줄 | GET | /api/schedules | 스케줄 목록 |
| 스케줄 | POST | /api/schedules | 스케줄 등록 |
| 스케줄 | PUT | /api/schedules/{id} | 스케줄 수정 |
| 스케줄 | DELETE | /api/schedules/{id} | 스케줄 삭제 |
| 스케줄 | PATCH | /api/schedules/{id}/payment-status | 결제 상태 변경 |
| 스케줄 | GET | /api/schedules/available-persons | 가용 근로자 조회 |
| 출근 | GET | /api/attendance | 출근 현황 |
| 출근 | GET | /api/attendance/person/{personId} | 상세 출근 기록 |
| 대시보드 | GET | /api/dashboard/stats | 대시보드 통계 |
| 알림 | GET | /api/notifications | 알림 목록 |
| 필터 | GET/POST/DELETE | /api/saved-filters | 저장된 필터 CRUD |
| 내보내기 | GET | /api/export/persons | 근로자 Excel |
| 내보내기 | GET | /api/export/schedules | 스케줄 Excel |
| 내보내기 | GET | /api/export/attendance | 출근 Excel |

---

## 8. 보안 설계

### 8.1 인증 방식

| 항목 | 설정 |
|------|------|
| 인증 방식 | Spring Security Form Login |
| 비밀번호 암호화 | BCrypt (강도: 10) |
| 세션 관리 | Spring Session (30분 타임아웃) |
| CSRF | API 요청 비활성화 |

### 8.2 URL 보안 패턴

```
/login, /signup, /api/members/join -> 모두 허용
/api/**, /dashboard, /person/**, /client/**, /schedule/** -> ADMIN 권한
/mypage/** -> 인증된 사용자
/uploads/** -> 정적 리소스 (모두 허용)
```

### 8.3 데이터 보호

- JPA/Hibernate 파라미터 바인딩 -> SQL Injection 방지
- Thymeleaf 기본 이스케이프 -> XSS 방어
- UUID 기반 파일명 -> 경로 추측 방지

---

## 9. 테스트 결과

### 9.1 테스트 케이스 현황

| 구분 | 수량 |
|------|------|
| 회원 관리 | 10개 |
| 근로자 관리 | 9개 |
| 고객사 관리 | 5개 |
| 스케줄 관리 | 7개 |
| 출근/급여 관리 | 3개 |
| 권한 테스트 | 3개 |
| **총계** | **37개** |

### 9.2 통합 테스트 현황

| 카테고리 | 수량 |
|----------|------|
| E2E 테스트 | 4개 |
| 데이터베이스 통합 | 7개 |
| 보안 통합 | 4개 |
| 외부 연동 | 3개 |
| API 통합 | 3개 |
| 동시성 | 2개 |
| 회귀 테스트 | 3개 |
| **총계** | **26개** |

### 9.3 성능 테스트 결과

| 항목 | 기준 | 측정값 | 충족 |
|------|------|--------|------|
| 페이지 로딩 | 3초 이내 | 최대 1.3초 | O |
| API 응답 시간 | 2초 이내 | 최대 0.6초 | O |
| 검색 응답 | 1초 이내 | 최대 0.28초 | O |
| 동시 접속 | 20명 이상 | 30명까지 안정 | O |

---

## 10. 비기능 요구사항 충족

### 10.1 성능

| 항목 | 기준 | 달성 |
|------|------|------|
| 페이지 로딩 | 3초 이내 | O |
| API 응답 시간 | 2초 이내 | O |
| 검색 응답 | 1초 이내 (100건 기준) | O |
| 동시 접속 | 20명 이상 | O |

### 10.2 보안

| 항목 | 달성 |
|------|------|
| BCrypt 비밀번호 암호화 | O |
| 30분 무활동 자동 로그아웃 | O |
| 역할 기반 URL 접근 제어 | O |
| SQL Injection 방지 (JPA) | O |
| XSS 방지 (Thymeleaf) | O |

### 10.3 사용성

| 항목 | 달성 |
|------|------|
| Chrome/Firefox/Edge 지원 | O |
| 1280x720 이상 해상도 | O |
| 한국어 UI | O |
| 10가지 색상 테마 | O |
| 다크 모드 | O |

---

## 11. 프로젝트 통계

| 항목 | 수량 |
|------|------|
| Java 클래스 | 50+ |
| HTML 템플릿 | 15+ |
| 주요 모듈 | 6개 (회원, 근로자, 고객사, 스케줄, 출근, 대시보드) |
| REST API 엔드포인트 | 25+ |
| DB 테이블 | 9개 |
| 단위 테스트 케이스 | 37개 |
| 통합 테스트 케이스 | 26개 |
| 성능 테스트 항목 | 57개 |

---

## 12. 기대 효과

### 12.1 업무 효율화

- 수기 관리 대비 80% 이상 시간 단축
- 실시간 근로자 가용성 확인으로 중복 배정 오류 제거
- 자동 급여 계산으로 오류 감소

### 12.2 데이터 기반 의사결정

- 중앙화된 근로자 정보 관리
- 고객사별 이용 현황 분석 및 미결제 금액 추적
- 대시보드 통한 실시간 현황 파악

### 12.3 정보 통합 관리

- 분산된 인력 정보를 하나의 시스템으로 통합
- Excel 내보내기를 통한 데이터 활용
- 체계적인 스케줄 이력 관리

---

## 13. 향후 계획

### 13.1 단기 (1개월)

- 모바일 반응형 UI 개선
- 출근 QR 체크인 기능
- SMS/푸시 알림 연동

### 13.2 중기 (3개월)

- 모바일 앱 개발
- 다국어 지원 (영어, 베트남어 등)
- 급여 명세서 자동 생성

### 13.3 장기 (6개월)

- AI 기반 근로자 매칭 추천
- 통계 대시보드 강화
- 외부 회계 시스템 연동

---

## 14. 결론

ShinanEco는 외국인 근로자 인력 관리의 핵심 과제인 **정보 분산**, **일정 중복**, **급여 오류**, **결제 추적**을 해결하기 위해 개발된 종합 인력 관리 시스템입니다.

Spring Boot 3.5.7, Spring Security, JPA + QueryDSL, MySQL 8.0 등 검증된 기술 스택을 활용하여 안정적이고 확장 가능한 아키텍처를 구현하였으며, 10가지 색상 테마와 다크 모드를 지원하는 사용자 친화적 UI를 제공합니다.

4주의 개발 기간 동안 회원 관리, 근로자 관리, 고객사 관리, 스케줄 관리, 출근/급여 관리, 대시보드 등 6개 핵심 모듈과 25개 이상의 REST API를 구현하였으며, 37개의 단위 테스트 케이스, 26개의 통합 테스트 케이스, 57개의 성능 테스트 항목을 통해 기능의 정확성, 보안 및 성능을 검증하였습니다.

---

## 부록 A. 문서 목록

| 문서 | 설명 |
|------|------|
| [REQUIREMENTS.md](./REQUIREMENTS.md) | 요구사항 정의서 |
| [FUNCTIONAL_SPECIFICATION.md](./FUNCTIONAL_SPECIFICATION.md) | 기능 명세서 |
| [API_SPECIFICATION.md](./API_SPECIFICATION.md) | API 명세서 |
| [TECH_STACK.md](./TECH_STACK.md) | 기술 스택 |
| [USE_CASES.md](./USE_CASES.md) | 유스케이스 명세서 |
| [USE_CASE_DIAGRAM.md](./USE_CASE_DIAGRAM.md) | 유스케이스 다이어그램 |
| [SCREEN_DESIGN.md](./SCREEN_DESIGN.md) | 화면 설계서 |
| [TEST_CASES.md](./TEST_CASES.md) | 테스트 케이스 |
| [INTEGRATION_TEST_CASES.md](./INTEGRATION_TEST_CASES.md) | 통합 테스트 케이스 |
| [PERFORMANCE_TEST_REPORT.md](./PERFORMANCE_TEST_REPORT.md) | 성능 테스트 보고서 |
| [PRESENTATION.md](./PRESENTATION.md) | 시연 발표 자료 |
| [DEMO_SCRIPT.md](./DEMO_SCRIPT.md) | 시연 스크립트 |
| presentation.html | 프레젠테이션 (HTML) |

---

## 문서 이력

| 버전 | 변경일 | 변경 내용 |
|------|--------|----------|
| 1.0 | 2026-02-07 | 최초 작성 |
| 1.2 | 2026-02-09 | DOT-Project 형식 통일 (서비스 구성, 핵심 기술 설계, 통합 테스트 현황 추가) |
