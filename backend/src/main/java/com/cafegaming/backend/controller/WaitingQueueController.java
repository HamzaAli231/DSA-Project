
package com.cafegaming.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cafegaming.backend.model.WaitingQueue;
import com.cafegaming.backend.service.WaitingQueueService;

@RestController
@RequestMapping("/api/queue")
public class WaitingQueueController {

    private final WaitingQueueService service;

    public WaitingQueueController(WaitingQueueService service) {
        this.service = service;
    }

    @GetMapping
    public List<WaitingQueue> getAllQueueEntries() {
        return service.getAllQueueEntries();
    }

    @GetMapping("/{id}")
    public WaitingQueue getQueueEntryById(
            @PathVariable Long id) {
        return service.getQueueEntryById(id);
    }

    @GetMapping("/type/{type}")
    public List<WaitingQueue> getWaitingQueueByType(
            @PathVariable String type) {
        return service.getWaitingQueueByType(type);
    }

    @PostMapping
    public ResponseEntity<String> addToQueue(
            @RequestBody WaitingQueue queue) {
        service.addToQueue(queue);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Customer added to waiting queue successfully.");
    }


    @PutMapping("/{id}")
    public ResponseEntity<String> updateQueueEntry(
            @PathVariable Long id,
            @RequestBody WaitingQueue queue) {
        service.updateQueueEntry(id, queue);
        return ResponseEntity.ok("Queue entry updated successfully.");
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateQueueStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        service.updateQueueStatus(id, status);
        return ResponseEntity.ok("Queue status updated successfully.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> removeFromQueue(
            @PathVariable Long id) {
        service.removeFromQueue(id);
        return ResponseEntity.ok("Queue entry removed successfully.");
    }
}
