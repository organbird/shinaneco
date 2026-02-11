package com.smhrd.shinaneco.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.smhrd.shinaneco.entity.AttendanceDetailDTO;
import com.smhrd.shinaneco.entity.AttendanceSummaryDTO;
import com.smhrd.shinaneco.entity.Country;
import com.smhrd.shinaneco.entity.Person;
import com.smhrd.shinaneco.entity.PersonListResponse;
import com.smhrd.shinaneco.entity.PersonSearchRequest;
import com.smhrd.shinaneco.service.CountryService;
import com.smhrd.shinaneco.service.PersonService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/persons")
@RequiredArgsConstructor
public class PersonRestController {
	private final PersonService personService;
	private final CountryService countryService;
	

	@PostMapping(value = "/join", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> registerNewPerson(@ModelAttribute Person person, 
			@RequestParam("profileImage") MultipartFile profileImage,
			@RequestParam("countryId") Long countryId) {
		Optional<Country> country = countryService.findCountryById(countryId);
		
		// Country 객체는 내부적으로 ID(PK)를 포함하고 있어야 합니다.
		if (country.isEmpty() || person.getPassportNo() == null) {
			return new ResponseEntity<>("국가 ID와 여권번호는 필수입니다.", HttpStatus.BAD_REQUEST);
		}
		
		try {
			person.setCountry(country.get());
			// PersonService에서 Country 객체를 DB에서 찾아 연결하고 등록함
			Person registeredPerson = personService.registerPerson(person, profileImage);
			return new ResponseEntity<>(registeredPerson, HttpStatus.CREATED);
		} catch (IllegalStateException e) {
			// 중복 (여권/전화번호) 또는 유효성 검사 실패 시
			return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
		} catch (IllegalArgumentException e) {
		    // Country ID가 유효하지 않은 경우
		    return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
		} catch (Exception e) {
			return new ResponseEntity<>("사용자 등록 중 알 수 없는 오류 발생: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * GET /api/persons/checkPassportNo?countryId=1&passportNo=ABC12345
	 * @param countryId - 선택된 국가의 ID
	 * @param passportNo - 입력된 여권번호
	 * @return boolean - true: 사용 가능 (중복 아님), false: 사용 불가 (중복 또는 국가 없음)
	 */
	@GetMapping("/checkPassportNo")
	public boolean checkPassportNo(@RequestParam Long countryId, @RequestParam String passportNo) {
		
		System.out.println("checkPassportNo: 국가 ID = " + countryId + ", 여권번호 = " + passportNo);
        
        // 1. Country ID로 Country 엔티티 조회 (국가 존재 확인)
		Optional<Country> countryOpt = countryService.findCountryById(countryId);
		
		if (countryOpt.isEmpty()) {
			// 국가 ID가 유효하지 않은 경우 (중복 확인 불가 또는 입력 오류로 간주)
			// 클라이언트에게는 중복이 아닌 것으로 보일 수 있으나, 서버에서는 확인 불가. 
			// 여기서는 엄격하게 처리하기 위해 false를 반환하거나 400 Bad Request를 반환할 수 있으나,
			// 기존 코드의 boolean 반환 타입에 맞춰 false 반환 (중복 확인 실패)
            System.out.println("Error: Country ID not found.");
			return false; 
		} 
        
        Country country = countryOpt.get();
        
        // 2. 해당 국가와 여권번호 조합으로 Person 조회
        Optional<Person> personOpt = personService.findByCountryAndPassportNo(country, passportNo);
        
        // personOpt가 비어있지 않다면 (이미 존재한다면) -> 중복이므로 false 반환
        if (personOpt.isPresent()) {
            System.out.println("Result: PassportNo is duplicated in this country.");
            return false;
        } else {
            // personOpt가 비어있다면 (존재하지 않는다면) -> 중복 아님, 사용 가능하므로 true 반환
            System.out.println("Result: PassportNo is available.");
            return true;
        }
	}
	
	/**
     * 인력 목록 조회 (검색 및 페이징 적용)
     * GET /api/persons?keyword=김&countryId=1&page=0&size=10
     */
    @GetMapping
    public ResponseEntity<Page<PersonListResponse>> getPersonList(PersonSearchRequest request) {
        
        // Pageable 정보는 request.getPageable()을 통해 Service로 전달됨
        Page<PersonListResponse> resultPage = personService.searchPersons(request);
        
        return ResponseEntity.ok(resultPage);
    }

    // 2. 인력 상세 조회 (GET /api/persons/{id}) - 프론트엔드 openEditModal() 대응
    @GetMapping("/{id}")
    public ResponseEntity<Person> getPersonDetail(@PathVariable Long id) {
        return personService.getPersonDetail(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 3. 인력 수정 (PUT /api/persons/{id}) - 프론트엔드 수정 폼 제출 대응
    @PutMapping("/{id}")
    public ResponseEntity<Person> updatePerson(@PathVariable Long id, @ModelAttribute Person person, 
			@RequestParam("profileImage") MultipartFile profileImage,
			@RequestParam String oldImgPath,
			@RequestParam("countryId") Long countryId) {
        // Country ID만 DTO에서 받아서 처리한다고 가정하고, Person 엔티티에 Country 객체를 채워 Service에 전달해야 합니다.
        // **주의: 실제 구현 시 DTO를 사용하여 요청 데이터를 매핑하는 것이 좋습니다.**
        try {
            Person updatedPerson = personService.updatePerson(id, countryId, person, profileImage, oldImgPath);
            return ResponseEntity.ok(updatedPerson);
        } catch (IllegalArgumentException e) {
            // 예를 들어, 인력을 찾을 수 없거나 국가 ID가 유효하지 않은 경우
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // 4. 인력 삭제 (DELETE /api/persons/{id}) - 프론트엔드 삭제 버튼 대응
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerson(@PathVariable Long id) {
        personService.deletePerson(id);
        return ResponseEntity.noContent().build();
    }
}
