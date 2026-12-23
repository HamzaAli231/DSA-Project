package com.cafegaming.backend.repository;

import com.cafegaming.backend.model.Booking;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class BookingRepository {
    private final JdbcTemplate jdbcTemplate;

    public BookingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Booking> mapper = (rs, rowNum) -> {
        Booking booking = new Booking();
        booking.setBookingId(rs.getLong("BOOKING_ID"));
        booking.setCustomerId(rs.getLong("CUSTOMER_ID"));
        booking.setStationId(rs.getLong("STATION_ID"));
        Timestamp start = rs.getTimestamp("START_TIME");
        if (start != null) booking.setStartTime(start.toLocalDateTime());
        Timestamp end = rs.getTimestamp("END_TIME");
        if (end != null) booking.setEndTime(end.toLocalDateTime());
        booking.setBookingStatus(rs.getString("BOOKING_STATUS"));
        booking.setTotalAmount(rs.getBigDecimal("TOTAL_AMOUNT"));
        Timestamp created = rs.getTimestamp("CREATED_AT");
        if (created != null) booking.setCreatedAt(created.toLocalDateTime());
        return booking;
    };

    // Must run inside BookingService.createBooking's transaction.
    public BigDecimal lockStationAndGetRate(Long stationId) {
        String sql = """
            SELECT HOURLY_RATE FROM GAMING_STATIONS
            WHERE STATION_ID = ? AND UPPER(STATION_STATUS) <> 'MAINTENANCE'
            FOR UPDATE
            """;
        return jdbcTemplate.queryForObject(sql, BigDecimal.class, stationId);
    }

    public boolean hasBookingConflict(Long stationId, LocalDateTime start, LocalDateTime end) {
        String sql = """
            SELECT COUNT(*) FROM BOOKINGS
            WHERE STATION_ID = ?
              AND BOOKING_STATUS IN ('PENDING', 'CONFIRMED')
              AND START_TIME < ? AND END_TIME > ?
            """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, stationId,
                Timestamp.valueOf(end), Timestamp.valueOf(start));
        return count != null && count > 0;
    }


    public Long save(Booking booking) {
        String sql = """
            INSERT INTO BOOKINGS (CUSTOMER_ID, STATION_ID, START_TIME, END_TIME, BOOKING_STATUS, TOTAL_AMOUNT)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"BOOKING_ID"});
            ps.setLong(1, booking.getCustomerId());
            ps.setLong(2, booking.getStationId());
            ps.setTimestamp(3, Timestamp.valueOf(booking.getStartTime()));
            ps.setTimestamp(4, Timestamp.valueOf(booking.getEndTime()));
            ps.setString(5, booking.getBookingStatus());
            ps.setBigDecimal(6, booking.getTotalAmount());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Booking saved but Oracle did not return BOOKING_ID.");
        return key.longValue();
    }


    public List<Booking> findForManagement(boolean pendingOnly) {
        String sql = """
            SELECT b.*, c.CUSTOMER_NAME, gs.STATION_TYPE, gs.STATION_NUMBER
            FROM BOOKINGS b
            LEFT JOIN CUSTOMERS c ON c.CUSTOMER_ID = b.CUSTOMER_ID
            LEFT JOIN GAMING_STATIONS gs ON gs.STATION_ID = b.STATION_ID
            WHERE (? = 0 OR UPPER(b.BOOKING_STATUS) = 'PENDING')
            ORDER BY b.CREATED_AT DESC NULLS LAST, b.BOOKING_ID DESC
            """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Booking booking = new Booking();
            booking.setBookingId(rs.getLong("BOOKING_ID"));
            booking.setCustomerId(rs.getLong("CUSTOMER_ID"));
            booking.setStationId(rs.getLong("STATION_ID"));
            Timestamp start = rs.getTimestamp("START_TIME");
            if (start != null) booking.setStartTime(start.toLocalDateTime());
            Timestamp end = rs.getTimestamp("END_TIME");
            if (end != null) booking.setEndTime(end.toLocalDateTime());
            booking.setBookingStatus(rs.getString("BOOKING_STATUS"));
            booking.setTotalAmount(rs.getBigDecimal("TOTAL_AMOUNT"));
            Timestamp created = rs.getTimestamp("CREATED_AT");
            if (created != null) booking.setCreatedAt(created.toLocalDateTime());
            booking.setCustomerName(rs.getString("CUSTOMER_NAME"));
            booking.setStationType(rs.getString("STATION_TYPE"));
            int stationNumber = rs.getInt("STATION_NUMBER");
            booking.setStationNumber(rs.wasNull() ? null : stationNumber);
            return booking;
        }, pendingOnly ? 1 : 0);
    }

    public int updatePendingStatus(Long bookingId, String status) {
        return jdbcTemplate.update(
                "UPDATE BOOKINGS SET BOOKING_STATUS = ? WHERE BOOKING_ID = ? AND UPPER(BOOKING_STATUS) = 'PENDING'",
                status, bookingId);
    }

    public List<Booking> findByCustomerId(Long customerId) {
        return jdbcTemplate.query("SELECT * FROM BOOKINGS WHERE CUSTOMER_ID = ? ORDER BY START_TIME DESC", mapper, customerId);
    }

    public List<Booking> findByStationAndDate(Long stationId, LocalDate date) {
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
        String sql = """
            SELECT * FROM BOOKINGS WHERE STATION_ID = ?
              AND START_TIME < ? AND END_TIME > ?
              AND BOOKING_STATUS IN ('PENDING', 'CONFIRMED')
            ORDER BY START_TIME
            """;
        return jdbcTemplate.query(sql, mapper, stationId, Timestamp.valueOf(dayEnd), Timestamp.valueOf(dayStart));
    }

    public int cancelBooking(Long bookingId, Long customerId) {
        String sql = """
            UPDATE BOOKINGS SET BOOKING_STATUS = 'CANCELLED'
            WHERE BOOKING_ID = ? AND CUSTOMER_ID = ?
              AND BOOKING_STATUS IN ('PENDING', 'CONFIRMED')
              AND START_TIME > CURRENT_TIMESTAMP
            """;
        return jdbcTemplate.update(sql, bookingId, customerId);
    }

    public Booking findById(Long bookingId) {
        List<Booking> rows = jdbcTemplate.query("SELECT * FROM BOOKINGS WHERE BOOKING_ID = ?", mapper, bookingId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public List<Booking> findAll() {
        return jdbcTemplate.query("SELECT * FROM BOOKINGS ORDER BY CREATED_AT DESC", mapper);
    }
}
