package com.osd.safety.dto.review;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO отзыва
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDto {
    private Long id;
    private Long userId;
    private String userName;
    private Long specialistId;
    private String specialistName;
    private Long requestId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
