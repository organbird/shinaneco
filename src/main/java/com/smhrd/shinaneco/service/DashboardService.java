package com.smhrd.shinaneco.service;

import com.smhrd.shinaneco.entity.DashboardStatsDTO;
import com.smhrd.shinaneco.entity.Schedule;
import com.smhrd.shinaneco.repository.ClientRepository;
import com.smhrd.shinaneco.repository.PersonRepository;
import com.smhrd.shinaneco.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ScheduleRepository scheduleRepository;
    private final PersonRepository personRepository;
    private final ClientRepository clientRepository;

    /**
     * 대시보드 통계 데이터 조회
     */
    public DashboardStatsDTO getDashboardStats() {
        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(today);
        LocalDate monthStart = currentMonth.atDay(1);
        LocalDate monthEnd = currentMonth.atEndOfMonth();

        // 이번 달 스케줄 조회
        List<Schedule> monthlyScheduleList = scheduleRepository.findByScheduleDateBetweenOrderByScheduleDateAscStartTimeAsc(monthStart, monthEnd);

        // 이번 달 총 매출 (paid + unpaid 모두 포함)
        Long monthlyRevenue = monthlyScheduleList.stream()
                .mapToLong(s -> s.getTotalCost() != null ? s.getTotalCost() : 0L)
                .sum();

        // 완료된 스케줄 수 (paid 상태)
        Long completedSchedules = monthlyScheduleList.stream()
                .filter(s -> "paid".equals(s.getPaymentStatus()))
                .count();

        // 미수금 정보 (unpaid 상태)
        List<Schedule> unpaidSchedules = monthlyScheduleList.stream()
                .filter(s -> "unpaid".equals(s.getPaymentStatus()))
                .toList();

        Long unpaidTotal = unpaidSchedules.stream()
                .mapToLong(s -> s.getTotalCost() != null ? s.getTotalCost() : 0L)
                .sum();

        Long unpaidCount = (long) unpaidSchedules.size();

        // 인력 통계
        Long totalWorkers = personRepository.count();

        // 이번 달 활동 인력 (스케줄에 배정된 인력)
        Long activeWorkers = monthlyScheduleList.stream()
                .flatMap(s -> s.getWorkers() != null ? s.getWorkers().stream() : java.util.stream.Stream.empty())
                .distinct()
                .count();

        // 오늘 스케줄에 배정된 인력 수 (휴무 아닌 인력)
        List<Schedule> todaySchedules = scheduleRepository.findByScheduleDateOrderByStartTimeAsc(today);
        Long workingToday = todaySchedules.stream()
                .flatMap(s -> s.getWorkers() != null ? s.getWorkers().stream() : java.util.stream.Stream.empty())
                .distinct()
                .count();

        Long holidayWorkers = totalWorkers - workingToday;

        // 고객 통계
        Long totalClients = clientRepository.count();

        // 이번 달 스케줄 수
        Long monthlySchedulesCount = (long) monthlyScheduleList.size();

        // 오늘 스케줄 수
        Long todaySchedulesCount = (long) todaySchedules.size();

        return DashboardStatsDTO.builder()
                .monthlyRevenue(monthlyRevenue)
                .completedSchedules(completedSchedules)
                .unpaidTotal(unpaidTotal)
                .unpaidCount(unpaidCount)
                .totalWorkers(totalWorkers)
                .activeWorkers(activeWorkers)
                .holidayWorkers(holidayWorkers)
                .totalClients(totalClients)
                .monthlySchedules(monthlySchedulesCount)
                .todaySchedules(todaySchedulesCount)
                .build();
    }
}
