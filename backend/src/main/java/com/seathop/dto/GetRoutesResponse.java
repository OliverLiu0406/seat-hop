package com.seathop.dto;

import java.util.List;

import com.seathop.model.Route;

public record GetRoutesResponse(List<Route> routes) {

}