package com.osd.safety.repository;

import com.osd.safety.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findBySpecialistIdOrderByCreatedAtDesc(Long specialistId, Pageable pageable);

    Page<Review> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.specialist.id = :specialistId")
    Double getAverageRatingBySpecialistId(@Param("specialistId") Long specialistId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.specialist.id = :specialistId")
    long countBySpecialistId(@Param("specialistId") Long specialistId);

    boolean existsByUserIdAndRequestId(Long userId, Long requestId);
}
