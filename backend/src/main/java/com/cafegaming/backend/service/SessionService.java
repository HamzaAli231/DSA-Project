
package com.cafegaming.backend.service;

import com.cafegaming.backend.model.Session;
import com.cafegaming.backend.model.GamingStation;
import com.cafegaming.backend.repository.SessionRepository;
import com.cafegaming.backend.repository.CustomerRepository;
import com.cafegaming.backend.repository.StaffRepository;
import com.cafegaming.backend.repository.GamingStationRepository;
import com.cafegaming.backend.repository.PaymentRepository;
import com.cafegaming.backend.model.Payment;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final CustomerRepository customerRepository;
    private final StaffRepository staffRepository;
    private final GamingStationRepository gamingStationRepository;
    private final PaymentRepository paymentRepository;

    public SessionService(
            SessionRepository sessionRepository,
            CustomerRepository customerRepository,
            StaffRepository staffRepository,
            GamingStationRepository gamingStationRepository,
            PaymentRepository paymentRepository) {

        this.sessionRepository = sessionRepository;
        this.customerRepository = customerRepository;
        this.staffRepository = staffRepository;
        this.gamingStationRepository = gamingStationRepository;
        this.paymentRepository = paymentRepository;
    }

    public List<Session> getAllSessions() {
        return sessionRepository.findAll();
    }

    public Session getSessionById(Long id) {

        Session session = sessionRepository.findById(id);

        if (session == null) {
            throw new IllegalArgumentException("Session not found");
        }

        return session;
    }

    public List<Session> getSessionsByCustomer(Long customerId) {
        return sessionRepository.findByCustomerId(customerId);
    }

    public List<Session> getSessionsByStatus(String status) {
        return sessionRepository.findByStatus(status);
    }

    @Transactional
    public int startSession(Session session) {

        if (session.getCustomerId() == null ||
                customerRepository.findById(session.getCustomerId()) == null) {
            throw new IllegalArgumentException("Customer not found");
        }

        if (session.getStaffId() == null ||
                staffRepository.findById(session.getStaffId()) == null) {
            throw new IllegalArgumentException("Staff not found");
        }

        if (session.getStationId() == null) {
            throw new IllegalArgumentException("Station ID is required");
        }

        GamingStation station =
                gamingStationRepository.findById(session.getStationId());

        if (station == null) {
            throw new IllegalArgumentException("Gaming station not found");
        }

        int updated = gamingStationRepository
                .occupyIfAvailable(session.getStationId());

        if (updated == 0) {
            throw new IllegalArgumentException(
                    "Station is not available"
            );
        }

        session.setSessionStatus("ACTIVE");

        int result = sessionRepository.save(session);

        if (result == 0) {
            throw new IllegalArgumentException(
                    "Session could not be created"
            );
        }

        return result;
    }

    @Transactional
    public void completeSession(Long sessionId) {

        Session session = getSessionById(sessionId);

        if (session.getSessionStatus() == null ||
                !"ACTIVE".equalsIgnoreCase(session.getSessionStatus().trim())) {
            throw new IllegalArgumentException("Session is not active");
        }

        if (session.getStationId() == null) {
            throw new IllegalArgumentException("Session has no station assigned");
        }

        GamingStation station = gamingStationRepository.findById(session.getStationId());
        if (station == null) {
            throw new IllegalArgumentException("Gaming station not found");
        }

        LocalDateTime endTime = LocalDateTime.now();
        int completed = sessionRepository.completeSession(sessionId, endTime);
        if (completed == 0) {
            throw new IllegalArgumentException("Session could not be completed");
        }

        // Automatically create exactly one paid payment for this completed session.
        if (paymentRepository.findBySessionId(sessionId).isEmpty()) {
            long elapsedSeconds = Math.max(0L, Duration.between(
                    session.getStartTime() == null ? endTime : session.getStartTime(),
                    endTime).getSeconds());
            BigDecimal hours = BigDecimal.valueOf(elapsedSeconds)
                    .divide(BigDecimal.valueOf(3600), 8, RoundingMode.HALF_UP);
            BigDecimal amount = BigDecimal.valueOf(station.getHourlyRate())
                    .multiply(hours).setScale(2, RoundingMode.HALF_UP);

            Payment payment = new Payment();
            payment.setSessionId(sessionId);
            payment.setAmount(amount.doubleValue());
            payment.setPaymentMethod("CASH");
            payment.setPaymentStatus("PAID");
            int saved = paymentRepository.save(payment);
            if (saved == 0) {
                throw new IllegalArgumentException("Automatic payment could not be registered");
            }
        }

        int released = gamingStationRepository.updateStatus(session.getStationId(), "AVAILABLE");
        if (released == 0) {
            throw new IllegalArgumentException("Station could not be released");
        }
    }

    @Transactional
    public void updateSessionStatus(Long id, String status) {

        getSessionById(id);

        String normalized = status.toUpperCase();

        if ("COMPLETED".equals(normalized)) {
            completeSession(id);
            return;
        }

        if (!List.of("ACTIVE", "COMPLETED", "CANCELLED")
                .contains(normalized)) {
            throw new IllegalArgumentException("Invalid session status");
        }

        Session session = getSessionById(id);
        if ("ACTIVE".equals(normalized)) {
            if (!"ACTIVE".equalsIgnoreCase(session.getSessionStatus()) &&
                    (session.getStationId() == null ||
                    gamingStationRepository.occupyIfAvailable(session.getStationId()) == 0)) {
                throw new IllegalArgumentException("Station is not available");
            }
        } else if ("COMPLETED".equals(normalized) || "CANCELLED".equals(normalized)) {
            if ("ACTIVE".equalsIgnoreCase(session.getSessionStatus()) && session.getStationId() != null) {
                gamingStationRepository.updateStatus(session.getStationId(), "AVAILABLE");
            }
        }
        int updated = sessionRepository.updateStatus(id, normalized);
        if (updated == 0) throw new IllegalArgumentException("Session status was not updated");
    }

    @Transactional
    public void deleteSession(Long id) {

        Session session = getSessionById(id);

        if (session.getSessionStatus() != null &&
                "ACTIVE".equalsIgnoreCase(session.getSessionStatus().trim()) &&
                session.getStationId() != null) {
            gamingStationRepository.updateStatus(session.getStationId(), "AVAILABLE");
        }

        sessionRepository.deleteById(id);
    }
}
