package com.seathop.dto;

import java.util.List;

import com.seathop.model.RouteStop;

public record GetRouteStopsResponse(
        List<RouteStop> stops) {

}
