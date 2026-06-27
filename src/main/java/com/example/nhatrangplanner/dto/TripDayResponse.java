package com.example.nhatrangplanner.dto;

import java.time.LocalDate;
import java.util.List;

public record TripDayResponse(
        Long id,
        Integer dayNumber,
        LocalDate travelDate,
        String title,
        String summary,
        PlaceSummaryResponse hotel,
        List<ScheduleBlockResponse> scheduleBlocks
) {}
