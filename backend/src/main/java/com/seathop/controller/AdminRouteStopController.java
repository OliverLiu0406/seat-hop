package com.seathop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.CreateNewRouteStopRequest;
import com.seathop.service.RouteStopService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/route-stops")
public class AdminRouteStopController {
    private final RouteStopService routeStopService;

    public AdminRouteStopController(RouteStopService routeStopService) {
        this.routeStopService = routeStopService;
    }

    /**
     * Add consecutive stops on a route. It can insert before or after a reference
     * stop.
     * By default, it will add to the end (after the highest sequence) of the route.
     * 
     * @param req CreateNewRouteStopRequest(routeId, List<stopItem>, insertBefore,
     *            insertAfter)
     *            stopItem contains stopId and minutesFromStart
     * @return ResponseEntity(NO_CONTENT)
     */
    @PostMapping("/route-stop")
    public ResponseEntity<Void> createNewRouteStop(@Valid @RequestBody CreateNewRouteStopRequest req) {
        routeStopService.createNewRouteStop(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Remove a stop from a route
     * 
     * @param req RemoveStopFromRouteRequest(routeId, stopId)
     * @return ResponseEntity(NO_CONTENT)
     */
    @DeleteMapping("/routes/{routeId}/stops/{stopId}")
    public ResponseEntity<Void> removeStopFromRoute(@PathVariable Long routeId, @PathVariable Long stopId) {
        routeStopService.removeStopFromRoute(routeId, stopId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
