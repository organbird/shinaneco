package com.smhrd.shinaneco.entity;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.Period;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "tb_member")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@ToString
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // 회원 식별자 (PK)

    @Column(name = "user_id", nullable = false, unique = true, length = 50)
    private String userId; // 회원 아이디(email로 받음)

    @Column(nullable = false, length = 255)
    private String password;
    
    // 생년월일: 시간대 정보가 필요 없는 순수 날짜 타입 사용
    @Column(name = "date_of_birth", nullable = true)
    private LocalDate dob;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(name = "zip_code", nullable = false, length = 6)
    private String zipCode;

    @Column(nullable = false, length = 255)
    private String addr1;

    @Column(nullable = false, length = 255)
    private String addr2;

    @Column(nullable = true)
    private String bankName; // 은행명
    
    @Column(name = "banking", nullable = true)
    private String banking; // 계좌번호

    @Column(nullable = false, length = 6)
    private String role; // 사용자 권한(USER,ADMIN)

    @CreationTimestamp
    @Column(name = "joined_at", nullable = false, updatable = false)
    private Timestamp joinedAt;
    
    @Column(name = "profile_image", nullable = true, length = 255)
    private String profileImg;

    // 회원 정보 수정을 위한 메서드
    public void update(String password, String name, String phone, String zipCode, String addr1, String addr2, String profileImg) {
        this.password = password;
        this.name = name;
        this.phone = phone;
        this.zipCode = zipCode;
        this.addr1 = addr1;
        this.addr2 = addr2;
        this.profileImg = profileImg;
    }
    
    /**
     * 생년월일을 기준으로 현재 만 나이를 계산하여 반환합니다.
     * 이 값은 DB 컬럼으로 저장되지 않는 파생 데이터(Derived Data)입니다.
     * @return 현재 만 나이
     */
    // @Transient 어노테이션을 사용하여 JPA에게 DB 컬럼이 아님을 명시할 수도 있습니다.
    public Integer getAge() {
        if (this.dob == null) {
            return null;
        }
        // LocalDate.now()와 dob 사이의 기간(Period)을 계산하여 연도(Years)를 가져옵니다.
        return Period.between(this.dob, LocalDate.now()).getYears();
    }
}