package com.seathop.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateExtraTripRequest(
                @NotNull Long routeId,
                Long driverId,
                @Positive @NotNull Integer capacity,
                @NotNull LocalDate serviceDate,
                @NotNull LocalTime departureTime) {

}
