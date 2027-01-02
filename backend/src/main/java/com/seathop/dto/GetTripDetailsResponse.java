package com.seathop.dto;

import java.util.List;

import com.seathop.model.Trip;
import com.seathop.model.TripSegment;

public record GetTripDetailsResponse(
        Trip trip,
        List<TripSegment> segments) {

}
