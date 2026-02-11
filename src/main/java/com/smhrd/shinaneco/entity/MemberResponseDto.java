package com.smhrd.shinaneco.entity;

import java.time.format.DateTimeFormatter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberResponseDto {
    
    // 기본 정보 (읽기 전용 포함)
    private String userId;      // 아이디 (이메일)
    private String name;        // 이름
    private String dobWithAge;  // 생년월일 (나이 포함 문자열)
    private String profileImg;  // 프로필 이미지 경로

    // 주소 정보 (수정 가능)
    private String zipCode;
    private String addr1;
    private String addr2;

    // 연락처 (수정 가능)
    private String phone;

    // 금융 정보 (수정 가능)
    private String bankName;    // 은행명
    private String banking;     // 계좌번호

    /**
     * Member 엔티티를 DTO로 변환합니다.
     */
    public static MemberResponseDto fromEntity(Member member) {
        // 생년월일 포맷팅 및 나이 계산
        String dobString = "";
        if (member.getDob() != null) {
            dobString = member.getDob().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) 
                        + " (만 " + member.getAge() + "세)";
        }
        
        return MemberResponseDto.builder()
                .userId(member.getUserId())
                .name(member.getName())
                .dobWithAge(dobString)
                .profileImg(member.getProfileImg())
                .zipCode(member.getZipCode())
                .addr1(member.getAddr1())
                .addr2(member.getAddr2())
                .phone(member.getPhone())
                .bankName(member.getBankName())
                .banking(member.getBanking())
                .build();
    }
}