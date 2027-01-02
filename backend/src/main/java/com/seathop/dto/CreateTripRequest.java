package com.seathop.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record CreateTripRequest(
        @NotNull Long timetableEntryId,
        @NotNull LocalDate serviceDate,
        Long driverId) {
    public CreateTripRequest {
        if (driverId == null)
            driverId = null;
    }
}
