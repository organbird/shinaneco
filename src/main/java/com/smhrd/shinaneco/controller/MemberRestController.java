package com.smhrd.shinaneco.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.smhrd.shinaneco.config.FileUploadConfig;
import com.smhrd.shinaneco.entity.Member;
import com.smhrd.shinaneco.entity.PasswordChangeDto;
import com.smhrd.shinaneco.service.MemberService;

import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberRestController {

    private final MemberService memberService;
    
    @Autowired
	FileUploadConfig fileUploadConfig;
    
    
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberResponse {
        private Integer id;
        private String name;
        private String phone;
        
        public MemberResponse(Member member) {
            this.id = member.getId();
            this.name = member.getName();
            this.phone = member.getPhone();
        }
    }
    
    // =======================================================
    // 📢 1. DTO for Patient Assignment Request (신규 추가)
    // =======================================================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PatientAssignmentRequest {
        private Integer memberId; 
        private List<Integer> assignedPatientIds; 
    }
	
    
    @PostMapping(value = "/join", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Member> join(
        @ModelAttribute Member member, 
        @RequestParam("profileImage") MultipartFile profileImage 
    ) {
        try {
            Member savedMember = memberService.save(member, profileImage);
            
            // ✅ FIX: 빌더 패턴 사용. 201 Created 응답.
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMember); 
        } catch (IllegalStateException e) {
            // ✅ FIX: 빌더 패턴 사용. 본문(Body) 없이 상태 코드만 반환 (409 Conflict).
            // 타입 추론 오류를 방지하고, null 대신 build()를 사용하여 명확하게 본문이 없음을 표현.
            return ResponseEntity.status(HttpStatus.CONFLICT).build(); 
        } catch (Exception e) {
            // ✅ FIX: 빌더 패턴 사용. 본문(Body) 없이 상태 코드만 반환 (500 Internal Server Error).
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); 
        }
    }
    
    @PostMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Member> update(
        @ModelAttribute Member member, 
        @RequestParam String oldImgPath,
        @RequestParam("profileImage") MultipartFile profileImage) {
    	
    	System.out.println("member : " + member.toString());
        try {
            Member savedMember = memberService.update(member, profileImage, oldImgPath);
            
            // ✅ FIX: 빌더 패턴 사용. 201 Created 응답.
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMember); 
        } catch (IllegalStateException e) {
            // ✅ FIX: 빌더 패턴 사용. 409 Conflict 응답.
            return ResponseEntity.status(HttpStatus.CONFLICT).build(); 
        } catch (Exception e) {
            // ✅ FIX: 빌더 패턴 사용. 500 Internal Server Error 응답.
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); 
        }
    }

    // --- R (Read: 전체 회원 조회) ---
    @GetMapping
    public ResponseEntity<List<Member>> getAllMembers() {
        // ✅ FIX: 빌더 패턴 사용. 200 OK 응답.
        return ResponseEntity.ok(memberService.findAll()); 
    }
    
    // --- R (Read: 회원 상세 조회 - ID) ---
    @GetMapping("/member/{userId}")
    public ResponseEntity<Member> getMemberByUserId(@PathVariable String userId) {
        return memberService.findByUserId(userId)
                // 성공 시: 200 OK
                .map(ResponseEntity::ok) 
                // 실패 시: 404 Not Found (본문 없음)
                // ✅ FIX: notFound().build() 사용.
                .orElseGet(() -> ResponseEntity.notFound().build()); 
    }
    
    // --- R (Read: 회원 상세 조회 - ID) ---
    @PostMapping("/member")
    public ResponseEntity<Member> getMemberByUserId2(@RequestParam String userId){
    	System.out.println("getMemberByUserId2 " + userId);
        return memberService.findByUserId(userId)
                // 성공 시: 200 OK
                .map(ResponseEntity::ok)
                // 실패 시: 404 Not Found (본문 없음)
                // ✅ FIX: notFound().build() 사용.
                .orElseGet(() -> ResponseEntity.notFound().build()); 
    }
    
    @GetMapping("/checkId")
	public boolean checkId(@RequestParam String userId) {
    	System.out.println("checkId : " + userId);
		Optional<Member> member = memberService.findByUserId(userId);
		if(!member.isEmpty()) {			
			return false;
		} else {			
			return true;
		}
	}

    // --- D (Delete: 회원 삭제) ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMember(@PathVariable Integer id) {
        memberService.delete(id);
        // ✅ FIX: noContent().build() 사용 (204 No Content).
        return ResponseEntity.noContent().build(); 
    }
    
 // --- 마이페이지 데이터 조회 API ---
    @GetMapping("/profile")
    public ResponseEntity<Member> getMemberProfile(HttpSession session) {
        
        String userId = (String)session.getAttribute("userId"); 
        
        try {
            Member memberInfo = memberService.getMemberProfile(userId);
            // 조회된 DTO를 JSON 형태로 반환
            return ResponseEntity.ok(memberInfo);
            
        } catch (IllegalArgumentException e) {
            // 사용자를 찾을 수 없는 경우 404 Not Found 반환
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * [POST] 비밀번호 변경
     * URL: /api/user/change-password
     */
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(
            @ModelAttribute PasswordChangeDto passwordDto,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();
        String userId = authentication.getName(); 

        // 1. DTO 유효성 검사 (서버에서 최종 확인)
        if (!passwordDto.getNew_pw().equals(passwordDto.getConfirm_new_pw())) {
            response.put("success", false);
            response.put("message", "새 비밀번호와 확인 비밀번호가 일치하지 않습니다.");
            return ResponseEntity.ok(response);
        }

        try {
            boolean result = memberService.changePassword(userId, passwordDto);

            if (result) {
                response.put("success", true);
                response.put("message", "비밀번호가 성공적으로 변경되었습니다.");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "비밀번호 변경 실패: 현재 비밀번호가 일치하지 않습니다.");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response); 
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "서버 오류: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    @PostMapping("/find-password")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> findPassword(
            @RequestParam("name") String name,
            @RequestParam("username") String username,
            @RequestParam("phone") String phone) {

        Map<String, Object> response = new HashMap<>();
        
        // 1. 회원 정보 일치 여부 확인 (서비스 호출 전)
        Optional<Member> memberOpt = memberService.findByUserIdAndNameAndPhone(username, name, phone);

        if (memberOpt.isEmpty()) {
            // 💡 보안: 회원 정보가 일치하지 않아도, 일치하는 회원이 없다는 일반적인 메시지를 반환
            response.put("success", false);
            response.put("message", "입력 정보와 일치하는 회원 정보를 찾을 수 없습니다. 다시 확인해주세요.");
            return ResponseEntity.badRequest().body(response);
        }

        // 2. 회원 정보가 일치하면 비밀번호 재설정 및 메일 전송 시도
        boolean isMailSent = memberService.findAndResetPassword(username, name, phone);

        if (isMailSent) {
            // 성공: 임시 비밀번호 발급 및 메일 전송 성공
            response.put("success", true);
            response.put("message", "임시 비밀번호가 " + username + "으로 성공적으로 발송되었습니다. 메일함을 확인해주세요.");
            return ResponseEntity.ok(response);
        } else {
            // 실패: 임시 비밀번호 발급은 성공했으나, 메일 전송 실패
            // 💡 구체적인 피드백 제공
            response.put("success", false);
            response.put("message", "임시 비밀번호 발급은 완료되었으나, 메일 전송에 실패했습니다. 이메일 주소를 다시 확인하거나 관리자에게 문의해주세요.");
            // 메일 서버 문제일 가능성이 높으므로, 500 에러를 반환하는 것이 더 적절할 수 있습니다.
            return ResponseEntity.status(500).body(response);
        }
    }
}