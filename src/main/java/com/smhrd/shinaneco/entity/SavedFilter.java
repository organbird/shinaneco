package com.smhrd.shinaneco.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * 저장된 검색 필터 엔티티
 */
@Entity
@Table(name = "tb_saved_filter")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedFilter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 필터 이름
    @Column(nullable = false)
    private String filterName;

    // 필터 유형: SCHEDULE, CLIENT, PERSON, ATTENDANCE
    @Column(nullable = false)
    private String filterType;

    // 필터 조건 (JSON 형태로 저장)
    @Column(columnDefinition = "TEXT")
    private String filterJson;

    // 소유자 회원
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    // 생성 시간
    private LocalDateTime createdAt;

    // 수정 시간
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
