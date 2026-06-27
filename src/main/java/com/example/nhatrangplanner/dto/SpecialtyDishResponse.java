package com.example.nhatrangplanner.dto;

import com.example.nhatrangplanner.enums.DishCategory;

import java.math.BigDecimal;

public record SpecialtyDishResponse(
        Long id,
        String slug,
        String name,
        DishCategory category,
        String categoryName,
        String shortDescription,
        String howToEnjoy,
        BigDecimal typicalPrice,
        String priceUnit,
        String imageUrl,
        String imageAlt,
        PlaceSummaryResponse recommendedPlace
) {}
