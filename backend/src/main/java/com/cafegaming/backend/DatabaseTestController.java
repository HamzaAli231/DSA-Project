
package com.cafegaming.backend;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseTestController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseTestController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Test Oracle Database Connection
    @GetMapping("/test-db")
    public String testDatabase() {
        Integer result = jdbcTemplate.queryForObject(
            "SELECT 1 FROM DUAL",
            Integer.class
        );

        return "Oracle Database Connected Successfully! Result: " + result;
    }

    // Test Staff Table Directly
    @GetMapping("/test-staff")
    public List<Map<String, Object>> testStaff() {
        return jdbcTemplate.queryForList(
            "SELECT STAFF_ID, STAFF_NAME, STAFF_EMAIL, STAFF_ROLE, STAFF_STATUS " +
            "FROM STAFF ORDER BY STAFF_ID"
        );
    }

    // Display All Customers
    @GetMapping("/test-customers")
    public List<Map<String, Object>> testCustomers() {
        return jdbcTemplate.queryForList(
            "SELECT * FROM CUSTOMERS ORDER BY CUSTOMER_ID"
        );
    }

    // Add Customer
    @PostMapping("/add-customer")
    public String addCustomer(
            @RequestParam String name,
            @RequestParam String phone,
            @RequestParam(required = false) String email) {

        int rows = jdbcTemplate.update(
            "INSERT INTO CUSTOMERS " +
            "(CUSTOMER_NAME, CUSTOMER_PHONE, CUSTOMER_EMAIL) " +
            "VALUES (?, ?, ?)",
            name, phone, email
        );

        return rows == 1
            ? "Customer added successfully!"
            : "Customer could not be added.";
    }

    // Add Gaming Station
    @PostMapping("/add-station")
    public String addStation(
            @RequestParam String stationType,
            @RequestParam int stationNumber,
            @RequestParam double hourlyRate) {

        int rows = jdbcTemplate.update(
            "INSERT INTO GAMING_STATIONS " +
            "(STATION_TYPE, STATION_NUMBER, STATION_STATUS, HOURLY_RATE) " +
            "VALUES (?, ?, ?, ?)",
            stationType, stationNumber, "AVAILABLE", hourlyRate
        );

        return rows == 1
            ? "Gaming Station added successfully!"
            : "Gaming Station could not be added.";
    }

    // Display All Gaming Stations
    @GetMapping("/test-stations")
    public List<Map<String, Object>> testStations() {
        return jdbcTemplate.queryForList(
            "SELECT * FROM GAMING_STATIONS ORDER BY STATION_ID"
        );
    }

    // Display All PCs
    @GetMapping("/test-pcs")
    public List<Map<String, Object>> testPCs() {
        return jdbcTemplate.queryForList(
            "SELECT * FROM PCS ORDER BY PC_ID"
        );
    }

    // Add PC Specifications
    @PostMapping("/add-pc")
    public String addPC(
            @RequestParam int stationId,
            @RequestParam String processor,
            @RequestParam String ram,
            @RequestParam String gpu) {

        int rows = jdbcTemplate.update(
            "INSERT INTO PCS (STATION_ID, PROCESSOR, RAM, GPU) " +
            "VALUES (?, ?, ?, ?)",
            stationId, processor, ram, gpu
        );

        return rows == 1
            ? "PC specifications added successfully!"
            : "PC could not be added.";
    }
        @GetMapping("/test-db-info")
    public Map<String, Object> testDatabaseInfo() {

        return jdbcTemplate.queryForMap(
            "SELECT " +
            "USER AS DB_USER, " +
            "SYS_CONTEXT('USERENV','SERVICE_NAME') AS SERVICE_NAME, " +
            "SYS_CONTEXT('USERENV','CURRENT_SCHEMA') AS CURRENT_SCHEMA, " +
            "(SELECT COUNT(*) FROM SYSTEM.STAFF) AS STAFF_COUNT " +
            "FROM DUAL"
        );
    }
}
