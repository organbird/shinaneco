package com.smhrd.shinaneco.service;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.smhrd.shinaneco.entity.AttendanceDetailDTO;
import com.smhrd.shinaneco.entity.AttendanceSummaryDTO;
import com.smhrd.shinaneco.repository.PersonRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final PersonRepository personRepository;

    /**
     * 1. 근태 요약 목록 조회 및 DTO 변환 (LocalDate 필드가 없어 수정 없음)
     */
    public List<AttendanceSummaryDTO> getAttendanceSummary(LocalDate startDate, LocalDate endDate) {
        List<Object[]> results = personRepository.findAttendanceSummary(startDate, endDate);

        return results.stream()
                .map(row -> {
                    Double totalHours = row[5] instanceof Number ? ((Number) row[5]).doubleValue() : 0.0;
                    BigDecimal estimatedSalary = row[6] != null ? new BigDecimal(row[6].toString()) : BigDecimal.ZERO;
                    
                    return new AttendanceSummaryDTO(
                            ((Number) row[0]).longValue(),  // id
                            (String) row[1],                // nickname
                            (String) row[2],                // country (c.country_name)
                            (String) row[3],                // gender
                            (String) row[4],                // address (CONCAT(addr1, addr2))
                            totalHours,                     // totalHours
                            estimatedSalary                 // estimatedSalary
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * 2. 근태 상세 내역 조회 및 DTO 변환 (java.sql.Date -> java.time.LocalDate 변환 로직 추가)
     */
    public List<AttendanceDetailDTO> getAttendanceDetails(Long personId, LocalDate startDate, LocalDate endDate) {
        List<Object[]> results = personRepository.findAttendanceDetails(personId, startDate, endDate);
        
        return results.stream()
                .map(row -> {
                    // ★★★ 수정된 부분: java.sql.Date를 java.time.LocalDate로 변환 ★★★
                    LocalDate scheduleDate = row[0] != null ? ((Date) row[0]).toLocalDate() : null; 
                    
                    Double hours = row[5] instanceof Number ? ((Number) row[5]).doubleValue() : 0.0;
                    BigDecimal unitPay = row[6] != null ? new BigDecimal(row[6].toString()) : BigDecimal.ZERO;
                    
                    return new AttendanceDetailDTO(
                            scheduleDate,                   // date (변환 완료)
                            (String) row[1],                // task (Schedule.work_type)
                            (String) row[2],                // client
                            (String) row[3],                // start
                            (String) row[4],                // end
                            hours,                          // hours
                            unitPay                         // unitPay
                    );
                })
                .collect(Collectors.toList());
    }
}