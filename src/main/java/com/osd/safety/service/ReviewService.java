package com.osd.safety.service;

import com.osd.safety.dto.review.CreateReviewRequest;
import com.osd.safety.dto.review.ReviewDto;
import com.osd.safety.entity.Review;
import com.osd.safety.entity.ServiceRequest;
import com.osd.safety.entity.User;
import com.osd.safety.exception.BadRequestException;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.ReviewRepository;
import com.osd.safety.repository.ServiceRequestRepository;
import com.osd.safety.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис для работы с отзывами
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ServiceRequestRepository requestRepository;

    public Page<ReviewDto> getReviewsBySpecialist(Long specialistId, Pageable pageable) {
        return reviewRepository.findBySpecialistIdOrderByCreatedAtDesc(specialistId, pageable)
                .map(this::mapToDto);
    }

    public Page<ReviewDto> getReviewsByUser(Long userId, Pageable pageable) {
        return reviewRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::mapToDto);
    }

    public Double getSpecialistRating(Long specialistId) {
        return reviewRepository.getAverageRatingBySpecialistId(specialistId);
    }

    public long getSpecialistReviewCount(Long specialistId) {
        return reviewRepository.countBySpecialistId(specialistId);
    }

    @Transactional
    public ReviewDto createReview(Long userId, CreateReviewRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));

        User specialist = userRepository.findById(request.getSpecialistId())
                .orElseThrow(() -> new ResourceNotFoundException("Специалист", "id", request.getSpecialistId()));

        // Проверяем, что пользователь не оставляет отзыв себе
        if (userId.equals(request.getSpecialistId())) {
            throw new BadRequestException("Нельзя оставить отзыв самому себе");
        }

        ServiceRequest serviceRequest = null;
        if (request.getRequestId() != null) {
            serviceRequest = requestRepository.findById(request.getRequestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Заявка", "id", request.getRequestId()));

            // Проверяем, не оставлен ли уже отзыв на эту заявку
            if (reviewRepository.existsByUserIdAndRequestId(userId, request.getRequestId())) {
                throw new BadRequestException("Вы уже оставили отзыв на эту заявку");
            }
        }

        Review review = Review.builder()
                .user(user)
                .specialist(specialist)
                .request(serviceRequest)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        review = reviewRepository.save(review);
        log.info("Пользователь {} оставил отзыв специалисту {} с оценкой {}", 
                user.getEmail(), specialist.getEmail(), request.getRating());
        return mapToDto(review);
    }

    private ReviewDto mapToDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .userId(review.getUser().getId())
                .userName(review.getUser().getFullName())
                .specialistId(review.getSpecialist().getId())
                .specialistName(review.getSpecialist().getFullName())
                .requestId(review.getRequest() != null ? review.getRequest().getId() : null)
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
