
package com.cafegaming.backend.repository;

import com.cafegaming.backend.model.Session;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public class SessionRepository {

    private final JdbcTemplate jdbcTemplate;

    public SessionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    
    private final RowMapper<Session> rowMapper = (rs, rowNum) -> {
        Session session = new Session();

        session.setSessionId(rs.getLong("SESSION_ID"));
        session.setCustomerId(rs.getLong("CUSTOMER_ID"));
        session.setStaffId(rs.getLong("STAFF_ID"));

        long stationId = rs.getLong("STATION_ID");
        session.setStationId(rs.wasNull() ? null : stationId);

        Timestamp start = rs.getTimestamp("START_TIME");
        if (start != null) {
            session.setStartTime(start.toLocalDateTime());
        }

        Timestamp end = rs.getTimestamp("END_TIME");
        if (end != null) {
            session.setEndTime(end.toLocalDateTime());
        }

        session.setSessionStatus(rs.getString("SESSION_STATUS"));

        return session;
    };


    public List<Session> findAll() {
        String sql = "SELECT * FROM SESSIONS ORDER BY SESSION_ID";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Session findById(Long id) {
        String sql = "SELECT * FROM SESSIONS WHERE SESSION_ID = ?";

        List<Session> results =
                jdbcTemplate.query(sql, rowMapper, id);

        return results.isEmpty() ? null : results.get(0);
    }

    public List<Session> findByCustomerId(Long customerId) {
        String sql = """
                SELECT * FROM SESSIONS
                WHERE CUSTOMER_ID = ?
                ORDER BY SESSION_ID DESC
                """;

        return jdbcTemplate.query(sql, rowMapper, customerId);
    }

    public List<Session> findByStatus(String status) {
        String sql = """
                SELECT * FROM SESSIONS
                WHERE UPPER(SESSION_STATUS) = UPPER(?)
                """;

        return jdbcTemplate.query(sql, rowMapper, status);
    }

    public int save(Session session) {
        String sql = """
                INSERT INTO SESSIONS
                (CUSTOMER_ID, STAFF_ID, STATION_ID, SESSION_STATUS)
                VALUES (?, ?, ?, ?)
                """;

        return jdbcTemplate.update(
                sql,
                session.getCustomerId(),
                session.getStaffId(),
                session.getStationId(),
                session.getSessionStatus()
        );
    }

    public int completeSession(Long id, java.time.LocalDateTime endTime) {
        String sql = """
                UPDATE SESSIONS
                SET END_TIME = ?,
                    SESSION_STATUS = 'COMPLETED'
                WHERE SESSION_ID = ?
                AND UPPER(TRIM(SESSION_STATUS)) = 'ACTIVE'
                """;

        return jdbcTemplate.update(sql, java.sql.Timestamp.valueOf(endTime), id);
    }

    public int updateStatus(Long id, String status) {
        String sql = """
                UPDATE SESSIONS
                SET SESSION_STATUS = ?
                WHERE SESSION_ID = ?
                """;

        return jdbcTemplate.update(sql, status, id);
    }

    public int deleteById(Long id) {
        String sql = "DELETE FROM SESSIONS WHERE SESSION_ID = ?";
        return jdbcTemplate.update(sql, id);
    }
}
