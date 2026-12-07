
package com.cafegaming.backend.repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.cafegaming.backend.model.Staff;

@Repository
public class StaffRepository {

    private final JdbcTemplate jdbcTemplate;

    public StaffRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Staff> staffRowMapper = (rs, rowNum) -> {
        Staff staff = new Staff();

        staff.setStaffId(rs.getLong("STAFF_ID"));
        staff.setStaffName(rs.getString("STAFF_NAME"));
        staff.setStaffEmail(rs.getString("STAFF_EMAIL"));
        staff.setStaffPassword(rs.getString("STAFF_PASSWORD"));
        staff.setStaffRole(rs.getString("STAFF_ROLE"));
        staff.setStaffPhone(rs.getString("STAFF_PHONE"));
        staff.setStaffStatus(rs.getString("STAFF_STATUS"));

        Timestamp createdAt = rs.getTimestamp("CREATED_AT");
        if (createdAt != null) {
            staff.setCreatedAt(createdAt.toLocalDateTime());
        }

        return staff;
    };

    public List<Staff> findAll() {
        String sql = "SELECT * FROM STAFF ORDER BY STAFF_ID";
        return jdbcTemplate.query(sql, staffRowMapper);
    }

    public Optional<Staff> findById(Long staffId) {
        String sql = "SELECT * FROM STAFF WHERE STAFF_ID = ?";

        List<Staff> result = jdbcTemplate.query(
            sql, staffRowMapper, staffId
        );

        return result.stream().findFirst();
    }

    public Optional<Staff> findByEmail(String email) {
        String sql = "SELECT * FROM STAFF WHERE STAFF_EMAIL = ?";

        List<Staff> result = jdbcTemplate.query(
            sql, staffRowMapper, email
        );

        return result.stream().findFirst();
    }

    public int save(Staff staff) {
        String sql =
            "INSERT INTO STAFF " +
            "(STAFF_NAME, STAFF_EMAIL, STAFF_PASSWORD, STAFF_ROLE, STAFF_PHONE) " +
            "VALUES (?, ?, ?, ?, ?)";

        return jdbcTemplate.update(
            sql,
            staff.getStaffName(),
            staff.getStaffEmail(),
            staff.getStaffPassword(),
            staff.getStaffRole(),
            staff.getStaffPhone()
        );
    }

    public int update(Long staffId, Staff staff) {
        String sql =
            "UPDATE STAFF SET STAFF_NAME = ?, STAFF_EMAIL = ?, " +
            "STAFF_ROLE = ?, STAFF_PHONE = ?, STAFF_STATUS = ? " +
            "WHERE STAFF_ID = ?";

        return jdbcTemplate.update(
            sql,
            staff.getStaffName(),
            staff.getStaffEmail(),
            staff.getStaffRole(),
            staff.getStaffPhone(),
            staff.getStaffStatus(),
            staffId
        );
    }

    public int deleteById(Long staffId) {
        String sql = "DELETE FROM STAFF WHERE STAFF_ID = ?";
        return jdbcTemplate.update(sql, staffId);
    }
}
