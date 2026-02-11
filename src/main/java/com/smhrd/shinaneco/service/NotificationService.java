package com.smhrd.shinaneco.service;

import com.smhrd.shinaneco.entity.*;
import com.smhrd.shinaneco.repository.MemberRepository;
import com.smhrd.shinaneco.repository.NotificationRepository;
import com.smhrd.shinaneco.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ScheduleRepository scheduleRepository;
    private final MemberRepository memberRepository;

    /**
     * 회원의 알림 목록 조회
     */
    public List<NotificationDTO> getNotifications(Long memberId) {
        List<Notification> notifications = notificationRepository.findAllNotificationsForMember(memberId);
        return notifications.stream()
                .map(NotificationDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 읽지 않은 알림 개수
     */
    public Long getUnreadCount(Long memberId) {
        return notificationRepository.countUnreadForMember(memberId);
    }

    /**
     * 알림 읽음 처리
     */
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setIsRead(true);
            notificationRepository.save(notification);
        });
    }

    /**
     * 모든 알림 읽음 처리
     */
    @Transactional
    public void markAllAsRead(Long memberId) {
        notificationRepository.markAllAsRead(memberId);
    }

    /**
     * 알림 생성
     */
    @Transactional
    public Notification createNotification(String type, String title, String message, Long relatedId, String relatedType, Member member) {
        Notification notification = Notification.builder()
                .notificationType(type)
                .title(title)
                .message(message)
                .relatedId(relatedId)
                .relatedType(relatedType)
                .member(member)
                .isRead(false)
                .build();

        return notificationRepository.save(notification);
    }

    /**
     * 미수금 알림 생성 (스케줄러에서 호출)
     * 매일 오전 9시에 실행
     */
    @Scheduled(cron = "0 0 9 * * *")
    @Transactional
    public void generateUnpaidNotifications() {
        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysAgo = today.minusDays(30);

        // 30일 이상 미수금 상태인 스케줄 조회
        List<Schedule> unpaidSchedules = scheduleRepository.findByScheduleDateBetweenOrderByScheduleDateAscStartTimeAsc(thirtyDaysAgo, today)
                .stream()
                .filter(s -> "unpaid".equals(s.getPaymentStatus()))
                .toList();

        // 모든 관리자에게 알림 생성 (간단하게 모든 회원에게)
        List<Member> members = memberRepository.findAll();

        for (Schedule schedule : unpaidSchedules) {
            String title = "미수금 알림";
            String message = String.format("%s 고객의 %s 스케줄이 미입금 상태입니다. (금액: %,d원)",
                    schedule.getClient() != null ? schedule.getClient().getClientName() : "미지정",
                    schedule.getScheduleDate().toString(),
                    schedule.getTotalCost() != null ? schedule.getTotalCost() : 0);

            for (Member member : members) {
                createNotification("UNPAID", title, message, schedule.getId(), "SCHEDULE", member);
            }
        }
    }

    /**
     * 오늘 스케줄 알림 (스케줄러에서 호출)
     * 매일 오전 8시에 실행
     */
    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void generateScheduleReminders() {
        LocalDate today = LocalDate.now();
        List<Schedule> todaySchedules = scheduleRepository.findByScheduleDateOrderByStartTimeAsc(today);

        if (todaySchedules.isEmpty()) return;

        List<Member> members = memberRepository.findAll();

        String title = "오늘 스케줄 알림";
        String message = String.format("오늘 총 %d건의 스케줄이 있습니다.", todaySchedules.size());

        for (Member member : members) {
            createNotification("SCHEDULE", title, message, null, null, member);
        }
    }
}
