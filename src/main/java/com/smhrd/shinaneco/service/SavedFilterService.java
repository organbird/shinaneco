package com.smhrd.shinaneco.service;

import com.smhrd.shinaneco.entity.Member;
import com.smhrd.shinaneco.entity.SavedFilter;
import com.smhrd.shinaneco.entity.SavedFilterDTO;
import com.smhrd.shinaneco.repository.MemberRepository;
import com.smhrd.shinaneco.repository.SavedFilterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SavedFilterService {

    private final SavedFilterRepository savedFilterRepository;
    private final MemberRepository memberRepository;

    /**
     * 필터 저장
     */
    @Transactional
    public SavedFilterDTO saveFilter(Integer memberId, String filterName, String filterType, String filterJson) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("회원을 찾을 수 없습니다."));

        // 동일한 이름의 필터가 있으면 업데이트
        SavedFilter filter = savedFilterRepository.findByMemberIdAndFilterTypeOrderByCreatedAtDesc(memberId, filterType)
                .stream()
                .filter(f -> f.getFilterName().equals(filterName))
                .findFirst()
                .orElse(SavedFilter.builder()
                        .filterName(filterName)
                        .filterType(filterType)
                        .member(member)
                        .build());

        filter.setFilterJson(filterJson);
        SavedFilter saved = savedFilterRepository.save(filter);

        return SavedFilterDTO.fromEntity(saved);
    }

    /**
     * 회원의 저장된 필터 목록 조회
     */
    public List<SavedFilterDTO> getFilters(Integer memberId, String filterType) {
        List<SavedFilter> filters;
        if (filterType != null && !filterType.isEmpty()) {
            filters = savedFilterRepository.findByMemberIdAndFilterTypeOrderByCreatedAtDesc(memberId, filterType);
        } else {
            filters = savedFilterRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
        }

        return filters.stream()
                .map(SavedFilterDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 필터 조회
     */
    public SavedFilterDTO getFilter(Long filterId, Integer memberId) {
        SavedFilter filter = savedFilterRepository.findByIdAndMemberId(filterId, memberId)
                .orElseThrow(() -> new RuntimeException("필터를 찾을 수 없습니다."));

        return SavedFilterDTO.fromEntity(filter);
    }

    /**
     * 필터 삭제
     */
    @Transactional
    public void deleteFilter(Long filterId, Integer memberId) {
        SavedFilter filter = savedFilterRepository.findByIdAndMemberId(filterId, memberId)
                .orElseThrow(() -> new RuntimeException("필터를 찾을 수 없습니다."));

        savedFilterRepository.delete(filter);
    }
}
