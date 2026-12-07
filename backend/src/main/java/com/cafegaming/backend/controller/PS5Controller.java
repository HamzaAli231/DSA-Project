
package com.cafegaming.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cafegaming.backend.model.PS5;
import com.cafegaming.backend.service.PS5Service;

@RestController
@RequestMapping("/api/ps5")
public class PS5Controller {

    private final PS5Service service;

    public PS5Controller(PS5Service service) {
        this.service = service;
    }

    @GetMapping
    public List<PS5> getAllPS5s() {
        return service.getAllPS5s();
    }

    @GetMapping("/{id}")
    public PS5 getPS5ById(@PathVariable Long id) {
        return service.getPS5ById(id);
    }

    @GetMapping("/station/{stationId}")
    public PS5 getPS5ByStationId(
            @PathVariable Long stationId) {
        return service.getPS5ByStationId(stationId);
    }

    @PostMapping
    public ResponseEntity<String> addPS5(@RequestBody PS5 ps5) {
        service.addPS5(ps5);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("PS5 added successfully.");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updatePS5(
            @PathVariable Long id,
            @RequestBody PS5 ps5) {
        service.updatePS5(id, ps5);
        return ResponseEntity.ok("PS5 updated successfully.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePS5(
            @PathVariable Long id) {
        service.deletePS5(id);
        return ResponseEntity.ok("PS5 deleted successfully.");
    }
}
