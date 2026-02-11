package com.smhrd.shinaneco.entity;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScheduleUpdateDto {
    @NotNull(message = "총 금액은 필수입니다.")
    private Long totalCost;

    @NotNull(message = "입금 상태는 필수입니다.")
    private String paymentStatus; // 'paid' 또는 'unpaid'
}