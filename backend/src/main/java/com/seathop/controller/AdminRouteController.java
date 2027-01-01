package com.seathop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.CreateNewRouteStopRequest;
import com.seathop.dto.CreateRouteRequest;
import com.seathop.dto.ModifyRouteRequest;
import com.seathop.service.RouteService;
import com.seathop.service.RouteStopService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/admin/routes")
public class AdminRouteController {
    private final RouteService routeService;
    private final RouteStopService routeStopService;

    public AdminRouteController(RouteService routeService, RouteStopService routeStopService) {
        this.routeService = routeService;
        this.routeStopService = routeStopService;
    }

    /**
     * Create a new route and insert in database
     * 
     * @apiNote
     * @param req CreateRouteRequest(name)
     * @return ResponseEntity<Void> (NO_CONTENT)
     */
    @PostMapping
    public ResponseEntity<Void> createNewRoute(@Valid @RequestBody CreateRouteRequest req) {
        routeService.createNewRoute(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Modify route name
     * 
     * @param req ModifyRouteRequest(id, name)
     * @return ResponseEntity<Void> (NO_CONTENT)
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Void> modifyRoute(@PathVariable Long id, @Valid @RequestBody ModifyRouteRequest req) {
        routeService.modifyRoute(id, req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Delete route by id
     * 
     * @param req DeleteRouteRequest(routeId)
     * @return ResponseEntity<Void> (NO_CONTENT)
     */
    @DeleteMapping("/{routeId}")
    public ResponseEntity<Void> deleteRoute(@PathVariable Long routeId) {
        routeService.deleteRoute(routeId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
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
    @PostMapping("/{routeId}/stops")
    public ResponseEntity<Void> createNewRouteStop(@PathVariable Long routeId,
            @Valid @RequestBody CreateNewRouteStopRequest req) {
        routeStopService.createNewRouteStop(routeId, req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Remove a stop from a route
     * 
     * @param req RemoveStopFromRouteRequest(routeId, stopId)
     * @return ResponseEntity(NO_CONTENT)
     */
    @DeleteMapping("/{routeId}/stops/{stopId}")
    public ResponseEntity<Void> removeStopFromRoute(@PathVariable Long routeId, @PathVariable Long stopId) {
        routeStopService.removeStopFromRoute(routeId, stopId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
