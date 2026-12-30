
package com.cafegaming.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cafegaming.backend.model.PC;
import com.cafegaming.backend.repository.PCRepository;
import com.cafegaming.backend.repository.GamingStationRepository;

@Service
public class PCService {

    private final PCRepository repository;
    private final GamingStationRepository stationRepository;

    public PCService(PCRepository repository, GamingStationRepository stationRepository) {
        this.repository = repository;
        this.stationRepository = stationRepository;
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
        validateStation(pc.getStationId());
        if (repository.findByStationId(pc.getStationId()).isPresent()) {
            throw new IllegalArgumentException("A PC record already exists for this station.");
        }
        return repository.save(pc);
    }

    public int updatePC(Long id, PC pc) {
        getPCById(id);
        validate(pc);
        validateStation(pc.getStationId());
        PC existing = getPCById(id);
        repository.findByStationId(pc.getStationId()).ifPresent(other -> {
            if (!other.getPcId().equals(existing.getPcId())) {
                throw new IllegalArgumentException("A PC record already exists for this station.");
            }
        });
        return repository.update(id, pc);
    }

    public int deletePC(Long id) {
        getPCById(id);
        return repository.deleteById(id);
    }

    private void validateStation(Long stationId) {
        var station = stationRepository.findById(stationId);
        if (station == null || !"PC".equalsIgnoreCase(station.getStationType())) {
            throw new IllegalArgumentException("Select an existing PC station.");
        }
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
