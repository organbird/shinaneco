package com.smhrd.shinaneco.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smhrd.shinaneco.entity.Client;
import com.smhrd.shinaneco.entity.ClientListResponse;
import com.smhrd.shinaneco.entity.ClientRegistrationDto;
import com.smhrd.shinaneco.entity.ScheduleDetailResponse;
import com.smhrd.shinaneco.entity.ScheduleUpdateDto;
import com.smhrd.shinaneco.service.ClientService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/client")
public class ClientRestController {
	private final ClientService clientService;
	
    // 고객 목록 페이지 (GET /client/list) - (동일)
    @GetMapping("/list")
    public String clientList(Model model) {
        List<Client> clients = clientService.findAllClients();
        model.addAttribute("clients", clients);
        return "client/list";
    }
    
    /**
     * GET: 고객 등록 페이지 로드
     */
    @GetMapping("/add")
    public String showClientAddForm(Model model) {
        // DTO 객체가 이미 Model에 없으면 새로 추가
        if (!model.containsAttribute("client")) {
            model.addAttribute("client", new ClientRegistrationDto());
        }
        return "client/add"; // clientAdd.html 템플릿 반환
    }

    /**
     * POST: 고객 등록 처리
     */
    @PostMapping("/add")
    public String registerClient(@ModelAttribute("client") ClientRegistrationDto dto,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {

        if (bindingResult.hasErrors()) {
            // 유효성 검사 실패 시
            redirectAttributes.addFlashAttribute("errorMessage", "입력 항목을 다시 확인해주세요.");
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.client", bindingResult);
            redirectAttributes.addFlashAttribute("client", dto); // 기존 입력 데이터 유지
            return "redirect:/client/add";
        }

        try {
            // 연락처에서 하이픈 제거 (DTO Setter에서 이미 처리됨)
            String cleanedPhone = dto.getPhoneNumber(); 

            // 1차 중복 확인 (서버측 최종 검증)
            if (clientService.isCombinationDuplicate(dto.getClientName(), cleanedPhone)) {
                 throw new IllegalStateException("해당 고객명과 연락처 조합은 이미 등록되어 있습니다.");
            }

            clientService.registerClient(dto);
            
            // 성공 시 목록 페이지로 리다이렉트
            redirectAttributes.addFlashAttribute("successMessage", "고객 등록이 완료되었습니다.");
            return "redirect:/client/list"; 

        } catch (IllegalStateException e) {
            // 중복 등의 비즈니스 로직 오류 처리
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("client", dto); // 기존 입력 데이터 유지
            return "redirect:/client/add";
        } catch (Exception e) {
            // 기타 서버 오류 처리
            redirectAttributes.addFlashAttribute("errorMessage", "고객 등록 중 오류가 발생했습니다: " + e.getMessage());
            redirectAttributes.addFlashAttribute("client", dto); 
            return "redirect:/client/add";
        }
    }

    

    // --- 고객 수정 로직 (clientEdit.html) ---

    // 고객 수정 페이지 (GET /client/edit/{id}) - (동일)
    @GetMapping("/edit/{id}")
    public String clientEditForm(@PathVariable Long id, Model model) {
        Client client = clientService.findClientById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid client Id:" + id));
        model.addAttribute("client", client);
        return "client/clientEdit"; 
    }

    

    // 고객 삭제 처리 (POST /client/delete/{id}) - (동일)
    @PostMapping("/delete/{id}")
    public String clientDelete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        clientService.deleteClient(id);
        redirectAttributes.addFlashAttribute("successMessage", "고객 정보가 성공적으로 삭제되었습니다.");
        return "redirect:/client/list";
    }

    // --- 💡 API: 고객명 + 연락처 조합 중복 체크 엔드포인트 ---

    /**
     * API: 고객명/회사명과 연락처 조합 중복 체크
     * @param name 체크할 고객명/회사명
     * @param phone 체크할 연락처
     * @param id 수정 시 본인 제외를 위한 ID (등록 시 null)
     * @return 중복 여부 (true: 중복됨, false: 사용 가능)
     */
    @GetMapping("/api/check-combination")
    @ResponseBody
    public boolean checkCombinationDuplicate(@RequestParam String name, @RequestParam String phone, @RequestParam(required = false) Long id) {
        if (id == null) {
            return clientService.findClientByCombination(name, phone).isPresent(); // 등록 시 중복 체크
        } else {
            return clientService.findClientByCombinationAndIdNot(name, phone, id).isPresent(); // 수정 시 중복 체크
        }
    }


    /**
     * API: 고객 상세 정보 조회 (Modal용) - (동일)
     */
    @GetMapping("/api/detail/{id}")
    @ResponseBody
    public Client getClientDetail(@PathVariable Long id) {
        return clientService.findClientById(id)
                .orElse(null);
    }
    
 // =========================================================================
    // A. 고객 목록 API
    // =========================================================================

    /**
     * 고객 목록 조회 (메인 테이블)
     * GET /api/client/getClientList?search=김민수&status=unpaid&startDate=2025-01-01&endDate=2025-12-31
     */
    @GetMapping("/getClientList")
    public ResponseEntity<List<ClientListResponse>> getClientList(
        @RequestParam(value = "search", required = false) String searchName,
        @RequestParam(value = "status", required = false) String paymentStatus,
        @RequestParam(value = "startDate", required = false) String startDate,
        @RequestParam(value = "endDate", required = false) String endDate) {
        
        List<ClientListResponse> list = clientService.getClientList(searchName, paymentStatus, startDate, endDate);
        return ResponseEntity.ok(list);
    }
    
    // =========================================================================
    // B. 스케줄 상세 (이용 내역) API
    // =========================================================================

    /**
     * 특정 고객의 이용 내역(스케줄) 상세 조회
     * GET /api/client/1/details
     */
    @GetMapping("/{clientId}/details")
    public ResponseEntity<List<ScheduleDetailResponse>> getScheduleDetails(@PathVariable Long clientId) {
        List<ScheduleDetailResponse> details = clientService.getScheduleDetails(clientId);
        return ResponseEntity.ok(details);
    }

    /**
     * 스케줄 (이용 내역)의 총 금액 및 입금 상태 수정
     * PUT /api/client/schedule/101
     */
    @PutMapping("/schedule/{scheduleId}")
    public ResponseEntity<ScheduleDetailResponse> updateSchedule(@PathVariable Long scheduleId, 
                                                                 @RequestBody @Valid ScheduleUpdateDto dto) {
        try {
            ScheduleDetailResponse updatedSchedule = clientService.updateSchedule(scheduleId, dto);
            return ResponseEntity.ok(updatedSchedule);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 스케줄 (이용 내역) 삭제
     * DELETE /api/client/schedule/101
     */
    @DeleteMapping("/schedule/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long scheduleId) {
        try {
            clientService.deleteSchedule(scheduleId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
