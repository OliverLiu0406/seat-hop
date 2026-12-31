package com.seathop.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CreateNewRouteStopRequest(
                @NotNull Long routeId,
                @NotEmpty List<@Valid RouteStopItem> stops,
                Long insertBeforeStopId,
                Long insertAfterStopId) {

}
