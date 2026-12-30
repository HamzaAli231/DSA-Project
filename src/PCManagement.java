package src;

import com.cafegaming.backend.model.PC;
import com.cafegaming.backend.model.GamingStation;

public class PCManagement {

    private String PCName;
    private int PCID;
    private String PCSpecs;
    private String PCType;
    private String PCStatus;
    private double HourlyRate;

    private int count = 0;
    private final PCManagement[] pcs = new PCManagement[1000];

    public void setPCDetails(String name, int id, String specs,
                             String type, String status, double rate) {
        PCName = name;
        PCID = id;
        PCSpecs = specs;
        PCType = type;
        PCStatus = status;
        HourlyRate = rate;
    }

    // Backend fetches records from Oracle and passes arrays here.
    public void loadPCs(PC[] pcRecords, GamingStation[] stations) {
        clearPCs();
        if (pcRecords == null || stations == null) return;

        for (PC pc : pcRecords) {
            if (pc == null || pc.getPcId() == null || pc.getStationId() == null) continue;

            for (GamingStation station : stations) {
                if (station == null || station.getStationId() == null) continue;

                if (station.getStationId().equals(pc.getStationId())) {
                    if (count == pcs.length) return;

                    PCManagement item = new PCManagement();
                    String name = station.getStationType() + " #" + station.getStationNumber();
                    String specs = value(pc.getProcessor()) + ", "
                            + value(pc.getRam()) + ", " + value(pc.getGpu());
                    double rate = station.getHourlyRate() == null ? 0 : station.getHourlyRate();

                    item.setPCDetails(name, Math.toIntExact(pc.getPcId()), specs,
                            station.getStationType(), station.getStationStatus(), rate);
                    pcs[count++] = item;
                    break;
                }
            }
        }
    }

    // Add a PC record to the DSA array after the backend saves it to Oracle.
    public boolean addPC(String name, int id, String specs,
                         String type, String status, double rate) {
        if (count == pcs.length || searchPC(id) != null) return false;
        PCManagement item = new PCManagement();
        item.setPCDetails(name, id, specs, type, status, rate);
        pcs[count++] = item;
        return true;
    }

    // Linear Search by PC ID.
    public PCManagement searchPC(int id) {
        for (int i = 0; i < count; i++) {
            if (pcs[i].PCID == id) return pcs[i];
        }
        return null;
    }

    // Update the in-memory record after the backend updates Oracle.
    public boolean updatePC(int id, String name, String specs,
                            String type, String status, double rate) {
        PCManagement item = searchPC(id);
        if (item == null) return false;
        item.setPCDetails(name, id, specs, type, status, rate);
        return true;
    }

    // Delete from array after the backend deletes the database record.
    public boolean deletePC(int id) {
        for (int i = 0; i < count; i++) {
            if (pcs[i].PCID == id) {
                for (int j = i; j < count - 1; j++) pcs[j] = pcs[j + 1];
                pcs[--count] = null;
                return true;
            }
        }
        return false;
    }

    public PCManagement[] displayPCs() {
        PCManagement[] result = new PCManagement[count];
        for (int i = 0; i < count; i++) result[i] = pcs[i];
        return result;
    }

    public void clearPCs() {
        for (int i = 0; i < count; i++) pcs[i] = null;
        count = 0;
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    public String getPCName() { return PCName; }
    public int getPCID() { return PCID; }
    public String getPCSpecs() { return PCSpecs; }
    public String getPCType() { return PCType; }
    public String getPCStatus() { return PCStatus; }
    public double getHourlyRate() { return HourlyRate; }
    public int getCount() { return count; }
}
