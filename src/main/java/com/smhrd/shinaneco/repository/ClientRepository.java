package com.smhrd.shinaneco.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.smhrd.shinaneco.entity.Client;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long>, JpaSpecificationExecutor<Client> {

    /** 💡 핵심: 고객명과 연락처 두 필드의 조합으로 조회 **/
    Optional<Client> findByClientNameAndPhoneNumber(String clientName, String phoneNumber);

    /** 💡 수정 시: 특정 ID를 제외하고 고객명과 연락처 조합 중복 확인 **/
    Optional<Client> findByClientNameAndPhoneNumberAndIdNot(String clientName, String phoneNumber, Long id);

    // 검색 필터링을 위한 예시 (Specification을 사용하는 것이 더 유연하나, 간단한 예시로 메소드 추가)
    // ... (기존 검색 관련 메서드는 생략) ...
    // 고객명과 전화번호 조합으로 중복 확인
    boolean existsByClientNameAndPhoneNumber(String clientName, String phoneNumber);
    
    /**
     * 고객명 또는 전화번호에 주어진 키워드가 포함된 고객 리스트를 조회합니다.
     */
    @Query("SELECT c FROM Client c WHERE c.clientName LIKE %:keyword% OR c.phoneNumber LIKE %:keyword%")
    List<Client> findByClientNameOrPhoneNumberContaining(@Param("keyword") String keyword);
    
    /**
     * 고객 목록 화면을 위한 집계 정보를 조회합니다.
     * MySQL 기준으로 작성되었습니다. (PostgreSQL, Oracle 등은 함수 이름/포맷팅 변경 필요)
     */
    @Query(value =
        "SELECT " +
        "    c.id, " +
        "    c.client_name, " +
        "    c.phone_number, " +
        "    COUNT(s.id) AS monthly_usage_count, " + // 전체 스케줄 횟수 (월별 필터링은 Service에서)
        "    SUM(s.total_cost) AS total_accumulated_cost, " +
        "    SUM(CASE WHEN s.payment_status = 'unpaid' THEN s.total_cost ELSE 0 END) AS unpaid_cost, " +
        "    MAX(s.schedule_date) AS last_contract_date, " +
        "    c.details " +
        "FROM tb_client c " +
        "LEFT JOIN tb_schedule s ON c.id = s.client_id " +
        "WHERE (:nameFilter IS NULL OR c.client_name LIKE CONCAT('%', :nameFilter, '%') OR c.details LIKE CONCAT('%', :nameFilter, '%')) " +
        "  AND ((:paymentFilter = 'ALL' " +
        "    OR (:paymentFilter = 'unpaid' AND EXISTS (SELECT 1 FROM tb_schedule sub_s WHERE sub_s.client_id = c.id AND sub_s.payment_status = 'unpaid')) " +
        "    OR (:paymentFilter = 'paid' AND NOT EXISTS (SELECT 1 FROM tb_schedule sub_s WHERE sub_s.client_id = c.id AND sub_s.payment_status = 'unpaid')) " +
        "  )) " +
        "GROUP BY c.id, c.client_name, c.phone_number, c.details " +
        "HAVING MAX(s.schedule_date) IS NULL " + // 스케줄이 없는 고객도 포함
        "    OR (MAX(s.schedule_date) >= :startDate AND MAX(s.schedule_date) <= :endDate) " + // 날짜 필터링
        "ORDER BY c.client_name ASC",
        nativeQuery = true)
    List<Object[]> findClientSummaryList(
        @Param("nameFilter") String nameFilter,
        @Param("paymentFilter") String paymentFilter,
        @Param("startDate") String startDate,
        @Param("endDate") String endDate);
}