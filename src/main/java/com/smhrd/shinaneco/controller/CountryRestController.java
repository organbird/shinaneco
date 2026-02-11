package com.smhrd.shinaneco.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smhrd.shinaneco.entity.Country;
import com.smhrd.shinaneco.service.CountryService;

@RestController
@RequestMapping("/api/countries")
public class CountryRestController {
	private final CountryService countryService;

    @Autowired
    public CountryRestController(CountryService countryService) {
        this.countryService = countryService;
    }

    /**
     * R: 전체 국가 목록 조회 (GET /api/countries)
     */
    @GetMapping
    public ResponseEntity<List<Country>> getAllCountries() {
        List<Country> countries = countryService.findAllCountries();
        return ResponseEntity.ok(countries);
    }

    /**
     * R: 특정 국가 조회 (GET /api/countries/{id})
     */
    @GetMapping("/{id}")
    public ResponseEntity<Country> getCountryById(@PathVariable Long id) {
        Optional<Country> country = countryService.findCountryById(id);
        return country.map(ResponseEntity::ok)
                      .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * C: 새로운 국가 등록 (POST /api/countries)
     * 요청 본문: { "country": "vietnam", "name": "베트남 (Vietnam)" }
     */
    @PostMapping
    public ResponseEntity<Country> createCountry(@RequestBody Country country) {
        // ID는 자동 생성되므로, 요청 본문에서는 country(전송 값)와 name(표시 이름)만 받습니다.
        Country savedCountry = countryService.saveCountry(country);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCountry);
    }

    /**
     * U: 국가 정보 수정 (PUT /api/countries/{id})
     * 요청 본문: { "country": "vietnam_new", "name": "베트남 (New Vietnam)" }
     */
    @PutMapping("/{id}")
    public ResponseEntity<Country> updateCountry(@PathVariable Long id, @RequestBody Country countryDetails) {
        try {
            Country updatedCountry = countryService.updateCountry(id, countryDetails);
            return ResponseEntity.ok(updatedCountry);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * D: 국가 삭제 (DELETE /api/countries/{id})
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCountry(@PathVariable Long id) {
        try {
            countryService.deleteCountry(id);
            return ResponseEntity.noContent().build(); // 성공적인 삭제는 204 No Content 반환
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
