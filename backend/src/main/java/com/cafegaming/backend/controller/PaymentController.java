
package com.cafegaming.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cafegaming.backend.model.Payment;
import com.cafegaming.backend.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Payment> getAllPayments() {
        return service.getAllPayments();
    }

    @GetMapping("/{id}")
    public Payment getPaymentById(@PathVariable Long id) {
        return service.getPaymentById(id);
    }

    @GetMapping("/session/{sessionId}")
    public Payment getPaymentBySessionId(
            @PathVariable Long sessionId) {
        return service.getPaymentBySessionId(sessionId);
    }

    @PostMapping
    public ResponseEntity<String> addPayment(
            @RequestBody Payment payment) {
        service.addPayment(payment);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Payment added successfully.");
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        service.updatePaymentStatus(id, status);
        return ResponseEntity.ok("Payment status updated successfully.");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updatePayment(
            @PathVariable Long id,
            @RequestBody Payment payment) {
        service.updatePayment(id, payment);
        return ResponseEntity.ok("Payment updated successfully.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePayment(
            @PathVariable Long id) {
        service.deletePayment(id);
        return ResponseEntity.ok("Payment deleted successfully.");
    }
}
