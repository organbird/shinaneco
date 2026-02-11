package com.smhrd.shinaneco.entity;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkerResponseDto {
    private Long id;
    private String name;        // koreanNickname 사용
    private String gender;      // male, female
    private String country;     // Country 엔티티의 countryName 사용
    private String phone;
    private String address;     // addr1 + addr2 조합 사용
    private Integer age;

    public static WorkerResponseDto fromEntity(Person person) {
        // 나이 계산 (현재 연도 - 생년월일 연도)
        int age = LocalDate.now().getYear() - person.getDateOfBirth().getYear();
        
        // 주소 합치기
        String fullAddress = "";
        if (person.getAddr1() != null) {
            fullAddress += person.getAddr1();
        }
        if (person.getAddr2() != null && !person.getAddr2().isEmpty()) {
            if (!fullAddress.isEmpty()) fullAddress += " ";
            fullAddress += person.getAddr2();
        }

        return new WorkerResponseDto(
            person.getId(),
            person.getKoreanNickname(),
            person.getGender().toLowerCase(), // 소문자로 통일
            person.getCountry().getName(),
            person.getPhoneNumber(),
            fullAddress.trim(),
            age
        );
    }
}