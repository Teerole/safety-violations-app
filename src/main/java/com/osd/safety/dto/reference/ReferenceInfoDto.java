package com.osd.safety.dto.reference;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO справочной информации
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferenceInfoDto {
    private Long id;
    private String title;
    private String content;
    private String category;
    private String documentUrl;
    private LocalDateTime createdAt;
}
