package com.smhrd.shinaneco.entity;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // @Getter, @Setter, @ToString, @EqualsAndHashCode를 한 번에 제공
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleRegisterDto {

    // 1. 기본 작업 정보
    
    // 일정 날짜 (YYYY-MM-DD 형식의 문자열로 받음)
    private String date; 

    // 고객 ID (Client 엔티티 매핑을 위해 ID로 받음)
    private Long clientId;
    
    private String clientName;

    // 작업 주소
    private String workAddress;

    // 작업 시간 (시작, 예: "08:00")
    private String startTime; 

    // 작업 시간 (종료, 예: "17:00")
    private String endTime; 

    // 작업 형태
    private String workType; 

    // 비고
    private String note;
    
    private String client;
    
    private String clientPhone;

    // 2. 인력 및 비용 정보
    
    // 선택된 작업자 ID 목록 (Person 엔티티 매핑을 위해 ID 목록으로 받음)
    // 이 ID 목록을 Service 계층에서 List<Person> 엔티티로 변환하여 Schedule 엔티티에 저장합니다.
    private List<Long> workers; 

    // 남자 일당 단가
    private Long priceMale;

    // 여자 일당 단가
    private Long priceFemale;

    // 총 청구 금액 (클라이언트에서 계산되어 넘어올 수도 있음)
    private Long totalCost;

    // 입금 상태 ('unpaid', 'paid')
    private String paymentStatus;
}