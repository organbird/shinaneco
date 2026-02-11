package com.smhrd.shinaneco.entity;

import java.math.BigDecimal;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AttendanceSummaryDTO {
    private Long id;
    private String nickname; // Person.koreanNickname
    private String country;  // Person.country
    private String gender;   // Person.gender
    private String address;  // Person.address (근태 목록에 필요)
    private Double totalHours; // 총 근무 시간 (Double 또는 Float)
    private BigDecimal estimatedSalary; // 총 예상 급여

    // JPA Repository의 Native Query 결과를 매핑하기 위한 생성자
    public AttendanceSummaryDTO(Long id, String nickname, String country, String gender, String address, Double totalHours, BigDecimal estimatedSalary) {
        this.id = id;
        this.nickname = nickname;
        this.country = country;
        this.gender = gender;
        this.address = address;
        this.totalHours = totalHours;
        this.estimatedSalary = estimatedSalary;
    }
}