package com.smhrd.shinaneco.entity;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleResponseDto {

    // 1. 일정 기본 정보
    private Long id;
    private LocalDate scheduleDate;
    private String workAddress;
    private String startTime;
    private String endTime;
    private String workType;
    private String note;

    // 2. 고객 정보 (클라이언트가 식별할 수 있는 핵심 정보만 포함)
    private Long clientId;
    private String clientName;
    private String clientPhoneNumber;

    // 3. 작업자 정보 (List<Person> 대신 List<WorkerSummaryDto> 사용)
    private List<WorkerSummaryDto> workers;

    // 4. 비용 및 상태 정보
    private Long priceMale;
    private Long priceFemale;
    private Long totalCost;
    private String paymentStatus;

    // 5. 메타 정보
    private Timestamp registeredAt;

    // =========================================================================
    // 엔티티 변환 헬퍼 메서드
    // =========================================================================

    /**
     * Schedule 엔티티를 ScheduleResponseDto로 변환합니다.
     */
    public static ScheduleResponseDto fromEntity(Schedule schedule) {
        Client client = schedule.getClient();
        
        // Person 엔티티 리스트를 WorkerSummaryDto 리스트로 변환
        List<WorkerSummaryDto> workerSummaries = schedule.getWorkers().stream()
                .map(WorkerSummaryDto::fromPersonEntity)
                .collect(Collectors.toList());

        return ScheduleResponseDto.builder()
                .id(schedule.getId())
                .scheduleDate(schedule.getScheduleDate())
                .workAddress(schedule.getWorkAddress())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .workType(schedule.getWorkType())
                .note(schedule.getNote())
                .clientId(client.getId())
                .clientName(client.getClientName())
                .clientPhoneNumber(client.getPhoneNumber())
                .workers(workerSummaries)
                .priceMale(schedule.getPriceMale())
                .priceFemale(schedule.getPriceFemale())
                .totalCost(schedule.getTotalCost())
                .paymentStatus(schedule.getPaymentStatus())
                .registeredAt(schedule.getRegisteredAt())
                .build();
    }
    
    
}