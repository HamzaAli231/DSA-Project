
package com.cafegaming.backend.repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.cafegaming.backend.model.Payment;

@Repository
public class PaymentRepository {

    private final JdbcTemplate jdbcTemplate;

    public PaymentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Payment> mapper = (rs, rowNum) -> {
        Payment payment = new Payment();

        payment.setPaymentId(rs.getLong("PAYMENT_ID"));
        payment.setSessionId(rs.getLong("SESSION_ID"));
        payment.setAmount(rs.getDouble("AMOUNT"));

        Timestamp date = rs.getTimestamp("PAYMENT_DATE");
        if (date != null) {
            payment.setPaymentDate(date.toLocalDateTime());
        }

        payment.setPaymentMethod(rs.getString("PAYMENT_METHOD"));
        payment.setPaymentStatus(rs.getString("PAYMENT_STATUS"));

        return payment;
    };

    public List<Payment> findAll() {
        return jdbcTemplate.query(
            "SELECT * FROM PAYMENTS ORDER BY PAYMENT_ID", mapper
        );
    }

    public Optional<Payment> findById(Long id) {
        List<Payment> result = jdbcTemplate.query(
            "SELECT * FROM PAYMENTS WHERE PAYMENT_ID = ?",
            mapper, id
        );
        return result.stream().findFirst();
    }

    public Optional<Payment> findBySessionId(Long sessionId) {
        List<Payment> result = jdbcTemplate.query(
            "SELECT * FROM PAYMENTS WHERE SESSION_ID = ?",
            mapper, sessionId
        );
        return result.stream().findFirst();
    }

    public int save(Payment payment) {
        String sql = "INSERT INTO PAYMENTS " +
            "(SESSION_ID, AMOUNT, PAYMENT_METHOD, PAYMENT_STATUS) " +
            "VALUES (?, ?, ?, ?)";

        return jdbcTemplate.update(
            sql,
            payment.getSessionId(),
            payment.getAmount(),
            payment.getPaymentMethod(),
            payment.getPaymentStatus() == null
                ? "PENDING" : payment.getPaymentStatus()
        );
    }

    public int updateStatus(Long id, String status) {
        return jdbcTemplate.update(
            "UPDATE PAYMENTS SET PAYMENT_STATUS = ? WHERE PAYMENT_ID = ?",
            status, id
        );
    }

    public int update(Long id, Payment payment) {
        String sql = "UPDATE PAYMENTS SET AMOUNT = ?, " +
            "PAYMENT_METHOD = ?, PAYMENT_STATUS = ? " +
            "WHERE PAYMENT_ID = ?";

        return jdbcTemplate.update(
            sql,
            payment.getAmount(),
            payment.getPaymentMethod(),
            payment.getPaymentStatus(),
            id
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update(
            "DELETE FROM PAYMENTS WHERE PAYMENT_ID = ?", id
        );
    }
}
