
package com.cafegaming.backend.model;

public class PS5 {
    private Long ps5Id;
    private Long stationId;
    private Integer consoleNumber;

    public PS5() {}

    public Long getPs5Id() { return ps5Id; }
    public void setPs5Id(Long ps5Id) { this.ps5Id = ps5Id; }

    public Long getStationId() { return stationId; }
    public void setStationId(Long stationId) { this.stationId = stationId; }

    public Integer getConsoleNumber() { return consoleNumber; }
    public void setConsoleNumber(Integer consoleNumber) { this.consoleNumber = consoleNumber; }
}
