# ShinanEco API 명세서

## 문서 정보

| 항목 | 내용 |
|------|------|
| 프로젝트명 | ShinanEco (스마트 인력 관리 시스템) |
| 문서 버전 | 1.2 |
| 작성일 | 2026-02-09 |

---

## 1. API 개요

### 1.1 서버 구성

| 서버 | URL | 설명 |
|------|-----|------|
| Spring Boot | http://localhost:8083 | 메인 웹 서버 |
| MySQL | localhost:3306 | 데이터베이스 (shinan_eco_db) |

### 1.2 인증 방식

- **Spring Security**: Form Login 기반 세션 인증
- **비밀번호 암호화**: BCrypt (강도: 10)
- **CSRF**: API 요청 비활성화

### 1.3 공통 응답 형식

**성공 응답:**
```json
{
  "success": true,
  "message": "처리가 완료되었습니다.",
  "data": { ... }
}
```

**에러 응답:**
```json
{
  "success": false,
  "message": "오류 메시지",
  "error": "ERROR_CODE"
}
```

---

## 2. 회원 API (Member)

### 2.1 회원가입

```
POST /api/members/join
```

**요청**
```json
{
  "userId": "test@test.com",
  "password": "Test1234!",
  "name": "테스트사용자",
  "phoneNumber": "01012345678"
}
```

**응답**
```json
{
  "success": true,
  "message": "회원가입이 완료되었습니다."
}
```

**비즈니스 로직:**
1. 이메일 형식 검증
2. 중복 아이디 확인
3. 비밀번호 BCrypt 암호화
4. 기본 역할 USER로 설정

---

### 2.2 로그인

```
POST /login
```

**요청 (Form Data)**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| username | String | O | 사용자 아이디 (이메일) |
| password | String | O | 비밀번호 |

**응답:**
- 성공 (ADMIN): `/dashboard`로 리다이렉트
- 성공 (USER): `/mypage/mypage`로 리다이렉트
- 실패: `/login?error`로 리다이렉트

---

### 2.3 로그아웃

```
POST /logout
```

**응답:** `/login`으로 리다이렉트

---

### 2.4 비밀번호 찾기

```
POST /api/members/find-password
```

**요청**
```json
{
  "email": "admin@test.com"
}
```

**응답**
```json
{
  "success": true,
  "message": "임시 비밀번호가 이메일로 발송되었습니다."
}
```

**비즈니스 로직:**
1. 이메일로 회원 조회
2. 8자리 랜덤 임시 비밀번호 생성
3. BCrypt 암호화 후 DB 저장
4. Gmail SMTP로 발송

---

### 2.5 프로필 수정

```
PUT /api/members/update
```

**요청 (Multipart Form)**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| name | String | X | 변경할 이름 |
| phoneNumber | String | X | 변경할 연락처 |
| profileImg | MultipartFile | X | 프로필 이미지 |

**응답**
```json
{
  "success": true,
  "message": "프로필이 수정되었습니다."
}
```

---

### 2.6 비밀번호 변경

```
PUT /api/members/change-password
```

**요청**
```json
{
  "currentPassword": "현재비밀번호",
  "newPassword": "새비밀번호"
}
```

**응답**
```json
{
  "success": true,
  "message": "비밀번호가 변경되었습니다."
}
```

---

## 3. 근로자 API (Person)

### 3.1 근로자 목록 조회

