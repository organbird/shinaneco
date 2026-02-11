package com.smhrd.shinaneco.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkerAvailabilityDTO {
    private Long id;
    private String name; // Person 엔티티의 koreanNickname과 매핑됨
}