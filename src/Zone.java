package src;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a municipal/geographic zone containing multiple demand points.
 * Corresponds to Day 2 (create_zones) of the PRD.
 */
public class Zone {
    private String zoneId;
    private String name;
    private List<DemandPoint> demandPoints;
    private double totalPopulation;
    private double totalTraffic;
    private double zoneDemandWeight;

    public Zone(String zoneId, String name) {
        this.zoneId = zoneId;
        this.name = name;
        this.demandPoints = new ArrayList<>();
        this.totalPopulation = 0.0;
        this.totalTraffic = 0.0;
        this.zoneDemandWeight = 0.0;
    }

    public void addDemandPoint(DemandPoint point) {
        this.demandPoints.add(point);
        recalculateTotals();
    }

    public void recalculateTotals() {
        this.totalPopulation = 0.0;
        this.totalTraffic = 0.0;
        this.zoneDemandWeight = 0.0;
        for (DemandPoint dp : demandPoints) {
            this.totalPopulation += dp.getPopulation();
            this.totalTraffic += dp.getTraffic();
            this.zoneDemandWeight += dp.getDemandWeight();
        }
    }

    public double getCoveredDemandWeight() {
        double covered = 0.0;
        for (DemandPoint dp : demandPoints) {
            if (dp.isCovered()) {
                covered += dp.getDemandWeight();
            }
        }
        return covered;
    }

    public double getUncoveredDemandWeight() {
        return zoneDemandWeight - getCoveredDemandWeight();
    }

    // Getters and Setters
    public String getZoneId() { return zoneId; }
    public String getName() { return name; }
    public List<DemandPoint> getDemandPoints() { return demandPoints; }
    public double getTotalPopulation() { return totalPopulation; }
    public double getTotalTraffic() { return totalTraffic; }
    public double getZoneDemandWeight() { return zoneDemandWeight; }

    @Override
    public String toString() {
        return String.format("Zone[%s, %s, points=%d, pop=%.0f, traffic=%.0f, demandWeight=%.2f]",
                zoneId, name, demandPoints.size(), totalPopulation, totalTraffic, zoneDemandWeight);
    }
}
