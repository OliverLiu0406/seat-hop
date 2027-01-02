package com.seathop.dto;

import java.util.List;

import com.seathop.model.Trip;

public record GetTripsResponse(
                List<Trip> trips) {

}
