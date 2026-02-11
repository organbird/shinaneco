package com.smhrd.shinaneco.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientDetailDTO {
    private Long scheduleId;
    private LocalDate date;
    private String task; // 작업명 (Schedule.workType)
    private Long workerCount; // 작업인원 수
    private BigDecimal totalCost; // 총 금액 (Schedule.totalCost)
    private String note; // Schedule.note
    private String paymentStatus; // 입금/미입금 (paid/unpaid)
}