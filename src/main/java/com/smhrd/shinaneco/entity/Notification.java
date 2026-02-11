package com.smhrd.shinaneco.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * 알림 엔티티
 */
@Entity
@Table(name = "tb_notification")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 알림 유형: UNPAID(미수금), SCHEDULE(스케줄), SYSTEM(시스템)
    @Column(nullable = false)
    private String notificationType;

    // 알림 제목
    @Column(nullable = false)
    private String title;

    // 알림 내용
    @Column(columnDefinition = "TEXT")
    private String message;

    // 관련 엔티티 ID (스케줄ID, 고객ID 등)
    private Long relatedId;

    // 관련 엔티티 타입 (SCHEDULE, CLIENT, PERSON)
    private String relatedType;

    // 읽음 여부
    @Column(nullable = false)
    @Builder.Default
    private Boolean isRead = false;

    // 생성 시간
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // 대상 회원 (null이면 전체)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
