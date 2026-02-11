package com.smhrd.shinaneco.repository;

import com.smhrd.shinaneco.entity.SavedFilter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedFilterRepository extends JpaRepository<SavedFilter, Long> {

    // 회원별 저장된 필터 목록
    List<SavedFilter> findByMemberIdOrderByCreatedAtDesc(Integer memberId);

    // 회원별 + 필터 유형별 저장된 필터 목록
    List<SavedFilter> findByMemberIdAndFilterTypeOrderByCreatedAtDesc(Integer memberId, String filterType);

    // 회원 ID와 필터 ID로 조회
    Optional<SavedFilter> findByIdAndMemberId(Long id, Integer memberId);

    // 동일한 이름의 필터가 있는지 확인
    boolean existsByMemberIdAndFilterNameAndFilterType(Integer memberId, String filterName, String filterType);
}
