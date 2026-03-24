package com.sportsacademy.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity representing a Sport offered by the Academy.
 */
@Entity
@Table(name = "sports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Sport name is required")
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @NotBlank(message = "Category is required")
    @Column(name = "category", nullable = false, length = 50)
    private String category; // e.g., Team, Individual, Combat

    @Column(name = "max_students")
    @Min(value = 1, message = "Max students must be at least 1")
    private Integer maxStudents;

    @Column(name = "monthly_fee", nullable = false)
    @DecimalMin(value = "0.0", inclusive = false, message = "Monthly fee must be positive")
    private Double monthlyFee;

    @Column(name = "duration_weeks")
    private Integer durationWeeks;

    @Column(name = "venue", length = 150)
    private String venue;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private SportStatus status = SportStatus.AVAILABLE;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum SportStatus {
        AVAILABLE, FULL, SUSPENDED
    }
}
