package com.seathop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ModifyRouteRequest(
        @NotBlank @Size(max = 100) String name) {

}
