package com.smhrd.shinaneco.entity;

import java.util.List;

import lombok.Data;

@Data // Getter, Setter 자동 생성
public class ClientRegistrationDto {

    // 고객/회사명 (필수)    
    private String clientName;

    // 연락처 (필수, 패턴 검사)
    private String phoneNumber;

    // 비고/상세 내용 (선택)
    private String details;

    // 작업 주소 목록 (필수, 최소 1개 이상)    
    private List<WorkAddressDto> workAddresses;

    // 전화번호 저장 시 하이픈 제거를 위한 Setter 오버라이드
    public void setPhoneNumber(String phoneNumber) {
        // 전화번호 저장 시 하이픈 제거
        this.phoneNumber = phoneNumber != null ? phoneNumber.replaceAll("-", "") : null;
    }
}