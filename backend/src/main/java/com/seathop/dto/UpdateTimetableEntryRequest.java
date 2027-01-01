package com.seathop.dto;

import java.time.LocalTime;

import com.seathop.model.Weekday;

import jakarta.validation.constraints.NotNull;

public record UpdateTimetableEntryRequest(
        @NotNull Long id,
        Long newRouteId,
        Weekday newWeekday,
        LocalTime newDepartureTime,
        Integer newCapacity,
        Boolean isActive) {

}
