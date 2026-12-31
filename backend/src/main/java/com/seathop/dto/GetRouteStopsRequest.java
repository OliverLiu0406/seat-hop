package com.seathop.dto;

import jakarta.validation.constraints.NotNull;

public record GetRouteStopsRequest(
        @NotNull Long routeId) {

}
