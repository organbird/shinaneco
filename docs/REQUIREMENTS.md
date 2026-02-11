# ShinanEco 시스템 요구사항 정의서

## 문서 정보

| 항목 | 내용 |
|------|------|
| 프로젝트명 | ShinanEco (스마트 인력 관리 시스템) |
| 문서 버전 | 1.3 |
| 작성일 | 2026-02-09 |
| 작성자 | 최선임 (PM / 기획·프론트엔드·테스트) |

---

## 1. 프로젝트 개요

### 1.1 프로젝트 목적
ShinanEco는 외국인 근로자를 고용하는 농장, 공장 등의 사업장에서 근로자 정보 관리,
일정 배정, 출근 관리, 급여 계산 등을 체계적으로 수행하기 위한 스마트 인력 관리 시스템입니다.
수기/엑셀 기반 관리의 비효율성과 오류를 제거하고, 고객사별 결제 현황까지
통합 관리하는 것을 목표로 합니다.

### 1.2 프로젝트 범위
- 관리자/직원 계정 및 권한 관리 시스템
- 외국인 근로자 정보 등록·수정·검색·삭제
- 고객사(업체) 정보 및 다중 작업 주소 관리
- 근무 스케줄 등록·배정·중복 방지·비용 계산
- 출근 현황 조회 및 급여 자동 계산
- 알림(미수금, 스케줄, 시스템) 관리
- 검색 필터 저장/불러오기
- Excel 데이터 내보내기
- 대시보드 통계 조회
- 10가지 색상 테마 + 다크 모드 지원

### 1.3 용어 정의

| 용어 | 설명 |
|------|------|
| ADMIN | 시스템 관리자 권한 (전체 기능 접근) |
| USER | 일반 사용자 권한 (제한된 기능 접근) |
| Person (근로자) | 외국인 근로자 (일용직 인력) |
| Client (고객사) | 인력을 요청하는 업체 (농장, 공장 등) |
| Schedule (스케줄) | 특정 날짜/시간의 근무 일정 |
| WorkAddress (작업 주소) | 고객사의 실제 작업 장소 |
| Attendance (출근) | 스케줄에 따른 근로자의 출근 기록 |
| Payment Status | 스케줄별 결제 상태 (paid/unpaid) |
| SavedFilter | 사용자별 저장된 검색 조건 |

---

## 2. 시스템 구성

