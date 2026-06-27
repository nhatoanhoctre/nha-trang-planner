package com.example.nhatrangplanner.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class ScheduleOptionForm {
    @NotNull
    private Long placeId;

    @NotNull
    @PositiveOrZero
    private Integer optionOrder = 1;

    private String selectionReason;
    private String recommendedDishes;

    @PositiveOrZero
    private BigDecimal estimatedPricePerPerson;

    private String distanceFromPreviousPlace;
    private String travelDuration;
    private boolean recommended;
}
