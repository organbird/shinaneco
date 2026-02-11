package com.smhrd.shinaneco.service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.querydsl.core.BooleanBuilder;
import com.smhrd.shinaneco.config.FileUploadConfig;
import com.smhrd.shinaneco.entity.AttendanceDetailDTO;
import com.smhrd.shinaneco.entity.AttendanceSummaryDTO;
import com.smhrd.shinaneco.entity.Country;
import com.smhrd.shinaneco.entity.Person;
import com.smhrd.shinaneco.entity.PersonListResponse;
import com.smhrd.shinaneco.entity.PersonSearchRequest;
import com.smhrd.shinaneco.entity.QPerson;
import com.smhrd.shinaneco.entity.WorkerAvailabilityDTO;
import com.smhrd.shinaneco.repository.CountryRepository;
import com.smhrd.shinaneco.repository.PersonRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class PersonService {
	private final PersonRepository personRepository;
	private final CountryRepository countryRepository; // Country 엔티티 연동을 위해 필요
	@Autowired
	FileUploadConfig fileUploadConfig;

    @Transactional
    public Person registerPerson(Person person, MultipartFile profileImage) {
        // 1. 중복 검사: 여권번호(passportNo) + 국가(country) 조합은 Primary Key로 자동 검사됩니다.
        // findById(PersonId)를 호출하여 이미 존재하는지 확인합니다.
        if (personRepository.findByCountryAndPassportNo(person.getCountry(), person.getPassportNo()).isPresent()) {
             throw new IllegalStateException("이미 등록된 국가-여권번호 조합입니다.");
        }
        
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
			person.setProfileImg(imgPath);
		}
        
        
        // 3. 저장
        return personRepository.save(person);
    }
    
    // 휴대폰 번호 중복 검사 로직
    private void validateDuplicatePhoneNumber(String phoneNumber) {
        personRepository.findByPhoneNumber(phoneNumber)
            .ifPresent(p -> {
                throw new IllegalStateException("이미 등록된 휴대폰 번호입니다: " + p.getPhoneNumber());
            });
    }

    /**
     * 모든 사용자 목록을 조회합니다.
     */
    public List<Person> findAllPeople() {
        return personRepository.findAll();
    }
    
    /**
     * 복합 키(PersonId)로 특정 사용자를 조회합니다.
     * @param id 조회할 PersonId 객체 (country + passportNo)
     */
    public Optional<Person> findById(Long id) {
        return personRepository.findById(id);
    }
    /**
     * R: 국가와 여권번호로 인력 조회 (중복 확인용)
     * @param country - 조회할 Country 엔티티
     * @param passportNo - 조회할 여권번호
     * @return 일치하는 Person (Optional)
     */
    public Optional<Person> findByCountryAndPassportNo(Country country, String passportNo) {
        // Repository 메서드 이름과 맞춰 findByCountryAndPassportNo로 변경
        return personRepository.findByCountryAndPassportNo(country, passportNo);
    }
    
    @Transactional(readOnly = true)
    public Page<PersonListResponse> searchPersons(PersonSearchRequest request) {
        
        // 1. Pageable 객체 생성
        Pageable pageable = request.getPageable();
        
        // 2. 검색 조건 조합 (QueryDSL 사용)
        BooleanBuilder builder = new BooleanBuilder();
        QPerson person = QPerson.person; // QClass 인스턴스
        
        // 2-1. 국가 필터
        if (request.getCountryId() != null) {
            builder.and(person.country.id.eq(request.getCountryId()));
        }
        
        // 2-2. 성별 필터
        if (request.getGender() != null && !request.getGender().isEmpty()) {
            builder.and(person.gender.eq(request.getGender()));
        }
        
        // 2-3. 비고/특이사항 필터 (NOTE 컬럼에 키워드가 포함되는지 검사)
        if (request.getNote() != null && !request.getNote().isEmpty()) {
            builder.and(person.note.containsIgnoreCase(request.getNote()));
        }
        
        // 2-4. 핵심 키워드 검색 (이름, 닉네임, 연락처 등 OR 조건)
        if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
            String keyword = request.getKeyword();
            builder.and(
                person.englishName.containsIgnoreCase(keyword)
                .or(person.koreanNickname.containsIgnoreCase(keyword))
                .or(person.passportNo.containsIgnoreCase(keyword))
                .or(person.phoneNumber.containsIgnoreCase(keyword))
                .or(person.addr1.containsIgnoreCase(keyword))
            );
        }

        // 3. Repository 호출 및 페이징 결과 반환
        Page<Person> personPage = personRepository.findAll(builder, pageable);
        
        // 4. Page<Person>을 Page<PersonListResponse>로 변환하여 반환
        return personPage.map(PersonListResponse::fromEntity);
    }
    
 // DTO 정의 (요청/응답을 위한 데이터 전송 객체)
    // 실제 프로젝트에서는 PersonRequest/PersonResponse DTO를 사용하는 것이 좋으나,
    // 여기서는 Person 엔티티와 CountryId만 전송한다고 가정합니다.

    // 1. 인력 목록 조회 (검색 및 페이징)
    @Transactional(readOnly = true)
    public Page<Person> getPersonList(String keyword, Long countryId, String gender, Pageable pageable) {
        // 검색 조건이 null 또는 빈 문자열인 경우 null로 치환하여 Repository에 전달
        keyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        gender = (gender != null && !gender.trim().isEmpty()) ? gender.trim() : null;
        
        return personRepository.findBySearchCriteria(keyword, countryId, gender, pageable);
    }
    
    // 2. 인력 상세 조회 (모달 데이터 로딩용)
    @Transactional(readOnly = true)
    public Optional<Person> getPersonDetail(Long id) {
        return personRepository.findById(id);
    }

    // 3. 인력 수정 (PUT 요청 처리)
    @Transactional
    public Person updatePerson(Long id, Long countryId ,Person updateData, 
    						   MultipartFile profileImage, String oldImgPath) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Person not found with ID: " + id));

        // Country 엔티티 조회 (FK 업데이트)
        Country country = countryRepository.findById(countryId)
                .orElseThrow(() -> new IllegalArgumentException("Country not found with ID: " + updateData.getCountry().getId()));
        
        // 데이터 업데이트
        person.setCountry(country); 
        person.setPassportNo(updateData.getPassportNo());
        person.setGender(updateData.getGender());
        person.setDateOfBirth(updateData.getDateOfBirth());
        person.setEnglishName(updateData.getEnglishName());
        person.setEnglishAddress(updateData.getEnglishAddress());
        person.setKoreanNickname(updateData.getKoreanNickname());
        person.setPhoneNumber(updateData.getPhoneNumber());
        person.setZipCode(updateData.getZipCode());
        person.setAddr1(updateData.getAddr1());
        person.setAddr2(updateData.getAddr2());
        person.setBankName(updateData.getBankName());
        person.setBanking(updateData.getBanking());
        person.setNote(updateData.getNote());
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
			person.setProfileImg(imgPath);
		}

        // save() 호출이 없어도 @Transactional에 의해 변경 감지(Dirty Checking)로 업데이트됩니다.
        // 명시적으로 save()를 호출해도 무방합니다.
        return personRepository.save(person);
    }

    // 4. 인력 삭제 (DELETE 요청 처리)
    @Transactional
    public void deletePerson(Long id) {
        personRepository.deleteById(id);
    }

    public List<WorkerAvailabilityDTO> getAvailableWorkers(LocalDate date, String startTime, String endTime) {
        
        // Native Query 사용 시:
        List<Object[]> results = personRepository.findAvailableWorkersNative(date, startTime, endTime);
        
        // Object[] 결과를 DTO로 변환
        return results.stream()
                .map(row -> new WorkerAvailabilityDTO(
                        ((Number) row[0]).longValue(), // p.id (Long)
                        (String) row[1]               // p.koreanNickname (String)
                ))
                .collect(Collectors.toList());
        
        // JPQL Query 사용 시:
        // return personRepository.findAvailableWorkers(date, startTime, endTime);
    }
}