```
GET /api/persons
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| page | int | X | 페이지 번호 (기본값: 0) |
| size | int | X | 페이지 크기 (기본값: 10) |
| countryId | Long | X | 국가 필터 |
| gender | String | X | 성별 필터 (MALE/FEMALE) |
| keyword | String | X | 검색 키워드 |

**응답**
```json
{
  "content": [
    {
      "id": 1,
      "passportNo": "VN12345678",
      "englishName": "NGUYEN VAN A",
      "koreanNickname": "응우옌",
      "gender": "MALE",
      "country": { "id": 1, "name": "베트남" },
      "phoneNumber": "01012345678",
      "profileImg": "/uploads/abc123.jpg"
    }
  ],
  "totalElements": 100,
  "totalPages": 10,
  "number": 0
}
```

---

### 3.2 근로자 상세 조회

```
GET /api/persons/{id}
```

**경로 변수**

| 변수 | 타입 | 설명 |
|------|------|------|
| id | Long | 근로자 ID |

**응답**
```json
{
  "id": 1,
  "passportNo": "VN12345678",
  "englishName": "NGUYEN VAN A",
  "koreanNickname": "응우옌",
  "gender": "MALE",
  "birthDate": "1995-05-15",
  "country": { "id": 1, "name": "베트남" },
  "phoneNumber": "01012345678",
  "koreanAddress": "서울시 금천구 가산동 123",
  "bankName": "우리은행",
  "accountNumber": "1234-5678-9012",
  "profileImg": "/uploads/abc123.jpg",
  "createdAt": "2026-01-15T10:30:00"
}
```

---

### 3.3 근로자 등록

```
POST /api/persons
```

**요청 (Multipart Form)**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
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
| profileImg | MultipartFile | X | 프로필 이미지 |

**응답**
```json
{
  "success": true,
  "message": "근로자가 등록되었습니다.",
  "data": { "id": 1 }
}
```

---

### 3.4 근로자 수정

```
PUT /api/persons/{id}
```

**경로 변수:** id (Long) - 근로자 ID

**요청:** 3.3과 동일 (모든 필드 선택적)

**응답**
```json
{
  "success": true,
  "message": "근로자 정보가 수정되었습니다."
}
```

---

### 3.5 근로자 삭제

```
DELETE /api/persons/{id}
```

**응답**
```json
{
  "success": true,
  "message": "근로자가 삭제되었습니다."
}
```

---

### 3.6 여권번호 중복 확인

```
GET /api/persons/check-passport
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| countryId | Long | O | 국가 ID |
| passportNo | String | O | 여권번호 |

**응답**
```json
{
  "available": true
}
```

---

### 3.7 국가 목록 조회

```
GET /api/countries
```

**응답**
```json
[
  {"id": 1, "name": "베트남"},
  {"id": 2, "name": "필리핀"},
  {"id": 3, "name": "인도네시아"},
  {"id": 4, "name": "캄보디아"},
  {"id": 5, "name": "네팔"}
]
```

---

## 4. 고객사 API (Client)

### 4.1 고객사 목록 조회

```
GET /api/clients
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| keyword | String | X | 검색 키워드 (고객사명, 연락처) |

**응답**
```json
[
  {
    "id": 1,
    "clientName": "신안농장",
    "phoneNumber": "01012345678",
    "details": "양파 수확 전문",
    "usageCount": 15,
    "totalCost": 2250000,
    "unpaidAmount": 450000,
    "workAddresses": [
      {"id": 1, "address": "전남 신안군 압해읍 123"},
      {"id": 2, "address": "전남 신안군 자은면 456"}
    ]
  }
]
```

---

### 4.2 고객사 상세 조회

```
GET /api/clients/{id}
```

**응답**
```json
{
  "id": 1,
  "clientName": "신안농장",
  "phoneNumber": "01012345678",
  "details": "양파 수확 전문",
  "workAddresses": [
    {"id": 1, "address": "전남 신안군 압해읍 123"}
  ],
  "createdAt": "2026-01-10T09:00:00"
}
```

---

### 4.3 고객사 등록

```
POST /api/clients
```

**요청**
```json
{
  "clientName": "신안농장",
  "phoneNumber": "01012345678",
  "details": "양파 수확 전문",
  "workAddresses": [
    "전남 신안군 압해읍 123",
    "전남 신안군 자은면 456"
  ]
}
```

**응답**
```json
{
  "success": true,
  "message": "고객사가 등록되었습니다.",
  "data": { "id": 1 }
}
```

---

### 4.4 고객사 수정

```
PUT /api/clients/{id}
```

**요청:** 4.3과 동일 (모든 필드 선택적)

**응답**
```json
{
  "success": true,
  "message": "고객사 정보가 수정되었습니다."
}
```

---

### 4.5 고객사 삭제

```
DELETE /api/clients/{id}
```

**응답**
```json
{
  "success": true,
  "message": "고객사가 삭제되었습니다."
}
```

---

### 4.6 고객사 스케줄 이력 조회

```
GET /api/clients/{id}/schedules
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| startDate | LocalDate | X | 시작 날짜 |
| endDate | LocalDate | X | 종료 날짜 |

**응답**
```json
[
  {
    "id": 1,
    "scheduleDate": "2026-02-01",
    "startTime": "08:00",
    "endTime": "17:00",
    "workAddress": "전남 신안군 압해읍 123",
    "workType": "양파 수확",
    "personCount": 5,
    "totalCost": 700000,
    "paymentStatus": "PAID"
  }
]
```

