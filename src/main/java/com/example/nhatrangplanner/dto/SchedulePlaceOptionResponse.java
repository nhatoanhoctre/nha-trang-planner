package com.example.nhatrangplanner.dto;

import java.math.BigDecimal;

public record SchedulePlaceOptionResponse(
        Long id,
        Integer optionOrder,
        boolean recommended,
        String selectionReason,
        String recommendedDishes,
        BigDecimal estimatedPricePerPerson,
        String distanceFromPreviousPlace,
        String travelDuration,
        PlaceSummaryResponse place
) {}
