
package com.cafegaming.backend.service;

import com.cafegaming.backend.model.Session;
import com.cafegaming.backend.model.GamingStation;
import com.cafegaming.backend.repository.SessionRepository;
import com.cafegaming.backend.repository.CustomerRepository;
import com.cafegaming.backend.repository.StaffRepository;
import com.cafegaming.backend.repository.GamingStationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final CustomerRepository customerRepository;
    private final StaffRepository staffRepository;
    private final GamingStationRepository gamingStationRepository;

    public SessionService(
            SessionRepository sessionRepository,
            CustomerRepository customerRepository,
            StaffRepository staffRepository,
            GamingStationRepository gamingStationRepository) {

        this.sessionRepository = sessionRepository;
        this.customerRepository = customerRepository;
        this.staffRepository = staffRepository;
        this.gamingStationRepository = gamingStationRepository;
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

        if (!"ACTIVE".equalsIgnoreCase(session.getSessionStatus())) {
            throw new IllegalArgumentException("Session is not active");
        }

        int completed =
                sessionRepository.completeSession(sessionId);

        if (completed == 0) {
            throw new IllegalArgumentException(
                    "Session could not be completed"
            );
        }

        int released = gamingStationRepository.updateStatus(
                session.getStationId(),
                "AVAILABLE"
        );

        if (released == 0) {
            throw new IllegalArgumentException(
                    "Station could not be released"
            );
        }
    }

    public void updateSessionStatus(Long id, String status) {

        getSessionById(id);

        String normalized = status.toUpperCase();

        if (!List.of("ACTIVE", "COMPLETED", "CANCELLED")
                .contains(normalized)) {
            throw new IllegalArgumentException("Invalid session status");
        }

        sessionRepository.updateStatus(id, normalized);
    }

    @Transactional
    public void deleteSession(Long id) {

        Session session = getSessionById(id);

        if ("ACTIVE".equalsIgnoreCase(session.getSessionStatus())) {
            gamingStationRepository.updateStatus(
                    session.getStationId(),
                    "AVAILABLE"
            );
        }

        sessionRepository.deleteById(id);
    }
}
