
package com.cafegaming.backend.model;

public class PC {
    private Long pcId;
    private Long stationId;
    private String processor;
    private String ram;
    private String gpu;

    public PC() {}

    public Long getPcId() { return pcId; }
    public void setPcId(Long pcId) { this.pcId = pcId; }

    public Long getStationId() { return stationId; }
    public void setStationId(Long stationId) { this.stationId = stationId; }

    public String getProcessor() { return processor; }
    public void setProcessor(String processor) { this.processor = processor; }

    public String getRam() { return ram; }
    public void setRam(String ram) { this.ram = ram; }

    public String getGpu() { return gpu; }
    public void setGpu(String gpu) { this.gpu = gpu; }
}
