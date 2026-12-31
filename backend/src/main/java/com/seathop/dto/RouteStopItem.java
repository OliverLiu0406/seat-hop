package com.seathop.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record RouteStopItem(
        @NotNull Long stopId,
        @NotNull @PositiveOrZero Integer minutesFromStart) {

}
