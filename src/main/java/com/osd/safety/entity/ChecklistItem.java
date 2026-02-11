package com.osd.safety.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Сущность пункта чек-листа
 */
@Entity
@Table(name = "checklist_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChecklistItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checklist_id", nullable = false)
    private Checklist checklist;

    @Column(name = "item_text", nullable = false, length = 500)
    private String itemText;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "comment", length = 1000)
    private String comment;

    @Column(name = "is_completed")
    @Builder.Default
    private Boolean isCompleted = false;

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by")
    private User completedBy;

    public void complete(User user) {
        this.isCompleted = true;
        this.completedAt = LocalDateTime.now();
        this.completedBy = user;
    }

    public void uncomplete() {
        this.isCompleted = false;
        this.completedAt = null;
        this.completedBy = null;
    }
}
