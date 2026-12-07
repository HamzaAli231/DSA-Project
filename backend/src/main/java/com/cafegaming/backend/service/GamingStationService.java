
package com.cafegaming.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cafegaming.backend.model.GamingStation;
import com.cafegaming.backend.repository.GamingStationRepository;

@Service
public class GamingStationService {

    private final GamingStationRepository repository;

    public GamingStationService(GamingStationRepository repository) {
        this.repository = repository;
    }

    public List<GamingStation> getAllStations() {
        return repository.findAll();
    }

    public GamingStation getStationById(Long id) {

        GamingStation station = repository.findById(id);

        if (station == null) {
            throw new IllegalArgumentException(
                "Gaming station not found.");
        }

        return station;
    }

    public List<GamingStation> getStationsByType(String type) {
        validateType(type);
        return repository.findByType(type);
    }

    public int addStation(GamingStation station) {
        validate(station);
        if (station.getStationStatus() == null) {
            station.setStationStatus("AVAILABLE");
        }
        return repository.save(station);
    }

    public int updateStation(Long id, GamingStation station) {
        getStationById(id);
        validate(station);
        return repository.update(id, station);
    }

    public int updateStationStatus(Long id, String status) {
        getStationById(id);
        validateStatus(status);
        return repository.updateStatus(id, status.toUpperCase());
    }

    public int deleteStation(Long id) {
        getStationById(id);
        return repository.deleteById(id);
    }

    private void validate(GamingStation station) {
        if (station == null ||
                station.getStationType() == null ||
                station.getStationNumber() == null ||
                station.getStationNumber() <= 0 ||
                station.getHourlyRate() == null ||
                station.getHourlyRate() <= 0) {
            throw new IllegalArgumentException(
                    "Valid station type, number and hourly rate are required.");
        }

        validateType(station.getStationType());

        if (station.getStationStatus() != null) {
            validateStatus(station.getStationStatus());
        }
    }

    private void validateType(String type) {
        if (type == null ||
                (!type.equalsIgnoreCase("PC") &&
                !type.equalsIgnoreCase("PS5"))) {
            throw new IllegalArgumentException(
                    "Station type must be PC or PS5.");
        }
    }

    private void validateStatus(String status) {
        if (status == null ||
                (!status.equalsIgnoreCase("AVAILABLE") &&
                !status.equalsIgnoreCase("OCCUPIED") &&
                !status.equalsIgnoreCase("MAINTENANCE"))) {
            throw new IllegalArgumentException(
                    "Invalid station status.");
        }
    }
}
