package com.example.nhatrangplanner.dto;

import com.example.nhatrangplanner.enums.ScheduleBlockType;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

public record ScheduleBlockResponse(
        Long id,
        ScheduleBlockType blockType,
        String title,
        LocalTime startTime,
        LocalTime endTime,
        String description,
        PlaceSummaryResponse primaryPlace,
        BigDecimal estimatedCost,
        String travelDistance,
        String travelDuration,
        String notes,
        Integer displayOrder,
        List<SchedulePlaceOptionResponse> placeOptions
) {}
