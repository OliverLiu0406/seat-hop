package com.seathop.dto;

import java.util.List;

import com.seathop.model.Stop;

public record GetStopsResponse(List<Stop> stops) {
}
