
package com.cafegaming.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cafegaming.backend.model.Session;
import com.cafegaming.backend.service.SessionService;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService service;

    public SessionController(SessionService service) {
        this.service = service;
    }

    @GetMapping
    public List<Session> getAllSessions() {
        return service.getAllSessions();
    }

    @GetMapping("/{id}")
    public Session getSessionById(@PathVariable Long id) {
        return service.getSessionById(id);
    }

    @GetMapping("/customer/{customerId}")
    public List<Session> getSessionsByCustomer(
            @PathVariable Long customerId) {
        return service.getSessionsByCustomer(customerId);
    }

    @GetMapping("/status/{status}")
    public List<Session> getSessionsByStatus(
            @PathVariable String status) {
        return service.getSessionsByStatus(status);
    }

    @PostMapping
    public ResponseEntity<String> startSession(
            @RequestBody Session session) {
        service.startSession(session);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Gaming session started successfully.");
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<String> completeSession(
            @PathVariable Long id) {
        service.completeSession(id);
        return ResponseEntity.ok("Gaming session completed successfully.");
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        service.updateSessionStatus(id, status);
        return ResponseEntity.ok("Session status updated successfully.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSession(
            @PathVariable Long id) {
        service.deleteSession(id);
        return ResponseEntity.ok("Session deleted successfully.");
    }
}
