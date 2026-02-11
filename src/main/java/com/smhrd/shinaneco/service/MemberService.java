package com.smhrd.shinaneco.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.smhrd.shinaneco.config.FileUploadConfig;
import com.smhrd.shinaneco.entity.Member;
import com.smhrd.shinaneco.entity.PasswordChangeDto;
import com.smhrd.shinaneco.repository.MemberRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
@Transactional(readOnly = true) // 기본적으로 읽기 전용 트랜잭션 적용
public class MemberService {
	PasswordEncoder passwordEncoder;
    private final MemberRepository memberRepository;
    private final EmailService emailService;
    
    
    @Autowired
	FileUploadConfig fileUploadConfig;

    // --- C (Create: 회원 가입/저장) ---
    @Transactional
    public Member save(Member member, MultipartFile profileImage) {
        // 1. 비즈니스 로직: ID 중복 검사
        if (memberRepository.existsByUserId(member.getUserId())) {
            throw new IllegalStateException("이미 존재하는 회원 아이디입니다: " + member.getUserId());
        }
        
        String password = member.getPassword();
        String encPassword = passwordEncoder.encode(password);
        member.setPassword(encPassword);
        // 2. 저장 (CREATE)
        
        String imgPath = null;
		String uploadDir = fileUploadConfig.getUploadDir();

		if (profileImage != null && !profileImage.isEmpty()) {
			// 이미지가 들어 왔을 때 파일의 이름 설정
			// 랜덤 ID 값 설정
			// UUID(Universally Unique IDentifier)
			String fileName = UUID.randomUUID() + "_" + profileImage.getOriginalFilename();

			// 경로 설정 -> 데이터 저장시 -> C:/upload/uuid이름지어진파일명.jpg
			// uploadDir + fileName
			// OS 에 따라 윈도우는 \ 리눅스나 맥 /
			// OS 에 따라 경로 구분 자동처리
			String filePath = Paths.get(uploadDir, fileName).toString();

			// 만약에 디렉토리가 없으면 생성하는 코드
			File dir = new File(uploadDir);
			if (!dir.exists()) {
				// 폴더가 존재하지 않으면
				dir.mkdir();
			}

			// image.transferTo(new File(경로)) --> 해당 경로에 이미지 삽입 코드
			try {
				profileImage.transferTo(new File(filePath));
				imgPath = "/uploads/" + fileName;
			} catch (IllegalStateException e) {
				e.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			}
			member.setProfileImg(imgPath);
		}
        member.setRole("ADMIN");
        Member savedMember = memberRepository.save(member);
        return savedMember; 
    }

    // --- R (Read: 단일 회원 조회 - PK) ---
    public Optional<Member> findById(Integer id) {
        return memberRepository.findById(id);
    }
    
    /**
     * 사용자 ID로 마이페이지에 표시할 정보를 조회합니다.
     * @param userId 현재 로그인된 사용자 ID (세션에서 가져옴)
     * @return MemberResponseDto
     */
    @Transactional(readOnly = true) // 조회만 하므로 readOnly 설정
    public Member getMemberProfile(String userId) {
        Member member = memberRepository.findByUserId(userId)
                            .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. ID: " + userId));
        
        return member;
    }

    // --- R (Read: 단일 회원 조회 - user_id) ---
    public Optional<Member> findByUserId(String userId) {
        return memberRepository.findByUserId(userId);
    }

    // --- R (Read: 전체 회원 조회) ---
    public List<Member> findAll() {
        return memberRepository.findAll();
    }

