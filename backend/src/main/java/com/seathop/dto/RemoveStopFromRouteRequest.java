package com.seathop.dto;

import jakarta.validation.constraints.NotNull;

public record RemoveStopFromRouteRequest(
        @NotNull Long routeId,
        @NotNull Long stopId) {

}
