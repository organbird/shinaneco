package com.smhrd.shinaneco.controller;

import com.smhrd.shinaneco.entity.CustomUserDetails;
import com.smhrd.shinaneco.entity.SavedFilterDTO;
import com.smhrd.shinaneco.service.SavedFilterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/filters")
@RequiredArgsConstructor
public class SavedFilterRestController {

    private final SavedFilterService savedFilterService;

    /**
     * 필터 저장
     */
    @PostMapping
    public ResponseEntity<SavedFilterDTO> saveFilter(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, String> request) {

        String filterName = request.get("filterName");
        String filterType = request.get("filterType");
        String filterJson = request.get("filterJson");

        SavedFilterDTO saved = savedFilterService.saveFilter(
                userDetails.getMemberId(), filterName, filterType, filterJson);

        return ResponseEntity.ok(saved);
    }

    /**
     * 저장된 필터 목록 조회
     */
    @GetMapping
    public ResponseEntity<List<SavedFilterDTO>> getFilters(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) String filterType) {

        List<SavedFilterDTO> filters = savedFilterService.getFilters(
                userDetails.getMemberId(), filterType);

        return ResponseEntity.ok(filters);
    }

    /**
     * 필터 조회
     */
    @GetMapping("/{id}")
    public ResponseEntity<SavedFilterDTO> getFilter(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id) {

        SavedFilterDTO filter = savedFilterService.getFilter(id, userDetails.getMemberId());
        return ResponseEntity.ok(filter);
    }

    /**
     * 필터 삭제
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFilter(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id) {

        savedFilterService.deleteFilter(id, userDetails.getMemberId());
        return ResponseEntity.ok().build();
    }
}
