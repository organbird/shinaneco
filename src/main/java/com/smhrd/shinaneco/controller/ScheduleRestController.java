package com.smhrd.shinaneco.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smhrd.shinaneco.entity.ClientResponseDto;
import com.smhrd.shinaneco.entity.ScheduleRegisterDto;
import com.smhrd.shinaneco.entity.ScheduleResponseDto;
import com.smhrd.shinaneco.entity.ScheduleWorkerDTO;
import com.smhrd.shinaneco.entity.WorkerAvailabilityDTO;
import com.smhrd.shinaneco.entity.WorkerResponseDto;
import com.smhrd.shinaneco.service.PersonService;
import com.smhrd.shinaneco.service.ScheduleService;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleRestController {

    @Autowired
    private ScheduleService scheduleService;
    
    @Autowired
    private PersonService personService;
    
    // (Worker 엔티티가 있다면) WorkerService workerService;

    /**
     * [API 1] 고객 검색 모달에서 사용할 고객명 또는 연락처 검색
     * GET /api/schedule/client/search?keyword={keyword}
     */
    @GetMapping("/client/search")
    public ResponseEntity<List<ClientResponseDto>> searchClients(@RequestParam String keyword) {
        List<ClientResponseDto> clients = scheduleService.searchClients(keyword);
        return ResponseEntity.ok(clients);
    }
    
    /**
     * [API 2] 선택된 고객의 등록된 주소 목록 조회
     * GET /api/schedule/address/list?clientName={name}&clientPhone={phone}
     */
    @GetMapping("/address/list")
    public ResponseEntity<List<String>> getClientAddresses(
            @RequestParam String clientName, 
            @RequestParam String clientPhone) {
        
        try {
            List<String> addresses = scheduleService.getClientAddresses(clientName, clientPhone);
            return ResponseEntity.ok(addresses);
        } catch (IllegalArgumentException e) {
            // 고객 정보가 없을 경우
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null); 
        }
    }

    /**
     * [API 3] 새로운 일정 등록
     * POST /api/schedule/register
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerSchedule(@RequestBody ScheduleRegisterDto dto) {
        Map<String, Object> response = new HashMap<>();
        
        try {
        	        	
            // 필수 필드 유효성 검사
            if (dto.getClientName() == null || dto.getClientPhone() == null || dto.getWorkAddress() == null || dto.getDate() == null) {
                response.put("success", false);
                response.put("message", "날짜, 고객명, 작업 주소는 필수 입력 항목입니다.");
                return ResponseEntity.badRequest().body(response);
            }
            
            scheduleService.registerSchedule(dto);
            
            response.put("success", true);
            response.put("message", "일정이 성공적으로 등록되었습니다.");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            // Service에서 발생한 고객 미발견 등의 유효성 검사 오류 처리
            response.put("success", false);
            response.put("message", e.getMessage()); // 예: "등록된 고객 정보를 찾을 수 없습니다."
            return ResponseEntity.badRequest().body(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "일정 등록 중 서버 오류 발생: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * [API 4] 전체 작업자 리스트 조회 (초기 로드용)
     * GET /api/schedule/worker/all
     */
    @GetMapping("/worker/all")
    public ResponseEntity<List<WorkerResponseDto>> getAllWorkers() {
        List<WorkerResponseDto> workers = scheduleService.getAllWorkers();
        return ResponseEntity.ok(workers);
    }
    
    /**
     * [API 5] 작업자 검색
     * GET /api/schedule/worker/search?keyword={keyword}
     */
    @GetMapping("/worker/search")
    public ResponseEntity<List<WorkerResponseDto>> searchWorkers(@RequestParam String keyword) {
        List<WorkerResponseDto> workers = scheduleService.searchWorkers(keyword);
        return ResponseEntity.ok(workers);
    }
    
    /**
     * [API 6] 특정 작업자 상세 정보 조회
     * GET /api/schedule/worker/{workerId}
     */
    @GetMapping("/worker/{workerId}")
    public ResponseEntity<WorkerResponseDto> getWorkerDetails(@PathVariable Long workerId) {
        try {
            WorkerResponseDto worker = scheduleService.getWorkerById(workerId);
            return ResponseEntity.ok(worker);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    /**
     * [API 7] 전체 일정 목록 조회 (일정관리 페이지용)
     * GET /api/schedule/list
     */
    @GetMapping("/list")
    public ResponseEntity<List<ScheduleResponseDto>> getAllSchedules() {
        List<ScheduleResponseDto> schedules = scheduleService.getAllSchedules();
        return ResponseEntity.ok(schedules);
    }

    /**
     * [API 8] 일정 입금 상태 변경 (예: 목록에서 버튼 클릭)
     * PUT /api/schedule/{scheduleId}/payment
     * Body: {"status": "paid"} 또는 {"status": "unpaid"}
     */
    @PutMapping("/{scheduleId}/payment")
    public ResponseEntity<ScheduleResponseDto> updateSchedulePayment(
            @PathVariable Long scheduleId,
            @RequestBody Map<String, String> request) {
        
        String newStatus = request.get("status");
        
        try {
            ScheduleResponseDto updatedSchedule = scheduleService.updatePaymentStatus(scheduleId, newStatus);
            return ResponseEntity.ok(updatedSchedule);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * [API 9] 주간 일정 조회 (대시보드 주간 그리드용)
     * GET /api/schedule/weekly?start={startDate}&end={endDate}
     */
    @GetMapping("/weekly")
    public ResponseEntity<List<ScheduleResponseDto>> getWeeklySchedules(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        
        List<ScheduleResponseDto> schedules = scheduleService.getWeeklySchedules(start, end);
        return ResponseEntity.ok(schedules);
    }

    /**
     * [API 10] 특정 일자 상세 일정 조회 (대시보드 오늘의 일정 테이블용)
     * GET /api/schedule/daily?date={date}
     */
    @GetMapping("/daily")
    public ResponseEntity<List<ScheduleResponseDto>> getDailySchedules(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        List<ScheduleResponseDto> schedules = scheduleService.getDailySchedules(date);
        return ResponseEntity.ok(schedules);
    }
    
    /**
     * 특정 ID의 일정 상세 정보를 조회합니다.
     * GET /api/schedule/{scheduleId}
     *
     * @param scheduleId 조회할 일정의 고유 ID
     * @return ScheduleResponseDto (성공 시 200 OK), 일정 미발견 시 404 NOT_FOUND
     */
    @GetMapping("/{scheduleId}")
    public ResponseEntity<ScheduleResponseDto> getScheduleDetail(@PathVariable Long scheduleId) {
        
        // 입력 ID 유효성 검사 (Optional)
        if (scheduleId == null || scheduleId <= 0) {
            return ResponseEntity.badRequest().build(); // 400 Bad Request
        }
        
        try {
            // Service 계층에서 상세 정보를 조회합니다.
            ScheduleResponseDto schedule = scheduleService.getScheduleById(scheduleId);
            
            // 조회 성공 시 200 OK와 함께 DTO 반환
            return ResponseEntity.ok(schedule);
            
        } catch (IllegalArgumentException e) {
            // Service에서 "일정을 찾을 수 없습니다" 등의 이유로 발생시킨 경우
            // 클라이언트에게는 404 Not Found를 반환합니다.
            // 클라이언트가 요청한 리소스가 존재하지 않음을 의미합니다.
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); 
            
        } catch (Exception e) {
            // 그 외 예기치 않은 서버 오류 (DB 연결 문제, 내부 로직 오류 등)
            System.err.println("일정 상세 조회 중 서버 오류 발생 (ID: " + scheduleId + "): " + e.getMessage());
            // 500 Internal Server Error 반환
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * [API 11] 특정 ID의 일정을 삭제합니다.
     * DELETE /api/schedule/{scheduleId}
     *
     * @param scheduleId 삭제할 일정의 고유 ID
     * @return 204 No Content (성공 시), 404 Not Found (일정 미발견 시)
     */
    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long scheduleId) {
        
        // 입력 ID 유효성 검사 (Optional)
        if (scheduleId == null || scheduleId <= 0) {
            return ResponseEntity.badRequest().build(); // 400 Bad Request
        }
        
        try {
            scheduleService.deleteSchedule(scheduleId);
            
            // 삭제 성공 시, 클라이언트에게 응답 본문이 없음을 의미하는 204 No Content 반환
            return ResponseEntity.noContent().build(); 
            
        } catch (IllegalArgumentException e) {
            // Service에서 "일정을 찾을 수 없습니다" 예외 발생 시
            // 404 Not Found를 반환합니다.
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); 
            
        } catch (Exception e) {
            System.err.println("일정 삭제 중 서버 오류 발생 (ID: " + scheduleId + "): " + e.getMessage());
            // 500 Internal Server Error 반환
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * [API 12] 기존 일정 정보 수정
     * PUT /api/schedule/{scheduleId}
     * Body: ScheduleRegisterDto (수정 데이터)
     */
    @PutMapping("/{scheduleId}")
    public ResponseEntity<Map<String, Object>> updateSchedule(
            @PathVariable Long scheduleId,
            @RequestBody ScheduleRegisterDto dto) {
        
        Map<String, Object> response = new HashMap<>();
        
        // scheduleId 유효성 검사
        if (scheduleId == null || scheduleId <= 0) {
            response.put("success", false);
            response.put("message", "유효하지 않은 일정 ID입니다.");
            return ResponseEntity.badRequest().body(response);
        }
        
        // 필수 필드 유효성 검사
        if (dto.getClientName() == null || dto.getClientPhone() == null || dto.getWorkAddress() == null || dto.getDate() == null) {
            response.put("success", false);
            response.put("message", "날짜, 고객명, 작업 주소는 필수 입력 항목입니다.");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            scheduleService.updateSchedule(scheduleId, dto);
            
            response.put("success", true);
            response.put("message", "일정이 성공적으로 수정되었습니다.");
            // 수정 성공 시 200 OK
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            // Service에서 발생한 ID 미발견, 유효성 검사 오류 처리
            response.put("success", false);
            response.put("message", "수정 오류: " + e.getMessage());
            return ResponseEntity.badRequest().body(response); 
            
        } catch (Exception e) {
            System.err.println("일정 수정 중 서버 오류 발생 (ID: " + scheduleId + "): " + e.getMessage());
            response.put("success", false);
            response.put("message", "일정 수정 중 서버 오류 발생.");
            // 500 Internal Server Error 반환
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * [API 13] 특정 년월의 전체 일정 목록 조회 (달력 로드용)
     * GET /api/schedule/monthly?year={year}&month={month}
     */
    @GetMapping("/monthly")
    public ResponseEntity<List<ScheduleResponseDto>> getMonthlySchedules(
            @RequestParam int year, 
            @RequestParam int month) {
        
        // 1. 입력 값 유효성 검사 (간단히)
        if (year < 2000 || month < 1 || month > 12) {
            return ResponseEntity.badRequest().build(); // 400 Bad Request
        }
        
        try {
            // 2. Service 호출
            List<ScheduleResponseDto> schedules = scheduleService.getMonthlySchedules(year, month);
            
            // 3. 200 OK와 함께 DTO 목록 반환
            return ResponseEntity.ok(schedules);
            
        } catch (Exception e) {
            System.err.println("월별 일정 조회 중 오류 발생: " + e.getMessage());
            // 500 Internal Server Error 반환
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 오늘 날짜의 스케줄에 배정된 작업자 목록을 JSON 형태로 반환합니다.
     * 엔드포인트: GET /api/dashboard/todays-workers
     */
    @GetMapping("/todays-workers")
    public ResponseEntity<List<ScheduleWorkerDTO>> getTodaysWorkers() {
        List<ScheduleWorkerDTO> todaysSchedules = scheduleService.getTodaysScheduleWorkers();
        return ResponseEntity.ok(todaysSchedules);
    }
    
    @GetMapping("/available-workers")
    public ResponseEntity<List<WorkerAvailabilityDTO>> getAvailableWorkers(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam String startTime,
            @RequestParam String endTime) {
        
        List<WorkerAvailabilityDTO> workers = personService.getAvailableWorkers(date, startTime, endTime);
        return ResponseEntity.ok(workers);
    }
    
}