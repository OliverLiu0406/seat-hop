package com.seathop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.CreateTimetableEntryRequest;
import com.seathop.dto.GetTimetableEntriesResponse;
import com.seathop.dto.UpdateTimetableEntryRequest;
import com.seathop.service.TimetableEntryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/timetable-entries")
public class AdminTimetableEntryController {
    private final TimetableEntryService timetableEntryService;

    public AdminTimetableEntryController(TimetableEntryService timetableEntryService) {
        this.timetableEntryService = timetableEntryService;
    }

    @PostMapping
    public ResponseEntity<Void> createTimetableEntry(@Valid @RequestBody CreateTimetableEntryRequest req) {
        timetableEntryService.createTimetableEntry(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/{timetableEntryId}")
    public ResponseEntity<Void> updateTimetableEntry(@PathVariable Long timetableEntryId,
            @Valid @RequestBody UpdateTimetableEntryRequest req) {
        timetableEntryService.updateTimetableEntry(timetableEntryId, req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/{timetableEntryId}")
    public ResponseEntity<Void> deleteTimetableEntry(@PathVariable Long timetableEntryId) {
        timetableEntryService.deleteTimetableEntry(timetableEntryId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping
    public ResponseEntity<GetTimetableEntriesResponse> getAllTimetableEntries() {
        return ResponseEntity.ok(timetableEntryService.getAllTimetableEntries());
    }

    @GetMapping(params = "routeId")
    public ResponseEntity<GetTimetableEntriesResponse> getTimetableEntriesByRouteId(@RequestParam Long routeId) {
        return ResponseEntity.ok(timetableEntryService.getTimetableEntriesByRouteId(routeId));
    }
}
