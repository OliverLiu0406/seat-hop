package com.seathop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.CreateExtraTripRequest;
import com.seathop.dto.CreateTripRequest;
import com.seathop.dto.UpdateTripRequest;
import com.seathop.service.TripService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/trips")
public class AdminTripController {
    private final TripService tripService;

    public AdminTripController(TripService tripService) {
        this.tripService = tripService;
    }

    @PostMapping
    public ResponseEntity<Void> createTrip(@Valid @RequestBody CreateTripRequest req) {
        tripService.createTrip(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/extra")
    public ResponseEntity<Void> createExtraTrip(@Valid @RequestBody CreateExtraTripRequest req) {
        tripService.createExtraTrip(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/{tripId}")
    public ResponseEntity<Void> updateTrip(@PathVariable Long tripId, @Valid @RequestBody UpdateTripRequest req) {
        tripService.updateTrip(tripId, req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
