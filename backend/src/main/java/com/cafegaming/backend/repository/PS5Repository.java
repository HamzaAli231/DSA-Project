
package com.cafegaming.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.cafegaming.backend.model.PS5;

@Repository
public class PS5Repository {

    private final JdbcTemplate jdbcTemplate;

    public PS5Repository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<PS5> mapper = (rs, rowNum) -> {
        PS5 ps5 = new PS5();

        ps5.setPs5Id(rs.getLong("PS5_ID"));
        ps5.setStationId(rs.getLong("STATION_ID"));
        ps5.setConsoleNumber(rs.getString("CONSOLE_NUMBER"));

        return ps5;
    };

    public List<PS5> findAll() {
        return jdbcTemplate.query(
            "SELECT * FROM PS5S ORDER BY PS5_ID", mapper
        );
    }

    public Optional<PS5> findById(Long id) {
        List<PS5> result = jdbcTemplate.query(
            "SELECT * FROM PS5S WHERE PS5_ID = ?", mapper, id
        );
        return result.stream().findFirst();
    }

    public Optional<PS5> findByStationId(Long stationId) {
        List<PS5> result = jdbcTemplate.query(
            "SELECT * FROM PS5S WHERE STATION_ID = ?",
            mapper, stationId
        );
        return result.stream().findFirst();
    }

    public int save(PS5 ps5) {
        String sql = "INSERT INTO PS5S (STATION_ID, CONSOLE_NUMBER) " +
            "VALUES (?, ?)";

        return jdbcTemplate.update(
            sql, ps5.getStationId(), ps5.getConsoleNumber()
        );
    }

    public int update(Long id, PS5 ps5) {
        String sql = "UPDATE PS5S SET STATION_ID = ?, " +
            "CONSOLE_NUMBER = ? WHERE PS5_ID = ?";

        return jdbcTemplate.update(
            sql, ps5.getStationId(), ps5.getConsoleNumber(), id
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update(
            "DELETE FROM PS5S WHERE PS5_ID = ?", id
        );
    }
}
