package com.smhrd.shinaneco.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smhrd.shinaneco.entity.AttendanceDetailDTO;
import com.smhrd.shinaneco.entity.AttendanceSummaryDTO;
import com.smhrd.shinaneco.service.AttendanceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceRestController {

    private final AttendanceService attendanceService;

    /**
     * GET /api/attendance/summary?startDate=...&endDate=...
     * 기간별 근태 요약 목록 조회
     */
    @GetMapping("/summary")
    public ResponseEntity<List<AttendanceSummaryDTO>> getSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<AttendanceSummaryDTO> summaryList = attendanceService.getAttendanceSummary(startDate, endDate);
        return ResponseEntity.ok(summaryList);
    }

    /**
     * GET /api/attendance/details/{personId}?startDate=...&endDate=...
     * 특정 작업자의 기간별 근태 상세 내역 조회
     */
    @GetMapping("/details/{personId}")
    public ResponseEntity<List<AttendanceDetailDTO>> getDetails(
            @PathVariable Long personId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<AttendanceDetailDTO> detailList = attendanceService.getAttendanceDetails(personId, startDate, endDate);
        return ResponseEntity.ok(detailList);
    }
}