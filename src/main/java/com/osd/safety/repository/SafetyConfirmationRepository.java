package com.osd.safety.repository;

import com.osd.safety.entity.SafetyConfirmation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface SafetyConfirmationRepository extends JpaRepository<SafetyConfirmation, Long> {

    Page<SafetyConfirmation> findByUserIdOrderByConfirmedAtDesc(Long userId, Pageable pageable);

    Page<SafetyConfirmation> findByTimerIdOrderByConfirmedAtDesc(Long timerId, Pageable pageable);

    @Query("SELECT COUNT(sc) FROM SafetyConfirmation sc WHERE sc.confirmedAt >= :startDate AND sc.confirmedAt <= :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
