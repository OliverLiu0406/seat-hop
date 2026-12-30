package com.seathop.dto;

import jakarta.validation.constraints.NotNull;

public record DeleteRouteRequest(@NotNull Long id) {

}
