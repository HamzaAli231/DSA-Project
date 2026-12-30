
package com.cafegaming.backend.service;

import java.util.List;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.cafegaming.backend.model.Staff;
import com.cafegaming.backend.repository.StaffRepository;

@Service
public class StaffService {

    private final StaffRepository repository;
    private final BCryptPasswordEncoder passwordEncoder;

    public StaffService(StaffRepository repository, BCryptPasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Staff> getAllStaff() {
        return repository.findAll();
    }

    public Staff getStaffById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Staff member not found."));
    }

    public int addStaff(Staff staff) {
        validateStaff(staff);

        if (repository.findByEmail(staff.getStaffEmail()).isPresent()) {
            throw new IllegalArgumentException(
                    "Email is already registered.");
        }

        staff.setStaffPassword(
                passwordEncoder.encode(staff.getStaffPassword()));

        return repository.save(staff);
    }

    public int updateStaff(Long id, Staff staff) {
        getStaffById(id);
        validateStaffDetails(staff);
        repository.findByEmail(staff.getStaffEmail().trim()).ifPresent(existing -> {
            if (!existing.getStaffId().equals(id)) {
                throw new IllegalArgumentException("Email is already registered.");
            }
        });
        staff.setStaffEmail(staff.getStaffEmail().trim());
        return repository.update(id, staff);
    }

    public int changePassword(Long id, String newPassword) {
        Staff existing = getStaffById(id);

        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        existing.setStaffPassword(passwordEncoder.encode(newPassword));

        // Password is deliberately not included in the normal update query.
        String encodedPassword = existing.getStaffPassword();

        return repository.updatePassword(id, encodedPassword);
    }

    public int deleteStaff(Long id) {
        getStaffById(id);
        return repository.deleteById(id);
    }

    private void validateStaff(Staff staff) {
        validateStaffDetails(staff);

        if (staff.getStaffPassword() == null ||
                staff.getStaffPassword().length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }
    }

    private void validateStaffDetails(Staff staff) {
        if (staff == null ||
                staff.getStaffName() == null ||
                staff.getStaffName().isBlank() ||
                staff.getStaffEmail() == null ||
                !staff.getStaffEmail().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Valid staff name and email are required.");
        }

        if (!"ADMIN".equalsIgnoreCase(staff.getStaffRole()) &&
                !"STAFF".equalsIgnoreCase(staff.getStaffRole())) {
            throw new IllegalArgumentException(
                    "Staff role must be ADMIN or STAFF.");
        }
    }
}
