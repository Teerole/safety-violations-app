package com.osd.safety.repository;

import com.osd.safety.entity.TaskTimer;
import com.osd.safety.entity.enums.TimerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskTimerRepository extends JpaRepository<TaskTimer, Long> {

    List<TaskTimer> findByUserIdAndStatusOrderByExpectedEndAtAsc(Long userId, TimerStatus status);

    Page<TaskTimer> findByUserIdOrderByStartedAtDesc(Long userId, Pageable pageable);

    @Query("SELECT t FROM TaskTimer t WHERE t.status = 'ACTIVE' AND t.expectedEndAt < :now")
    List<TaskTimer> findOverdueTimers(@Param("now") LocalDateTime now);

    @Query("SELECT t FROM TaskTimer t WHERE t.user.id IN :userIds AND t.status = 'ACTIVE' ORDER BY t.expectedEndAt ASC")
    List<TaskTimer> findActiveTimersForUsers(@Param("userIds") List<Long> userIds);

    @Query("SELECT COUNT(t) FROM TaskTimer t WHERE t.status = :status")
    long countByStatus(@Param("status") TimerStatus status);

    @Query("SELECT COUNT(t) FROM TaskTimer t WHERE t.status = 'OVERDUE' AND t.startedAt >= :startDate AND t.startedAt <= :endDate")
    long countOverdueByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
