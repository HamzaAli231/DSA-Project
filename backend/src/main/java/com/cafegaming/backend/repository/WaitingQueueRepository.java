
package com.cafegaming.backend.repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.cafegaming.backend.model.WaitingQueue;

@Repository
public class WaitingQueueRepository {

    private final JdbcTemplate jdbcTemplate;

    public WaitingQueueRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<WaitingQueue> mapper = (rs, rowNum) -> {
        WaitingQueue queue = new WaitingQueue();

        queue.setQueueId(rs.getLong("QUEUE_ID"));
        queue.setCustomerId(rs.getLong("CUSTOMER_ID"));
        queue.setStationType(rs.getString("STATION_TYPE"));
        queue.setQueuePosition(rs.getInt("QUEUE_POSITION"));

        Timestamp joined = rs.getTimestamp("JOINED_AT");
        if (joined != null) {
            queue.setJoinedAt(joined.toLocalDateTime());
        }

        queue.setQueueStatus(rs.getString("QUEUE_STATUS"));

        return queue;
    };

    public List<WaitingQueue> findAll() {
        return jdbcTemplate.query(
            "SELECT * FROM WAITING_QUEUE ORDER BY QUEUE_POSITION",
            mapper
        );
    }

    public Optional<WaitingQueue> findById(Long id) {
        List<WaitingQueue> result = jdbcTemplate.query(
            "SELECT * FROM WAITING_QUEUE WHERE QUEUE_ID = ?",
            mapper, id
        );
        return result.stream().findFirst();
    }

    public List<WaitingQueue> findWaitingByType(String type) {
        String sql = "SELECT * FROM WAITING_QUEUE " +
            "WHERE UPPER(STATION_TYPE) = ? " +
            "AND QUEUE_STATUS = 'WAITING' ORDER BY QUEUE_POSITION";

        return jdbcTemplate.query(sql, mapper, type.toUpperCase());
    }

    public int save(WaitingQueue queue) {
        String sql = "INSERT INTO WAITING_QUEUE " +
            "(CUSTOMER_ID, STATION_TYPE, QUEUE_POSITION, QUEUE_STATUS) " +
            "VALUES (?, ?, ?, ?)";

        return jdbcTemplate.update(
            sql,
            queue.getCustomerId(),
            queue.getStationType(),
            queue.getQueuePosition(),
            queue.getQueueStatus() == null
                ? "WAITING" : queue.getQueueStatus()
        );
    }


    public int update(Long id, WaitingQueue queue) {
        String sql = "UPDATE WAITING_QUEUE SET CUSTOMER_ID = ?, STATION_TYPE = ?, " +
            "QUEUE_POSITION = ?, QUEUE_STATUS = ? WHERE QUEUE_ID = ?";

        return jdbcTemplate.update(
            sql,
            queue.getCustomerId(),
            queue.getStationType(),
            queue.getQueuePosition(),
            queue.getQueueStatus(),
            id
        );
    }

    public int updateStatus(Long id, String status) {
        return jdbcTemplate.update(
            "UPDATE WAITING_QUEUE SET QUEUE_STATUS = ? WHERE QUEUE_ID = ?",
            status, id
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update(
            "DELETE FROM WAITING_QUEUE WHERE QUEUE_ID = ?", id
        );
    }
}
