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
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tb_person")
@Data
@NoArgsConstructor
public class Person {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 2. 입력 항목

	// 국가
	@ManyToOne
	@JoinColumn(name = "country_id", nullable = false)
	private Country country;

	// 여권번호 (고유)
	@Column(unique = true, nullable = false)
	private String passportNo;

	// 성별
	@Column(nullable = false)
	private String gender; // Male, Female 등

	// 생년월일
	@Column(nullable = false)
	private LocalDate dateOfBirth;

	// 영문이름
	@Column(nullable = false)
	private String englishName;

	// 영문주소
	@Column(nullable = false, length = 500)
	private String englishAddress;

	// 한국닉네임
	@Column(nullable = false)
	private String koreanNickname;

	// 휴대폰번호 (고유)
	@Column(unique = true, nullable = false)
	private String phoneNumber;

	// 한국숙소 - 우편번호
	@Column(nullable = true)
	private String zipCode;

	// 한국숙소 - 기본주소
	@Column(nullable = true, length = 500)
	private String addr1;

	// 한국숙소 - 상세주소

	@Column(nullable = true, length = 500)
	private String addr2;

	// 은행이름	  
	@Column(nullable = true)
	private String bankName;

	// 계좌번호	  
	@Column(nullable = true)
	private String banking;
	
	// 비고 (메모)	
	@Column(nullable = true, length = 1000)
	private String note;

	// 3. 메타 정보
	@CreationTimestamp
	@Column(name = "joined_at", nullable = false, updatable = false)
	private Timestamp joinedAt;
	
	@Column(name = "profile_image", nullable = true, length = 255)
	private String profileImg;
}
