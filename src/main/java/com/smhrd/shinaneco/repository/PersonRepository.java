package com.smhrd.shinaneco.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.smhrd.shinaneco.entity.Country;
import com.smhrd.shinaneco.entity.Person;

@Repository
public interface PersonRepository extends JpaRepository<Person, Integer>, QuerydslPredicateExecutor<Person> {
	Optional<Person> findById(Long id);	
	Optional<Person> findByPhoneNumber(String phoneNumber);
	// Country 엔티티와 String passportNo를 기준으로 Person을 찾는 메서드 추가
    // JPA가 필드명(country, passportNo)을 기반으로 쿼리를 자동 생성합니다.
    Optional<Person> findByCountryAndPassportNo(Country country, String passportNo);
    
    // 기존의 passportNo 단독 중복 확인 메서드는 유지 (필요하다면)
    boolean existsByPassportNo(String passportNo);
    
 // 검색 조건에 따른 인력 목록 조회 (Pagination 포함)
    @Query("SELECT p FROM Person p JOIN FETCH p.country c "
         + "WHERE (:keyword IS NULL OR LOWER(p.englishName) LIKE LOWER(CONCAT('%', :keyword, '%')) "
         + "OR LOWER(p.koreanNickname) LIKE LOWER(CONCAT('%', :keyword, '%')) "
         + "OR LOWER(p.passportNo) LIKE LOWER(CONCAT('%', :keyword, '%')) "
         + "OR LOWER(p.phoneNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
         + "AND (:countryId IS NULL OR c.id = :countryId) "
         + "AND (:gender IS NULL OR p.gender = :gender)")
    Page<Person> findBySearchCriteria(
        @Param("keyword") String keyword,
        @Param("countryId") Long countryId,
        @Param("gender") String gender,
        Pageable pageable
    );
	void deleteById(Long id);
	
	
	/**
     * 모든 작업자 리스트를 조회합니다. (초기 로드 및 정렬에 사용)
     */
    // 성별(남성->여성), 국가 이름, 한국 닉네임 순으로 정렬
    @Query("SELECT p FROM Person p JOIN p.country c ORDER BY p.gender DESC, c.name ASC, p.koreanNickname ASC")
    List<Person> findAllOrderByGenderCountryName();

    /**
     * 한국 닉네임, 휴대폰 번호, 한국 숙소 주소(addr1, addr2), 국가 이름에 키워드가 포함된 작업자를 조회합니다.
     */
    @Query("SELECT p FROM Person p JOIN p.country c " +
           "WHERE p.koreanNickname LIKE %:keyword% " +
           "OR p.phoneNumber LIKE %:keyword% " +
           "OR p.addr1 LIKE %:keyword% " +
           "OR p.addr2 LIKE %:keyword% " +
           "OR c.name LIKE %:keyword%")
    List<Person> searchWorkers(@Param("keyword") String keyword);
	List<Person> findByIdIn(List<Long> workerIds);
    
	/**
     * 특정 날짜/시간 범위에 일정이 없는 (가용한) 작업자 목록을 조회합니다. (Native Query)
     * * Native Query는 JPA의 제약 없이 복잡한 SQL 로직을 사용할 수 있습니다.
     */
    @Query(value = "SELECT p.id, p.korean_nickname as name " +
                   "FROM tb_person p " +
                   "WHERE p.id NOT IN (" +
                   "    SELECT tps.person_id " + // tb_schedule_person 테이블에서 ID를 가져옴
                   "    FROM tb_schedule_person tps " +
                   "    JOIN tb_schedule ts ON tps.schedule_id = ts.id " +
                   "    WHERE ts.schedule_date = :date " +
                   "    AND (" +
                   "        (ts.start_time BETWEEN :startTime AND :endTime AND ts.start_time <> :endTime) OR " +
                   "        (ts.end_time BETWEEN :startTime AND :endTime AND ts.end_time <> :startTime) OR " +
                   "        (:startTime < ts.start_time AND :endTime > ts.end_time) " +
                   "    )" +
                   ") ORDER BY p.korean_nickname ASC",
           nativeQuery = true)
    List<Object[]> findAvailableWorkersNative(@Param("date") LocalDate date, 
                                            @Param("startTime") String startTime, 
                                            @Param("endTime") String endTime);
    
    /**
     * 1. 특정 기간 동안의 작업자별 근태 요약 정보를 조회합니다. (Native Query)
     * - VARCHAR(5) 타입의 시간을 DATETIME으로 명시적 변환하여 분 단위 차이를 계산합니다.
     */
    @Query(value =
        "SELECT " +
        "    p.id, " +
        "    p.korean_nickname AS nickname, " +
        "    c.name, " +
        "    p.gender, " +
        "    CONCAT(p.addr1, ' ', p.addr2) AS address, " +
        "    COALESCE( " +
        "        SUM(TIMESTAMPDIFF(MINUTE, STR_TO_DATE(s.start_time, '%H:%i'), STR_TO_DATE(s.end_time, '%H:%i')) / 60.0), 0 " + // ★ 수정된 부분
        "    ) AS total_hours, " +
        "    COALESCE( " +
        "        SUM( " +
        "            (TIMESTAMPDIFF(MINUTE, STR_TO_DATE(s.start_time, '%H:%i'), STR_TO_DATE(s.end_time, '%H:%i')) / 60.0) * " + // ★ 수정된 부분
        "            (CASE WHEN p.gender = '남' THEN s.price_male ELSE s.price_female END) " +
        "        ), 0 " +
        "    ) AS estimated_salary " +
        "FROM tb_person p " +
        "JOIN tb_country c ON p.country_id = c.id " +
        "LEFT JOIN tb_schedule_person tsp ON p.id = tsp.person_id " +
        "LEFT JOIN tb_schedule s ON tsp.schedule_id = s.id " +
        "WHERE s.schedule_date BETWEEN :startDate AND :endDate " +
        "GROUP BY p.id, p.korean_nickname, c.name, p.gender, p.addr1, p.addr2 " +
        "ORDER BY c.name ASC, p.gender DESC, p.korean_nickname ASC",
        nativeQuery = true)
    List<Object[]> findAttendanceSummary(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    /**
     * 2. 특정 작업자의 특정 기간 동안의 상세 근무 내역을 조회합니다. (Native Query)
     * - VARCHAR(5) 타입의 시간을 DATETIME으로 명시적 변환하여 분 단위 차이를 계산합니다.
     */
    @Query(value =
        "SELECT " +
        "    s.schedule_date, " +
        "    s.work_type, " +
        "    cl.client_name, " +
        "    s.start_time, " +
        "    s.end_time, " +
        "    TIMESTAMPDIFF(MINUTE, STR_TO_DATE(s.start_time, '%H:%i'), STR_TO_DATE(s.end_time, '%H:%i')) / 60.0 AS hours, " + // ★ 수정된 부분
        "    CASE WHEN p.gender = '남' THEN s.price_male ELSE s.price_female END AS unit_pay " +
        "FROM tb_schedule s " +
        "JOIN tb_schedule_person tsp ON s.id = tsp.schedule_id " +
        "LEFT JOIN tb_client cl ON s.client_id = cl.id " +
        "JOIN tb_person p ON tsp.person_id = p.id " + 
        "WHERE tsp.person_id = :personId " +
        "AND s.schedule_date BETWEEN :startDate AND :endDate " +
        "ORDER BY s.schedule_date ASC",
        nativeQuery = true)
    List<Object[]> findAttendanceDetails(@Param("personId") Long personId,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);
}
