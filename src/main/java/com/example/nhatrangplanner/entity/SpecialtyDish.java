package com.example.nhatrangplanner.entity;

import com.example.nhatrangplanner.enums.DishCategory;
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
@Table(name = "specialty_dishes")
public class SpecialtyDish {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 160)
    private String slug;

    @Column(nullable = false, length = 180)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private DishCategory category;

    @Column(name = "short_description", nullable = false, length = 700)
    private String shortDescription;

    @Column(name = "how_to_enjoy", columnDefinition = "TEXT")
    private String howToEnjoy;

    @Column(name = "typical_price", precision = 15, scale = 2)
    private BigDecimal typicalPrice;

    @Column(name = "price_unit", length = 80)
    private String priceUnit;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    @Column(name = "image_alt", length = 500)
    private String imageAlt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recommended_place_id")
    private Place recommendedPlace;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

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
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
