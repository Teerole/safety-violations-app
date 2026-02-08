package com.osd.safety.repository;

import com.osd.safety.entity.LocationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LocationLogRepository extends JpaRepository<LocationLog, Long> {

    @Query("SELECT l FROM LocationLog l WHERE l.user.id = :userId ORDER BY l.recordedAt DESC LIMIT 1")
    Optional<LocationLog> findLatestByUserId(@Param("userId") Long userId);

    Page<LocationLog> findByUserIdOrderByRecordedAtDesc(Long userId, Pageable pageable);

    @Query("SELECT l FROM LocationLog l WHERE l.user.id = :userId AND l.recordedAt >= :startDate AND l.recordedAt <= :endDate ORDER BY l.recordedAt ASC")
    List<LocationLog> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT l FROM LocationLog l WHERE l.user.id IN :userIds AND l.recordedAt = " +
           "(SELECT MAX(l2.recordedAt) FROM LocationLog l2 WHERE l2.user.id = l.user.id)")
    List<LocationLog> findLatestForUsers(@Param("userIds") List<Long> userIds);
}
