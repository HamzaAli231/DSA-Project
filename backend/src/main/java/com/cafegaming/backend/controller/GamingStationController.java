
package com.cafegaming.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cafegaming.backend.model.GamingStation;
import com.cafegaming.backend.service.GamingStationService;

@RestController
@RequestMapping("/api/stations")
public class GamingStationController {

    private final GamingStationService service;

    public GamingStationController(GamingStationService service) {
        this.service = service;
    }

    @GetMapping
    public List<GamingStation> getAllStations() {
        return service.getAllStations();
    }

    @GetMapping("/{id}")
    public GamingStation getStationById(
            @PathVariable Long id) {
        return service.getStationById(id);
    }

    @GetMapping("/type/{type}")
    public List<GamingStation> getStationsByType(
            @PathVariable String type) {
        return service.getStationsByType(type);
    }

    @PostMapping
    public ResponseEntity<String> addStation(
            @RequestBody GamingStation station) {
        service.addStation(station);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Gaming station added successfully.");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateStation(
            @PathVariable Long id,
            @RequestBody GamingStation station) {
        service.updateStation(id, station);
        return ResponseEntity.ok("Gaming station updated successfully.");
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        service.updateStationStatus(id, status);
        return ResponseEntity.ok("Station status updated successfully.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStation(
            @PathVariable Long id) {
        service.deleteStation(id);
        return ResponseEntity.ok("Gaming station deleted successfully.");
    }
}
