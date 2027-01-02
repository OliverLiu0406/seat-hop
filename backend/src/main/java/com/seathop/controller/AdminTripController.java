package com.seathop.controller;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.CreateExtraTripRequest;
import com.seathop.dto.CreateTripRequest;
import com.seathop.dto.GetTripsResponse;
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

    /**
     * Create a new trip from a timetable entry
     * 
     * @param req CreateTripRequest:
     *            Long timetableEntryId,
     *            Localdate serviceDate ("YYYY-MM-DD"),
     *            (optional) Long driverId
     * @return 204
     */
    @PostMapping
    public ResponseEntity<Void> createTrip(@Valid @RequestBody CreateTripRequest req) {
        tripService.createTrip(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Create an extra trip which is outside of the timetable
     * 
     * @param req CreateExtraTripRequest:
     *            Long routeId,
     *            Integer capacity,
     *            LocalDate serviceDate,
     *            LocalTime departureTime,
     *            (optional) Long driverId
     * @return 204
     */
    @PostMapping("/extra")
    public ResponseEntity<Void> createExtraTrip(@Valid @RequestBody CreateExtraTripRequest req) {
        tripService.createExtraTrip(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Update a trip
     * 
     * @param tripId
     * @param req    UpdateTripRequest:
     *               (optional) Long driverId,
     *               (optional) Long capacity (positive),
     *               (optional) TripStatus status,
     *               (optional) String cancelReason (max = 255)
     * 
     * @return 204
     */
    @PatchMapping("/{tripId}")
    public ResponseEntity<Void> updateTrip(@PathVariable Long tripId, @Valid @RequestBody UpdateTripRequest req) {
        tripService.updateTrip(tripId, req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Get trip from a service date
     * 
     * @param serviceDate "YYY-MM-DD"
     * @return 200 + GetTripsResponse:
     *         List<Trip> trips
     */
    @GetMapping(params = "serviceDate")
    public ResponseEntity<GetTripsResponse> getTripsByServiceDate(@RequestParam LocalDate serviceDate) {
        return ResponseEntity.ok(tripService.getTripsByServiceDate(serviceDate));
    }
}
