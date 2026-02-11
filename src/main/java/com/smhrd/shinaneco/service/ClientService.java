package com.smhrd.shinaneco.service;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smhrd.shinaneco.entity.Client;
import com.smhrd.shinaneco.entity.ClientListResponse;
import com.smhrd.shinaneco.entity.ClientRegistrationDto;
import com.smhrd.shinaneco.entity.Schedule;
import com.smhrd.shinaneco.entity.ScheduleDetailResponse;
import com.smhrd.shinaneco.entity.ScheduleUpdateDto;
import com.smhrd.shinaneco.entity.WorkAddress;
import com.smhrd.shinaneco.repository.ClientRepository;
import com.smhrd.shinaneco.repository.ScheduleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientService {
	private final ClientRepository clientRepository;
	private final ScheduleRepository scheduleRepository;

	/**
	 * 고객명과 연락처 조합 중복 확인
	 * 
	 * @param clientName  고객명
	 * @param phoneNumber 연락처 (하이픈 없이 순수 숫자)
	 * @return 중복 시 true, 아니면 false
	 */
	public boolean isCombinationDuplicate(String clientName, String phoneNumber) {
		// 이미 DTO에서 하이픈이 제거되었지만, 혹시 모를 경우를 대비하여 한 번 더 처리
		String cleanedPhone = phoneNumber.replaceAll("-", "");
		return clientRepository.existsByClientNameAndPhoneNumber(clientName, cleanedPhone);
	}

	/**
	 * 고객 정보 및 작업 주소를 등록
	 * 
	 * @param dto 고객 등록 DTO
	 * @return 등록된 Client 엔티티
	 */
	@Transactional
	public Client registerClient(ClientRegistrationDto dto) {
		if (isCombinationDuplicate(dto.getClientName(), dto.getPhoneNumber())) {
			throw new IllegalStateException("이미 존재하는 고객/연락처 조합입니다.");
		}

		// 2. Client 엔티티 생성 및 기본 정보 설정
		Client client = new Client();
		client.setClientName(dto.getClientName());
		client.setPhoneNumber(dto.getPhoneNumber()); // Lombok Setter 사용 (오버라이드된 Setter)
		client.setDetails(dto.getDetails());

		// 3. WorkAddress 엔티티 목록 생성 및 Client에 연결
		List<WorkAddress> workAddresses = dto.getWorkAddresses().stream().map(addrDto -> {
			WorkAddress workAddress = new WorkAddress();
			workAddress.setAddress(addrDto.getAddress());
			// workAddress.setClient(client); // Client.setWorkAddresses에서 처리됨
			return workAddress;
		}).collect(Collectors.toList());

		// 4. Client 엔티티에 WorkAddresses 목록 설정 (양방향 연결)
		client.setWorkAddresses(workAddresses); // 이 부분에서 Client.java의 오버라이드된 Setter가 사용됨

		// 5. 저장
		return clientRepository.save(client);
	}

	/**
	 * 고객명/회사명과 연락처 조합의 중복 검사를 수행하는 핵심 로직
	 * 
	 * @param clientName  고객명/회사명
	 * @param phoneNumber 연락처
	 * @param clientId    수정 시 본인을 제외하기 위한 ID (등록 시 null)
	 */
	private void checkDuplicate(String clientName, String phoneNumber, Long clientId) {
		Optional<Client> existingClient;
		String combination = "[" + clientName + "] - [" + phoneNumber + "]";

		if (clientId == null) {
			// 등록 시: 고객명 + 연락처 조합 중복 확인
			existingClient = clientRepository.findByClientNameAndPhoneNumber(clientName, phoneNumber);
		} else {
			// 수정 시: 특정 ID를 제외한 고객명 + 연락처 조합 중복 확인
			existingClient = clientRepository.findByClientNameAndPhoneNumberAndIdNot(clientName, phoneNumber, clientId);
		}

		if (existingClient.isPresent()) {
			throw new IllegalStateException("이미 존재하는 고객 정보 조합입니다: " + combination + ". (고객명과 연락처가 모두 동일한 데이터)");
		}
	}

	// --- 💡 API 지원을 위한 메서드 수정 ---
	// API에서도 조합 체크만 수행하도록 수정

	@Transactional(readOnly = true)
	public Optional<Client> findClientByCombination(String clientName, String phoneNumber) {
		return clientRepository.findByClientNameAndPhoneNumber(clientName, phoneNumber);
	}

	@Transactional(readOnly = true)
	public Optional<Client> findClientByCombinationAndIdNot(String clientName, String phoneNumber, Long id) {
		return clientRepository.findByClientNameAndPhoneNumberAndIdNot(clientName, phoneNumber, id);
	}

	public List<Client> findAllClients() {
		// TODO Auto-generated method stub
		return clientRepository.findAll();
	}

	public void deleteClient(Long id) {
		clientRepository.deleteById(id);

	}

	public java.util.Optional<Client> findClientById(Long id) {
		// TODO Auto-generated method stub
		return java.util.Optional.empty();
	}

	/**
	 * 고객 목록 및 집계 정보 조회 (필터링 포함)
	 */
	public List<ClientListResponse> getClientList(String nameFilter, String paymentFilter, String startDate,
			String endDate) {

		// paymentFilter 매핑: 'unpaid', 'paid', 또는 'ALL' (DB 쿼리에서 처리)
		String actualPaymentFilter = paymentFilter == null || paymentFilter.isEmpty() ? "ALL" : paymentFilter;

		// 날짜 기본값 설정 (필수)
		String actualStartDate = startDate != null && !startDate.isEmpty() ? startDate : "1900-01-01";
		String actualEndDate = endDate != null && !endDate.isEmpty() ? endDate : "2999-12-31";

		List<Object[]> results = clientRepository.findClientSummaryList(nameFilter, actualPaymentFilter,
				actualStartDate, actualEndDate);

		// Object[] 결과를 DTO로 매핑
		return results.stream().map(row -> {
            // 쿼리 결과 순서: id(0), client_name(1), phone_number(2), monthly_usage_count(3), total_accumulated_cost(4), unpaid_cost(5), last_contract_date(6), details(7)
            
            Long totalCost = row[4] != null ? ((BigDecimal) row[4]).longValue() : 0L;
            Long unpaidCost = row[5] != null ? ((BigDecimal) row[5]).longValue() : 0L;
            String lastDate = row[6] != null ? ((Date) row[6]).toLocalDate().toString() : "N/A";
            
            // 월별 이용 횟수 로직 (현재는 총 횟수지만, Service에서 추가 필터링 가능)
            Long usageCount = row[3] != null ? ((Number) row[3]).longValue() : 0L; 
            
            // 12월 이용현황 표시를 위한 간단한 로직 (실제로는 ScheduleDate를 기반으로 계산해야 함)
            String monthlyUsage = usageCount > 0 ? String.format("%d회 (%s)", usageCount, lastDate.substring(5, 7) + "월") : "내역 없음";

            return ClientListResponse.builder()
                .id(((Number) row[0]).longValue())
                .clientName((String) row[1])
                .phoneNumber((String) row[2])
                .monthlyUsageCount(usageCount)
                .totalAccumulatedCost(totalCost)
                .unpaidCost(unpaidCost)
                .lastContractDate(lastDate)
                .details((String) row[7])
                .build();
        }).collect(Collectors.toList());
	}

	/**
	 * 특정 고객의 스케줄 (이용 내역) 상세 목록 조회
	 */
	@Transactional(readOnly = true)
	public List<ScheduleDetailResponse> getScheduleDetails(Long clientId) {
		List<Schedule> schedules = scheduleRepository.findByClientIdOrderByScheduleDateDesc(clientId);

		return schedules.stream().map(ScheduleDetailResponse::fromEntity).collect(Collectors.toList());
	}

	/**
	 * 스케줄 (이용 내역)의 금액, 입금 상태 수정
	 */
	@Transactional
	public ScheduleDetailResponse updateSchedule(Long scheduleId, ScheduleUpdateDto dto) {
		Schedule schedule = scheduleRepository.findById(scheduleId)
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스케줄 ID입니다: " + scheduleId));

		if (dto.getTotalCost() != null) {
			schedule.setTotalCost(dto.getTotalCost());
		}
		if (dto.getPaymentStatus() != null) {
			schedule.setPaymentStatus(dto.getPaymentStatus());
		}

		// save를 명시적으로 호출하지 않아도 @Transactional에 의해 변경 감지(Dirty Checking)로 저장됨
		return ScheduleDetailResponse.fromEntity(schedule);
	}

	/**
	 * 스케줄 (이용 내역) 삭제
	 */
	@Transactional
	public void deleteSchedule(Long scheduleId) {
		if (!scheduleRepository.existsById(scheduleId)) {
			throw new IllegalArgumentException("존재하지 않는 스케줄 ID입니다: " + scheduleId);
		}
		scheduleRepository.deleteById(scheduleId);
	}
}
