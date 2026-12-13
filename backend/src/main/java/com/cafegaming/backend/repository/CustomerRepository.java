
package com.cafegaming.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.cafegaming.backend.model.Customer;

@Repository
public class CustomerRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Customer> customerRowMapper = (rs, rowNum) -> {
        Customer customer = new Customer();

        customer.setCustomerId(rs.getLong("CUSTOMER_ID"));
        customer.setCustomerName(rs.getString("CUSTOMER_NAME"));
        customer.setCustomerPhone(rs.getString("CUSTOMER_PHONE"));
        customer.setCustomerEmail(rs.getString("CUSTOMER_EMAIL"));

        if (rs.getTimestamp("REGISTERED_AT") != null) {
            customer.setRegisteredAt(
                rs.getTimestamp("REGISTERED_AT").toLocalDateTime()
            );
        }

        return customer;
    };

    
    public int occupyIfAvailable(Long stationId) {

        String sql = """
            UPDATE GAMING_STATIONS
            SET STATION_STATUS = 'OCCUPIED'
            WHERE STATION_ID = ?
            AND UPPER(STATION_STATUS) = 'AVAILABLE'
            """;

        return jdbcTemplate.update(sql, stationId);
    }



    public Optional<Customer> findByEmail(String email) {
        String sql = "SELECT * FROM CUSTOMERS WHERE CUSTOMER_EMAIL = ?";
        List<Customer> result = jdbcTemplate.query(sql, customerRowMapper, email);
        return result.stream().findFirst();
    }

    public String findPasswordHashByEmail(String email) {
        List<String> result = jdbcTemplate.query(
            "SELECT CUSTOMER_PASSWORD FROM CUSTOMERS WHERE CUSTOMER_EMAIL = ?",
            (rs, rowNum) -> rs.getString(1), email);
        return result.isEmpty() ? null : result.get(0);
    }

    public int saveRegistered(Customer customer, String passwordHash) {
        return jdbcTemplate.update(
            "INSERT INTO CUSTOMERS (CUSTOMER_NAME, CUSTOMER_PHONE, CUSTOMER_EMAIL, CUSTOMER_PASSWORD) VALUES (?, ?, ?, ?)",
            customer.getCustomerName(), customer.getCustomerPhone(),
            customer.getCustomerEmail(), passwordHash);
    }

    // Get all customers
    public List<Customer> findAll() {
        String sql = "SELECT * FROM CUSTOMERS ORDER BY CUSTOMER_ID";

        return jdbcTemplate.query(sql, customerRowMapper);
    }

    // Get customer by ID
    public Optional<Customer> findById(Long customerId) {
        String sql = "SELECT * FROM CUSTOMERS WHERE CUSTOMER_ID = ?";

        List<Customer> customers = jdbcTemplate.query(
            sql,
            customerRowMapper,
            customerId
        );

        return customers.stream().findFirst();
    }

    // Add customer
    public int save(Customer customer) {
        String sql =
            "INSERT INTO CUSTOMERS " +
            "(CUSTOMER_NAME, CUSTOMER_PHONE, CUSTOMER_EMAIL) " +
            "VALUES (?, ?, ?)";

        return jdbcTemplate.update(
            sql,
            customer.getCustomerName(),
            customer.getCustomerPhone(),
            customer.getCustomerEmail()
        );
    }

    // Update customer
    public int update(Long customerId, Customer customer) {
        String sql =
            "UPDATE CUSTOMERS SET " +
            "CUSTOMER_NAME = ?, " +
            "CUSTOMER_PHONE = ?, " +
            "CUSTOMER_EMAIL = ? " +
            "WHERE CUSTOMER_ID = ?";

        return jdbcTemplate.update(
            sql,
            customer.getCustomerName(),
            customer.getCustomerPhone(),
            customer.getCustomerEmail(),
            customerId
        );
    }

    // Delete customer
    public int deleteById(Long customerId) {
        String sql = "DELETE FROM CUSTOMERS WHERE CUSTOMER_ID = ?";

        return jdbcTemplate.update(sql, customerId);
    }
}
