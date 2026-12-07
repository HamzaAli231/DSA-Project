
package com.cafegaming.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cafegaming.backend.model.PS5;
import com.cafegaming.backend.repository.PS5Repository;

@Service
public class PS5Service {

    private final PS5Repository repository;

    public PS5Service(PS5Repository repository) {
        this.repository = repository;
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
        return repository.save(ps5);
    }

    public int updatePS5(Long id, PS5 ps5) {
        getPS5ById(id);
        validate(ps5);
        return repository.update(id, ps5);
    }

    public int deletePS5(Long id) {
        getPS5ById(id);
        return repository.deleteById(id);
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
