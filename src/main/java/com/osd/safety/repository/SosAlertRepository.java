package com.osd.safety.repository;

import com.osd.safety.entity.SosAlert;
import com.osd.safety.entity.enums.SosStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SosAlertRepository extends JpaRepository<SosAlert, Long> {

    List<SosAlert> findByStatusInOrderByCreatedAtDesc(List<SosStatus> statuses);

    @Query("SELECT s FROM SosAlert s WHERE s.status IN ('ACTIVE', 'IN_PROGRESS') ORDER BY s.createdAt DESC")
    List<SosAlert> findActiveAlerts();

    Page<SosAlert> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<SosAlert> findByResponderIdOrderByCreatedAtDesc(Long responderId, Pageable pageable);

    @Query("SELECT COUNT(s) FROM SosAlert s WHERE s.status = :status")
    long countByStatus(@Param("status") SosStatus status);

    @Query("SELECT COUNT(s) FROM SosAlert s WHERE s.createdAt >= :startDate AND s.createdAt <= :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT AVG(EXTRACT(EPOCH FROM (s.respondedAt - s.createdAt))) FROM SosAlert s " +
           "WHERE s.respondedAt IS NOT NULL AND s.createdAt >= :startDate AND s.createdAt <= :endDate")
    Double getAverageResponseTimeInSeconds(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    Page<SosAlert> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
