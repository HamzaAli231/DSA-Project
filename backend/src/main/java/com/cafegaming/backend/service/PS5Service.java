
package com.cafegaming.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cafegaming.backend.model.PS5;
import com.cafegaming.backend.repository.PS5Repository;
import com.cafegaming.backend.repository.GamingStationRepository;

@Service
public class PS5Service {

    private final PS5Repository repository;
    private final GamingStationRepository stationRepository;

    public PS5Service(PS5Repository repository, GamingStationRepository stationRepository) {
        this.repository = repository;
        this.stationRepository = stationRepository;
    }

    public List<PS5> getAllPS5s() {
        return repository.findAll();
    }

    public PS5 getPS5ById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "PS5 console not found."));
    }

    public PS5 getPS5ByStationId(Long stationId) {
        return repository.findByStationId(stationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "PS5 not found for this station."));
    }

    public int addPS5(PS5 ps5) {
        validate(ps5);
        validateStation(ps5.getStationId());
        if (repository.findByStationId(ps5.getStationId()).isPresent()) {
            throw new IllegalArgumentException("A PS5 record already exists for this station.");
        }
        return repository.save(ps5);
    }

    public int updatePS5(Long id, PS5 ps5) {
        getPS5ById(id);
        validate(ps5);
        validateStation(ps5.getStationId());
        PS5 existing = getPS5ById(id);
        repository.findByStationId(ps5.getStationId()).ifPresent(other -> {
            if (!other.getPs5Id().equals(existing.getPs5Id())) {
                throw new IllegalArgumentException("A PS5 record already exists for this station.");
            }
        });
        return repository.update(id, ps5);
    }

    public int deletePS5(Long id) {
        getPS5ById(id);
        return repository.deleteById(id);
    }

    private void validateStation(Long stationId) {
        var station = stationRepository.findById(stationId);
        if (station == null || !"PS5".equalsIgnoreCase(station.getStationType())) {
            throw new IllegalArgumentException("Select an existing PS5 station.");
        }
    }

    private void validate(PS5 ps5) {
        if (ps5 == null ||
                ps5.getStationId() == null ||
                ps5.getStationId() <= 0) {
            throw new IllegalArgumentException(
                    "A valid gaming station ID is required.");
        }
    }
}
