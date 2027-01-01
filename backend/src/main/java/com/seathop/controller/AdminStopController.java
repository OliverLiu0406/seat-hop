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

import com.seathop.service.StopService;

import jakarta.validation.Valid;

import com.seathop.dto.*;

//the GET mehod of stops is not in AdminStopController, its locate at UserStopController, which can be accessed by passengers
@RestController
@RequestMapping("/api/admin/stops")
public class AdminStopController {
    private final StopService stopService;

    public AdminStopController(StopService stopService) {
        this.stopService = stopService;
    }

    /**
     * Create a new stop and insert in database
     * 
     * @apiNote latitude and longitude are Composite Unique Index, name can be
     *          repaeated
     * @param req CreateStopRequest(name, latitude, longitude)
     * @return ResponseEntity<Void> (NO_CONTENT)
     */
    @PostMapping
    public ResponseEntity<Void> createNewStop(@Valid @RequestBody CreateStopRequest req) {
        stopService.createNewStop(req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Modify stop name, latitude, or longitude
     * 
     * @param req ModifyStopRequest(id, name, latitude, longitude)
     * @return ResponseEntity<Void> (NO_CONTENT)
     */
    @PatchMapping("/{stopId}")
    public ResponseEntity<Void> modifyStop(@PathVariable Long stopId, @Valid @RequestBody ModifyStopRequest req) {
        stopService.modifyStop(stopId, req);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Delete stop by id
     * 
     * @param req DeleteStopRequest(id)
     * @return ResponseEntity<Void> (NO_CONTENT)
     */
    @DeleteMapping("/{stopId}")
    public ResponseEntity<Void> deleteStop(@PathVariable Long stopId) {
        stopService.deleteStop(stopId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
