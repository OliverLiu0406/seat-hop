package com.seathop.dto;

import com.seathop.model.TripStatus;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateTripRequest(
        Long driverId,
        @Positive Integer capacity,
        TripStatus status,
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 255) String cancelReason) {
    public UpdateTripRequest {
        if (driverId == null)
            driverId = null;
        if (capacity == null)
            capacity = null;
        if (status == null)
            status = null;
        if (cancelReason == null)
            cancelReason = null;
    }
}
