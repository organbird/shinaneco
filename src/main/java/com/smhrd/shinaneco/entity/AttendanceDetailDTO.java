package com.smhrd.shinaneco.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AttendanceDetailDTO {
    private LocalDate date;    // 일정 날짜
    private String task;       // 작업명 (Schedule.taskName)
    private String client;     // 고객사명 (Client.clientName)
    private String start;      // 시작 시간 (HH:mm)
    private String end;        // 종료 시간 (HH:mm)
    private Double hours;      // 근무 시간
    private BigDecimal unitPay; // 시간당 단가 (Person.unitPayPerHour 또는 Schedule.unitPay)
    private BigDecimal dailyPay; // 일 급여 (hours * unitPay)

    // Repository 매핑 생성자
    public AttendanceDetailDTO(LocalDate date, String task, String client, String start, String end, Double hours, BigDecimal unitPay) {
        this.date = date;
        this.task = task;
        this.client = client;
        this.start = start;
        this.end = end;
        this.hours = hours;
        this.unitPay = unitPay;
        this.dailyPay = unitPay.multiply(BigDecimal.valueOf(hours));
    }
}