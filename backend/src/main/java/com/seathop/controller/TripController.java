package com.seathop.controller;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.GetTripDetailsResponse;
import com.seathop.dto.GetTripsResponse;
import com.seathop.service.TripService;

@RestController
@RequestMapping("/api/trips")
public class TripController {
    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    /**
     * Get all trips form a given service date
     * 
     * @param serviceDate (format: "YYYY-MM-DD", e.g.
     *                    "2027-01-01")
     * @return GetTripsResponse: List<Trip> trips
     */
    @GetMapping(params = "serviceDate")
    public ResponseEntity<GetTripsResponse> getScheduledTripByServiceDate(@RequestParam LocalDate serviceDate) {
        return ResponseEntity.ok(tripService.getScheduledTripByServiceDate(serviceDate));
    }

    /**
     * Get details of a specific trip
     * 
     * @param tripId
     * @return GetTripDetailsResponse: Trip trip, List<TripSegment> segments
     */
    @GetMapping("/{tripId}")
    public ResponseEntity<GetTripDetailsResponse> getTripDetails(@PathVariable Long tripId) {
        return ResponseEntity.ok(tripService.getTripDetails(tripId));
    }
}
