package com.smhrd.shinaneco.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smhrd.shinaneco.entity.Country;
import com.smhrd.shinaneco.repository.CountryRepository;

@Service
public class CountryService {
	private final CountryRepository countryRepository;

    @Autowired
    public CountryService(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    /**
     * R: 전체 국가 목록 조회
     */
    public List<Country> findAllCountries() {
        return countryRepository.findAll();
    }

    /**
     * R: ID로 특정 국가 조회
     */
    public Optional<Country> findCountryById(Long id) {
        return countryRepository.findById(id);
    }

    /**
     * C: 새로운 국가 등록
     * @param country - 등록할 Country 엔티티
     * @return 등록된 Country 엔티티
     */
    public Country saveCountry(Country country) {        
        return countryRepository.save(country);
    }

    /**
     * U: 국가 정보 수정
     * @param id - 수정할 국가의 ID
     * @param updatedCountry - 수정될 정보가 담긴 Country 엔티티
     * @return 수정된 Country 엔티티
     */
    @Transactional
    public Country updateCountry(Long id, Country updatedCountry) {
        // 1. 기존 엔티티를 찾습니다.
        Country existingCountry = countryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid country Id:" + id));

        // 2. 필드를 업데이트합니다.        
        existingCountry.setName(updatedCountry.getName()); // 표시 이름

        // save() 메서드가 내부적으로 merge()를 호출하여 업데이트를 수행합니다.
        // @Transactional 어노테이션 덕분에 save를 명시적으로 호출하지 않아도 변경사항이 반영될 수 있으나,
        // 명시적으로 호출하여 통일성을 기하는 것이 일반적입니다.
        return countryRepository.save(existingCountry);
    }

    /**
     * D: 국가 삭제
     * @param id - 삭제할 국가의 ID
     */
    public void deleteCountry(Long id) {
        if (!countryRepository.existsById(id)) {
            throw new IllegalArgumentException("Country not found with Id:" + id);
        }
        countryRepository.deleteById(id);
    }
}
