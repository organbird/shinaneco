package com.smhrd.shinaneco.entity;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import lombok.Data;

@Data
public class PersonSearchRequest {
    
    // 핵심 검색어 (이름, 닉네임, 연락처 등 다중 검색 필드)
    private String keyword; 
    
    // 필터 조건
    private Long countryId; // 국가 ID
    private String gender;  // 성별
    private String note;    // 비고/특이사항 키워드
    
    // 페이징 조건
    private int page = 0; // 요청 페이지 번호 (0부터 시작)
    private int size = 5; // 페이지당 항목 수
    private String sortField = "joinedAt"; // 기본 정렬 필드
    private Sort.Direction sortDirection = Sort.Direction.DESC; // 기본 정렬 방향
    
    // Pageable 객체 생성 유틸리티 메서드
    public Pageable getPageable() {
        return PageRequest.of(page, size, Sort.by(sortDirection, sortField));
    }
}