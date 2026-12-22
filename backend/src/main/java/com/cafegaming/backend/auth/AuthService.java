package com.cafegaming.backend.auth;

import org.springframework.stereotype.Service;

import com.cafegaming.backend.model.Staff;
import com.cafegaming.backend.model.Customer;
import com.cafegaming.backend.repository.StaffRepository;
import com.cafegaming.backend.repository.CustomerRepository;

@Service
public class AuthService {

    private final StaffRepository staffRepository;
    private final CustomerRepository customerRepository;
    private final AuthSessionStore sessions;

    public AuthService(StaffRepository staffRepository,
                       CustomerRepository customerRepository,
                       AuthSessionStore sessions) {

        this.staffRepository = staffRepository;
        this.customerRepository = customerRepository;
        this.sessions = sessions;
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
                && password.equals(staff.getStaffPassword())
                && "ACTIVE".equalsIgnoreCase(staff.getStaffStatus())) {

            String role = staff.getStaffRole().toUpperCase();

            String token = sessions.create(
                    role, staff.getStaffId(), staff.getStaffName());

            return new AuthResult(
                    token,
                    role,
                    staff.getStaffId(),
                    staff.getStaffName(),
                    staff.getStaffEmail());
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
                        customer.getCustomerEmail());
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

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    public record AuthResult(
            String token,
            String role,
            Long userId,
            String name,
            String email) {
    }
}