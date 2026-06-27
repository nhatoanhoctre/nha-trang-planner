package com.example.nhatrangplanner.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record TripResponse(
        Long id,
        String title,
        String slug,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        LocalTime arrivalTime,
        LocalTime departureTime,
        String heroImageUrl,
        List<TripDayResponse> days
) {}
