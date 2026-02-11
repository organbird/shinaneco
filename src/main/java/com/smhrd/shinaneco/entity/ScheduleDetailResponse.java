package com.smhrd.shinaneco.entity;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScheduleDetailResponse {
    private Long id;
    private String date; // YYYY-MM-DD
    private String workType; // 작업명 (workType을 사용)
    private int workerCount; // 투입 인력 수
    private Long totalCost; // 총 금액
    private String note; // 비고
    private String paymentStatus; // 'paid' 또는 'unpaid'
    
    // 작업자 목록은 별도의 API 호출로 처리할 수도 있지만, 여기서는 DTO에 포함
    private List<WorkerInfo> workers; // 투입된 작업자 정보 요약

    // Schedule 엔티티로부터 DTO 생성
    public static ScheduleDetailResponse fromEntity(Schedule schedule) {
        return ScheduleDetailResponse.builder()
            .id(schedule.getId())
            .date(schedule.getScheduleDate().format(DateTimeFormatter.ISO_LOCAL_DATE))
            .workType(schedule.getWorkType())
            .workerCount(schedule.getWorkers() != null ? schedule.getWorkers().size() : 0)
            .totalCost(schedule.getTotalCost())
            .note(schedule.getNote())
            .paymentStatus(schedule.getPaymentStatus())
            .workers(schedule.getWorkers() != null ? 
                     schedule.getWorkers().stream().map(WorkerInfo::fromEntity).collect(Collectors.toList()) : 
                     List.of())
            .build();
    }
    
    // 작업자 목록 모달을 위한 내부 DTO
    @Data
    @Builder
    public static class WorkerInfo {
        private Long id;
        private String name; // koreanNickname 또는 englishName
        private String phoneNumber;
        
        public static WorkerInfo fromEntity(Person person) {
            return WorkerInfo.builder()
                .id(person.getId())
                .name(person.getKoreanNickname() != null ? person.getKoreanNickname() : person.getEnglishName())
                .phoneNumber(person.getPhoneNumber())
                .build();
        }
    }
}