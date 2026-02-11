package com.smhrd.shinaneco.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PersonListResponse {
    
    private Long id;
    private String englishName;
    private String koreanNickname;
    private String countryName;
    private String phoneNumber;
    private String accommodationBaseAddress; // addr1
    private String note;
    private String joinedAt; // 등록일자 (포맷된 문자열)

    public static PersonListResponse fromEntity(Person person) {
        return PersonListResponse.builder()
            .id(person.getId())
            .englishName(person.getEnglishName())
            .koreanNickname(person.getKoreanNickname())
            .countryName(person.getCountry() != null ? person.getCountry().getName() : "N/A")
            .phoneNumber(person.getPhoneNumber())
            .accommodationBaseAddress(person.getAddr1())
            .note(person.getNote())
            // 등록일자는 원하는 형식으로 포맷해야 함 (여기서는 임시로 Timestamp.toString())
            .joinedAt(person.getJoinedAt() != null ? person.getJoinedAt().toLocalDateTime().toLocalDate().toString() : "")
            .build();
    }
}