package com.seathop.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.GetStopsResponse;
import com.seathop.service.StopService;

@RestController
@RequestMapping("/api/stops")
public class StopController {
    private final StopService stopService;

    public StopController(StopService stopService) {
        this.stopService = stopService;
    }

    /**
     * Get all stops from database
     * 
     * @return GetStopsResponse(List<Stop>)
     */
    @GetMapping
    public ResponseEntity<GetStopsResponse> getAllStops() {
        return ResponseEntity.ok(stopService.getAllStops());
    }

    /**
     * Get stops by name from database (include stops with same name)
     * 
     * @param name stop name
     * @return GetStopsResponse(List<Stop>)
     */
    @GetMapping(params = "name")
    public ResponseEntity<GetStopsResponse> getStopsByName(@RequestParam String name) {
        return ResponseEntity.ok(stopService.getStopsByName(name));
    }
}
