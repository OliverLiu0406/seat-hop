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

import com.seathop.dto.CreateRouteRequest;
import com.seathop.dto.ModifyRouteRequest;
import com.seathop.service.RouteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/admin/routes")
public class AdminRouteController {
    private final RouteService routeService;

    public AdminRouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    /**
     * Create a new route and insert in database
     * 
     * @apiNote
     * @param req CreateRouteRequest(name)
     * @return ResponseEntity<Void> (NO_CONTENT)
     */
    @PostMapping("/route")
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
    @PatchMapping("/route")
    public ResponseEntity<Void> modifyRoute(@Valid @RequestBody ModifyRouteRequest req) {
        routeService.modifyRoute(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Delete route by id
     * 
     * @param req DeleteRouteRequest(id)
     * @return ResponseEntity<Void> (NO_CONTENT)
     */
    @DeleteMapping("/route/{id}")
    public ResponseEntity<Void> deleteRoute(@PathVariable Long id) {
        routeService.deleteRoute(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
