package com.seathop.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seathop.dto.GetTimetableEntriesResponse;
import com.seathop.service.TimetableEntryService;

@RestController
@RequestMapping("/api/timetable-entries")
public class TimetableEntryController {
    private final TimetableEntryService timetableEntryService;

    public TimetableEntryController(TimetableEntryService timetableEntryService) {
        this.timetableEntryService = timetableEntryService;
    }

    @GetMapping
    public ResponseEntity<GetTimetableEntriesResponse> getAllActiveTimetableEntries() {
        return ResponseEntity.ok(timetableEntryService.getAllActiveTimetableEntries());
    }

    @GetMapping(params = "routeId")
    public ResponseEntity<GetTimetableEntriesResponse> getActiveTimetableEntriesByRouteId(@RequestParam Long routeId) {
        return ResponseEntity.ok(timetableEntryService.getActiveTimetableEntriesByRouteId(routeId));
    }
}
