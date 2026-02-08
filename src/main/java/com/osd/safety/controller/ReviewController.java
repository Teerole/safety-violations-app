package com.osd.safety.controller;

import com.osd.safety.dto.review.CreateReviewRequest;
import com.osd.safety.dto.review.ReviewDto;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Контроллер для работы с отзывами
 */
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Отзывы", description = "API для работы с отзывами")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/specialist/{specialistId}")
    @Operation(summary = "Получить отзывы о специалисте")
    public ResponseEntity<Page<ReviewDto>> getReviewsBySpecialist(
            @PathVariable Long specialistId,
            Pageable pageable) {
        Page<ReviewDto> reviews = reviewService.getReviewsBySpecialist(specialistId, pageable);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/specialist/{specialistId}/rating")
    @Operation(summary = "Получить рейтинг специалиста")
    public ResponseEntity<Map<String, Object>> getSpecialistRating(@PathVariable Long specialistId) {
        Double rating = reviewService.getSpecialistRating(specialistId);
        long count = reviewService.getSpecialistReviewCount(specialistId);
        
        return ResponseEntity.ok(Map.of(
                "specialistId", specialistId,
                "rating", rating != null ? rating : 0.0,
                "reviewCount", count
        ));
    }

    @GetMapping("/my")
    @Operation(summary = "Получить мои отзывы")
    public ResponseEntity<Page<ReviewDto>> getMyReviews(
            @CurrentUser UserPrincipal currentUser,
            Pageable pageable) {
        Page<ReviewDto> reviews = reviewService.getReviewsByUser(currentUser.getId(), pageable);
        return ResponseEntity.ok(reviews);
    }

    @PostMapping
    @Operation(summary = "Оставить отзыв")
    public ResponseEntity<ReviewDto> createReview(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody CreateReviewRequest request) {
        ReviewDto review = reviewService.createReview(currentUser.getId(), request);
        return new ResponseEntity<>(review, HttpStatus.CREATED);
    }
}