    // --- U (Update: 회원 정보 수정) ---
    @Transactional
    public Member update(Member member, MultipartFile profileImage, String oldImgPath) {
    	Member existMember = memberRepository.findById(member.getId())
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다. ID: " + member.getId()));
    	
    	existMember.setAddr1(member.getAddr1());
    	existMember.setAddr2(member.getAddr2());
    	existMember.setZipCode(member.getZipCode());
    	existMember.setDob(member.getDob());
    	existMember.setPhone(member.getPhone());
    	existMember.setBankName(member.getBankName());
    	existMember.setBanking(member.getBanking());
    	
        String imgPath = null;
		String uploadDir = fileUploadConfig.getUploadDir();

		if (profileImage != null && !profileImage.isEmpty()) {
			if (!oldImgPath.isEmpty() && oldImgPath != null) {
				// 경로 접근
				Path oldPath = Paths.get(uploadDir, oldImgPath.replace("/uploads/", ""));
				// 이미지 삭제
				try {
					Files.deleteIfExists(oldPath);
				} catch (IOException e) {
					e.printStackTrace();
				}

			}
			// 이미지가 들어 왔을 때 파일의 이름 설정
			// 랜덤 ID 값 설정
			// UUID(Universally Unique IDentifier)
			String fileName = UUID.randomUUID() + "_" + profileImage.getOriginalFilename();

			// 경로 설정 -> 데이터 저장시 -> C:/upload/uuid이름지어진파일명.jpg
			// uploadDir + fileName
			// OS 에 따라 윈도우는 \ 리눅스나 맥 /
			// OS 에 따라 경로 구분 자동처리
			String filePath = Paths.get(uploadDir, fileName).toString();

			// 만약에 디렉토리가 없으면 생성하는 코드
			File dir = new File(uploadDir);
			if (!dir.exists()) {
				// 폴더가 존재하지 않으면
				dir.mkdir();
			}

			// image.transferTo(new File(경로)) --> 해당 경로에 이미지 삽입 코드
			try {
				profileImage.transferTo(new File(filePath));
				imgPath = "/uploads/" + fileName;
			} catch (IllegalStateException e) {
				e.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			}
			existMember.setProfileImg(imgPath);
		}
        
        Member savedMember = memberRepository.save(existMember);
        
        
        return savedMember;
    }

    // --- D (Delete: 회원 삭제) ---
    @Transactional
    public void delete(Integer id) {
        memberRepository.deleteById(id);
    }
	
    public List<Member> findByRole(String role) {
        return memberRepository.findByRole(role);
    }
    
    /**
     * 사용자 비밀번호를 변경합니다.
     * @param userId 현재 로그인된 사용자 ID
     * @param dto 현재 비밀번호, 새 비밀번호 정보
     * @return 비밀번호 변경 성공 여부
     */
    @Transactional
    public boolean changePassword(String userId, PasswordChangeDto dto) {
        
        Member member = memberRepository.findByUserId(userId)
                            .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        if (passwordEncoder == null) {
             throw new IllegalStateException("PasswordEncoder가 설정되지 않았습니다. 보안 설정을 확인하세요.");
        }
        
        // 1. 현재 비밀번호 검증
        if (!passwordEncoder.matches(dto.getCurrent_pw(), member.getPassword())) {
            return false; // 현재 비밀번호 불일치
        }
        
        // 2. 새 비밀번호 해싱 및 설정
        String newHashedPassword = passwordEncoder.encode(dto.getNew_pw());
        member.setPassword(newHashedPassword);
        
        // JPA의 Dirty Checking으로 자동 저장
        return true;
    }
    
    @Transactional
    public boolean findAndResetPassword(String userId, String name, String phone) {
        Optional<Member> memberOpt = memberRepository.findByUserIdAndNameAndPhone(userId, name, phone);

        if (memberOpt.isEmpty()) {
            return true; // 회원 정보 불일치 시에도 'true' 반환 (Controller에서 처리)
        }

        Member member = memberOpt.get();

        String tempPassword = UUID.randomUUID().toString().substring(0, 8);
        String encodedPassword = passwordEncoder.encode(tempPassword);
        
        member.setPassword(encodedPassword); 

        // 💡 HTML 템플릿에 사용할 수 있도록 member.getName()을 추가하여 호출
        boolean isMailSent = emailService.sendTempPassword(member.getUserId(), tempPassword, member.getName());

        return isMailSent; 
    }

	public Optional<Member> findByUserIdAndNameAndPhone(String username, String name, String phone) {
		return memberRepository.findByUserIdAndNameAndPhone(username, name, phone);		
	}
}