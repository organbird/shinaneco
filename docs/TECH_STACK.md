# ShinanEco 기술 스택

## 문서 정보

| 항목 | 내용 |
|------|------|
| 프로젝트명 | ShinanEco (외국인 근로자 관리 시스템) |
| 문서 버전 | 1.2 |
| 작성일 | 2026-02-09 |
| 작성자 | 박제연 (DB / 백엔드) |

> **외국인 근로자 관리 및 스케줄링 시스템** - Spring Boot 기반 인력 관리 플랫폼

---

## 목차

1. [Backend (Spring Boot)](#backend-spring-boot)
2. [Frontend (Thymeleaf)](#frontend-thymeleaf)
3. [데이터베이스](#데이터베이스)
4. [인프라](#인프라)
5. [아키텍처](#아키텍처)
6. [기능별 기술 매핑](#기능별-기술-매핑)
7. [API 엔드포인트 및 접근 권한](#api-엔드포인트-및-접근-권한)

---

## Backend (Spring Boot)

### 코어 프레임워크

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| Spring Boot | 3.5.7 | 메인 애플리케이션 프레임워크 |
| Java | 17 (LTS) | 런타임 환경 |
| Maven Wrapper | - | 빌드 도구 및 의존성 관리 (WAR 패키징) |

### 웹 & 템플릿

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| spring-boot-starter-web | 3.5.7 | Spring MVC 웹 프레임워크 |
| spring-boot-starter-thymeleaf | 3.5.7 | 서버 사이드 템플릿 엔진 |
| thymeleaf-extras-springsecurity6 | - | Thymeleaf Spring Security 6 통합 |

### 데이터 접근

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| spring-boot-starter-data-jpa | 3.5.7 | Spring Data JPA (ORM) |
| Hibernate | 6.x | JPA 구현체 (Boot 내장) |
| mysql-connector-j | runtime | MySQL JDBC 드라이버 |
| QueryDSL JPA | 5.0.0 (Jakarta) | 타입세이프 동적 쿼리 빌더 |
| querydsl-core | 5.0.0 | QueryDSL 코어 모듈 |
| querydsl-apt | 5.0.0 (Jakarta) | QueryDSL 어노테이션 프로세서 (Q클래스 생성) |
| jakarta.validation-api | 3.1.1 | Bean Validation API |
| jakarta.persistence-api | 3.1.0 | JPA Persistence API |

### 보안

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| spring-boot-starter-security | 3.5.7 | Spring Security 6.x 인증/인가 프레임워크 |
| BCryptPasswordEncoder | - | 비밀번호 단방향 암호화 (강도: 10) |

### 이메일

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| spring-boot-starter-mail | 3.5.7 | Gmail SMTP 기반 이메일 발송 |

### Excel 처리

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| Apache POI | 5.2.5 | Excel 파일 생성 (xls) |
| Apache POI OOXML | 5.2.5 | Excel 파일 생성 (xlsx) |

### 유틸리티

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| Lombok | - | 보일러플레이트 코드 제거 (@Getter, @Setter 등) |
| spring-boot-devtools | runtime | 개발 편의 도구 (Hot Reload) |
| RestTemplate | - | 외부 API HTTP 클라이언트 |

### 테스트

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| spring-boot-starter-test | 3.5.7 | 통합 테스트 프레임워크 |
| spring-security-test | - | Spring Security 테스트 지원 |

---

## Frontend (Thymeleaf)

### 코어

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| Thymeleaf | 3.x | 서버 사이드 렌더링 (SSR) 템플릿 엔진 |
| HTML5 | - | 시맨틱 마크업 |
| CSS3 | - | CSS Variables 기반 테마 시스템 |

### JavaScript

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| Vanilla JS | ES6+ | DOM 조작, AJAX, 이벤트 처리 |
| Fetch API | - | REST API 비동기 HTTP 요청 |
| themeSelector.js | - | 테마 선택 및 다크 모드 관리 |

### 아이콘 & 폰트

| 라이브러리 | 버전 | 설명 |
|-----------|------|------|
| Font Awesome | 6.4.0 | 아이콘 라이브러리 (CDN) |
| Noto Sans KR | - | 한국어 웹폰트 (Google Fonts) |

### 테마 시스템

시스템은 10가지 색상 테마와 다크 모드를 지원합니다.

| 테마 이름 | 색상 코드 | 설명 |
|----------|----------|------|
| green | #4CAF50 | 기본 그린 (Default) |
| blue | #2196F3 | 블루 |
| purple | #9C27B0 | 퍼플 |
| orange | #FF9800 | 오렌지 |
| pink | #E91E63 | 핑크 |
| teal | #009688 | 틸 |
| indigo | #3F51B5 | 인디고 |
| red | #F44336 | 레드 |
| cyan | #00BCD4 | 시안 |
| amber | #FFC107 | 앰버 |

### CSS 변수 시스템

테마는 CSS 변수를 통해 일관성 있게 적용됩니다:

```css
:root {
  --primary-color: #4CAF50;
  --primary-light: #81C784;
  --primary-dark: #388E3C;
  --card-bg: #ffffff;
  --text-main: #333333;
  --text-secondary: #666666;
  --border-color: #e0e0e0;
  --accent-bg: #e8f5e9;
  --shadow-light: 0 2px 8px rgba(0,0,0,0.08);
}
```

### 다크 모드

| 요소 | 라이트 모드 | 다크 모드 |
|------|------------|----------|
| 배경색 | #f5f5f5 | #1a1a2e |
| 카드 배경 | #ffffff | #2d2d44 |
| 텍스트 | #333333 | #e0e0e0 |
| 테두리 | #e0e0e0 | #404060 |

---

## 데이터베이스

### MySQL

| 항목 | 값 |
|------|-----|
| 버전 | 8.0 |
| 데이터베이스명 | shinan_eco_db |
| 호스트 | localhost |
| 포트 | 3306 |
| 계정 | root / 12345 |
| 커넥션 풀 | HikariCP (Boot 기본) |

### JPA 설정

| 설정 | 값 |
|------|-----|
| DDL Auto | update |
| Dialect | MySQLDialect |
| Show SQL | true |
| Format SQL | true |

### 테이블 구조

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

## 인프라

### 서버 구성

| 기술 | 포트 | 설명 |
|------|------|------|
| Spring Boot (Embedded Tomcat) | 8083 | 메인 웹 애플리케이션 서버 |
| MySQL 8.0 | 3306 | 관계형 데이터베이스 |

### 파일 시스템

| 항목 | 값 |
|------|-----|
| 업로드 경로 | C:/shinanEco |
| 최대 파일 크기 | 10MB |
| 최대 요청 크기 | 20MB |
| 최대 파일 수 | 30개/요청 |
| 파일명 규칙 | UUID + 원본 파일명 |

### 정적 리소스 매핑

| 경로 | 매핑 |
|------|------|
| /assets/css/** | classpath:/static/assets/css/ |
| /assets/js/** | classpath:/static/assets/js/ |
| /assets/images/** | classpath:/static/assets/images/ |
| /uploads/** | file:///C:/shinanEco |

### 이메일 (Gmail SMTP)

| 설정 | 값 |
|------|-----|
| Host | smtp.gmail.com |
| Port | 587 |
| TLS | Enabled |
| Auth | true |
| 용도 | 임시 비밀번호 발송 |

### 빌드 & 패키징

| 항목 | 값 |
|------|-----|
| 빌드 도구 | Maven Wrapper (mvnw, mvnw.cmd) |
| 패키징 | WAR |
| WAR 파일명 | ShinanEco.war |
| QueryDSL 생성 경로 | target/generated-sources/annotations |

---

## 아키텍처

### 시스템 구성도

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                              Client (Browser)                                    │
│                    Thymeleaf SSR + Vanilla JS + CSS Variables                    │
│                    Font Awesome 6.4.0 + Noto Sans KR                            │
└───────────────────────────────────┬─────────────────────────────────────────────┘
                                    │ HTTP (Port 8083)
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                    Spring Boot Application (Port: 8083)                          │
│                                                                                  │
│  ┌──────────────────────────────────────────────────────────────────────────┐   │
│  │                       Spring Security Filter Chain                        │   │
│  │  SecurityConfig | CustomUserDetailsService | CustomAuthSuccessHandler    │   │
│  │  Form Login | BCrypt | Role-Based Access (ADMIN / USER)                 │   │
│  └──────────────────────────────────┬───────────────────────────────────────┘   │
│                                     │                                            │
│  ┌──────────────────────────────────▼───────────────────────────────────────┐   │
│  │                          Controller Layer                                 │   │
│  │  MainController | MemberRestController | PersonRestController            │   │
│  │  ClientRestController | ScheduleRestController | AttendanceRestController│   │
│  │  DashboardRestController | NotificationRestController                    │   │
│  │  SavedFilterRestController | ExcelExportController | CountryRestController│  │
│  └──────────────────────────────────┬───────────────────────────────────────┘   │
│                                     │                                            │
│  ┌──────────────────────────────────▼───────────────────────────────────────┐   │
│  │                           Service Layer                                   │   │
│  │  MemberService | PersonService | ClientService | ScheduleService         │   │
│  │  AttendanceService | EmailService | NotificationService                   │   │
│  │  SavedFilterService | DashboardService | ExcelExportService               │   │
│  └──────────────────────────────────┬───────────────────────────────────────┘   │
│                                     │                                            │
│  ┌──────────────────────────────────▼───────────────────────────────────────┐   │
│  │                    Repository Layer (Spring Data JPA)                     │   │
│  │  MemberRepository | PersonRepository | ClientRepository                   │   │
│  │  ScheduleRepository | CountryRepository | WorkAddressRepository          │   │
│  │  ┌───────────────────────────────────────────────────────────────────┐   │   │
│  │  │  QueryDSL: BooleanBuilder 기반 동적 쿼리 (국가/성별/키워드 필터)   │   │   │
│  │  └───────────────────────────────────────────────────────────────────┘   │   │
│  └──────────────────────────────────┬───────────────────────────────────────┘   │
│                                     │                                            │
└───────────────────────────────────┬─────────────────────────────────────────────┘
                                    │ JDBC (HikariCP)
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                         MySQL 8.0 (shinan_eco_db)                               │
│                              Port: 3306                                          │
│                                                                                  │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐                     │
│  │   tb_member    │  │   tb_person    │  │   tb_client    │                     │
│  └────────────────┘  └────────────────┘  └────────────────┘                     │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐                     │
│  │  tb_schedule   │  │  tb_country    │  │tb_work_address │                     │
│  └────────────────┘  └────────────────┘  └────────────────┘                     │
│  ┌────────────────────┐  ┌────────────────┐  ┌────────────────┐                 │
│  │tb_schedule_person  │  │tb_notification │  │ tb_saved_filter│                 │
│  └────────────────────┘  └────────────────┘  └────────────────┘                 │
│                                                                                  │
└─────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────┐
│                          외부 연동                                               │
│                                                                                  │
│  ┌─────────────────┐       ┌─────────────────┐       ┌─────────────────┐        │
│  │  EmailService   │──────▶│  Gmail SMTP     │       │   File System   │        │
│  │  (임시 비밀번호) │       │  smtp.gmail.com │       │  C:/shinanEco   │        │
│  └─────────────────┘       │  Port: 587      │       │  (프로필 이미지) │        │
│                             └─────────────────┘       └─────────────────┘        │
│                                                                                  │
└─────────────────────────────────────────────────────────────────────────────────┘
```

### 데이터 흐름

```
사용자 요청 → Browser → Spring Security Filter Chain → Controller → 처리 분기 → 응답
                                    │
                                    ├── 페이지 렌더링 (MainController):
                                    │   ├── Thymeleaf 템플릿 렌더링 (SSR)
                                    │   └── 정적 리소스 서빙 (CSS, JS, Images)
                                    │
                                    ├── REST API (RestController):
                                    │   ├── 회원 CRUD (MemberRestController)
                                    │   ├── 근로자 CRUD + QueryDSL 검색 (PersonRestController)
                                    │   ├── 고객사 CRUD (ClientRestController)
                                    │   ├── 스케줄 관리 (ScheduleRestController)
                                    │   ├── 출근 현황 집계 (AttendanceRestController)
                                    │   ├── 대시보드 통계 (DashboardRestController)
                                    │   ├── 알림 관리 (NotificationRestController)
                                    │   └── 필터 저장 (SavedFilterRestController)
                                    │
                                    └── Excel 내보내기 (ExcelExportController):
                                        └── Apache POI → xlsx 파일 다운로드
```

---

## 기능별 기술 매핑

| 기능 | Frontend | Backend | Database |
|------|----------|---------|----------|
| **회원가입** | Thymeleaf Form, JS Validation | Spring Security, BCrypt | MySQL (tb_member) |
| **로그인/로그아웃** | Thymeleaf Form | Spring Security Form Login | Session 관리 |
| **비밀번호 재설정** | Modal Form, Fetch API | EmailService, Gmail SMTP | tb_member 업데이트 |
| **근로자 등록** | Thymeleaf Form, 이미지 업로드 | PersonService, 파일 처리 | tb_person, tb_country |
| **근로자 검색** | JS AJAX, 필터 UI | QueryDSL 동적 쿼리 (BooleanBuilder) | tb_person JOIN tb_country |
| **고객사 등록** | Thymeleaf Form, 다중 주소 | ClientService | tb_client, tb_work_address |
| **고객사 통계** | 목록 테이블 | Native SQL 집계 | tb_client, tb_schedule |
| **스케줄 등록** | 고객 검색, 근로자 선택 | ScheduleService | tb_schedule, tb_schedule_person |
| **가용 근로자 조회** | AJAX 목록 | Native SQL (시간 중복 체크) | tb_person, tb_schedule |
| **출근 현황** | 기간 필터, 테이블 | Native SQL 집계 | tb_schedule, tb_schedule_person |
| **급여 계산** | 자동 표시 | Native SQL (시간 x 일당) | tb_schedule |
| **마이페이지** | Thymeleaf Form, Fetch API | MemberService | tb_member |
| **대시보드 통계** | 차트, 위젯 UI | DashboardService | 집계 쿼리 |
| **알림** | AJAX, 드롭다운 UI | NotificationService | tb_notification |
| **저장된 필터** | AJAX, 필터 저장 UI | SavedFilterService | tb_saved_filter |
| **Excel 내보내기** | 다운로드 버튼 | ExcelExportService (Apache POI 5.2.5) | 조회 데이터 |
| **테마 시스템** | themeSelector.js, CSS Variables | - | LocalStorage |
| **다크 모드** | themeSelector.js | - | LocalStorage |

---

## API 엔드포인트 및 접근 권한

### 공개 (Anonymous)

| 메서드 | 엔드포인트 | 설명 |
|--------|-----------|------|
| GET | `/`, `/login` | 로그인 페이지 |
| GET | `/signup` | 회원가입 페이지 |
| POST | `/api/members/join` | 회원가입 처리 |
| GET | `/api/members/checkId` | 아이디 중복 확인 |
| GET | `/api/members/checkEmail` | 이메일 중복 확인 |
| POST | `/api/members/find-password` | 비밀번호 찾기 (임시 비밀번호 발송) |
| GET | `/api/members/user` | 사용자 정보 조회 |
| GET | `/api/countries/**` | 국가 목록 조회 |
| POST | `/loginProc` | 로그인 처리 (Spring Security) |
| GET | `/view/**` | 뷰 페이지 렌더링 |
| GET | `/css/**`, `/js/**`, `/images/**` | 정적 리소스 |

### ADMIN 전용

| 메서드 | 엔드포인트 | 설명 |
|--------|-----------|------|
| GET | `/dashboard` | 대시보드 |
| GET | `/person/add`, `/person/add2` | 근로자 등록 페이지 |
| GET | `/person/list` | 근로자 목록 페이지 |
| ALL | `/person/**` | 근로자 관리 |
| ALL | `/client/**` | 고객사 관리 |
| ALL | `/api/schedule/**` | 스케줄 API |
| GET | `/schedule/register` | 스케줄 등록 페이지 |
| ALL | `/admin/**` | 관리자 기능 |
| ALL | `/api/members/person/**` | 근로자 회원 관리 |

### 인증된 사용자 (USER + ADMIN)

| 메서드 | 엔드포인트 | 설명 |
|--------|-----------|------|
| GET | `/member/main` | 회원 메인 페이지 |
| GET | `/mypage/mypage` | 마이페이지 |
| GET | `/api/members/info/*` | 회원 정보 조회 |
| PUT | `/api/members/update` | 회원 정보 수정 |
| GET | `/attendance/list` | 출근 현황 |

---

## 관련 문서

| 문서 | 설명 |
|------|------|
| [REQUIREMENTS.md](./REQUIREMENTS.md) | 요구사항 정의서 |
| [FUNCTIONAL_SPECIFICATION.md](./FUNCTIONAL_SPECIFICATION.md) | 기능 명세서 |
| [API_SPECIFICATION.md](./API_SPECIFICATION.md) | API 명세서 |
| [USE_CASES.md](./USE_CASES.md) | 유스케이스 명세서 |
| [USE_CASE_DIAGRAM.md](./USE_CASE_DIAGRAM.md) | 유스케이스 다이어그램 |
| [SCREEN_DESIGN.md](./SCREEN_DESIGN.md) | 화면 설계서 |
| [TEST_CASES.md](./TEST_CASES.md) | 테스트 케이스 |
| [INTEGRATION_TEST_CASES.md](./INTEGRATION_TEST_CASES.md) | 통합 테스트 케이스 |
| [PERFORMANCE_TEST_REPORT.md](./PERFORMANCE_TEST_REPORT.md) | 성능 테스트 보고서 |
| [DEMO_SCRIPT.md](./DEMO_SCRIPT.md) | 시연 스크립트 |
| [PRESENTATION.md](./PRESENTATION.md) | 발표 자료 |
| [FINAL_REPORT.md](./FINAL_REPORT.md) | 최종 보고서 |

---

*버전: 1.2 | 최종 업데이트: 2026-02-09 | 작성자: 박제연*
