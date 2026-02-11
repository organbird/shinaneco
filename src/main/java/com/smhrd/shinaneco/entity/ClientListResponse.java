package com.smhrd.shinaneco.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClientListResponse {
	private Long id;
    private String clientName;
    private String phoneNumber;
    private Long monthlyUsageCount; // 월별 이용 횟수 (예: 12월 3회)
    private Long totalAccumulatedCost; // 총 누적 이용 금액
    private Long unpaidCost; // 미입금 총액 (미입금 상태인 Schedule의 totalCost 합계)
    private String lastContractDate; // 가장 최근 계약/스케줄 날짜
    private String details; // 비고
    
    // 이 DTO는 Custom Query 또는 Service 로직 내에서 집계하여 생성됩니다.
    // fromEntity 메서드는 집계 로직이 복잡하여 생략합니다.
}