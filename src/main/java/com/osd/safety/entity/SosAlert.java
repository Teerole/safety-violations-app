package com.osd.safety.entity;

import com.osd.safety.entity.enums.SosStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Сущность SOS-оповещения (SHEQSY)
 */
@Entity
@Table(name = "sos_alerts")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SosAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(length = 500)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Builder.Default
    private SosStatus status = SosStatus.ACTIVE;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responder_id")
    private User responder;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    public void respond(User responder) {
        this.status = SosStatus.IN_PROGRESS;
        this.responder = responder;
        this.respondedAt = LocalDateTime.now();
    }

    public void resolve() {
        this.status = SosStatus.RESOLVED;
        this.resolvedAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = SosStatus.CANCELLED;
        this.resolvedAt = LocalDateTime.now();
    }
}
