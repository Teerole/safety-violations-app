package com.osd.safety.repository;

import com.osd.safety.entity.ServiceRequest;
import com.osd.safety.entity.enums.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    Page<ServiceRequest> findByUserId(Long userId, Pageable pageable);

    Page<ServiceRequest> findByUserIdAndStatus(Long userId, RequestStatus status, Pageable pageable);

    Page<ServiceRequest> findBySpecialistId(Long specialistId, Pageable pageable);

    Page<ServiceRequest> findByStatus(RequestStatus status, Pageable pageable);

    @Query("SELECT sr FROM ServiceRequest sr WHERE sr.specialist IS NULL AND sr.status = 'PENDING'")
    Page<ServiceRequest> findPendingRequestsWithoutSpecialist(Pageable pageable);

    @Query("SELECT sr FROM ServiceRequest sr WHERE sr.specialist.id = :specialistId AND sr.status IN :statuses")
    Page<ServiceRequest> findBySpecialistIdAndStatusIn(
            @Param("specialistId") Long specialistId,
            @Param("statuses") List<RequestStatus> statuses,
            Pageable pageable);

    @Query("SELECT COUNT(sr) FROM ServiceRequest sr WHERE sr.status = :status")
    long countByStatus(@Param("status") RequestStatus status);

    @Query("SELECT COUNT(sr) FROM ServiceRequest sr WHERE sr.createdAt >= :startDate AND sr.createdAt <= :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT sr.status, COUNT(sr) FROM ServiceRequest sr GROUP BY sr.status")
    List<Object[]> countByStatusGrouped();
}
