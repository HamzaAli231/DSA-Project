
package com.cafegaming.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cafegaming.backend.model.Payment;
import com.cafegaming.backend.service.PaymentService;
import com.cafegaming.backend.auth.RoleGuard;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;
    private final RoleGuard roleGuard;

    public PaymentController(PaymentService service, RoleGuard roleGuard) {
        this.service = service;
        this.roleGuard = roleGuard;
    }

    @GetMapping
    public List<Payment> getAllPayments() {
        roleGuard.require("ADMIN", "STAFF");
        return service.getAllPayments();
    }

    @GetMapping("/{id}")
    public Payment getPaymentById(@PathVariable Long id) {
        roleGuard.require("ADMIN", "STAFF");
        return service.getPaymentById(id);
    }

    @GetMapping("/session/{sessionId}")
    public Payment getPaymentBySessionId(
            @PathVariable Long sessionId) {
        roleGuard.require("ADMIN", "STAFF");
        return service.getPaymentBySessionId(sessionId);
    }

    @PostMapping
    public ResponseEntity<String> addPayment(
            @RequestBody Payment payment) {
        roleGuard.require("ADMIN", "STAFF");
        service.addPayment(payment);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Payment added successfully.");
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        roleGuard.require("ADMIN");
        service.updatePaymentStatus(id, status);
        return ResponseEntity.ok("Payment status updated successfully.");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updatePayment(
            @PathVariable Long id,
            @RequestBody Payment payment) {
        roleGuard.require("ADMIN");
        service.updatePayment(id, payment);
        return ResponseEntity.ok("Payment updated successfully.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePayment(
            @PathVariable Long id) {
        roleGuard.require("ADMIN");
        service.deletePayment(id);
        return ResponseEntity.ok("Payment deleted successfully.");
    }
}
