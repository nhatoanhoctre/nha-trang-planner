package com.example.nhatrangplanner.entity;

import com.example.nhatrangplanner.enums.PlaceType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "places")
public class Place {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên địa điểm không được để trống")
    @Column(nullable = false, length = 180)
    private String name;

    @NotBlank(message = "Slug không được để trống")
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "Slug chỉ gồm chữ thường không dấu, số và dấu gạch ngang")
    @Column(nullable = false, unique = true, length = 180)
    private String slug;

    @NotNull(message = "Hãy chọn loại địa điểm")
    @Enumerated(EnumType.STRING)
    @Column(name = "place_type", nullable = false, length = 30)
    private PlaceType placeType;

    @NotBlank(message = "Địa chỉ không được để trống")
    @Column(nullable = false, length = 500)
    private String address;

    @DecimalMin(value = "-90.0", message = "Vĩ độ không hợp lệ")
    @DecimalMax(value = "90.0", message = "Vĩ độ không hợp lệ")
    private BigDecimal latitude;

    @DecimalMin(value = "-180.0", message = "Kinh độ không hợp lệ")
    @DecimalMax(value = "180.0", message = "Kinh độ không hợp lệ")
    private BigDecimal longitude;

    @Column(name = "short_description", length = 700)
    private String shortDescription;

    @Column(name = "full_description", columnDefinition = "TEXT")
    private String fullDescription;

    @Column(columnDefinition = "TEXT")
    private String highlights;

    @Column(name = "opening_hours", length = 255)
    private String openingHours;

    @Column(length = 80)
    private String phone;

    @Pattern(regexp = "^$|https?://.*", message = "Website phải bắt đầu bằng http:// hoặc https://")
    @Column(name = "website_url", length = 1000)
    private String websiteUrl;

    @Pattern(regexp = "^$|https?://.*", message = "Link bản đồ phải bắt đầu bằng http:// hoặc https://")
    @Column(name = "map_url", length = 1000)
    private String mapUrl;

    @PositiveOrZero(message = "Giá không được âm")
    @Column(name = "average_price", precision = 15, scale = 2)
    private BigDecimal averagePrice;

    @Column(name = "price_unit", length = 80)
    private String priceUnit;

    @DecimalMin(value = "0.0", message = "Rating phải từ 0 đến 5")
    @DecimalMax(value = "5.0", message = "Rating phải từ 0 đến 5")
    @Column(name = "google_rating", precision = 2, scale = 1)
    private BigDecimal googleRating;

    @DecimalMin(value = "0.0", message = "Rating phải từ 0 đến 5")
    @DecimalMax(value = "5.0", message = "Rating phải từ 0 đến 5")
    @Column(name = "tripadvisor_rating", precision = 2, scale = 1)
    private BigDecimal tripadvisorRating;

    @DecimalMin(value = "0.0", message = "Rating phải từ 0 đến 5")
    @DecimalMax(value = "5.0", message = "Rating phải từ 0 đến 5")
    @Column(name = "foody_rating", precision = 2, scale = 1)
    private BigDecimal foodyRating;

    @PositiveOrZero(message = "Số lượt đánh giá không được âm")
    @Column(name = "review_count")
    private Integer reviewCount;

    @Column(name = "image_keyword", length = 255)
    private String imageKeyword;

    @Pattern(regexp = "^$|https?://.*|/.*", message = "URL ảnh không hợp lệ")
    @Column(name = "cover_image_url", length = 1000)
    private String coverImageUrl;

    @OneToMany(mappedBy = "place", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private List<PlaceImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "place", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("tagName ASC")
    private List<PlaceTag> tags = new ArrayList<>();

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
