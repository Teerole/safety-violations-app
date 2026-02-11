package com.osd.safety.repository;

import com.osd.safety.entity.Violation;
import com.osd.safety.entity.enums.ViolationSeverity;
import com.osd.safety.entity.enums.ViolationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ViolationRepository extends JpaRepository<Violation, Long> {

    Page<Violation> findByReporterIdOrderByCreatedAtDesc(Long reporterId, Pageable pageable);

    Page<Violation> findByStatusOrderByCreatedAtDesc(ViolationStatus status, Pageable pageable);

    Page<Violation> findBySeverityOrderByCreatedAtDesc(ViolationSeverity severity, Pageable pageable);

    Page<Violation> findByCategoryIdOrderByCreatedAtDesc(Long categoryId, Pageable pageable);

    @Query("SELECT v FROM Violation v WHERE v.status NOT IN ('RESOLVED', 'CLOSED') ORDER BY " +
           "CASE v.severity WHEN 'CRITICAL' THEN 1 WHEN 'HIGH' THEN 2 WHEN 'MEDIUM' THEN 3 ELSE 4 END, " +
           "v.createdAt DESC")
    Page<Violation> findActiveViolationsOrderBySeverity(Pageable pageable);

    @Query("SELECT COUNT(v) FROM Violation v WHERE v.status = :status")
    long countByStatus(@Param("status") ViolationStatus status);

    @Query("SELECT COUNT(v) FROM Violation v WHERE v.severity = :severity")
    long countBySeverity(@Param("severity") ViolationSeverity severity);

    @Query("SELECT v.status, COUNT(v) FROM Violation v GROUP BY v.status")
    List<Object[]> countByStatusGrouped();

    @Query("SELECT v.severity, COUNT(v) FROM Violation v GROUP BY v.severity")
    List<Object[]> countBySeverityGrouped();

    @Query("SELECT v.category.name, COUNT(v) FROM Violation v WHERE v.category IS NOT NULL GROUP BY v.category.name")
    List<Object[]> countByCategoryGrouped();

    @Query("SELECT COUNT(v) FROM Violation v WHERE v.createdAt >= :startDate AND v.createdAt <= :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT CAST(v.createdAt AS date), COUNT(v) FROM Violation v WHERE v.createdAt >= :startDate AND v.createdAt <= :endDate GROUP BY CAST(v.createdAt AS date) ORDER BY CAST(v.createdAt AS date)")
    List<Object[]> countByDateGrouped(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
