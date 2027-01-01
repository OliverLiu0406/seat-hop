package com.seathop.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record CreateTripRequest(
        @NotNull Long timetableEntryId,
        Long driverId,
        @NotNull LocalDate serviceDate) {
    public CreateTripRequest {
        if (driverId == null)
            driverId = null;
    }
}
