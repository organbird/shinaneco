package com.smhrd.shinaneco.repository;

import com.smhrd.shinaneco.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 특정 회원의 알림 목록 (최신순)
    List<Notification> findByMemberIdOrderByCreatedAtDesc(Integer memberId);

    // 특정 회원의 읽지 않은 알림 목록
    List<Notification> findByMemberIdAndIsReadFalseOrderByCreatedAtDesc(Integer memberId);

    // 전체 알림 (회원 ID가 null인 것) 포함 조회
    @Query("SELECT n FROM Notification n WHERE n.member.id = :memberId OR n.member IS NULL ORDER BY n.createdAt DESC")
    List<Notification> findAllNotificationsForMember(@Param("memberId") Long memberId);

    // 읽지 않은 알림 개수
    Long countByMemberIdAndIsReadFalse(Integer memberId);

    // 전체 읽지 않은 알림 개수 (회원별 + 공용)
    @Query("SELECT COUNT(n) FROM Notification n WHERE (n.member.id = :memberId OR n.member IS NULL) AND n.isRead = false")
    Long countUnreadForMember(@Param("memberId") Long memberId);

    // 모든 알림 읽음 처리
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.member.id = :memberId AND n.isRead = false")
    void markAllAsRead(@Param("memberId") Long memberId);

    // 알림 유형별 조회
    List<Notification> findByMemberIdAndNotificationTypeOrderByCreatedAtDesc(Integer memberId, String notificationType);
}
