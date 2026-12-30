package com.cafegaming.backend.auth;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.cafegaming.backend.model.Staff;
import com.cafegaming.backend.model.Customer;
import com.cafegaming.backend.repository.StaffRepository;
import com.cafegaming.backend.repository.CustomerRepository;

@Service
public class AuthService {

    private final StaffRepository staffRepository;
    private final CustomerRepository customerRepository;
    private final AuthSessionStore sessions;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(StaffRepository staffRepository,
                       CustomerRepository customerRepository,
                       AuthSessionStore sessions,
                       BCryptPasswordEncoder passwordEncoder) {

        this.staffRepository = staffRepository;
        this.customerRepository = customerRepository;
        this.sessions = sessions;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResult login(AuthRequest request) {

        if (request == null || blank(request.getEmail())
                || blank(request.getPassword())) {
            throw new IllegalArgumentException(
                    "Email and password are required.");
        }

        String email = request.getEmail().trim();
        String password = request.getPassword();

        // STAFF / ADMIN LOGIN
        Staff staff = staffRepository.findByEmail(email).orElse(null);

        if (staff != null
                && staff.getStaffPassword() != null
                && passwordMatches(password, staff.getStaffPassword())
                && ("ACTIVE".equalsIgnoreCase(staff.getStaffStatus())
                    || "LOGGED_IN".equalsIgnoreCase(staff.getStaffStatus()))) {

            // Update only after the password has been verified. The Oracle
            // trigger records LAST_LOGIN when STAFF_STATUS is updated.
            int updated = staffRepository.markLoggedIn(staff.getStaffId());
            if (updated != 1) {
                throw new IllegalStateException("Could not update staff login status.");
            }

            String lastLogin = staffRepository.findLastLogin(staff.getStaffId());
            String role = staff.getStaffRole() == null
                    ? "STAFF"
                    : staff.getStaffRole().trim().toUpperCase();

            String token = sessions.create(
                    role, staff.getStaffId(), staff.getStaffName());

            return new AuthResult(
                    token,
                    role,
                    staff.getStaffId(),
                    staff.getStaffName(),
                    staff.getStaffEmail(),
                    lastLogin);
        }

        // CUSTOMER LOGIN
        Customer customer = customerRepository.findByEmail(email).orElse(null);

        if (customer != null) {

            String customerPassword =
                    customerRepository.findPasswordHashByEmail(email);

            if (customerPassword != null
                    && password.equals(customerPassword)) {

                String token = sessions.create(
                        "CUSTOMER",
                        customer.getCustomerId(),
                        customer.getCustomerName());

                return new AuthResult(
                        token,
                        "CUSTOMER",
                        customer.getCustomerId(),
                        customer.getCustomerName(),
                        customer.getCustomerEmail(),
                        null);
            }
        }

        throw new IllegalArgumentException(
                "Invalid email or password.");
    }

    public void register(CustomerRegistrationRequest request) {

        if (request == null
                || blank(request.getCustomerName())
                || blank(request.getCustomerPhone())
                || blank(request.getCustomerEmail())
                || blank(request.getPassword())) {

            throw new IllegalArgumentException(
                    "Name, phone, email and password are required.");
        }

        String email = request.getCustomerEmail().trim().toLowerCase();

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Enter a valid email address.");
        }

        if (request.getPassword().length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        if (customerRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Email is already registered.");
        }

        Customer customer = new Customer();

        customer.setCustomerName(request.getCustomerName().trim());
        customer.setCustomerPhone(request.getCustomerPhone().trim());
        customer.setCustomerEmail(email);

        // Temporarily save password without BCrypt
        customerRepository.saveRegistered(
                customer, request.getPassword());
    }

    private boolean passwordMatches(String raw, String stored) {
        if (raw == null || stored == null) return false;
        // Support BCrypt accounts created by StaffService and legacy plaintext rows.
        if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
            return passwordEncoder.matches(raw, stored);
        }
        return raw.equals(stored);
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    public record AuthResult(
            String token,
            String role,
            Long userId,
            String name,
            String email,
            String lastLogin) {
    }
}