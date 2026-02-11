package com.smhrd.shinaneco.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smhrd.shinaneco.entity.Client;
import com.smhrd.shinaneco.entity.ClientResponseDto;
import com.smhrd.shinaneco.entity.Person;
import com.smhrd.shinaneco.entity.Schedule;
import com.smhrd.shinaneco.entity.ScheduleRegisterDto;
import com.smhrd.shinaneco.entity.ScheduleResponseDto;
import com.smhrd.shinaneco.entity.ScheduleWorkerDTO;
import com.smhrd.shinaneco.entity.WorkerResponseDto;
import com.smhrd.shinaneco.repository.ClientRepository;
import com.smhrd.shinaneco.repository.PersonRepository;
import com.smhrd.shinaneco.repository.ScheduleRepository;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepository;
    
    @Autowired
    private PersonRepository personRepository; // PersonRepository 주입

    @Autowired
    private ClientRepository clientRepository;

    /**
     * [API 1] 고객 검색 모달에 표시할 데이터를 조회합니다.
     */
    @Transactional(readOnly = true)
    public List<ClientResponseDto> searchClients(String keyword) {
        List<Client> clients = clientRepository.findByClientNameOrPhoneNumberContaining(keyword);

        return clients.stream()
                .map(ClientResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * [API 2] 특정 고객의 주소 목록을 조회합니다.
     */
    @Transactional(readOnly = true)
    public List<String> getClientAddresses(String clientName, String clientPhone) {
    	Optional<Client> client = clientRepository.findByClientNameAndPhoneNumber(clientName, clientPhone);

        if (client.isEmpty()) {
            throw new IllegalArgumentException("존재하지 않는 고객 정보입니다.");
        }

        return client.get().getWorkAddresses().stream()
                .map(wa -> wa.getAddress())
                .collect(Collectors.toList());
    }

    /**
     * [API 3] 새로운 일정을 등록합니다.
     */
    @Transactional
    public void registerSchedule(ScheduleRegisterDto dto) {
    	// 1. 고객 (Client) 엔티티 조회
        // 클라이언트 ID를 사용하여 Client 엔티티를 찾습니다.
        Client client = clientRepository.findByClientNameAndPhoneNumber(dto.getClientName(), dto.getClientPhone())
            .orElseThrow(() -> new IllegalArgumentException("등록된 고객 ID를 찾을 수 없습니다: " + dto.getClientId()));
        
        // 2. 작업자 (Person) 엔티티 목록 조회
        // DTO의 workerIds(List<Long>)를 사용하여 Person 엔티티 목록을 찾습니다.
        List<Person> selectedWorkers = personRepository.findByIdIn(dto.getWorkers());
        
        // 요청된 작업자 수와 조회된 작업자 수가 다를 경우 검증 (선택적)
        if (selectedWorkers.size() != dto.getWorkers().size()) {
            throw new IllegalArgumentException("요청된 작업자 중 데이터베이스에 없는 작업자가 포함되어 있습니다.");
        }
        
        // 3. DTO와 조회된 엔티티들을 사용하여 Schedule 엔티티로 변환
        Schedule schedule = Schedule.fromDto(dto, client, selectedWorkers);
        
        // 4. Schedule 엔티티 저장
        scheduleRepository.save(schedule);
    }
    
    // (선택 사항) 작업자 리스트를 조회하는 메서드 (Worker 엔티티 필요)
    // public List<Worker> getAllWorkers() {...}
    
    /**
     * [API 4] 모든 작업자 리스트를 조회하고 정렬하여 반환합니다.
     */
    @Transactional(readOnly = true)
    public List<WorkerResponseDto> getAllWorkers() {
        List<Person> people = personRepository.findAllOrderByGenderCountryName();
        return people.stream()
                .map(WorkerResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * [API 5] 키워드를 사용하여 작업자 리스트를 검색합니다.
     */
    @Transactional(readOnly = true)
    public List<WorkerResponseDto> searchWorkers(String keyword) {
        List<Person> people = personRepository.searchWorkers(keyword);
        return people.stream()
                .map(WorkerResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * [API 6] 특정 작업자의 상세 정보를 ID로 조회합니다.
     */
    @Transactional(readOnly = true)
    public WorkerResponseDto getWorkerById(Long id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID " + id + "에 해당하는 작업자를 찾을 수 없습니다."));
        
        return WorkerResponseDto.fromEntity(person);
    }
    
    /**
     * [API 7] 모든 일정 목록을 날짜 기준 내림차순으로 조회합니다.
     */
    @Transactional(readOnly = true)
    public List<ScheduleResponseDto> getAllSchedules() {
        // ScheduleRepository에 findAllByOrderByScheduleDateDesc() 같은 메서드가 있다고 가정합니다.
        // 또는 findAll(Sort.by(Sort.Direction.DESC, "scheduleDate")) 사용
        List<Schedule> schedules = scheduleRepository.findAll(Sort.by(Sort.Direction.DESC, "scheduleDate"));

        return schedules.stream()
                .map(ScheduleResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * [API 8] 특정 일정의 입금 상태를 변경합니다.
     */
    @Transactional
    public ScheduleResponseDto updatePaymentStatus(Long scheduleId, String newStatus) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("일정을 찾을 수 없습니다. ID: " + scheduleId));
        
        if (!("paid".equals(newStatus) || "unpaid".equals(newStatus))) {
             throw new IllegalArgumentException("유효하지 않은 입금 상태입니다.");
        }

        // 엔티티의 paymentStatus를 변경하는 Setter가 필요합니다.
        // Lombok @Setter가 엔티티에 없으므로, 엔티티에 직접 메서드를 추가하거나 @Setter를 허용해야 합니다.
        // 여기서는 엔티티에 updatePaymentStatus(String status) 메서드가 있다고 가정하고 진행합니다.
        schedule.setPaymentStatus(newStatus); // ⚠️ Schedule 엔티티에 이 메서드가 추가되어야 합니다.
        
        // save를 명시적으로 호출하지 않아도 @Transactional에 의해 변경 내용이 DB에 반영됩니다.
        return ScheduleResponseDto.fromEntity(schedule);
    }
    
    /**
     * [API 9] 특정 주간의 모든 일정을 조회합니다.
     */
    @Transactional(readOnly = true)
    public List<ScheduleResponseDto> getWeeklySchedules(LocalDate startDate, LocalDate endDate) {
        List<Schedule> schedules = scheduleRepository.findByScheduleDateBetweenOrderByScheduleDateAscStartTimeAsc(startDate, endDate);
        return schedules.stream()
                .map(ScheduleResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * [API 10] 특정 일자의 상세 일정 목록을 조회합니다.
     */
    @Transactional(readOnly = true)
    public List<ScheduleResponseDto> getDailySchedules(LocalDate date) {
        List<Schedule> schedules = scheduleRepository.findByScheduleDateOrderByStartTimeAsc(date);
        return schedules.stream()
                .map(ScheduleResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * 특정 일정 ID로 상세 정보를 조회합니다.
     * @param scheduleId 조회할 일정 ID
     * @return ScheduleResponseDto
     * @throws IllegalArgumentException 해당 ID의 일정이 없을 경우
     */
    @Transactional(readOnly = true)
    public ScheduleResponseDto getScheduleById(Long scheduleId) {
        
        // Fetch Join을 사용하여 Schedule과 연관된 Worker 목록을 한 번에 로드
        Schedule schedule = scheduleRepository.findScheduleWithWorkersById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("ID " + scheduleId + "에 해당하는 일정을 찾을 수 없습니다."));

        // 엔티티를 DTO로 변환
        return convertToDto(schedule);
    }
    
    /**
     * Schedule 엔티티를 ScheduleResponseDto로 변환하는 인스턴스 헬퍼 메서드입니다.
     * Service 내부의 코드를 간결하게 유지하기 위해 사용될 수 있습니다.
     * * @param schedule 변환할 Schedule 엔티티
     * @return ScheduleResponseDto
     */
    public ScheduleResponseDto convertToDto(Schedule schedule) {
        // ScheduleResponseDto 클래스에 정의된 정적 메서드를 호출하여 변환을 위임합니다.
        return ScheduleResponseDto.fromEntity(schedule);
    }
    
    /**
     * 특정 ID의 일정을 삭제합니다.
     * @param scheduleId 삭제할 일정 ID
     * @throws IllegalArgumentException 해당 ID의 일정을 찾을 수 없을 경우
     */
    @Transactional
    public void deleteSchedule(Long scheduleId) {
        
        // 1. 일정 존재 여부 확인
        // deleteById()를 바로 호출해도 되지만, 존재하지 않는 ID에 대해 의미있는 예외를 발생시키기 위해 체크합니다.
        if (!scheduleRepository.existsById(scheduleId)) {
            throw new IllegalArgumentException("Schedule ID: " + scheduleId + "에 해당하는 일정을 찾을 수 없어 삭제할 수 없습니다.");
        }
        
        // 2. 삭제 실행
        scheduleRepository.deleteById(scheduleId);
    }
    
    /**
     * 특정 ID의 일정을 수정합니다.
     * @param scheduleId 수정할 일정 ID
     * @param dto 수정된 데이터 (ScheduleRegisterDto)
     * @throws IllegalArgumentException 일정/고객/작업자를 찾을 수 없을 경우
     */
    @Transactional
    public void updateSchedule(Long scheduleId, ScheduleRegisterDto dto) {
        
        // 1. 기존 일정 엔티티 조회
        Schedule scheduleToUpdate = scheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new IllegalArgumentException("Schedule ID: " + scheduleId + "에 해당하는 일정을 찾을 수 없습니다."));

        // 2. 연관 엔티티 재조회 (클라이언트 ID는 DTO에 포함되어야 함)
        // DTO 구조가 scheduleData.client, scheduleData.clientPhone을 사용하고 있으므로, 
        // 클라이언트 ID를 ScheduleRegisterDto에 추가했다고 가정하고 로직을 작성합니다.
        // **[주의]** DTO가 클라이언트 ID를 직접 포함하는 것이 일반적입니다.
        
        // **[가정]** ScheduleRegisterDto에 clientId 필드가 있다고 가정합니다.
    	Optional<Client> client = clientRepository.findByClientNameAndPhoneNumber(dto.getClientName(), dto.getClientPhone());

        if (client.isEmpty()) {
            throw new IllegalArgumentException("존재하지 않는 고객 정보입니다.");
        }
        // 3. 작업자 엔티티 목록 재조회
        List<Person> selectedWorkers = personRepository.findByIdIn(dto.getWorkers());
        if (selectedWorkers.size() != dto.getWorkers().size()) {
            throw new IllegalArgumentException("요청된 작업자 중 데이터베이스에 없는 작업자가 포함되어 있습니다.");
        }

        // 4. 엔티티 필드 업데이트
        scheduleToUpdate.setScheduleDate(LocalDate.parse(dto.getDate()));
        scheduleToUpdate.setClient(client.get());
        scheduleToUpdate.setWorkAddress(dto.getWorkAddress());
        scheduleToUpdate.setStartTime(dto.getStartTime());
        scheduleToUpdate.setEndTime(dto.getEndTime());
        scheduleToUpdate.setWorkType(dto.getWorkType());
        scheduleToUpdate.setNote(dto.getNote());
        
        // ManyToMany 관계 업데이트
        scheduleToUpdate.setWorkers(selectedWorkers); 
        
        scheduleToUpdate.setPriceMale(dto.getPriceMale());
        scheduleToUpdate.setPriceFemale(dto.getPriceFemale());
        scheduleToUpdate.setTotalCost(dto.getTotalCost());
        scheduleToUpdate.setPaymentStatus(dto.getPaymentStatus());

        // 5. 저장 (Transactional 환경에서 save()는 dirty checking을 유발하지만 명시적으로 호출해도 무방)
        scheduleRepository.save(scheduleToUpdate); 
    }
    
    /**
     * 특정 년월에 해당하는 모든 일정을 조회하고 DTO로 변환합니다.
     * @param year 조회할 연도
     * @param month 조회할 월
     * @return 해당 월의 일정 목록 DTO
     */
    @Transactional(readOnly = true)
    public List<ScheduleResponseDto> getMonthlySchedules(int year, int month) {
        
        // 1. 해당 년월의 기간 계산
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1); // 해당 월의 첫 날 (YYYY-MM-01)
        LocalDate endDate = yearMonth.atEndOfMonth(); // 해당 월의 마지막 날 (YYYY-MM-DD)
        
        // 2. Repository 호출 (기간 조회 쿼리를 사용)
        List<Schedule> schedules = scheduleRepository.findByScheduleDateBetween(startDate, endDate);
        
        // 3. 엔티티를 DTO로 변환하여 반환
        return schedules.stream()
                .map(schedule -> ScheduleResponseDto.fromEntity(schedule))
                .collect(Collectors.toList());
    }
    
    public List<ScheduleWorkerDTO> getTodaysScheduleWorkers() {
        LocalDate today = LocalDate.now();
        List<Schedule> schedules = scheduleRepository.findSchedulesWithWorkersByDate(today);
        
        return mapSchedulesToDTO(schedules);
    }
    
    // Service 계층에서 DTO로 변환 및 LocalTime 변환 처리
    private List<ScheduleWorkerDTO> mapSchedulesToDTO(List<Schedule> schedules) {
        List<ScheduleWorkerDTO> dtoList = new ArrayList<>();

        for (Schedule schedule : schedules) {
            
            LocalTime startTime = parseLocalTime(schedule.getStartTime());
            LocalTime endTime = parseLocalTime(schedule.getEndTime());
            
            // 스케줄에 배정된 모든 작업자(Person)에 대해 각각 DTO를 생성합니다.
            if (schedule.getWorkers().isEmpty()) {
                 // 작업자가 없을 경우 '미배정'으로 처리
                 dtoList.add(new ScheduleWorkerDTO(
                     schedule.getId(),
                     startTime,
                     endTime,
                     schedule.getClient().getClientName(),
                     "미배정", 
                     schedule.getPaymentStatus()
                 ));
            } else {
                 for (Person worker : schedule.getWorkers()) {
                     dtoList.add(new ScheduleWorkerDTO(
                         schedule.getId(),
                         startTime,
                         endTime,
                         schedule.getClient().getClientName(),
                         worker.getKoreanNickname(), // Person 엔티티의 닉네임 사용
                         schedule.getPaymentStatus()
                     ));
                 }
            }
        }
        return dtoList;
    }
    
    // String 시간을 LocalTime으로 안전하게 변환하는 헬퍼 함수
    private LocalTime parseLocalTime(String timeString) {
        if (timeString == null || timeString.length() != 5) {
            return null; // 또는 LocalTime.MIN 등으로 처리
        }
        try {
            // "HH:mm" 포맷이라고 가정합니다.
            return LocalTime.parse(timeString);
        } catch (DateTimeParseException e) {
            System.err.println("시간 포맷 오류: " + timeString);
            return null;
        }
    }
    
    
}
