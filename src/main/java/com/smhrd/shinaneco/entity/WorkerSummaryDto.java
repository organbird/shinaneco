package com.smhrd.shinaneco.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkerSummaryDto {
    
    // 작업자 ID
    private Long workerId;
    
    // 한국 닉네임 (대시보드 표시에 사용)
    private String nickname;
    
    // 성별 (비용 계산 및 인원수 카운트에 사용)
    private String gender;

    /**
     * Person 엔티티를 WorkerSummaryDto로 변환합니다.
     */
    public static WorkerSummaryDto fromPersonEntity(Person person) {
        return WorkerSummaryDto.builder()
                .workerId(person.getId())
                .nickname(person.getKoreanNickname())
                .gender(person.getGender())
                .build();
    }
}