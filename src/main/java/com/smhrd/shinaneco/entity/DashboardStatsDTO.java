package com.smhrd.shinaneco.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 대시보드 통계 데이터 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {

    // 이번 달 총 매출 (수금 + 미수금 포함)
    private Long monthlyRevenue;

    // 이번 달 완료된 스케줄 수
    private Long completedSchedules;

    // 미수금 총액
    private Long unpaidTotal;

    // 미수금 건수
    private Long unpaidCount;

    // 총 인력 수
    private Long totalWorkers;

    // 이번 달 활동 인력 수
    private Long activeWorkers;

    // 휴무 인력 수 (오늘 기준)
    private Long holidayWorkers;

    // 총 고객 수
    private Long totalClients;

    // 이번 달 스케줄 수
    private Long monthlySchedules;

    // 오늘 스케줄 수
    private Long todaySchedules;
}
