package com.osd.safety.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Сущность категории нарушения
 */
@Entity
@Table(name = "violation_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ViolationCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "color_code", length = 7)
    @Builder.Default
    private String colorCode = "#FF0000";
}
