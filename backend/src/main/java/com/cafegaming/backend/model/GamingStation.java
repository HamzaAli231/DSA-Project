
package com.cafegaming.backend.model;

public class GamingStation {
    private Long stationId;
    private String stationType;
    private Integer stationNumber;
    private String stationStatus;
    private Double hourlyRate;

    public GamingStation() {}

    public Long getStationId() { return stationId; }
    public void setStationId(Long stationId) { this.stationId = stationId; }

    public String getStationType() { return stationType; }
    public void setStationType(String stationType) { this.stationType = stationType; }

    public Integer getStationNumber() { return stationNumber; }
    public void setStationNumber(Integer stationNumber) { this.stationNumber = stationNumber; }

    public String getStationStatus() { return stationStatus; }
    public void setStationStatus(String stationStatus) { this.stationStatus = stationStatus; }

    public Double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(Double hourlyRate) { this.hourlyRate = hourlyRate; }
}
