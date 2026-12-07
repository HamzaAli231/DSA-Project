
package com.cafegaming.backend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cafegaming.backend.model.Payment;
import com.cafegaming.backend.model.Session;
import com.cafegaming.backend.repository.PaymentRepository;
import com.cafegaming.backend.repository.SessionRepository;

@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final SessionRepository sessionRepository;

    public PaymentService(
            PaymentRepository repository,
            SessionRepository sessionRepository) {

        this.repository = repository;
        this.sessionRepository = sessionRepository;
    }

    // Get all payments
    public List<Payment> getAllPayments() {
        return repository.findAll();
    }

    // Get payment by ID
    public Payment getPaymentById(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Payment not found."));
    }

    // Get payment by session ID
    public Payment getPaymentBySessionId(Long sessionId) {

        return repository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Payment not found for this session."));
    }

    // Add a new payment
    public int addPayment(Payment payment) {

        validate(payment);

        // SessionRepository.findById returns Session, not Optional<Session>
        Session session =
                sessionRepository.findById(payment.getSessionId());

        if (session == null) {
            throw new IllegalArgumentException(
                    "Session does not exist.");
        }

        if (!"COMPLETED".equalsIgnoreCase(session.getSessionStatus())) {
            throw new IllegalArgumentException(
                    "Payment can only be added for a completed session.");
        }

        if (repository.findBySessionId(payment.getSessionId()).isPresent()) {
            throw new IllegalArgumentException(
                    "A payment already exists for this session.");
        }

        payment.setPaymentStatus("PENDING");

        return repository.save(payment);
    }

    // Update payment status
    public int updatePaymentStatus(Long id, String status) {

        getPaymentById(id);
        validateStatus(status);

        return repository.updateStatus(id, status.toUpperCase());
    }

    // Update payment details
    public int updatePayment(Long id, Payment payment) {

        getPaymentById(id);
        validate(payment);

        return repository.update(id, payment);
    }

    // Delete payment
    public int deletePayment(Long id) {

        getPaymentById(id);

        return repository.deleteById(id);
    }

    // Validate payment details
    private void validate(Payment payment) {

        if (payment == null ||
                payment.getSessionId() == null ||
                payment.getAmount() == null) {

            throw new IllegalArgumentException(
                    "Session ID and payment amount are required.");
        }

        BigDecimal amount =
                BigDecimal.valueOf(payment.getAmount());

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero.");
        }

        String method = payment.getPaymentMethod();

        if (method == null ||
                (!method.equalsIgnoreCase("CASH") &&
                !method.equalsIgnoreCase("CARD") &&
                !method.equalsIgnoreCase("ONLINE"))) {

            throw new IllegalArgumentException(
                    "Payment method must be CASH, CARD or ONLINE.");
        }
    }

    // Validate payment status
    private void validateStatus(String status) {

        if (status == null ||
                (!status.equalsIgnoreCase("PENDING") &&
                !status.equalsIgnoreCase("PAID") &&
                !status.equalsIgnoreCase("FAILED"))) {

            throw new IllegalArgumentException(
                    "Invalid payment status.");
        }
    }
}
