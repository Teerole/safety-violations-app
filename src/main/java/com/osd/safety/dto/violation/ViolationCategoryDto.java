package com.osd.safety.dto.violation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO категории нарушения
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ViolationCategoryDto {
    private Long id;
    private String name;
    private String description;
    private String colorCode;
}
