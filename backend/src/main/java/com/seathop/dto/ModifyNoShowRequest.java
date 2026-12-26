package com.seathop.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ModifyNoShowRequest(@NotNull @Min(0) @Max(3) Integer noShowCount) {

}
