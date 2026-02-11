package com.smhrd.shinaneco.entity;

import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor // Lombok은 기본 생성자도 필요합니다.
public class ScheduleWorkerDTO {
    private Long scheduleId;
    private LocalTime startTime;
    private LocalTime endTime;
    private String clientName;
    private String workerName;
    private String paymentStatus; // PAID, UNPAID 등
}