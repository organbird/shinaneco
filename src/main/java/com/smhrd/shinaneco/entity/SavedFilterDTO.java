package com.smhrd.shinaneco.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 저장된 필터 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavedFilterDTO {

    private Long id;
    private String filterName;
    private String filterType;
    private String filterJson;

    public static SavedFilterDTO fromEntity(SavedFilter filter) {
        return SavedFilterDTO.builder()
                .id(filter.getId())
                .filterName(filter.getFilterName())
                .filterType(filter.getFilterType())
                .filterJson(filter.getFilterJson())
                .build();
    }
}