---

## 5. 스케줄 API (Schedule)

### 5.1 스케줄 목록 조회

```
GET /api/schedules
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| startDate | LocalDate | X | 시작 날짜 |
| endDate | LocalDate | X | 종료 날짜 |
| clientId | Long | X | 고객사 필터 |
| paymentStatus | String | X | 결제 상태 필터 (PAID/UNPAID) |

**응답**
```json
{
  "content": [
    {
      "id": 1,
      "scheduleDate": "2026-02-01",
      "startTime": "08:00",
      "endTime": "17:00",
      "client": { "id": 1, "clientName": "신안농장" },
      "workAddress": "전남 신안군 압해읍 123",
      "workType": "양파 수확",
      "priceMale": 150000,
      "priceFemale": 130000,
      "personCount": 5,
      "totalCost": 700000,
      "paymentStatus": "UNPAID"
    }
  ],
  "totalElements": 50
}
```

---

### 5.2 스케줄 상세 조회

```
GET /api/schedules/{id}
```

**응답**
```json
{
  "id": 1,
  "scheduleDate": "2026-02-01",
  "startTime": "08:00",
  "endTime": "17:00",
  "client": {
    "id": 1,
    "clientName": "신안농장",
    "phoneNumber": "01012345678"
  },
  "workAddress": "전남 신안군 압해읍 123",
  "workType": "양파 수확",
  "priceMale": 150000,
  "priceFemale": 130000,
  "paymentStatus": "UNPAID",
  "persons": [
    {
      "id": 1,
      "koreanNickname": "응우옌",
      "gender": "MALE",
      "phoneNumber": "01012345678"
    }
  ],
  "totalCost": 280000,
  "createdAt": "2026-01-25T14:30:00"
}
```

---

### 5.3 스케줄 등록

```
POST /api/schedules
```

**요청**
```json
{
  "clientId": 1,
  "workAddressId": 1,
  "scheduleDate": "2026-02-05",
  "startTime": "08:00",
  "endTime": "17:00",
  "workType": "양파 수확",
  "priceMale": 150000,
  "priceFemale": 130000,
  "personIds": [1, 2, 3, 4, 5]
}
```

**응답**
```json
{
  "success": true,
  "message": "스케줄이 등록되었습니다.",
  "data": { "id": 1, "totalCost": 700000 }
}
```

**비즈니스 로직:**
1. 근로자 가용성 확인 (시간 중복 체크)
2. Schedule 엔티티 생성
3. SchedulePerson 연관관계 설정
4. 총비용 계산 (남성 수 x 남성일당 + 여성 수 x 여성일당)

---

### 5.4 스케줄 수정

```
PUT /api/schedules/{id}
```

**요청:** 5.3과 동일 (모든 필드 선택적)

**응답**
```json
{
  "success": true,
  "message": "스케줄이 수정되었습니다."
}
```

---

### 5.5 스케줄 삭제

```
DELETE /api/schedules/{id}
```

**응답**
```json
{
  "success": true,
  "message": "스케줄이 삭제되었습니다."
}
```

---

### 5.6 결제 상태 변경

```
PATCH /api/schedules/{id}/payment-status
```

**요청**
```json
{
  "paymentStatus": "PAID"
}
```

**결제 상태값**

| 상태 | 설명 |
|------|------|
| UNPAID | 미결제 |
| PAID | 결제완료 |

**응답**
```json
{
  "success": true,
  "message": "결제 상태가 변경되었습니다."
}
```

---

### 5.7 가용 근로자 조회

```
GET /api/schedules/available-persons
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| scheduleDate | LocalDate | O | 근무 날짜 |
| startTime | LocalTime | O | 시작 시간 |
| endTime | LocalTime | O | 종료 시간 |
| excludeScheduleId | Long | X | 제외할 스케줄 ID (수정 시) |

**응답**
```json
[
  {
    "id": 1,
    "koreanNickname": "응우옌",
    "englishName": "NGUYEN VAN A",
    "gender": "MALE",
    "country": "베트남",
    "phoneNumber": "01012345678"
  }
]
```

---

## 6. 출근/급여 API (Attendance)

### 6.1 출근 현황 조회

