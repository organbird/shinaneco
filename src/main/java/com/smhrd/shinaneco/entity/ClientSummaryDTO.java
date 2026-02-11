package com.smhrd.shinaneco.entity;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientSummaryDTO {
    private Long id;
    private String name; // 고객/회사명 (Client.clientName)
    private String phoneNumber; // 연락처 (Client.phoneNumber)
    private Long usageCount; // 총 이용 횟수
    private BigDecimal totalAmount; // 총 이용 금액
    private Long unpaidCount; // 미입금 건수
    private String description; // 비고 (Client.details)
}