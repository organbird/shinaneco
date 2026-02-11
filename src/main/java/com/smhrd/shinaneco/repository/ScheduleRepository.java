package com.smhrd.shinaneco.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.smhrd.shinaneco.entity.Schedule;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

	
	/**
     * [API 9] 시작일과 종료일 사이의 모든 일정을 조회합니다. (주간/월간 달력용)
     */
    List<Schedule> findByScheduleDateBetweenOrderByScheduleDateAscStartTimeAsc(LocalDate startDate, LocalDate endDate);

    /**
     * [API 10] 특정 날짜의 모든 일정을 조회합니다. (오늘의 일정 테이블용)
     */
    List<Schedule> findByScheduleDateOrderByStartTimeAsc(LocalDate date);
    
    /**
     * 특정 날짜의 모든 일정을 조회합니다.
     */
    List<Schedule> findByScheduleDate(LocalDate scheduleDate);
    
    /**
     * 특정 기간(시작일, 종료일)의 일정을 조회합니다. (주간 일정 뷰 등에 사용)
     */
    List<Schedule> findByScheduleDateBetween(LocalDate startDate, LocalDate endDate);
    
    /**
     * 특정 날짜의 스케줄과 관련된 모든 엔티티(Client, Person)를 EAGER 로딩으로 조회합니다.
     */
    
    @Query("SELECT s FROM Schedule s " + 
           "JOIN FETCH s.client c " + // Client를 즉시 로딩
           "JOIN FETCH s.workers w " + // Workers를 즉시 로딩
           "WHERE s.scheduleDate = :scheduleDate " + 
           "ORDER BY s.startTime ASC")
    List<Schedule> findSchedulesWithWorkersByDate(@Param("scheduleDate") LocalDate scheduleDate);

	Optional<Schedule> findScheduleWithWorkersById(Long scheduleId);
	
	// 특정 고객의 모든 스케줄 (이용 내역)을 날짜 내림차순으로 조회
    List<Schedule> findByClientIdOrderByScheduleDateDesc(Long clientId);
	
	
}