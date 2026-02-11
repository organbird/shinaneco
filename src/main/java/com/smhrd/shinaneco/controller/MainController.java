package com.smhrd.shinaneco.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.smhrd.shinaneco.entity.Member;
import com.smhrd.shinaneco.service.MemberService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MainController {
	
	private final MemberService memberService;
	
	@GetMapping("/")
	public String index(Model model) {
		// 주의 사항 확장자는 작성하지 않습니다.
		// html 파일명만 가능합니다!
		// boot의 view resolver는 설정이 되어있습니다.
		// html을 실행 하겠다고 코드 작성
		return "login"; // index.html
	}

	@GetMapping("/view/{viewPage}")
	public String displayView(@PathVariable String viewPage) {
		// 주의 사항 확장자는 작성하지 않습니다.
		// html 파일명만 가능합니다!
		// boot의 view resolver는 설정이 되어있습니다.
		// html을 실행 하겠다고 코드 작성
		return "view/" + viewPage; // index.html
	}

	@GetMapping("/login")
	public String login() {
		return "login"; // login.html
	}

	@GetMapping("/signup")
	public String memberAddUser(Model model) {
		// 주의 사항 확장자는 작성하지 않습니다.
		// html 파일명만 가능합니다!
		// boot의 view resolver는 설정이 되어있습니다.
		// html을 실행 하겠다고 코드 작성
		return "signup"; // index.html
	}

	@GetMapping("/member/main")
	public String memberMain(HttpSession session, Model model) { 
		String userId = (String) session.getAttribute("userId");
		Integer memberId = (Integer) session.getAttribute("memberId");
		System.out.println("/member/main userId : " + userId);
		System.out.println("/member/main memberId : " + memberId);
		if (userId != null) {
			model.addAttribute("currentUserId", userId);			
			
			return "member/mainNew"; // index.html
		} else {
			// 세션이 없거나 만료된 경우, 로그인 페이지로 리다이렉트 고려
			return "redirect:/login";			
		}
		
	}

	@GetMapping("/dashboard")
	public String AdminMain(Model model) {
		// 주의 사항 확장자는 작성하지 않습니다.
		// html 파일명만 가능합니다!
		// boot의 view resolver는 설정이 되어있습니다.
		// html을 실행 하겠다고 코드 작성
		return "dashboard"; // index.html
	}
	
	@GetMapping("/person/add")
	public String personAdd() {
		return "person/add"; // login.html
	}
	
	@GetMapping("/person/add2")
	public String personAdd2() {
		return "person/add2"; // login.html
	}
	
	@GetMapping("/person/list")
	public String presonList() {
		return "person/list"; // login.html
	}
	
	@GetMapping("/schedule/scheduleRegister")
	public String scheduleRegister() {
		return "schedule/schedule_register"; // login.html
	}
	
	@GetMapping("/schedule/register")
	public String schduleAdd() {
		return "schedule/register"; // login.html
	}
	
	@GetMapping("/attendance/list")
	public String attendanceList() {
		return "attendance/list"; // login.html
	}
	
	@GetMapping("/mypage/mypage")
	public String mypage(Authentication authentication, Model model) {
		// 1. 현재 로그인된 사용자 ID를 세션/Security에서 가져옵니다.
        String userId = authentication.getName();
		// 2. 서비스에서 사용자 정보를 조회합니다.
        Member memberInfo = memberService.getMemberProfile(userId);
        
        // 3. Thymeleaf/JSP 등 뷰 템플릿으로 데이터를 전달합니다.
        model.addAttribute("member", memberInfo);
		return "mypage/mypage"; // login.html
	}
	
}