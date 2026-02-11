package com.smhrd.shinaneco.entity;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tb_schedule")
@Data
@Builder // DTO로부터 엔티티를 생성하는 Builder 패턴을 위해 필수
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor // Builder 패턴을 위해 필수
public class Schedule {
	// 1. 기본 키 (Primary Key)

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDate scheduleDate;

	// 고객 정보
	@ManyToOne

	@JoinColumn(name = "client_id", nullable = false)
	private Client client;

	// 작업 주소

	@Column(nullable = false, length = 500)
	private String workAddress;

	// 작업 시간 (시작)

	@Column(nullable = false, length = 5)
	private String startTime;

	// 작업 시간 (종료)

	@Column(nullable = false, length = 5)
	private String endTime;

	// 작업 형태

	@Column(nullable = true, length = 100)
	private String workType;

	// 비고

	@Column(nullable = true, length = 1000)
	private String note;
	// 3. 인력 및 비용 정보
	// 선택된 작업자 (Person 엔티티) 리스트 (관계의 주인)

	@ManyToMany
	@JoinTable(name = "tb_schedule_person", // 중간 테이블 이름
			joinColumns = @JoinColumn(name = "schedule_id"), inverseJoinColumns = @JoinColumn(name = "person_id"))
	private List<Person> workers;

	// 남자 일당 단가

	@Column(nullable = false)
	private Long priceMale;

	// 여자 일당 단가

	@Column(nullable = false)
	private Long priceFemale;

	// 총 청구 금액

	@Column(nullable = false)
	private Long totalCost;

	// 입금 상태 ('unpaid', 'paid')

	@Column(nullable = false, length = 10)
	private String paymentStatus;

	// 4. 메타 정보

	@CreationTimestamp
	@Column(name = "registered_at", nullable = false, updatable = false)
	private Timestamp registeredAt;

	// =========================================================================
	// DTO 변환 헬퍼 메서드
	// =========================================================================

	/**
	 * ScheduleRegisterDto와 Service 계층에서 조회된 Client 및 Person 엔티티 목록을 받아 Schedule
	 * 엔티티를 생성합니다.
	 */
	public static Schedule fromDto(ScheduleRegisterDto dto, Client client, List<Person> selectedWorkers) {
		return Schedule.builder()
				// DTO의 date(String)을 LocalDate로 변환
				.scheduleDate(LocalDate.parse(dto.getDate()))

				// Service 계층에서 ID를 통해 조회된 엔티티 주입
				.client(client)

				.workAddress(dto.getWorkAddress()).startTime(dto.getStartTime()).endTime(dto.getEndTime())
				.workType(dto.getWorkType()).note(dto.getNote())

				// Service 계층에서 ID 목록을 통해 조회된 Person 엔티티 목록 주입
				.workers(selectedWorkers)

				.priceMale(dto.getPriceMale()).priceFemale(dto.getPriceFemale()).totalCost(dto.getTotalCost())
				.paymentStatus(dto.getPaymentStatus())

				// registeredAt 필드는 @CreationTimestamp에 의해 DB에 저장 시 자동 생성됩니다.
				.build();
	}
}
