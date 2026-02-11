package com.smhrd.shinaneco.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smhrd.shinaneco.entity.Member;

// tb_member
@Repository
public interface MemberRepository extends JpaRepository<Member, Integer> {
    Optional<Member> findByUserId(String userId);
    boolean existsByUserId(String userId);	
	
	List<Member> findByRole(String role);
	List<Member> findByRoleAndIdNotIn(String role, List<Integer> assignedPatientIds);
	// ⭐️ 배정된 환자 조회: role이 'USER'이면서, ID가 assignedIds 목록에 포함된 Member를 조회
    List<Member> findByRoleAndIdIn(String role, List<Integer> assignedIds);
    
    /**
     * 아이디(이메일), 이름, 휴대폰 번호가 모두 일치하는 회원을 조회합니다.
     * 비밀번호 찾기에 사용됩니다.
     * @param userId 회원 아이디 (이메일)
     * @param name 회원 이름
     * @param phone 회원 휴대폰 번호
     * @return 일치하는 Member 객체를 Optional로 반환
     */
    Optional<Member> findByUserIdAndNameAndPhone(String userId, String name, String phone);
}