### 2.1 시스템 아키텍처

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                                Client (Browser)                                │
│                     Thymeleaf SSR + JavaScript (Fetch API)                     │
└───────────────────────────────────────┬─────────────────────────────────────────┘
                                        │ HTTP (Port 8083)
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                        Spring Boot Application Server                          │
│  ┌─────────────────────────────────────────────────────────────────────────────┐│
│  │                          Spring Security 6.x                               ││
│  │   - Form Login (/loginProc)                                                ││
│  │   - BCrypt Password Encoding                                               ││
│  │   - Role-Based Access Control (ADMIN / USER)                               ││
│  │   - CSRF Disabled                                                          ││
│  └─────────────────────────────────────────────────────────────────────────────┘│
│  ┌───────────────────┐ ┌───────────────────┐ ┌───────────────────────────────┐ │
│  │   View Controllers │ │   REST Controllers │ │     Service Layer            │ │
│  │   (Thymeleaf SSR) │ │   (/api/**)        │ │  ┌─────────────────────────┐ │ │
│  │                   │ │                   │ │  │ MemberService           │ │ │
│  │  - MainController │ │  - MemberRest     │ │  │ PersonService           │ │ │
│  │                   │ │  - PersonRest     │ │  │ ClientService           │ │ │
│  │                   │ │  - ScheduleRest   │ │  │ ScheduleService         │ │ │
│  │                   │ │  - ClientRest     │ │  │ AttendanceService       │ │ │
│  │                   │ │  - AttendanceRest │ │  │ NotificationService     │ │ │
│  │                   │ │  - DashboardRest  │ │  │ SavedFilterService      │ │ │
│  │                   │ │  - ExcelExport    │ │  │ ExcelExportService      │ │ │
│  │                   │ │  - NotificationR  │ │  │ DashboardService        │ │ │
│  │                   │ │  - SavedFilterR   │ │  │ EmailService            │ │ │
│  │                   │ │  - CountryRest    │ │  └─────────────────────────┘ │ │
│  └───────────────────┘ └───────────────────┘ └───────────────────────────────┘ │
│  ┌─────────────────────────────────────────────────────────────────────────────┐│
│  │                    JPA Repository + QueryDSL 5.0.0                         ││
│  └─────────────────────────────────────────────────────────────────────────────┘│
└───────────────────────────────────────┬─────────────────────────────────────────┘
                                        │ JDBC
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           MySQL 8.0 (shinan_eco_db)                            │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────────────┐  │
│  │  tb_member    │ │  tb_person    │ │  tb_client    │ │  tb_schedule         │  │
│  │  tb_country   │ │  tb_work_addr │ │  tb_notific.  │ │  tb_schedule_person  │  │
│  │  tb_saved_flt │ │               │ │               │ │                      │  │
│  └──────────────┘ └──────────────┘ └──────────────┘ └──────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                    ┌───────────────────┼───────────────────┐
                    ▼                                       ▼
        ┌───────────────────┐                   ┌───────────────────┐
        │  File Storage     │                   │  Gmail SMTP       │
        │  C:/shinanEco     │                   │  (비밀번호 재설정)│
        │  (프로필 이미지)  │                   │                   │
        └───────────────────┘                   └───────────────────┘
```

### 2.2 포트 구성

| 서비스 | 포트 | 설명 |
|--------|------|------|
| **Spring Boot Application** | 8083 | Embedded Tomcat 웹 서버 |
| **MySQL** | 3306 | 관계형 데이터베이스 |
| **Gmail SMTP** | 587 | 이메일 발송 (비밀번호 재설정) |

### 2.3 기술 스택

| 구분 | 기술 |
|------|------|
| Backend | Spring Boot 3.5.7, Java 17, Spring Security 6.x |
| Frontend | Thymeleaf, JavaScript (Fetch API), CSS |
| Database | MySQL 8.0, Spring Data JPA, Hibernate |
| Dynamic Query | QueryDSL 5.0.0 (jakarta) |
| Excel Export | Apache POI 5.2.5 |
| Email | Spring Boot Starter Mail (Gmail SMTP) |
| Validation | Jakarta Validation API 3.1.1 |
| Build | Maven (WAR 패키징) |
| Utility | Lombok, Spring Boot DevTools |

---

## 3. 기능 요구사항

### 3.1 사용자 관리 (UR: User Requirement)

#### UR-001: 관리자 회원가입
| 항목 | 내용 |
|------|------|
| 요구사항 ID | UR-001 |
| 요구사항명 | 관리자 회원가입 기능 |
| 우선순위 | High |
| 설명 | 신규 관리자가 시스템에 가입할 수 있어야 한다 |
| 상세 요구사항 | - 이메일 아이디 (필수, 최대 50자, 중복 불가)<br>- 비밀번호 (필수, BCrypt 암호화 저장)<br>- 이름 (필수, 최대 50자)<br>- 생년월일 (선택)<br>- 연락처 (필수, 최대 20자)<br>- 우편번호 + 주소 (필수)<br>- 은행명/계좌번호 (선택)<br>- 프로필 이미지 (선택, 파일 업로드)<br>- 역할: 기본 ADMIN |
| 관련 화면 | SCR-002 |

#### UR-002: 로그인
| 항목 | 내용 |
|------|------|
| 요구사항 ID | UR-002 |
| 요구사항명 | 로그인 기능 |
| 우선순위 | High |
| 설명 | 등록된 사용자가 시스템에 로그인할 수 있어야 한다 |
| 상세 요구사항 | - 이메일과 비밀번호로 폼 기반 인증<br>- Spring Security UsernamePasswordAuthenticationFilter 자동 처리<br>- 로그인 성공 시 역할에 따른 페이지 이동 (ADMIN->대시보드, USER->메인)<br>- 로그인 실패 시 에러 메시지 표시 |
| 관련 화면 | SCR-001 |

#### UR-003: 로그아웃
| 항목 | 내용 |
|------|------|
| 요구사항 ID | UR-003 |
| 요구사항명 | 로그아웃 기능 |
| 우선순위 | High |
| 설명 | 로그인된 사용자가 시스템에서 로그아웃할 수 있어야 한다 |
| 상세 요구사항 | - 세션 무효화 (invalidateHttpSession)<br>- 인증 정보 삭제 (clearAuthentication)<br>- 메인 페이지(/)로 리다이렉트 |
| 관련 화면 | 공통 (네비게이션 바) |

#### UR-004: 비밀번호 재설정
| 항목 | 내용 |
|------|------|
| 요구사항 ID | UR-004 |
| 요구사항명 | 비밀번호 찾기 (이메일 임시 비밀번호 발급) |
| 우선순위 | Medium |
| 설명 | 이름, 이메일, 연락처 확인 후 임시 비밀번호를 이메일로 발송한다 |
| 상세 요구사항 | - 이름 + 이메일(아이디) + 연락처 3개 항목 일치 확인<br>- 임시 비밀번호 생성 및 BCrypt 암호화 저장<br>- Gmail SMTP를 통한 이메일 발송 |
| 관련 화면 | SCR-001 (로그인 페이지 내 모달) |

#### UR-005: 비밀번호 변경
| 항목 | 내용 |
|------|------|
| 요구사항 ID | UR-005 |
| 요구사항명 | 비밀번호 변경 기능 |
| 우선순위 | Medium |
| 설명 | 로그인된 사용자가 현재 비밀번호를 확인하고 새 비밀번호로 변경할 수 있어야 한다 |
| 상세 요구사항 | - 현재 비밀번호 검증 (BCrypt matches)<br>- 새 비밀번호와 확인 비밀번호 일치 검증<br>- BCrypt 암호화 후 저장 |
| 관련 화면 | SCR-010 |

#### UR-006: 프로필 관리
| 항목 | 내용 |
|------|------|
| 요구사항 ID | UR-006 |
| 요구사항명 | 개인정보 조회 및 수정 |
| 우선순위 | Medium |
| 설명 | 사용자가 자신의 개인정보를 조회하고 수정할 수 있어야 한다 |
| 상세 요구사항 | - 프로필 정보 조회 (이름, 이메일, 연락처, 주소, 은행 정보 등)<br>- 이름, 연락처, 주소, 은행 정보 수정<br>- 프로필 이미지 변경 (파일 업로드, UUID 파일명 저장)<br>- 기존 이미지 파일 삭제 후 교체 |
| 관련 화면 | SCR-010 |

#### UR-007: 권한 관리
| 항목 | 내용 |
|------|------|
| 요구사항 ID | UR-007 |
| 요구사항명 | 역할 기반 접근 제어 |
| 우선순위 | High |
| 설명 | ADMIN과 USER 역할을 구분하여 기능 접근을 제어해야 한다 |
| 상세 요구사항 | - ADMIN: 근로자 관리, 고객사 관리, 스케줄 등록, 마이페이지 등 전체 접근<br>- USER: 메인 페이지, 프로필 조회/수정 등 제한된 접근<br>- 비인증 사용자: 로그인, 회원가입, 비밀번호 찾기만 접근 가능 |
| 관련 화면 | 전체 |

---

### 3.2 근로자 관리 (PR: Person Requirement)

#### PR-001: 근로자 등록
| 항목 | 내용 |
|------|------|
| 요구사항 ID | PR-001 |
| 요구사항명 | 외국인 근로자 등록 |
| 우선순위 | High |
| 설명 | 외국인 근로자 정보를 등록할 수 있어야 한다 |
| 상세 요구사항 | - 국적 선택 (필수, Country 엔티티 FK)<br>- 여권번호 (필수, 국가별 고유)<br>- 성별 (필수, Male/Female)<br>- 생년월일 (필수)<br>- 영문 이름 (필수)<br>- 영문 주소 (필수, 본국 주소)<br>- 한국어 닉네임 (필수, 스케줄 표시용)<br>- 연락처 (필수, 고유)<br>- 한국 숙소 주소 (선택, 우편번호+기본+상세)<br>- 은행명/계좌번호 (선택)<br>- 비고 메모 (선택, 최대 1000자)<br>- 프로필 이미지 (선택, 파일 업로드) |
| 관련 화면 | SCR-004 |

#### PR-002: 여권번호 검증
| 항목 | 내용 |
|------|------|
| 요구사항 ID | PR-002 |
| 요구사항명 | 여권번호 중복 체크 |
| 우선순위 | High |
| 설명 | 동일 국가 내에서 여권번호가 고유해야 한다 |
| 상세 요구사항 | - 국가 ID + 여권번호 조합으로 중복 확인<br>- 실시간 Ajax 중복 체크 API 제공 |
| 관련 화면 | SCR-004 |

#### PR-003: 근로자 검색
| 항목 | 내용 |
|------|------|
| 요구사항 ID | PR-003 |
| 요구사항명 | 근로자 목록 조회 및 검색 |
| 우선순위 | High |
| 설명 | 다양한 조건으로 근로자를 검색하고 페이징된 목록을 조회할 수 있어야 한다 |
| 상세 요구사항 | - 키워드 검색 (이름, 닉네임, 여권번호)<br>- 국가별 필터링<br>- 성별 필터링<br>- 페이지네이션 지원<br>- QueryDSL 동적 쿼리 사용 |
| 관련 화면 | SCR-005 |

#### PR-004: 근로자 상세/수정/삭제
| 항목 | 내용 |
|------|------|
| 요구사항 ID | PR-004 |
| 요구사항명 | 근로자 상세 조회, 수정 및 삭제 |
| 우선순위 | High |
| 설명 | 등록된 근로자의 상세 정보를 조회하고 수정/삭제할 수 있어야 한다 |
| 상세 요구사항 | - 근로자 상세 정보 조회 (전체 필드)<br>- 정보 수정 (국적, 여권번호 포함 전체 필드)<br>- 프로필 이미지 교체 (기존 파일 삭제)<br>- 근로자 삭제 |
| 관련 화면 | SCR-005 |

---

### 3.3 고객사 관리 (CR: Client Requirement)

#### CR-001: 고객사 등록
| 항목 | 내용 |
|------|------|
| 요구사항 ID | CR-001 |
| 요구사항명 | 고객사 등록 |
| 우선순위 | High |
| 설명 | 고객사(업체) 정보를 등록할 수 있어야 한다 |
| 상세 요구사항 | - 고객사명 (필수)<br>- 대표 연락처 (필수, 고유)<br>- 상세 설명 (선택, TEXT)<br>- 작업 주소 목록 (다중 등록 가능, CascadeType.ALL) |
| 입력 검증 | - 고객사명 + 연락처 조합 중복 체크 (Ajax 실시간 검증) |
| 관련 화면 | SCR-007 |

#### CR-002: 고객사 목록 및 통계
| 항목 | 내용 |
|------|------|
| 요구사항 ID | CR-002 |
| 요구사항명 | 고객사 목록 조회 및 이용 통계 |
| 우선순위 | High |
| 설명 | 고객사 목록을 이용 통계와 함께 조회할 수 있어야 한다 |
| 상세 요구사항 | - 고객사 목록 테이블 (이름, 연락처, 이용 횟수, 누적 비용, 미결제 금액)<br>- 이름/결제 상태/기간별 검색 필터<br>- 고객사별 이용 내역(스케줄) 상세 조회<br>- 미결제 현황 확인 |
| 관련 화면 | SCR-006 |

#### CR-003: 고객사 수정/삭제
| 항목 | 내용 |
|------|------|
| 요구사항 ID | CR-003 |
| 요구사항명 | 고객사 정보 수정 및 삭제 |
| 우선순위 | Medium |
| 설명 | 등록된 고객사의 정보를 수정하거나 삭제할 수 있어야 한다 |
| 상세 요구사항 | - 고객사 정보 수정 (이름, 연락처, 설명, 작업 주소)<br>- 수정 시 중복 체크 (본인 제외)<br>- 고객사 삭제<br>- 스케줄 이용 내역의 금액/결제 상태 수정 |
| 관련 화면 | SCR-006, SCR-007 |

---

### 3.4 스케줄 관리 (SR: Schedule Requirement)

#### SR-001: 스케줄 등록
| 항목 | 내용 |
|------|------|
| 요구사항 ID | SR-001 |
| 요구사항명 | 근무 스케줄 등록 |
| 우선순위 | High |
| 설명 | 근무 일정을 등록하고 근로자를 배정할 수 있어야 한다 |
| 상세 요구사항 | - 근무 날짜 선택 (필수)<br>- 고객사 검색 및 선택 (필수)<br>- 작업 주소 선택 (고객사의 등록된 주소 중 선택, 필수)<br>- 시작/종료 시간 (필수, HH:mm 형식)<br>- 작업 유형 (선택, 최대 100자)<br>- 근로자 배정 (다중 선택, M:N 관계)<br>- 남성/여성별 일당 설정 (필수)<br>- 총 비용 자동 계산 (배정 인원 x 일당)<br>- 결제 상태 (필수, paid/unpaid)<br>- 비고 (선택, 최대 1000자) |
| 관련 화면 | SCR-008 |

#### SR-002: 근로자 가용성 확인
| 항목 | 내용 |
|------|------|
| 요구사항 ID | SR-002 |
| 요구사항명 | 가용 근로자 조회 및 중복 배정 방지 |
| 우선순위 | High |
| 설명 | 특정 날짜/시간에 배정 가능한 근로자를 조회하고 중복 배정을 방지해야 한다 |
| 상세 요구사항 | - 날짜 + 시작/종료 시간 기준 가용 근로자 목록 조회<br>- 이미 다른 스케줄에 배정된 근로자 자동 제외<br>- 근로자 검색 (키워드 기반) |
| 관련 화면 | SCR-008 |

#### SR-003: 스케줄 목록 조회
| 항목 | 내용 |
|------|------|
| 요구사항 ID | SR-003 |
| 요구사항명 | 스케줄 목록 조회 (월별/주별/일별) |
| 우선순위 | High |
| 설명 | 등록된 스케줄을 다양한 뷰로 조회할 수 있어야 한다 |
| 상세 요구사항 | - 전체 스케줄 목록 조회<br>- 월별 스케줄 조회 (달력 뷰)<br>- 주별 스케줄 조회 (대시보드 주간 그리드)<br>- 일별 스케줄 조회 (오늘의 일정)<br>- 스케줄 상세 정보 조회 (배정된 근로자 포함) |
| 관련 화면 | SCR-003, SCR-009 |

#### SR-004: 스케줄 수정/삭제
| 항목 | 내용 |
|------|------|
| 요구사항 ID | SR-004 |
| 요구사항명 | 스케줄 수정 및 삭제 |
| 우선순위 | Medium |
| 설명 | 등록된 스케줄을 수정하거나 삭제할 수 있어야 한다 |
| 상세 요구사항 | - 스케줄 전체 정보 수정 (날짜, 고객사, 주소, 시간, 근로자, 비용 등)<br>- 결제 상태 변경 (paid <-> unpaid)<br>- 스케줄 삭제 |
| 관련 화면 | SCR-009 |

---

### 3.5 출근/급여 관리 (AR: Attendance Requirement)

#### AR-001: 출근 현황 조회
| 항목 | 내용 |
|------|------|
| 요구사항 ID | AR-001 |
| 요구사항명 | 기간별 출근 현황 요약 |
| 우선순위 | High |
| 설명 | 기간별 근로자 출근 현황과 급여를 요약하여 조회할 수 있어야 한다 |
| 상세 요구사항 | - 시작일/종료일 기간 설정<br>- 근로자별 근무 일수, 총 근무 시간 계산<br>- 성별 일당 기반 급여 자동 계산<br>- 요약 테이블 (이름, 닉네임, 국적, 성별, 근무일수, 근무시간, 급여) |
| 관련 화면 | SCR-009 |

#### AR-002: 출근 상세 조회
| 항목 | 내용 |
|------|------|
| 요구사항 ID | AR-002 |
| 요구사항명 | 근로자별 상세 근무 기록 |
| 우선순위 | Medium |
| 설명 | 특정 근로자의 기간별 상세 근무 기록을 조회할 수 있어야 한다 |
| 상세 요구사항 | - 근로자 ID + 기간으로 상세 기록 조회<br>- 일자별 고객사, 작업 주소, 시간, 일당 정보 표시 |
| 관련 화면 | SCR-009 |

---

### 3.6 알림 관리 (NR: Notification Requirement)

#### NR-001: 알림 조회
| 항목 | 내용 |
|------|------|
| 요구사항 ID | NR-001 |
| 요구사항명 | 알림 목록 조회 및 관리 |
| 우선순위 | Medium |
| 설명 | 사용자별 알림을 조회하고 관리할 수 있어야 한다 |
| 상세 요구사항 | - 알림 유형: UNPAID(미수금), SCHEDULE(스케줄), SYSTEM(시스템)<br>- 사용자별 알림 목록 조회<br>- 읽지 않은 알림 개수 배지 표시<br>- 개별 알림 읽음 처리<br>- 전체 알림 읽음 처리<br>- 관련 엔티티 링크 (스케줄ID, 고객ID 등) |
| 관련 화면 | 공통 (헤더 알림 아이콘) |

---

### 3.7 대시보드 (DR: Dashboard Requirement)

#### DR-001: 대시보드 통계
| 항목 | 내용 |
|------|------|
| 요구사항 ID | DR-001 |
| 요구사항명 | 관리자 대시보드 통계 |
| 우선순위 | High |
| 설명 | 관리자가 시스템 주요 현황을 한눈에 파악할 수 있어야 한다 |
| 상세 요구사항 | - 통계 카드 (총 근로자 수, 고객사 수, 오늘 스케줄 수 등)<br>- 주간 스케줄 그리드<br>- 오늘의 일정 테이블<br>- 오늘 배정된 작업자 목록 |
| 관련 화면 | SCR-003 |

---

### 3.8 데이터 내보내기 (EX: Export Requirement)

#### EX-001: Excel 내보내기
| 항목 | 내용 |
|------|------|
| 요구사항 ID | EX-001 |
| 요구사항명 | Excel 파일 내보내기 |
| 우선순위 | Medium |
| 설명 | 주요 데이터를 Excel 파일로 내보낼 수 있어야 한다 |
| 상세 요구사항 | - 스케줄 내보내기 (기간 지정, .xlsx)<br>- 출근부 내보내기 (기간 지정, .xlsx)<br>- 고객 목록 내보내기 (.xlsx)<br>- 인력 목록 내보내기 (.xlsx)<br>- Apache POI 5.2.5 사용<br>- 한글 파일명 UTF-8 인코딩 |
| 관련 화면 | SCR-005, SCR-006, SCR-009 |

---

### 3.9 필터 저장 (FT: Filter Requirement)

#### FT-001: 검색 필터 저장/관리
| 항목 | 내용 |
|------|------|
| 요구사항 ID | FT-001 |
| 요구사항명 | 검색 조건 필터 저장 및 적용 |
| 우선순위 | Low |
| 설명 | 자주 사용하는 검색 조건을 필터로 저장하고 불러올 수 있어야 한다 |
| 상세 요구사항 | - 필터 이름 지정하여 저장<br>- 필터 유형: SCHEDULE, CLIENT, PERSON, ATTENDANCE<br>- 필터 조건 JSON 형태 저장<br>- 저장된 필터 목록 조회 (유형별 필터링)<br>- 필터 불러오기 및 적용<br>- 필터 삭제<br>- 사용자별 격리 (회원 FK) |
| 관련 화면 | SCR-005, SCR-006, SCR-009 |

---

### 3.10 UI/UX (UX: Usability Requirement)

#### UX-001: 테마 시스템
| 항목 | 내용 |
|------|------|
| 요구사항 ID | UX-001 |
| 요구사항명 | 10가지 색상 테마 및 다크 모드 |
| 우선순위 | Medium |
| 설명 | 사용자가 원하는 색상 테마와 다크 모드를 선택할 수 있어야 한다 |
| 상세 요구사항 | - 10가지 색상 테마 중 선택 가능<br>- 다크 모드 ON/OFF 전환<br>- 선택한 테마/다크 모드 설정이 브라우저 로컬 스토리지에 저장<br>- 텍스트와 배경 색상의 적절한 대비 유지 |
| 관련 화면 | 전체 |

---

## 4. 비기능 요구사항

### 4.1 성능 요구사항 (PR: Performance Requirement)

| ID | 요구사항명 | 설명 | 목표치 |
|----|----------|------|--------|
| PR-001 | 페이지 로딩 속도 | Thymeleaf SSR 페이지 초기 로딩 시간 | 3초 이내 |
| PR-002 | API 응답 시간 | REST API 요청 응답 시간 | 2초 이내 |
| PR-003 | 검색 응답 시간 | QueryDSL 동적 쿼리 검색 응답 시간 (100건 기준) | 1초 이내 |
| PR-004 | 동시 접속자 | 동시 접속 가능 사용자 수 | 20명 이상 |

### 4.2 보안 요구사항 (SEC: Security Requirement)

| ID | 요구사항명 | 설명 |
|----|----------|------|
| SEC-001 | 세션 기반 인증 | Spring Security 폼 로그인 + HttpSession 기반 인증 |
| SEC-002 | 권한 기반 접근 제어 | 역할(ADMIN/USER)에 따른 URL 패턴 접근 제한 |
| SEC-003 | 비밀번호 암호화 | BCrypt 해시 알고리즘으로 비밀번호 암호화 저장 |
| SEC-004 | CSRF 비활성화 | REST API 호환성을 위해 CSRF 보호 비활성화 |
| SEC-005 | SQL Injection 방지 | JPA 파라미터 바인딩 및 QueryDSL 사용 |
| SEC-006 | XSS 방지 | Thymeleaf 자동 이스케이프 처리 |
| SEC-007 | 세션 관리 | 30분 무활동 시 자동 로그아웃 (서버 세션 타임아웃) |

### 4.3 사용성 요구사항 (UX: Usability Requirement)

| ID | 요구사항명 | 설명 |
|----|----------|------|
| UX-001 | 브라우저 호환 | Chrome, Firefox, Edge 최신 버전 지원 |
| UX-002 | 최소 해상도 | 1280x720 이상 지원 |
| UX-003 | 언어 | 한국어 UI |
| UX-004 | 실시간 피드백 | 입력값 검증 결과 실시간 표시 (Ajax) |
| UX-005 | 에러 메시지 | 사용자 친화적 에러 메시지 표시 |

### 4.4 운영 요구사항 (OP: Operation Requirement)

| ID | 요구사항명 | 설명 |
|----|----------|------|
| OP-001 | 데이터 백업 | 일일 데이터베이스 백업 권장 |
| OP-002 | SQL 로깅 | 개발 환경에서 SQL 쿼리 로깅 활성화 (show-sql, format_sql) |
| OP-003 | 파일 저장 | 로컬 파일 시스템 (C:/shinanEco) 사용, UUID 파일명 |

---

## 5. 데이터 요구사항

### 5.1 데이터 모델

#### 회원 (tb_member)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|---------|------|
| id | INT | PK, AUTO_INCREMENT | 회원 식별자 |
| user_id | VARCHAR(50) | UNIQUE, NOT NULL | 이메일 아이디 |
| password | VARCHAR(255) | NOT NULL | BCrypt 암호화 비밀번호 |
| date_of_birth | DATE | NULLABLE | 생년월일 |
| name | VARCHAR(50) | NOT NULL | 이름 |
| phone | VARCHAR(20) | NOT NULL | 연락처 |
| zip_code | VARCHAR(6) | NOT NULL | 우편번호 |
| addr1 | VARCHAR(255) | NOT NULL | 기본 주소 |
| addr2 | VARCHAR(255) | NOT NULL | 상세 주소 |
| bank_name | VARCHAR(255) | NULLABLE | 은행명 |
| banking | VARCHAR(255) | NULLABLE | 계좌번호 |
| role | VARCHAR(6) | NOT NULL | 역할 (ADMIN/USER) |
| joined_at | TIMESTAMP | NOT NULL, AUTO | 가입일 (@CreationTimestamp) |
| profile_image | VARCHAR(255) | NULLABLE | 프로필 이미지 경로 |

#### 국가 (tb_country)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|---------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 국가 ID |
| name | VARCHAR(50) | NOT NULL | 국가명 |

#### 근로자 (tb_person)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|---------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 근로자 ID |
| country_id | BIGINT | FK (tb_country), NOT NULL | 국적 |
| passport_no | VARCHAR(255) | UNIQUE, NOT NULL | 여권번호 |
| gender | VARCHAR(255) | NOT NULL | 성별 (Male/Female) |
| date_of_birth | DATE | NOT NULL | 생년월일 |
| english_name | VARCHAR(255) | NOT NULL | 영문 이름 |
| english_address | VARCHAR(500) | NOT NULL | 영문 주소 (본국) |
| korean_nickname | VARCHAR(255) | NOT NULL | 한국어 닉네임 |
| phone_number | VARCHAR(255) | UNIQUE, NOT NULL | 연락처 |
| zip_code | VARCHAR(255) | NULLABLE | 한국 숙소 우편번호 |
| addr1 | VARCHAR(500) | NULLABLE | 한국 숙소 기본 주소 |
| addr2 | VARCHAR(500) | NULLABLE | 한국 숙소 상세 주소 |
| bank_name | VARCHAR(255) | NULLABLE | 은행명 |
| banking | VARCHAR(255) | NULLABLE | 계좌번호 |
| note | VARCHAR(1000) | NULLABLE | 비고 (메모) |
| joined_at | TIMESTAMP | NOT NULL, AUTO | 등록일 (@CreationTimestamp) |
| profile_image | VARCHAR(255) | NULLABLE | 프로필 이미지 경로 |

#### 고객사 (tb_client)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|---------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 고객사 ID |
| client_name | VARCHAR(255) | | 고객사명 |
| phone_number | VARCHAR(255) | UNIQUE | 대표 연락처 |
| details | TEXT (LOB) | NULLABLE | 상세 설명 |

#### 작업 주소 (tb_work_address)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|---------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 주소 ID |
| address | VARCHAR(255) | | 작업 주소 |
| client_id | BIGINT | FK (tb_client) | 고객사 ID |

#### 스케줄 (tb_schedule)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|---------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 스케줄 ID |
| schedule_date | DATE | NOT NULL | 근무 날짜 |
| client_id | BIGINT | FK (tb_client), NOT NULL | 고객사 ID |
| work_address | VARCHAR(500) | NOT NULL | 작업 주소 |
| start_time | VARCHAR(5) | NOT NULL | 시작 시간 (HH:mm) |
| end_time | VARCHAR(5) | NOT NULL | 종료 시간 (HH:mm) |
| work_type | VARCHAR(100) | NULLABLE | 작업 유형 |
| note | VARCHAR(1000) | NULLABLE | 비고 |
| price_male | BIGINT | NOT NULL | 남성 일당 |
| price_female | BIGINT | NOT NULL | 여성 일당 |
| total_cost | BIGINT | NOT NULL | 총 비용 (자동 계산) |
| payment_status | VARCHAR(10) | NOT NULL | 결제 상태 (paid/unpaid) |
| registered_at | TIMESTAMP | NOT NULL, AUTO | 등록일 (@CreationTimestamp) |

#### 스케줄-근로자 중간 테이블 (tb_schedule_person)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|---------|------|
| schedule_id | BIGINT | FK (tb_schedule), PK | 스케줄 ID |
| person_id | BIGINT | FK (tb_person), PK | 근로자 ID |

#### 알림 (tb_notification)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|---------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 알림 ID |
| notification_type | VARCHAR(255) | NOT NULL | 유형 (UNPAID/SCHEDULE/SYSTEM) |
| title | VARCHAR(255) | NOT NULL | 알림 제목 |
| message | TEXT | NULLABLE | 알림 내용 |
| related_id | BIGINT | NULLABLE | 관련 엔티티 ID |
| related_type | VARCHAR(255) | NULLABLE | 관련 엔티티 타입 |
| is_read | BOOLEAN | NOT NULL, DEFAULT false | 읽음 여부 |
| created_at | DATETIME | NOT NULL, AUTO | 생성 시간 |
| member_id | INT | FK (tb_member), NULLABLE | 대상 회원 (null=전체) |

#### 저장 필터 (tb_saved_filter)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|---------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 필터 ID |
| filter_name | VARCHAR(255) | NOT NULL | 필터 이름 |
| filter_type | VARCHAR(255) | NOT NULL | 유형 (SCHEDULE/CLIENT/PERSON/ATTENDANCE) |
| filter_json | TEXT | NULLABLE | 필터 조건 (JSON) |
| member_id | INT | FK (tb_member), NOT NULL | 소유자 회원 |
| created_at | DATETIME | AUTO | 생성 시간 |
| updated_at | DATETIME | AUTO | 수정 시간 |

---

## 6. 인터페이스 요구사항

### 6.1 화면 목록

| ID | 화면명 | 경로 | 접근 권한 | 설명 |
|----|--------|------|----------|------|
| SCR-001 | 로그인 | /login | Public | 사용자 로그인 |
| SCR-002 | 회원가입 | /signup | Public | 관리자 가입 |
| SCR-003 | 대시보드 | /dashboard | ADMIN | 통계 및 주간 일정 |
| SCR-004 | 근로자 등록 | /person/add | ADMIN | 근로자 정보 입력 |
| SCR-005 | 근로자 목록 | /person/list | ADMIN | 근로자 검색 및 관리 |
| SCR-006 | 고객사 목록 | /client/list | ADMIN | 고객사 및 이용 통계 |
| SCR-007 | 고객사 등록 | /client/add | ADMIN | 고객사 정보 입력 |
| SCR-008 | 스케줄 등록 | /schedule/register | ADMIN | 근무 일정 등록 |
| SCR-009 | 스케줄/출근 관리 | /attendance/list | ADMIN | 스케줄 및 출근 현황 |
| SCR-010 | 마이페이지 | /mypage/mypage | ADMIN | 프로필 및 비밀번호 관리 |
| SCR-011 | 일반 사용자 메인 | /member/main | USER, ADMIN | 일반 사용자 메인 페이지 |

### 6.2 API 인터페이스

#### 회원 API (/api/members)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/members/join | 회원가입 (multipart/form-data) |
| POST | /api/members/update | 프로필 수정 (multipart/form-data) |
| GET | /api/members | 전체 회원 목록 조회 |
| GET | /api/members/member/{userId} | 회원 상세 조회 (userId) |
| GET | /api/members/checkId | 아이디 중복 체크 |
| GET | /api/members/profile | 마이페이지 프로필 조회 |
| POST | /api/members/change-password | 비밀번호 변경 |
| POST | /api/members/find-password | 비밀번호 찾기 (이메일 발송) |
| DELETE | /api/members/{id} | 회원 삭제 |

#### 근로자 API (/api/persons)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/persons/join | 근로자 등록 (multipart/form-data) |
| GET | /api/persons | 근로자 목록 검색 (페이징) |
| GET | /api/persons/{id} | 근로자 상세 조회 |
| PUT | /api/persons/{id} | 근로자 수정 |
| DELETE | /api/persons/{id} | 근로자 삭제 |
| GET | /api/persons/checkPassportNo | 여권번호 중복 체크 |

#### 스케줄 API (/api/schedule)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/schedule/register | 스케줄 등록 |
| GET | /api/schedule/list | 전체 스케줄 목록 |
| GET | /api/schedule/{scheduleId} | 스케줄 상세 조회 |
| PUT | /api/schedule/{scheduleId} | 스케줄 수정 |
| DELETE | /api/schedule/{scheduleId} | 스케줄 삭제 |
| PUT | /api/schedule/{scheduleId}/payment | 결제 상태 변경 |
| GET | /api/schedule/monthly | 월별 스케줄 조회 |
| GET | /api/schedule/weekly | 주간 스케줄 조회 |
| GET | /api/schedule/daily | 일별 스케줄 조회 |
| GET | /api/schedule/client/search | 고객사 검색 (스케줄용) |
| GET | /api/schedule/address/list | 고객사 작업 주소 조회 |
| GET | /api/schedule/worker/all | 전체 근로자 조회 |
| GET | /api/schedule/worker/search | 근로자 검색 |
| GET | /api/schedule/worker/{workerId} | 근로자 상세 조회 |
| GET | /api/schedule/available-workers | 가용 근로자 조회 |
| GET | /api/schedule/todays-workers | 오늘 배정 근로자 |

#### 고객사 API (/client)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /client/list | 고객사 목록 페이지 |
| GET | /client/add | 고객사 등록 페이지 |
| POST | /client/add | 고객사 등록 처리 |
| GET | /client/edit/{id} | 고객사 수정 페이지 |
| POST | /client/delete/{id} | 고객사 삭제 처리 |
| GET | /client/getClientList | 고객사 목록 API (검색/필터) |
| GET | /client/{clientId}/details | 고객사 이용 내역 상세 |
| PUT | /client/schedule/{scheduleId} | 이용 내역 수정 |
| DELETE | /client/schedule/{scheduleId} | 이용 내역 삭제 |
| GET | /client/api/check-combination | 고객사 중복 체크 |
| GET | /client/api/detail/{id} | 고객사 상세 (Modal) |

#### 출근 API (/api/attendance)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/attendance/summary | 기간별 출근 요약 |
| GET | /api/attendance/details/{personId} | 근로자별 출근 상세 |

#### 대시보드 API (/api/dashboard)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/dashboard/stats | 대시보드 통계 데이터 |

#### Excel 내보내기 API (/api/export)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/export/schedules | 스케줄 Excel 내보내기 |
| GET | /api/export/attendance | 출근부 Excel 내보내기 |
| GET | /api/export/clients | 고객 목록 Excel 내보내기 |
| GET | /api/export/persons | 인력 목록 Excel 내보내기 |

#### 알림 API (/api/notifications)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/notifications | 알림 목록 조회 |
| GET | /api/notifications/unread-count | 미읽은 알림 개수 |
| POST | /api/notifications/{id}/read | 알림 읽음 처리 |
| POST | /api/notifications/read-all | 전체 읽음 처리 |

#### 필터 API (/api/filters)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/filters | 필터 저장 |
| GET | /api/filters | 필터 목록 조회 |
| GET | /api/filters/{id} | 필터 상세 조회 |
| DELETE | /api/filters/{id} | 필터 삭제 |

#### 국가 API (/api/countries)
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/countries/** | 국가 목록 조회 (Public) |

---

## 7. 환경설정

### 7.1 환경설정 항목

| 항목 | 값 | 설명 | 필수 |
|------|------|------|------|
| server.port | 8083 | 애플리케이션 포트 | O |
| spring.datasource.url | jdbc:mysql://localhost:3306/shinan_eco_db | DB 연결 URL | O |
| spring.datasource.username | root | DB 사용자명 | O |
| spring.datasource.password | ***** | DB 비밀번호 | O |
| spring.jpa.hibernate.ddl-auto | update | DDL 자동 생성 전략 | O |
| spring.jpa.database-platform | org.hibernate.dialect.MySQLDialect | Hibernate 방언 | O |
| spring.jpa.show-sql | true | SQL 쿼리 로깅 | X |
| file.upload-dir | C:/shinanEco | 파일 업로드 경로 | O |
| spring.servlet.multipart.max-file-size | 10MB | 단일 파일 최대 크기 | X |
| spring.servlet.multipart.max-request-size | 20MB | 전체 요청 최대 크기 | X |
| spring.mail.host | smtp.gmail.com | SMTP 호스트 | O |
| spring.mail.port | 587 | SMTP 포트 | O |
| spring.mail.username | (Gmail 계정) | SMTP 인증 이메일 | O |
| spring.mail.password | (앱 비밀번호) | SMTP 앱 비밀번호 | O |

### 7.2 환경설정 파일 예시

```properties
# 서버 설정
spring.application.name=ShinanEco
server.port=8083

# 데이터베이스 설정
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/shinan_eco_db
spring.datasource.username=root
spring.datasource.password=your_password

# JPA 설정
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# 파일 업로드 설정
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=20MB
file.upload-dir=C:/shinanEco

# Gmail SMTP 설정
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.ssl.trust=smtp.gmail.com
```

---

## 8. 제약사항

### 8.1 기술적 제약사항
- Java 17 이상 필수
- MySQL 8.0 이상 필수
- Maven 빌드 환경 필수
- WAR 패키징 (외부 Tomcat 배포 또는 Embedded Tomcat 실행)

### 8.2 운영 제약사항
- 단일 서버 구성 (클러스터링 미지원)
- 파일 저장소 로컬 한정 (C:/shinanEco, 클라우드 스토리지 미지원)
- 이메일 발송 Gmail SMTP 의존

### 8.3 데이터 제약사항
- 여권번호: 국가별 고유 (tb_person.passport_no UNIQUE)
- 고객사: 고객사명 + 연락처 조합 고유
- 스케줄: 동일 시간대 근로자 중복 배정 불가 (가용성 검증)
- 연락처: 근로자 연락처 고유 (tb_person.phone_number UNIQUE)

---

## 관련 문서

| 문서 | 설명 |
|------|------|
| [FUNCTIONAL_SPECIFICATION.md](./FUNCTIONAL_SPECIFICATION.md) | 기능 명세서 |
| [API_SPECIFICATION.md](./API_SPECIFICATION.md) | API 명세서 |
| [TECH_STACK.md](./TECH_STACK.md) | 기술 스택 |
| [USE_CASES.md](./USE_CASES.md) | 유스케이스 명세서 |
| [USE_CASE_DIAGRAM.md](./USE_CASE_DIAGRAM.md) | 유스케이스 다이어그램 |
| [SCREEN_DESIGN.md](./SCREEN_DESIGN.md) | 화면 설계서 |
| [TEST_CASES.md](./TEST_CASES.md) | 테스트 케이스 |
| [INTEGRATION_TEST_CASES.md](./INTEGRATION_TEST_CASES.md) | 통합 테스트 케이스 |
| [PERFORMANCE_TEST_REPORT.md](./PERFORMANCE_TEST_REPORT.md) | 성능 테스트 보고서 |

---

## 문서 이력

| 버전 | 변경일 | 변경자 | 변경 내용 |
|------|--------|--------|----------|
| 1.0 | 2026-02-03 | 최선임 | 최초 작성 |
| 1.1 | 2026-02-06 | 최선임 | 테마 시스템, 알림, 필터 저장, Excel 내보내기 요구사항 추가 |
| 1.2 | 2026-02-09 | 박제연 | 관련 문서 링크 추가, 최신화 |
| 1.3 | 2026-02-09 | 박제연 | DOT-Project 표준 포맷으로 전면 재구성: 시스템 아키텍처, 데이터 모델 전체 컬럼, API 인터페이스 완전 목록, 환경설정, UR-ID 상세 테이블 형식 적용 |
