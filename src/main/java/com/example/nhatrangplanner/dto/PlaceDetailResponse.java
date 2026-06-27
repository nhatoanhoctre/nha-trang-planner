package com.example.nhatrangplanner.dto;

import com.example.nhatrangplanner.enums.PlaceType;

import java.math.BigDecimal;
import java.util.List;

public record PlaceDetailResponse(
        Long id,
        String name,
        String slug,
        PlaceType placeType,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String shortDescription,
        String fullDescription,
        String highlights,
        String openingHours,
        String phone,
        String websiteUrl,
        String mapUrl,
        BigDecimal averagePrice,
        String priceUnit,
        BigDecimal googleRating,
        BigDecimal tripadvisorRating,
        BigDecimal foodyRating,
        Integer reviewCount,
        String coverImageUrl,
        List<ImageResult> images,
        List<String> tags
) {}
