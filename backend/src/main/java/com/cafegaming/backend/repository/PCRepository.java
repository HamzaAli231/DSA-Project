
package com.cafegaming.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.cafegaming.backend.model.PC;

@Repository
public class PCRepository {

    private final JdbcTemplate jdbcTemplate;

    public PCRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<PC> mapper = (rs, rowNum) -> {
        PC pc = new PC();

        pc.setPcId(rs.getLong("PC_ID"));
        pc.setStationId(rs.getLong("STATION_ID"));
        pc.setProcessor(rs.getString("PROCESSOR"));
        pc.setRam(rs.getString("RAM"));
        pc.setGpu(rs.getString("GPU"));

        return pc;
    };

    public List<PC> findAll() {
        return jdbcTemplate.query(
            "SELECT * FROM PCS ORDER BY PC_ID", mapper
        );
    }

    public Optional<PC> findById(Long id) {
        List<PC> result = jdbcTemplate.query(
            "SELECT * FROM PCS WHERE PC_ID = ?", mapper, id
        );
        return result.stream().findFirst();
    }

    public Optional<PC> findByStationId(Long stationId) {
        List<PC> result = jdbcTemplate.query(
            "SELECT * FROM PCS WHERE STATION_ID = ?",
            mapper, stationId
        );
        return result.stream().findFirst();
    }

    public int save(PC pc) {
        String sql = "INSERT INTO PCS " +
            "(STATION_ID, PROCESSOR, RAM, GPU) VALUES (?, ?, ?, ?)";

        return jdbcTemplate.update(
            sql,
            pc.getStationId(),
            pc.getProcessor(),
            pc.getRam(),
            pc.getGpu()
        );
    }

    public int update(Long id, PC pc) {
        String sql = "UPDATE PCS SET STATION_ID = ?, " +
            "PROCESSOR = ?, RAM = ?, GPU = ? WHERE PC_ID = ?";

        return jdbcTemplate.update(
            sql,
            pc.getStationId(),
            pc.getProcessor(),
            pc.getRam(),
            pc.getGpu(),
            id
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update(
            "DELETE FROM PCS WHERE PC_ID = ?", id
        );
    }
}
