
package com.cafegaming.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cafegaming.backend.model.PC;
import com.cafegaming.backend.service.PCService;

@RestController
@RequestMapping("/api/pcs")
public class PCController {

    private final PCService service;

    public PCController(PCService service) {
        this.service = service;
    }

    @GetMapping
    public List<PC> getAllPCs() {
        return service.getAllPCs();
    }

    @GetMapping("/{id}")
    public PC getPCById(@PathVariable Long id) {
        return service.getPCById(id);
    }

    @GetMapping("/station/{stationId}")
    public PC getPCByStationId(
            @PathVariable Long stationId) {
        return service.getPCByStationId(stationId);
    }

    @PostMapping
    public ResponseEntity<String> addPC(@RequestBody PC pc) {
        service.addPC(pc);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("PC specifications added successfully.");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updatePC(
            @PathVariable Long id,
            @RequestBody PC pc) {
        service.updatePC(id, pc);
        return ResponseEntity.ok("PC specifications updated successfully.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePC(
            @PathVariable Long id) {
        service.deletePC(id);
        return ResponseEntity.ok("PC deleted successfully.");
    }
}
