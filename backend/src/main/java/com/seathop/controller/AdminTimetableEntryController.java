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

import com.seathop.dto.CreateTimetableEntryRequest;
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

    @PostMapping("/timetable-entry")
    public ResponseEntity<Void> createTimetableEntry(@Valid @RequestBody CreateTimetableEntryRequest req) {
        timetableEntryService.createTimetableEntry(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/timetable-entry")
    public ResponseEntity<Void> updateTimetableEntry(@Valid @RequestBody UpdateTimetableEntryRequest req) {
        timetableEntryService.updateTimetableEntry(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/timetable-entry/{id}")
    public ResponseEntity<Void> deleteTimetableEntry(@PathVariable Long id) {
        timetableEntryService.deleteTimetableEntry(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
