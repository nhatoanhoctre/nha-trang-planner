package com.example.nhatrangplanner.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "schedule_place_options")
public class SchedulePlaceOption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "schedule_block_id", nullable = false)
    private ScheduleBlock scheduleBlock;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;

    @Column(name = "option_order", nullable = false)
    private Integer optionOrder;

    @Column(name = "selection_reason", columnDefinition = "TEXT")
    private String selectionReason;

    @Column(name = "recommended_dishes", columnDefinition = "TEXT")
    private String recommendedDishes;

    @Column(name = "estimated_price_per_person", precision = 15, scale = 2)
    private BigDecimal estimatedPricePerPerson;

    @Column(name = "distance_from_previous_place", length = 100)
    private String distanceFromPreviousPlace;

    @Column(name = "travel_duration", length = 100)
    private String travelDuration;

    @Column(name = "is_recommended", nullable = false)
    private boolean recommended;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = createdAt == null ? now : createdAt;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() { updatedAt = LocalDateTime.now(); }
}
