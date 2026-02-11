# ShinanEco 기능명세서

## 문서 정보

| 항목 | 내용 |
|------|------|
| 프로젝트명 | ShinanEco (외국인 근로자 파견 관리 시스템) |
| 문서 버전 | 1.2 |
| 작성일 | 2026-02-09 |
| 작성자 | 박제연 (DB / 백엔드) |

---

## 목차

1. [인증 및 회원 관리](#1-인증-및-회원-관리)
2. [근로자 관리](#2-근로자-관리)
3. [고객사 관리](#3-고객사-관리)
4. [스케줄 관리](#4-스케줄-관리)
5. [출근/급여 관리](#5-출근급여-관리)
6. [대시보드](#6-대시보드)
7. [알림 관리](#7-알림-관리)
8. [저장된 필터](#8-저장된-필터)
9. [국가 관리](#9-국가-관리)
10. [Excel 내보내기](#10-excel-내보내기)
11. [마이페이지](#11-마이페이지)
12. [테마 설정](#12-테마-설정)

---

## 1. 인증 및 회원 관리

### 1.1 회원가입

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-AUTH-001 |
| 화면 경로 | `/signup` |
| API 엔드포인트 | `POST /api/members/join` |
| 접근 권한 | Public (비로그인 사용자) |

#### 입력 항목

| 필드명 | 타입 | 필수 | 검증 규칙 | 설명 |
|--------|------|------|----------|------|
| userId | String | O | 이메일 형식, 중복 불가 | 로그인 ID로 사용 |
| password | String | O | 8자 이상 | 비밀번호 (BCrypt 해싱 저장) |
| name | String | O | - | 사용자 이름 |
| phoneNumber | String | X | - | 연락처 |
| profileImage | MultipartFile | O | jpg, jpeg, png, gif | 프로필 이미지 |

#### 처리 로직

1. 클라이언트에서 입력값 유효성 검증 (실시간)
2. 이메일 형식 검증
3. 아이디 중복 확인 (`checkId` API 호출)
4. 비밀번호 BCrypt 암호화
5. 기본 역할 USER로 설정
6. 프로필 이미지 UUID 파일명으로 저장
7. `member` 테이블에 신규 레코드 삽입

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `201 Created` + Member 객체 |
| 아이디 중복 | `409 Conflict` |
| 서버 오류 | `500 Internal Server Error` |

---

### 1.2 로그인

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-AUTH-002 |
| 화면 경로 | `/login` |
| API 엔드포인트 | `POST /login` (Spring Security FormLogin) |
| 접근 권한 | Public |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| username | String | O | 사용자 아이디 (이메일) |
| password | String | O | 비밀번호 |

#### 처리 로직

1. Spring Security FormLogin 처리
2. CustomUserDetailsService에서 사용자 조회
3. BCrypt 비밀번호 검증
4. 세션 생성 및 SecurityContext 설정
5. 역할에 따른 리다이렉션:
   - `ADMIN` → `/dashboard`
   - `USER` → `/mypage/mypage`

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 (ADMIN) | 302 Redirect → `/dashboard` |
| 성공 (USER) | 302 Redirect → `/mypage/mypage` |
| 실패 | 302 Redirect → `/login?error` |

---

### 1.3 로그아웃

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-AUTH-003 |
| API 엔드포인트 | `POST /logout` (Spring Security) |
| 접근 권한 | 인증된 사용자 |

#### 처리 로직

1. 세션 무효화
2. SecurityContext 클리어
3. `/login` 페이지로 리다이렉트

---

### 1.4 아이디 중복 확인

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-AUTH-004 |
| API 엔드포인트 | `GET /api/members/checkId` |
| 접근 권한 | Public |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| userId | String | O | 확인할 아이디 |

#### 출력

| 상태 | 응답 |
|------|------|
| 사용 가능 | `200 OK` + `true` |
| 중복 | `200 OK` + `false` |

---

### 1.5 비밀번호 찾기

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-AUTH-005 |
| API 엔드포인트 | `POST /api/members/find-password` |
| 접근 권한 | Public |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| name | String | O | 회원 이름 |
| username | String | O | 등록된 이메일 주소 |
| phone | String | O | 등록된 연락처 |

#### 처리 로직

1. 이름, 이메일, 연락처로 회원 조회
2. 일치하는 회원이 없으면 오류 반환
3. 임시 비밀번호 생성 (8자리 랜덤)
4. BCrypt 암호화 후 DB 저장
5. Gmail SMTP로 임시 비밀번호 발송

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `{ "success": true, "message": "임시 비밀번호가 ... 발송되었습니다." }` |
| 회원 미존재 | `400 Bad Request` + `{ "success": false, "message": "... 찾을 수 없습니다." }` |
| 메일 발송 실패 | `500 Internal Server Error` + `{ "success": false, "message": "메일 전송에 실패했습니다." }` |

---

### 1.6 회원 정보 수정

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-AUTH-006 |
| API 엔드포인트 | `POST /api/members/update` |
| 접근 권한 | 인증된 사용자 |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| member | Member (ModelAttribute) | O | 수정할 회원 정보 |
| oldImgPath | String | O | 기존 프로필 이미지 경로 |
| profileImage | MultipartFile | O | 새 프로필 이미지 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `201 Created` + Member 객체 |
| 중복 오류 | `409 Conflict` |
| 서버 오류 | `500 Internal Server Error` |

---

### 1.7 비밀번호 변경

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-AUTH-007 |
| API 엔드포인트 | `POST /api/members/change-password` |
| 접근 권한 | 인증된 사용자 |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| current_pw | String | O | 현재 비밀번호 |
| new_pw | String | O | 새 비밀번호 |
| confirm_new_pw | String | O | 새 비밀번호 확인 |

#### 처리 로직

1. 새 비밀번호와 확인 비밀번호 일치 검증
2. 현재 비밀번호 BCrypt 검증
3. 새 비밀번호 BCrypt 암호화
4. DB 업데이트

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `{ "success": true, "message": "비밀번호가 성공적으로 변경되었습니다." }` |
| 불일치 | `200 OK` + `{ "success": false, "message": "새 비밀번호와 확인 비밀번호가 일치하지 않습니다." }` |
| 현재 비밀번호 오류 | `401 Unauthorized` + `{ "success": false, "message": "현재 비밀번호가 일치하지 않습니다." }` |

---

### 1.8 회원 삭제

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-AUTH-008 |
| API 엔드포인트 | `DELETE /api/members/{id}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Integer (PathVariable) | O | 회원 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `204 No Content` |

---

### 1.9 프로필 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-AUTH-009 |
| API 엔드포인트 | `GET /api/members/profile` |
| 접근 권한 | 인증된 사용자 |

- 세션의 userId를 기반으로 현재 로그인된 사용자 정보 반환
- 응답: Member 객체 (id, userId, name, phone, role, profileImg 등)

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + Member 객체 |
| 미존재 | `404 Not Found` |

---

### 1.10 회원 상세 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-AUTH-010 |
| API 엔드포인트 | `GET /api/members/member/{userId}` 또는 `POST /api/members/member` |
| 접근 권한 | 인증된 사용자 |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| userId | String | O | 조회할 회원 아이디 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + Member 객체 |
| 미존재 | `404 Not Found` |

---

## 2. 근로자 관리

### 2.1 근로자 등록

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-PER-001 |
| 화면 경로 | `/person/add` |
| API 엔드포인트 | `POST /api/persons/join` |
| 접근 권한 | ADMIN |

#### 입력 항목 (Multipart Form)

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| countryId | Long | O | 국가 ID |
| passportNo | String | O | 여권번호 |
| englishName | String | O | 영문 이름 |
| koreanNickname | String | O | 한국어 닉네임 |
| gender | String | O | 성별 (MALE/FEMALE) |
| birthDate | LocalDate | O | 생년월일 |
| phoneNumber | String | X | 연락처 |
| koreanAddress | String | X | 한국 주소 |
| bankName | String | X | 은행명 |
| accountNumber | String | X | 계좌번호 |
| profileImage | MultipartFile | O | 프로필 이미지 |

#### 처리 로직

1. Country ID로 국가 엔티티 조회
2. 국가별 여권번호 중복 체크
3. 이미지 파일 업로드 (UUID 파일명)
4. Person 엔티티 생성 및 저장

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `201 Created` + Person 객체 |
| 필수 항목 누락 | `400 Bad Request` + 오류 메시지 |
| 여권번호 중복 | `409 Conflict` + 오류 메시지 |
| 서버 오류 | `500 Internal Server Error` |

---

### 2.2 여권번호 중복 확인

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-PER-002 |
| API 엔드포인트 | `GET /api/persons/checkPassportNo` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| countryId | Long | O | 국가 ID |
| passportNo | String | O | 여권번호 |

#### 처리 로직

1. Country ID로 국가 엔티티 조회
2. 해당 국가와 여권번호 조합으로 Person 조회
3. 중복 여부 반환

#### 출력

| 상태 | 응답 |
|------|------|
| 사용 가능 | `200 OK` + `true` |
| 중복 또는 국가 미존재 | `200 OK` + `false` |

---

### 2.3 근로자 목록 조회 (페이징)

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-PER-003 |
| 화면 경로 | `/person/list` |
| API 엔드포인트 | `GET /api/persons` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| page | int | X | 페이지 번호 (기본값: 0) |
| size | int | X | 페이지 크기 (기본값: 10) |
| countryId | Long | X | 국가 필터 |
| gender | String | X | 성별 필터 (MALE/FEMALE) |
| keyword | String | X | 검색 키워드 |

#### 처리 로직

1. QueryDSL BooleanBuilder로 동적 조건 생성
2. 국가, 성별, 키워드 필터 적용
3. PageRequest로 페이징 처리
4. Country 정보 JOIN FETCH

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `Page<PersonListResponse>` (content, totalElements, totalPages, number) |

---

### 2.4 근로자 상세 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-PER-004 |
| API 엔드포인트 | `GET /api/persons/{id}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 근로자 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + Person 객체 (여권번호, 영문이름, 닉네임, 성별, 생년월일, 국가, 연락처, 주소, 계좌정보 등) |
| 미존재 | `404 Not Found` |

---

### 2.5 근로자 수정

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-PER-005 |
| API 엔드포인트 | `PUT /api/persons/{id}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 근로자 ID |
| countryId | Long | O | 국가 ID |
| oldImgPath | String | O | 기존 이미지 경로 |
| profileImage | MultipartFile | O | 새 프로필 이미지 |
| (기타) | Person 필드 | X | 수정 대상 항목 (FN-PER-001 입력 항목 참조) |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + 수정된 Person 객체 |
| 유효하지 않은 ID/국가 | `400 Bad Request` |

---

### 2.6 근로자 삭제

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-PER-006 |
| API 엔드포인트 | `DELETE /api/persons/{id}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 근로자 ID |

#### 처리 로직

1. 연관된 스케줄 확인
2. 프로필 이미지 파일 삭제
3. Person 엔티티 삭제

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `204 No Content` |

---

## 3. 고객사 관리

### 3.1 고객사 목록 조회 (페이지)

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CLT-001 |
| 화면 경로 | `/client/list` |
| API 엔드포인트 | `GET /client/list` (View) / `GET /client/getClientList` (API) |
| 접근 권한 | ADMIN |

#### 입력 항목 (API)

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| search | String | X | 검색 키워드 (고객사명) |
| status | String | X | 결제 상태 필터 (paid/unpaid) |
| startDate | String | X | 시작 날짜 |
| endDate | String | X | 종료 날짜 |

#### 처리 로직

1. 고객사 정보 조회
2. Native SQL로 이용 횟수, 총비용, 미결제 금액 집계
3. 작업 주소 목록 포함

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 (View) | Thymeleaf `client/list.html` 렌더링 (model: clients) |
| 성공 (API) | `200 OK` + `List<ClientListResponse>` (clientName, phoneNumber, details, usageCount, totalCost, unpaidAmount, workAddresses) |

---

### 3.2 고객사 등록

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CLT-002 |
| 화면 경로 | `/client/add` |
| API 엔드포인트 | `POST /client/add` (Form Submit) |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| clientName | String | O | 고객사명 |
| phoneNumber | String | O | 연락처 |
| details | String | X | 상세 설명 |
| workAddresses | List<String> | O | 작업 주소 목록 |

#### 처리 로직

1. 고객사명 + 연락처 조합 중복 체크
2. 연락처에서 하이픈 제거
3. Client 엔티티 생성
4. WorkAddress 엔티티 생성 및 연관 설정

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | 302 Redirect → `/client/list` + 성공 메시지 |
| 중복 | 302 Redirect → `/client/add` + 오류 메시지 |
| 유효성 실패 | 302 Redirect → `/client/add` + 오류 메시지 |

---

### 3.3 고객사 수정 페이지

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CLT-003 |
| 화면 경로 | `/client/edit/{id}` |
| API 엔드포인트 | `GET /client/edit/{id}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 고객사 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | Thymeleaf `client/clientEdit.html` 렌더링 (model: client) |
| 미존재 | `IllegalArgumentException` 발생 |

---

### 3.4 고객사 삭제

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CLT-004 |
| API 엔드포인트 | `POST /client/delete/{id}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 고객사 ID |

#### 처리 로직

1. 연관된 스케줄 확인
2. WorkAddress 연쇄 삭제
3. Client 엔티티 삭제

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | 302 Redirect → `/client/list` + 성공 메시지 |

---

### 3.5 고객사명+연락처 중복 확인

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CLT-005 |
| API 엔드포인트 | `GET /client/api/check-combination` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| name | String | O | 고객사명 |
| phone | String | O | 연락처 |
| id | Long | X | 수정 시 본인 제외를 위한 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 중복 | `200 OK` + `true` |
| 사용 가능 | `200 OK` + `false` |

---

### 3.6 고객사 상세 조회 (API)

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CLT-006 |
| API 엔드포인트 | `GET /client/api/detail/{id}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 고객사 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + Client 객체 (clientName, phoneNumber, details, workAddresses, createdAt) |
| 미존재 | `200 OK` + `null` |

---

### 3.7 고객사 스케줄 이력 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CLT-007 |
| API 엔드포인트 | `GET /client/{clientId}/details` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| clientId | Long (PathVariable) | O | 고객사 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<ScheduleDetailResponse>` (scheduleDate, startTime, endTime, workAddress, workType, personCount, totalCost, paymentStatus) |

---

### 3.8 고객사 스케줄 수정

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CLT-008 |
| API 엔드포인트 | `PUT /client/schedule/{scheduleId}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| scheduleId | Long (PathVariable) | O | 스케줄 ID |
| (body) | ScheduleUpdateDto | O | 총 금액, 입금 상태 등 수정 데이터 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + ScheduleDetailResponse |
| 미존재 | `404 Not Found` |

---

### 3.9 고객사 스케줄 삭제

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CLT-009 |
| API 엔드포인트 | `DELETE /client/schedule/{scheduleId}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| scheduleId | Long (PathVariable) | O | 스케줄 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `204 No Content` |
| 미존재 | `404 Not Found` |

---

## 4. 스케줄 관리

### 4.1 고객 검색 (스케줄 등록용)

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-001 |
| API 엔드포인트 | `GET /api/schedule/client/search` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| keyword | String | O | 고객명 또는 연락처 검색어 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<ClientResponseDto>` |

---

### 4.2 고객 주소 목록 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-002 |
| API 엔드포인트 | `GET /api/schedule/address/list` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| clientName | String | O | 고객사명 |
| clientPhone | String | O | 고객사 연락처 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<String>` (주소 목록) |
| 고객 미존재 | `404 Not Found` |

---

### 4.3 스케줄 등록

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-003 |
| 화면 경로 | `/schedule/register` |
| API 엔드포인트 | `POST /api/schedule/register` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| clientName | String | O | 고객사명 |
| clientPhone | String | O | 고객사 연락처 |
| workAddress | String | O | 작업 주소 |
| date | LocalDate | O | 근무 날짜 |
| startTime | String | X | 시작 시간 |
| endTime | String | X | 종료 시간 |
| workType | String | X | 작업 유형 |
| priceMale | Integer | X | 남성 일당 |
| priceFemale | Integer | X | 여성 일당 |
| personIds | List<Long> | X | 배정 근로자 ID 목록 |

#### 처리 로직

1. 필수 필드 유효성 검사 (날짜, 고객명, 작업 주소)
2. 고객 정보 조회 (clientName + clientPhone)
3. 근로자 가용성 확인 (시간 중복 체크)
4. Schedule 엔티티 생성
5. SchedulePerson 연관관계 설정
6. 총비용 계산 (남성 수 x 남성일당 + 여성 수 x 여성일당)

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `201 Created` + `{ "success": true, "message": "일정이 성공적으로 등록되었습니다." }` |
| 유효성 실패 | `400 Bad Request` + `{ "success": false, "message": "..." }` |
| 서버 오류 | `500 Internal Server Error` |

---

### 4.4 스케줄 상세 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-004 |
| API 엔드포인트 | `GET /api/schedule/{scheduleId}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| scheduleId | Long (PathVariable) | O | 스케줄 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + ScheduleResponseDto (scheduleDate, startTime, endTime, client, workAddress, workType, priceMale, priceFemale, paymentStatus, persons, totalCost) |
| 유효하지 않은 ID | `400 Bad Request` |
| 미존재 | `404 Not Found` |

---

### 4.5 스케줄 수정

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-005 |
| API 엔드포인트 | `PUT /api/schedule/{scheduleId}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| scheduleId | Long (PathVariable) | O | 스케줄 ID |
| (body) | ScheduleRegisterDto | O | 수정 데이터 (FN-SCH-003 입력 항목 참조) |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `{ "success": true, "message": "일정이 성공적으로 수정되었습니다." }` |
| 유효성 실패 | `400 Bad Request` + `{ "success": false, "message": "..." }` |
| 서버 오류 | `500 Internal Server Error` |

---

### 4.6 스케줄 삭제

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-006 |
| API 엔드포인트 | `DELETE /api/schedule/{scheduleId}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| scheduleId | Long (PathVariable) | O | 스케줄 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `204 No Content` |
| 유효하지 않은 ID | `400 Bad Request` |
| 미존재 | `404 Not Found` |

---

### 4.7 스케줄 목록 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-007 |
| API 엔드포인트 | `GET /api/schedule/list` |
| 접근 권한 | ADMIN |

- 전체 일정 목록을 조회하여 일정관리 페이지에 표시
- 응답: `List<ScheduleResponseDto>`

---

### 4.8 결제 상태 변경

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-008 |
| API 엔드포인트 | `PUT /api/schedule/{scheduleId}/payment` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| scheduleId | Long (PathVariable) | O | 스케줄 ID |
| status | String (body) | O | 결제 상태 ("paid" / "unpaid") |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + 수정된 ScheduleResponseDto |
| 유효하지 않은 상태 | `400 Bad Request` |

---

### 4.9 주간 일정 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-009 |
| API 엔드포인트 | `GET /api/schedule/weekly` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| start | LocalDate | O | 시작 날짜 (ISO 형식) |
| end | LocalDate | O | 종료 날짜 (ISO 형식) |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<ScheduleResponseDto>` |

---

### 4.10 일별 일정 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-010 |
| API 엔드포인트 | `GET /api/schedule/daily` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| date | LocalDate | O | 조회 날짜 (ISO 형식) |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<ScheduleResponseDto>` |

---

### 4.11 월별 일정 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-011 |
| API 엔드포인트 | `GET /api/schedule/monthly` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| year | int | O | 조회 연도 |
| month | int | O | 조회 월 (1~12) |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<ScheduleResponseDto>` |
| 유효하지 않은 입력 | `400 Bad Request` |

---

### 4.12 오늘의 작업자 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-012 |
| API 엔드포인트 | `GET /api/schedule/todays-workers` |
| 접근 권한 | ADMIN |

- 오늘 날짜의 스케줄에 배정된 작업자 목록 반환
- 응답: `List<ScheduleWorkerDTO>`

---

### 4.13 가용 근로자 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-013 |
| API 엔드포인트 | `GET /api/schedule/available-workers` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| date | LocalDate | O | 근무 날짜 (ISO 형식) |
| startTime | String | O | 시작 시간 |
| endTime | String | O | 종료 시간 |

#### 처리 로직

1. 해당 날짜에 스케줄이 있는 근로자 조회
2. 시간 범위 중복 체크
3. 중복되지 않는 근로자만 반환

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<WorkerAvailabilityDTO>` |

---

### 4.14 전체 작업자 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-014 |
| API 엔드포인트 | `GET /api/schedule/worker/all` |
| 접근 권한 | ADMIN |

- 전체 작업자 목록 조회 (스케줄 등록 시 초기 로드용)
- 응답: `List<WorkerResponseDto>`

---

### 4.15 작업자 검색

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-015 |
| API 엔드포인트 | `GET /api/schedule/worker/search` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| keyword | String | O | 작업자 검색 키워드 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<WorkerResponseDto>` |

---

### 4.16 작업자 상세 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-SCH-016 |
| API 엔드포인트 | `GET /api/schedule/worker/{workerId}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| workerId | Long (PathVariable) | O | 작업자 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + WorkerResponseDto |
| 미존재 | `404 Not Found` |

---

## 5. 출근/급여 관리

### 5.1 출근 현황 요약 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-ATT-001 |
| 화면 경로 | `/attendance/list` |
| API 엔드포인트 | `GET /api/attendance/summary` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| startDate | LocalDate | O | 시작 날짜 (ISO 형식) |
| endDate | LocalDate | O | 종료 날짜 (ISO 형식) |

#### 처리 로직

1. 기간 내 스케줄-근로자 매핑 조회
2. 근로자별 출근 일수 집계
3. 근무 시간 계산 (종료시간 - 시작시간)
4. 급여 계산 (성별 x 일당)

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<AttendanceSummaryDTO>` (personId, koreanNickname, gender, workDays, totalHours, totalSalary) |

---

### 5.2 근로자별 상세 출근 기록

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-ATT-002 |
| API 엔드포인트 | `GET /api/attendance/details/{personId}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| personId | Long (PathVariable) | O | 근로자 ID |
| startDate | LocalDate | O | 시작 날짜 (ISO 형식) |
| endDate | LocalDate | O | 종료 날짜 (ISO 형식) |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<AttendanceDetailDTO>` (scheduleDate, clientName, workAddress, startTime, endTime, workHours, dailySalary) |

---

## 6. 대시보드

### 6.1 대시보드 통계 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-DSH-001 |
| 화면 경로 | `/dashboard` |
| API 엔드포인트 | `GET /api/dashboard/stats` |
| 접근 권한 | ADMIN |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + DashboardStatsDTO |

#### 응답 데이터 구성

| 데이터 항목 | 설명 |
|------------|------|
| totalPersons | 전체 근로자 수 |
| totalClients | 전체 고객사 수 |
| todaySchedules | 오늘 스케줄 수 |
| unpaidAmount | 미결제 총 금액 |
| weeklySchedules | 주간 일정 수 추이 |
| recentActivities | 최근 활동 내역 |

---

## 7. 알림 관리

### 7.1 알림 목록 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-NTF-001 |
| API 엔드포인트 | `GET /api/notifications` |
| 접근 권한 | 인증된 사용자 |

- 현재 로그인한 사용자의 알림 목록 반환 (AuthenticationPrincipal 기반)
- 응답: `List<NotificationDTO>` (id, title, message, read, createdAt)

---

### 7.2 읽지 않은 알림 개수 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-NTF-002 |
| API 엔드포인트 | `GET /api/notifications/unread-count` |
| 접근 권한 | 인증된 사용자 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `{ "count": 5 }` |

---

### 7.3 알림 읽음 처리

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-NTF-003 |
| API 엔드포인트 | `POST /api/notifications/{id}/read` |
| 접근 권한 | 인증된 사용자 |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 알림 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` |

---

### 7.4 모든 알림 읽음 처리

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-NTF-004 |
| API 엔드포인트 | `POST /api/notifications/read-all` |
| 접근 권한 | 인증된 사용자 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` |

---

## 8. 저장된 필터

### 8.1 필터 저장

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-FLT-001 |
| API 엔드포인트 | `POST /api/filters` |
| 접근 권한 | 인증된 사용자 |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| filterName | String | O | 필터 이름 |
| filterType | String | O | 필터 유형 (PERSON, CLIENT, SCHEDULE, ATTENDANCE) |
| filterJson | String | O | JSON 형식의 필터 데이터 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + SavedFilterDTO |

---

### 8.2 저장된 필터 목록 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-FLT-002 |
| API 엔드포인트 | `GET /api/filters` |
| 접근 권한 | 인증된 사용자 |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| filterType | String | X | 필터 유형 필터 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<SavedFilterDTO>` (id, filterName, filterType, filterJson) |

---

### 8.3 필터 상세 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-FLT-003 |
| API 엔드포인트 | `GET /api/filters/{id}` |
| 접근 권한 | 인증된 사용자 |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 필터 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + SavedFilterDTO |

---

### 8.4 필터 삭제

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-FLT-004 |
| API 엔드포인트 | `DELETE /api/filters/{id}` |
| 접근 권한 | 인증된 사용자 |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 필터 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` |

---

## 9. 국가 관리

### 9.1 국가 목록 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CTR-001 |
| API 엔드포인트 | `GET /api/countries` |
| 접근 권한 | ADMIN |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + `List<Country>` (id, country, name) |

---

### 9.2 국가 상세 조회

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CTR-002 |
| API 엔드포인트 | `GET /api/countries/{id}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 국가 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + Country 객체 |
| 미존재 | `404 Not Found` |

---

### 9.3 국가 등록

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CTR-003 |
| API 엔드포인트 | `POST /api/countries` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| country | String | O | 국가 코드 (예: "vietnam") |
| name | String | O | 표시 이름 (예: "베트남 (Vietnam)") |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `201 Created` + Country 객체 |

---

### 9.4 국가 수정

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CTR-004 |
| API 엔드포인트 | `PUT /api/countries/{id}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 국가 ID |
| country | String | O | 수정할 국가 코드 |
| name | String | O | 수정할 표시 이름 |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `200 OK` + 수정된 Country 객체 |
| 미존재 | `404 Not Found` |

---

### 9.5 국가 삭제

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-CTR-005 |
| API 엔드포인트 | `DELETE /api/countries/{id}` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| id | Long (PathVariable) | O | 국가 ID |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | `204 No Content` |
| 미존재 | `404 Not Found` |

---

## 10. Excel 내보내기

### 10.1 스케줄 Excel 내보내기

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-EXL-001 |
| API 엔드포인트 | `GET /api/export/schedules` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| startDate | LocalDate | O | 시작 날짜 (ISO 형식) |
| endDate | LocalDate | O | 종료 날짜 (ISO 형식) |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` / 파일명: `스케줄_{startDate}_{endDate}.xlsx` |

---

### 10.2 출근부 Excel 내보내기

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-EXL-002 |
| API 엔드포인트 | `GET /api/export/attendance` |
| 접근 권한 | ADMIN |

#### 입력 항목

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| startDate | LocalDate | O | 시작 날짜 (ISO 형식) |
| endDate | LocalDate | O | 종료 날짜 (ISO 형식) |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` / 파일명: `출근부_{startDate}_{endDate}.xlsx` |

---

### 10.3 고객 목록 Excel 내보내기

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-EXL-003 |
| API 엔드포인트 | `GET /api/export/clients` |
| 접근 권한 | ADMIN |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` / 파일명: `고객목록_{date}.xlsx` |

---

### 10.4 인력 목록 Excel 내보내기

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-EXL-004 |
| API 엔드포인트 | `GET /api/export/persons` |
| 접근 권한 | ADMIN |

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` / 파일명: `인력목록_{date}.xlsx` |

---

## 11. 마이페이지

### 11.1 마이페이지 화면

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-MY-001 |
| 화면 경로 | `/mypage/mypage` |
| 접근 권한 | 인증된 사용자 |

#### 처리 로직

1. Spring Security Authentication에서 현재 로그인된 사용자 ID 추출
2. MemberService에서 사용자 정보 조회
3. Thymeleaf 뷰 템플릿으로 데이터 전달

#### 출력

| 상태 | 응답 |
|------|------|
| 성공 | Thymeleaf `mypage/mypage.html` 렌더링 (model: member) |

---

## 12. 테마 설정

### 12.1 테마 관리 (클라이언트 사이드)

| 항목 | 내용 |
|------|------|
| 기능 ID | FN-THM-001 |
| 저장 위치 | LocalStorage |
| 저장 키 | selectedTheme, darkMode |

#### 지원 테마

| 테마 | 색상 코드 |
|------|----------|
| green | #4CAF50 |
| blue | #2196F3 |
| purple | #9C27B0 |
| orange | #FF9800 |
| pink | #E91E63 |
| teal | #009688 |
| indigo | #3F51B5 |
| red | #F44336 |
| cyan | #00BCD4 |
| amber | #FFC107 |

#### 다크 모드

다크 모드 활성화 시 자동으로 배경, 텍스트, 테두리 색상이 어두운 톤으로 변경됩니다.

---

## 부록 A: 화면 경로 매핑

| 화면 | 경로 | 접근 권한 | 뷰 템플릿 |
|------|------|----------|----------|
| 루트 | `/` | Public | redirect → login |
| 로그인 | `/login` | Public | login.html |
| 회원가입 | `/signup` | Public | signup.html |
| 대시보드 | `/dashboard` | ADMIN | dashboard.html |
| 근로자 등록 | `/person/add` | ADMIN | person/add.html |
| 근로자 등록 (v2) | `/person/add2` | ADMIN | person/add2.html |
| 근로자 목록 | `/person/list` | ADMIN | person/list.html |
| 고객사 목록 | `/client/list` | ADMIN | client/list.html |
| 고객사 등록 | `/client/add` | ADMIN | client/add.html |
| 고객사 수정 | `/client/edit/{id}` | ADMIN | client/clientEdit.html |
| 스케줄 등록 (이전) | `/schedule/scheduleRegister` | ADMIN | schedule/schedule_register.html |
| 스케줄 등록 | `/schedule/register` | ADMIN | schedule/register.html |
| 출근 현황 | `/attendance/list` | ADMIN | attendance/list.html |
| 마이페이지 | `/mypage/mypage` | 인증된 사용자 | mypage/mypage.html |
| 범용 뷰 | `/view/{viewPage}` | - | view/{viewPage}.html |

---

## 부록 B: API 엔드포인트 요약

### 인증/회원 (`/api/members`)

| 메서드 | 경로 | 설명 | 기능 ID |
|--------|------|------|---------|
| POST | `/api/members/join` | 회원가입 | FN-AUTH-001 |
| POST | `/api/members/update` | 회원 수정 | FN-AUTH-006 |
| GET | `/api/members` | 전체 회원 조회 | - |
| GET | `/api/members/member/{userId}` | 회원 상세 (GET) | FN-AUTH-010 |
| POST | `/api/members/member` | 회원 상세 (POST) | FN-AUTH-010 |
| GET | `/api/members/checkId` | 아이디 중복 확인 | FN-AUTH-004 |
| DELETE | `/api/members/{id}` | 회원 삭제 | FN-AUTH-008 |
| GET | `/api/members/profile` | 프로필 조회 | FN-AUTH-009 |
| POST | `/api/members/change-password` | 비밀번호 변경 | FN-AUTH-007 |
| POST | `/api/members/find-password` | 비밀번호 찾기 | FN-AUTH-005 |

### 근로자 (`/api/persons`)

| 메서드 | 경로 | 설명 | 기능 ID |
|--------|------|------|---------|
| POST | `/api/persons/join` | 근로자 등록 | FN-PER-001 |
| GET | `/api/persons/checkPassportNo` | 여권번호 중복 확인 | FN-PER-002 |
| GET | `/api/persons` | 근로자 목록 (페이징) | FN-PER-003 |
| GET | `/api/persons/{id}` | 근로자 상세 조회 | FN-PER-004 |
| PUT | `/api/persons/{id}` | 근로자 수정 | FN-PER-005 |
| DELETE | `/api/persons/{id}` | 근로자 삭제 | FN-PER-006 |

### 고객사 (`/client`)

| 메서드 | 경로 | 설명 | 기능 ID |
|--------|------|------|---------|
| GET | `/client/list` | 고객사 목록 (View) | FN-CLT-001 |
| GET | `/client/getClientList` | 고객사 목록 (API) | FN-CLT-001 |
| GET | `/client/add` | 고객사 등록 폼 | FN-CLT-002 |
| POST | `/client/add` | 고객사 등록 처리 | FN-CLT-002 |
| GET | `/client/edit/{id}` | 고객사 수정 폼 | FN-CLT-003 |
| POST | `/client/delete/{id}` | 고객사 삭제 | FN-CLT-004 |
| GET | `/client/api/check-combination` | 중복 확인 | FN-CLT-005 |
| GET | `/client/api/detail/{id}` | 고객사 상세 (API) | FN-CLT-006 |
| GET | `/client/{clientId}/details` | 스케줄 이력 조회 | FN-CLT-007 |
| PUT | `/client/schedule/{scheduleId}` | 스케줄 수정 | FN-CLT-008 |
| DELETE | `/client/schedule/{scheduleId}` | 스케줄 삭제 | FN-CLT-009 |

### 스케줄 (`/api/schedule`)

| 메서드 | 경로 | 설명 | 기능 ID |
|--------|------|------|---------|
| GET | `/api/schedule/client/search` | 고객 검색 | FN-SCH-001 |
| GET | `/api/schedule/address/list` | 주소 목록 | FN-SCH-002 |
| POST | `/api/schedule/register` | 스케줄 등록 | FN-SCH-003 |
| GET | `/api/schedule/{scheduleId}` | 스케줄 상세 | FN-SCH-004 |
| PUT | `/api/schedule/{scheduleId}` | 스케줄 수정 | FN-SCH-005 |
| DELETE | `/api/schedule/{scheduleId}` | 스케줄 삭제 | FN-SCH-006 |
| GET | `/api/schedule/list` | 전체 목록 | FN-SCH-007 |
| PUT | `/api/schedule/{scheduleId}/payment` | 결제 상태 변경 | FN-SCH-008 |
| GET | `/api/schedule/weekly` | 주간 일정 | FN-SCH-009 |
| GET | `/api/schedule/daily` | 일별 일정 | FN-SCH-010 |
| GET | `/api/schedule/monthly` | 월별 일정 | FN-SCH-011 |
| GET | `/api/schedule/todays-workers` | 오늘의 작업자 | FN-SCH-012 |
| GET | `/api/schedule/available-workers` | 가용 근로자 | FN-SCH-013 |
| GET | `/api/schedule/worker/all` | 전체 작업자 | FN-SCH-014 |
| GET | `/api/schedule/worker/search` | 작업자 검색 | FN-SCH-015 |
| GET | `/api/schedule/worker/{workerId}` | 작업자 상세 | FN-SCH-016 |

### 출근/급여 (`/api/attendance`)

| 메서드 | 경로 | 설명 | 기능 ID |
|--------|------|------|---------|
| GET | `/api/attendance/summary` | 출근 현황 요약 | FN-ATT-001 |
| GET | `/api/attendance/details/{personId}` | 근로자별 상세 기록 | FN-ATT-002 |

### 대시보드 (`/api/dashboard`)

| 메서드 | 경로 | 설명 | 기능 ID |
|--------|------|------|---------|
| GET | `/api/dashboard/stats` | 대시보드 통계 | FN-DSH-001 |

### 알림 (`/api/notifications`)

| 메서드 | 경로 | 설명 | 기능 ID |
|--------|------|------|---------|
| GET | `/api/notifications` | 알림 목록 | FN-NTF-001 |
| GET | `/api/notifications/unread-count` | 읽지 않은 수 | FN-NTF-002 |
| POST | `/api/notifications/{id}/read` | 읽음 처리 | FN-NTF-003 |
| POST | `/api/notifications/read-all` | 전체 읽음 | FN-NTF-004 |

### 저장된 필터 (`/api/filters`)

| 메서드 | 경로 | 설명 | 기능 ID |
|--------|------|------|---------|
| POST | `/api/filters` | 필터 저장 | FN-FLT-001 |
| GET | `/api/filters` | 필터 목록 | FN-FLT-002 |
| GET | `/api/filters/{id}` | 필터 상세 | FN-FLT-003 |
| DELETE | `/api/filters/{id}` | 필터 삭제 | FN-FLT-004 |

### 국가 (`/api/countries`)

| 메서드 | 경로 | 설명 | 기능 ID |
|--------|------|------|---------|
| GET | `/api/countries` | 국가 목록 | FN-CTR-001 |
| GET | `/api/countries/{id}` | 국가 상세 | FN-CTR-002 |
| POST | `/api/countries` | 국가 등록 | FN-CTR-003 |
| PUT | `/api/countries/{id}` | 국가 수정 | FN-CTR-004 |
| DELETE | `/api/countries/{id}` | 국가 삭제 | FN-CTR-005 |

### Excel 내보내기 (`/api/export`)

| 메서드 | 경로 | 설명 | 기능 ID |
|--------|------|------|---------|
| GET | `/api/export/schedules` | 스케줄 Excel | FN-EXL-001 |
| GET | `/api/export/attendance` | 출근부 Excel | FN-EXL-002 |
| GET | `/api/export/clients` | 고객 목록 Excel | FN-EXL-003 |
| GET | `/api/export/persons` | 인력 목록 Excel | FN-EXL-004 |

---

## 부록 C: 역할 및 접근 권한

| 역할 | 설명 | 접근 가능 기능 |
|------|------|--------------|
| PUBLIC | 비로그인 사용자 | 로그인, 회원가입, 비밀번호 찾기 |
| USER | 일반 사용자 | 마이페이지, 프로필 수정, 비밀번호 변경, 알림, 필터 |
| ADMIN | 관리자 | 대시보드, 근로자 관리, 고객사 관리, 스케줄 관리, 출근/급여 관리, 국가 관리, Excel 내보내기 + USER 기능 전체 |

---

## 부록 D: 에러 코드

| HTTP 코드 | 상황 | 설명 |
|----------|------|------|
| 200 | 성공 | 요청 처리 완료 |
| 201 | 생성 | 리소스 생성 완료 (회원가입, 등록 등) |
| 204 | 삭제 | 리소스 삭제 완료 (응답 본문 없음) |
| 400 | 잘못된 요청 | 입력값 검증 실패, 비즈니스 규칙 위반 |
| 401 | 인증 실패 | 비밀번호 불일치, 인증 정보 오류 |
| 403 | 권한 없음 | 접근 권한 부족 (Spring Security) |
| 404 | 미존재 | 요청한 리소스를 찾을 수 없음 |
| 409 | 충돌 | 중복 데이터 (아이디, 여권번호 등) |
| 500 | 서버 오류 | 내부 서버 오류, 메일 발송 실패 등 |

---

## 문서 이력

| 버전 | 변경일 | 변경자 | 변경 내용 |
|------|--------|--------|----------|
| 1.0 | 2026-02-04 | 박제연 | 최초 작성 |
| 1.1 | 2026-02-06 | 박제연 | 알림, 저장된 필터, 대시보드, Excel 내보내기, 테마 기능 추가 |
| 1.2 | 2026-02-09 | 박제연 | DOT-Project 형식으로 전면 리팩터링 - FN-xxx-NNN 기능 ID 체계, 입출력 테이블, 처리 로직 번호 단계, 부록(화면 매핑/API 요약/역할/에러코드) 추가, 컨트롤러 코드 기반 엔드포인트 전수 검증 |

---

## 관련 문서

| 문서 | 설명 |
|------|------|
| [REQUIREMENTS.md](./REQUIREMENTS.md) | 요구사항 정의서 |
| [API_SPECIFICATION.md](./API_SPECIFICATION.md) | API 명세서 |
| [TECH_STACK.md](./TECH_STACK.md) | 기술 스택 |
| [USE_CASES.md](./USE_CASES.md) | 유스케이스 명세서 |
| [USE_CASE_DIAGRAM.md](./USE_CASE_DIAGRAM.md) | 유스케이스 다이어그램 |
| [SCREEN_DESIGN.md](./SCREEN_DESIGN.md) | 화면 설계서 |
| [TEST_CASES.md](./TEST_CASES.md) | 테스트 케이스 |
| [INTEGRATION_TEST_CASES.md](./INTEGRATION_TEST_CASES.md) | 통합 테스트 케이스 |
| [PERFORMANCE_TEST_REPORT.md](./PERFORMANCE_TEST_REPORT.md) | 성능 테스트 보고서 |

---

*최종 업데이트: 2026-02-09*
