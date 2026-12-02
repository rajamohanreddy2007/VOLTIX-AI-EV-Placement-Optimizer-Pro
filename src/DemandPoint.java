package src;

/**
 * Represents a geographic point in a city zone requiring EV charging access.
 * Corresponds to Day 2 (create_zones) and Day 3 (calculate_demand) of the PRD.
 */
public class DemandPoint {
    private String pointId;
    private String zoneId;
    private String name;
    private double x;
    private double y;
    private double traffic;     // Vehicles per hour
    private double population;  // Aggregate population
    private double demandWeight; // Computed demand score
    private boolean isCovered;  // Coverage status
    private String coveredByStationId;

    public DemandPoint(String pointId, String zoneId, String name, double x, double y, double traffic, double population) {
        if (traffic < 0 || population < 0) {
            throw new IllegalArgumentException("Traffic and population cannot be negative.");
        }
        this.pointId = pointId;
        this.zoneId = zoneId;
        this.name = name;
        this.x = x;
        this.y = y;
        this.traffic = traffic;
        this.population = population;
        this.demandWeight = 0.0;
        this.isCovered = false;
        this.coveredByStationId = null;
    }

    public double distanceTo(double targetX, double targetY) {
        double dx = this.x - targetX;
        double dy = this.y - targetY;
        return Math.sqrt(dx * dx + dy * dy);
    }

    // Getters and Setters
    public String getPointId() { return pointId; }
    public String getZoneId() { return zoneId; }
    public String getName() { return name; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getTraffic() { return traffic; }
    public double getPopulation() { return population; }
    public double getDemandWeight() { return demandWeight; }
    public void setDemandWeight(double demandWeight) { this.demandWeight = demandWeight; }
    public boolean isCovered() { return isCovered; }
    public void setCovered(boolean covered) { isCovered = covered; }
    public String getCoveredByStationId() { return coveredByStationId; }
    public void setCoveredByStationId(String coveredByStationId) { this.coveredByStationId = coveredByStationId; }

    @Override
    public String toString() {
        return String.format("DemandPoint[%s, %s, (%.1f, %.1f), traffic=%.0f, pop=%.0f, weight=%.2f, covered=%b]",
                pointId, name, x, y, traffic, population, demandWeight, isCovered);
    }
}
