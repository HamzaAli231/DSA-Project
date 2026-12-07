
package com.cafegaming.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cafegaming.backend.model.PC;
import com.cafegaming.backend.repository.PCRepository;

@Service
public class PCService {

    private final PCRepository repository;

    public PCService(PCRepository repository) {
        this.repository = repository;
    }

    public List<PC> getAllPCs() {
        return repository.findAll();
    }

    public PC getPCById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "PC not found."));
    }

    public PC getPCByStationId(Long stationId) {
        return repository.findByStationId(stationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "PC specifications not found for this station."));
    }

    public int addPC(PC pc) {
        validate(pc);
        return repository.save(pc);
    }

    public int updatePC(Long id, PC pc) {
        getPCById(id);
        validate(pc);
        return repository.update(id, pc);
    }

    public int deletePC(Long id) {
        getPCById(id);
        return repository.deleteById(id);
    }

    private void validate(PC pc) {
        if (pc == null ||
                pc.getStationId() == null ||
                pc.getStationId() <= 0) {
            throw new IllegalArgumentException(
                    "A valid gaming station ID is required.");
        }
    }
}