```
GET /api/attendance
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| startDate | LocalDate | O | 시작 날짜 |
| endDate | LocalDate | O | 종료 날짜 |
| personId | Long | X | 근로자 필터 |

**응답**
```json
{
  "summary": [
    {
      "personId": 1,
      "koreanNickname": "응우옌",
      "gender": "MALE",
      "workDays": 15,
      "totalHours": 135.0,
      "totalSalary": 2250000
    }
  ],
  "totalWorkDays": 150,
  "totalSalary": 22500000
}
```

---

### 6.2 근로자별 상세 출근 기록

```
GET /api/attendance/person/{personId}
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| startDate | LocalDate | O | 시작 날짜 |
| endDate | LocalDate | O | 종료 날짜 |

**응답**
```json
{
  "person": {
    "id": 1,
    "koreanNickname": "응우옌",
    "gender": "MALE"
  },
  "records": [
    {
      "scheduleDate": "2026-02-01",
      "clientName": "신안농장",
      "workAddress": "전남 신안군 압해읍 123",
      "startTime": "08:00",
      "endTime": "17:00",
      "workHours": 9.0,
      "dailySalary": 150000
    }
  ],
  "totalDays": 15,
  "totalHours": 135.0,
  "totalSalary": 2250000
}
```

---

## 7. 대시보드 API (Dashboard)

### 7.1 대시보드 통계 조회

```
GET /api/dashboard/stats
```

**응답**
```json
{
  "totalPersons": 150,
  "totalClients": 25,
  "todaySchedules": 5,
  "unpaidAmount": 2500000,
  "weeklySchedules": [
    {"date": "2026-02-06", "count": 5},
    {"date": "2026-02-07", "count": 3}
  ],
  "recentActivities": [
    {
      "type": "SCHEDULE_CREATED",
      "message": "신안농장 스케줄 등록",
      "createdAt": "2026-02-06T10:00:00"
    }
  ]
}
```

---

## 8. 알림 API (Notification)

### 8.1 알림 목록 조회

```
GET /api/notifications
```

**응답**
```json
{
  "notifications": [
    {
      "id": 1,
      "title": "새 스케줄 등록",
      "message": "2026-02-06 신안농장 스케줄이 등록되었습니다.",
      "read": false,
      "createdAt": "2026-02-06T10:30:00"
    }
  ],
  "unreadCount": 5
}
```

---

### 8.2 알림 읽음 처리

```
PUT /api/notifications/{id}/read
```

**응답**
```json
{
  "success": true,
  "message": "알림이 읽음 처리되었습니다."
}
```

---

### 8.3 모든 알림 읽음 처리

```
PUT /api/notifications/read-all
```

**응답**
```json
{
  "success": true,
  "message": "모든 알림이 읽음 처리되었습니다."
}
```

---

## 9. 저장된 필터 API (SavedFilter)

### 9.1 필터 목록 조회

```
GET /api/saved-filters
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| filterType | String | X | 필터 유형 (PERSON, CLIENT, SCHEDULE, ATTENDANCE) |

**응답**
```json
[
  {
    "id": 1,
    "name": "베트남 남성 근로자",
    "filterType": "PERSON",
    "filterData": "{\"countryId\":1,\"gender\":\"MALE\"}"
  }
]
```

---

### 9.2 필터 저장

```
POST /api/saved-filters
```

**요청**
```json
{
  "name": "베트남 남성 근로자",
  "filterType": "PERSON",
  "filterData": "{\"countryId\":1,\"gender\":\"MALE\"}"
}
```

**응답**
```json
{
  "success": true,
  "message": "필터가 저장되었습니다.",
  "data": { "id": 1 }
}
```

---

### 9.3 필터 삭제

```
DELETE /api/saved-filters/{id}
```

**응답**
```json
{
  "success": true,
  "message": "필터가 삭제되었습니다."
}
```

---

## 10. Excel 내보내기 API (Export)

### 10.1 근로자 목록 Excel

```
GET /api/export/persons
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| countryId | Long | X | 국가 필터 |
| gender | String | X | 성별 필터 |
| keyword | String | X | 검색 키워드 |

**응답:** `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- 파일명: `persons_YYYYMMDD.xlsx`

---

### 10.2 스케줄 목록 Excel

```
GET /api/export/schedules
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| startDate | LocalDate | X | 시작 날짜 |
| endDate | LocalDate | X | 종료 날짜 |
| clientId | Long | X | 고객사 필터 |

