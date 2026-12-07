
package com.cafegaming.backend.controller;

import com.cafegaming.backend.model.Staff;
import com.cafegaming.backend.service.StaffService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/staff")
@CrossOrigin(origins = "*")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    // Get all staff
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllStaff() {

        List<Map<String, Object>> result =
                staffService.getAllStaff()
                        .stream()
                        .map(this::safeResponse)
                        .toList();

        return ResponseEntity.ok(result);
    }

    // Get staff by ID
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getStaffById(
            @PathVariable Long id) {

        Staff staff = staffService.getStaffById(id);

        return ResponseEntity.ok(safeResponse(staff));
    }

    // Add staff
    @PostMapping
    public ResponseEntity<String> addStaff(@RequestBody Staff staff) {

        staffService.addStaff(staff);

        return ResponseEntity.ok("Staff added successfully");
    }

    // Update staff
    @PutMapping("/{id}")
    public ResponseEntity<String> updateStaff(
            @PathVariable Long id,
            @RequestBody Staff staff) {

        staffService.updateStaff(id, staff);

        return ResponseEntity.ok("Staff updated successfully");
    }

    // Delete staff
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStaff(
            @PathVariable Long id) {

        staffService.deleteStaff(id);

        return ResponseEntity.ok("Staff deleted successfully");
    }

    // Hide password from API response
    private Map<String, Object> safeResponse(Staff staff) {

        Map<String, Object> response = new HashMap<>();

        response.put("staffId", staff.getStaffId());
        response.put("staffName", staff.getStaffName());
        response.put("staffEmail", staff.getStaffEmail());
        response.put("staffRole", staff.getStaffRole());
        response.put("staffPhone", staff.getStaffPhone());
        response.put("staffStatus", staff.getStaffStatus());
        response.put("createdAt", staff.getCreatedAt());

        return response;
    }
}
