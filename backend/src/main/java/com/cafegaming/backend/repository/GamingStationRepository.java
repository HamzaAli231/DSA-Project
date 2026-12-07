
package com.cafegaming.backend.repository;

import com.cafegaming.backend.model.GamingStation;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class GamingStationRepository {

    private final JdbcTemplate jdbcTemplate;

    public GamingStationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Mapping database columns to GamingStation object
    private final RowMapper<GamingStation> rowMapper = (rs, rowNum) -> {

        GamingStation station = new GamingStation();

        station.setStationId(rs.getLong("STATION_ID"));
        station.setStationType(rs.getString("STATION_TYPE"));
        station.setStationNumber(rs.getInt("STATION_NUMBER"));
        station.setStationStatus(rs.getString("STATION_STATUS"));
        station.setHourlyRate(rs.getDouble("HOURLY_RATE"));

        return station;
    };

    // Get all gaming stations
    public List<GamingStation> findAll() {

        String sql = """
                SELECT *
                FROM GAMING_STATIONS
                ORDER BY STATION_ID
                """;

        return jdbcTemplate.query(sql, rowMapper);
    }

    // Find gaming station by ID
    public GamingStation findById(Long id) {

        String sql = """
                SELECT *
                FROM GAMING_STATIONS
                WHERE STATION_ID = ?
                """;

        List<GamingStation> results =
                jdbcTemplate.query(sql, rowMapper, id);

        return results.isEmpty() ? null : results.get(0);
    }

    // Find stations by type (PC or PS5)
    public List<GamingStation> findByType(String type) {

        String sql = """
                SELECT *
                FROM GAMING_STATIONS
                WHERE UPPER(STATION_TYPE) = UPPER(?)
                ORDER BY STATION_NUMBER
                """;

        return jdbcTemplate.query(sql, rowMapper, type);
    }

    // Add a new gaming station
    public int save(GamingStation station) {

        String sql = """
                INSERT INTO GAMING_STATIONS
                (STATION_TYPE, STATION_NUMBER, STATION_STATUS, HOURLY_RATE)
                VALUES (?, ?, ?, ?)
                """;

        return jdbcTemplate.update(
                sql,
                station.getStationType(),
                station.getStationNumber(),
                station.getStationStatus(),
                station.getHourlyRate()
        );
    }

    // Update gaming station details
    public int update(Long id, GamingStation station) {

        String sql = """
                UPDATE GAMING_STATIONS
                SET STATION_TYPE = ?,
                    STATION_NUMBER = ?,
                    STATION_STATUS = ?,
                    HOURLY_RATE = ?
                WHERE STATION_ID = ?
                """;

        return jdbcTemplate.update(
                sql,
                station.getStationType(),
                station.getStationNumber(),
                station.getStationStatus(),
                station.getHourlyRate(),
                id
        );
    }

    // Update station status
    public int updateStatus(Long id, String status) {

        String sql = """
                UPDATE GAMING_STATIONS
                SET STATION_STATUS = ?
                WHERE STATION_ID = ?
                """;

        return jdbcTemplate.update(sql, status, id);
    }

    // Mark station as occupied only if it is available
    public int occupyIfAvailable(Long stationId) {

        String sql = """
                UPDATE GAMING_STATIONS
                SET STATION_STATUS = 'OCCUPIED'
                WHERE STATION_ID = ?
                AND UPPER(STATION_STATUS) = 'AVAILABLE'
                """;

        return jdbcTemplate.update(sql, stationId);
    }

    // Delete gaming station
    public int deleteById(Long id) {

        String sql = """
                DELETE FROM GAMING_STATIONS
                WHERE STATION_ID = ?
                """;

        return jdbcTemplate.update(sql, id);
    }
}