**응답:** `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- 파일명: `schedules_YYYYMMDD.xlsx`

---

### 10.3 출근 현황 Excel

```
GET /api/export/attendance
```

**요청 파라미터**

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| startDate | LocalDate | O | 시작 날짜 |
| endDate | LocalDate | O | 종료 날짜 |

**응답:** `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- 파일명: `attendance_YYYYMMDD.xlsx`

---

## 11. 에러 코드

### 11.1 HTTP 상태 코드

| 코드 | 설명 |
|------|------|
| 200 | 성공 |
| 201 | 생성 성공 |
| 400 | 잘못된 요청 |
| 401 | 인증 필요 |
| 403 | 권한 없음 |
| 404 | 리소스 없음 |
| 500 | 서버 오류 |

### 11.2 비즈니스 에러 코드

| 코드 | HTTP 상태 | 설명 |
|------|-----------|------|
| MEMBER_NOT_FOUND | 404 | 회원을 찾을 수 없음 |
| DUPLICATE_USER_ID | 400 | 중복된 아이디 |
| INVALID_PASSWORD | 400 | 잘못된 비밀번호 |
| PERSON_NOT_FOUND | 404 | 근로자를 찾을 수 없음 |
| DUPLICATE_PASSPORT | 400 | 중복된 여권번호 |
| CLIENT_NOT_FOUND | 404 | 고객사를 찾을 수 없음 |
| SCHEDULE_NOT_FOUND | 404 | 스케줄을 찾을 수 없음 |
| PERSON_NOT_AVAILABLE | 400 | 해당 시간에 배정 불가 |
| FILE_UPLOAD_ERROR | 500 | 파일 업로드 실패 |
| EMAIL_SEND_ERROR | 500 | 이메일 발송 실패 |

---

## 12. 보안 설정

### 12.1 URL 접근 제어

| URL 패턴 | 접근 권한 |
|----------|----------|
| `/login`, `/signup`, `/api/members/join` | 모든 사용자 |
| `/api/**`, `/dashboard`, `/person/**`, `/client/**`, `/schedule/**` | ADMIN |
| `/mypage/**` | 인증된 사용자 |
| `/uploads/**` | 모든 사용자 (정적 리소스) |

### 12.2 CORS 설정

- 동일 서버 내 Thymeleaf 렌더링으로 CORS 이슈 없음
- API 호출은 동일 Origin 내 AJAX 처리

---

## 13. API 엔드포인트 요약

| 모듈 | 엔드포인트 수 | 주요 기능 |
|------|-------------|----------|
| 회원 (Member) | 5 | 가입, 로그인, 비밀번호, 프로필 |
| 근로자 (Person) | 7 | CRUD, 검색, 여권 중복확인, 국가 |
| 고객사 (Client) | 6 | CRUD, 스케줄 이력 |
| 스케줄 (Schedule) | 7 | CRUD, 결제상태, 가용근로자 |
| 출근 (Attendance) | 2 | 현황 조회, 상세 기록 |
| 대시보드 (Dashboard) | 1 | 통계 조회 |
| 알림 (Notification) | 3 | 목록, 읽음 처리 |
| 필터 (SavedFilter) | 3 | 저장, 조회, 삭제 |
| Excel 내보내기 | 3 | 근로자, 스케줄, 출근 |
| **총계** | **37** | |

---

## 관련 문서

| 문서 | 설명 |
|------|------|
| [FUNCTIONAL_SPECIFICATION.md](./FUNCTIONAL_SPECIFICATION.md) | 기능 명세서 |
| [TECH_STACK.md](./TECH_STACK.md) | 기술 스택 |
| [TEST_CASES.md](./TEST_CASES.md) | 테스트 케이스 |
| [INTEGRATION_TEST_CASES.md](./INTEGRATION_TEST_CASES.md) | 통합 테스트 케이스 |
| [REQUIREMENTS.md](./REQUIREMENTS.md) | 요구사항 정의서 |

---

## 문서 이력

| 버전 | 변경일 | 변경 내용 | 작성자 |
|------|--------|----------|--------|
| 1.0 | 2026-02-09 | 최초 작성 | 박제연 |
| 1.2 | 2026-02-09 | DOT-Project 형식 통일 (문서 정보 헤더, 버전 업데이트) |  |
