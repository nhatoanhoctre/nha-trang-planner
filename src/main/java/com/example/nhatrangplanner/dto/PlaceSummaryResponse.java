package com.example.nhatrangplanner.dto;

import com.example.nhatrangplanner.enums.PlaceType;

import java.math.BigDecimal;
import java.util.List;

public record PlaceSummaryResponse(
        Long id,
        String name,
        String slug,
        PlaceType placeType,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String shortDescription,
        BigDecimal averagePrice,
        String priceUnit,
        BigDecimal preferredRating,
        Integer reviewCount,
        String coverImageUrl,
        List<String> tags,
        String mapUrl
) {}
