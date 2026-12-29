package com.seathop.dto;

import jakarta.validation.constraints.NotNull;

public record DeleteStopRequest(@NotNull Long id) {

}
