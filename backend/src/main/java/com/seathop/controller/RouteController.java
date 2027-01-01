package com.seathop.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.GetRouteStopsResponse;
import com.seathop.dto.GetRoutesResponse;
import com.seathop.service.RouteService;
import com.seathop.service.RouteStopService;

@RestController
@RequestMapping("/api/routes")
public class RouteController {
    private final RouteService routeService;
    private final RouteStopService routeStopService;

    public RouteController(RouteService routeService, RouteStopService routeStopService) {
        this.routeService = routeService;
        this.routeStopService = routeStopService;
    }

    /**
     * Get all routes from database
     * 
     * @return GetRoutesResponse(List<Route>)
     */
    @GetMapping
    public ResponseEntity<GetRoutesResponse> getAllRoutes() {
        return ResponseEntity.ok(routeService.getAllRoutes());
    }

    /**
     * Get routes by name from database (include routes with same name)
     * 
     * @param name route name
     * @return GetRoutesResponse(List<Route>)
     */
    @GetMapping(params = "name")
    public ResponseEntity<GetRoutesResponse> getRoutesByName(@RequestParam String name) {
        return ResponseEntity.ok(routeService.getRoutesByName(name));
    }

    /**
     * Get all stops from a given route
     * 
     * @param req GetRouteStopsRequest(routeId)
     * @return GetRouteStopsRespond(List<RouteStop>)
     */
    @GetMapping("/{routeId}/stops")
    public ResponseEntity<GetRouteStopsResponse> getAllRouteStopsFromGivenRoute(
            @PathVariable Long routeId) {
        return ResponseEntity.ok(routeStopService.getAllRouteStopsFromGivenRoute(routeId));
    }

}
