package com.osd.safety.entity;

import com.osd.safety.entity.enums.TimerStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Сущность таймера задачи (SHEQSY)
 */
@Entity
@Table(name = "task_timers")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskTimer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "task_name", nullable = false, length = 255)
    private String taskName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Builder.Default
    private TimerStatus status = TimerStatus.ACTIVE;

    @CreatedDate
    @Column(name = "started_at", updatable = false)
    private LocalDateTime startedAt;

    @Column(name = "expected_end_at", nullable = false)
    private LocalDateTime expectedEndAt;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @PrePersist
    public void prePersist() {
        if (startedAt == null) {
            startedAt = LocalDateTime.now();
        }
        if (expectedEndAt == null && durationMinutes != null) {
            expectedEndAt = startedAt.plusMinutes(durationMinutes);
        }
    }

    public void confirm() {
        this.status = TimerStatus.CONFIRMED;
        this.confirmedAt = LocalDateTime.now();
    }

    public void markOverdue() {
        this.status = TimerStatus.OVERDUE;
    }

    public void cancel() {
        this.status = TimerStatus.CANCELLED;
    }

    public boolean isOverdue() {
        return status == TimerStatus.ACTIVE && 
               LocalDateTime.now().isAfter(expectedEndAt);
    }
}
