package com.seathop.dto;

import java.time.LocalTime;

import com.seathop.model.Weekday;

import jakarta.validation.constraints.Positive;

public record UpdateTimetableEntryRequest(
        Long newRouteId,
        Weekday newWeekday,
        LocalTime newDepartureTime,
        @Positive Integer newCapacity,
        Boolean isActive) {

}
