package src;

/**
 * Represents an operational existing or candidate EV Charging Station.
 * Corresponds to Day 1 (collect_data) and Day 4 (check_coverage) of the PRD.
 */
public class Station {
    private String stationId;
    private String name;
    private double x;
    private double y;
    private double capacity;       // vehicles/hour
    private double coverageRadius; // km

    public Station(String stationId, String name, double x, double y, double capacity, double coverageRadius) {
        if (capacity < 0 || coverageRadius < 0) {
            throw new IllegalArgumentException("Station capacity and coverage radius must be non-negative.");
        }
        this.stationId = stationId;
        this.name = name;
        this.x = x;
        this.y = y;
        this.capacity = capacity;
        this.coverageRadius = coverageRadius;
    }

    public double distanceTo(DemandPoint dp) {
        return dp.distanceTo(this.x, this.y);
    }

    public boolean isWithinCoverage(DemandPoint dp) {
        return distanceTo(dp) <= this.coverageRadius;
    }

    // Getters and Setters
    public String getStationId() { return stationId; }
    public String getName() { return name; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getCapacity() { return capacity; }
    public double getCoverageRadius() { return coverageRadius; }
    public void setCoverageRadius(double coverageRadius) { this.coverageRadius = coverageRadius; }

    @Override
    public String toString() {
        return String.format("Station[%s, %s, (%.1f, %.1f), cap=%.0f, radius=%.1f km]",
                stationId, name, x, y, capacity, coverageRadius);
    }
}
