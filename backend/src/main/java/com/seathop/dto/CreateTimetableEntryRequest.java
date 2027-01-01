package com.seathop.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalTime;
import java.util.List;

import com.seathop.model.Weekday;

public record CreateTimetableEntryRequest(
                @NotNull Long routeId,
                @NotEmpty List<@NotNull Weekday> weekdays,
                @NotNull LocalTime departureTime,
                @NotNull @Positive Integer capacity,
                Boolean isActive) {
        public CreateTimetableEntryRequest {
                if (isActive == null)
                        isActive = true;
        }
}
