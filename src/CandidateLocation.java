package src;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a candidate location for a prospective new EV charging station.
 * Corresponds to Day 6 (calculate_score) and Day 7 (optimize_locations) of the PRD.
 */
public class CandidateLocation {
    private String candidateId;
    private String name;
    private double x;
    private double y;
    private double capacity;       // vehicles/hour
    private double coverageRadius; // km
    private double estimatedCost;  // in lakhs or currency units
    private double score;          // Net benefit score
    private boolean selected;

    // Ephemeral evaluation collections during scoring
    private List<DemandPoint> newlyCoveredPoints;
    private List<DemandPoint> redundantPoints;
    private double newlyCoveredDemand;
    private double redundantDemand;

    public CandidateLocation(String candidateId, String name, double x, double y, double capacity, double coverageRadius, double estimatedCost) {
        if (capacity < 0 || coverageRadius < 0 || estimatedCost < 0) {
            throw new IllegalArgumentException("Capacity, radius, and estimated cost must be non-negative.");
        }
        this.candidateId = candidateId;
        this.name = name;
        this.x = x;
        this.y = y;
        this.capacity = capacity;
        this.coverageRadius = coverageRadius;
        this.estimatedCost = estimatedCost;
        this.score = 0.0;
        this.selected = false;
        this.newlyCoveredPoints = new ArrayList<>();
        this.redundantPoints = new ArrayList<>();
        this.newlyCoveredDemand = 0.0;
        this.redundantDemand = 0.0;
    }

    public double distanceTo(DemandPoint dp) {
        return dp.distanceTo(this.x, this.y);
    }

    public boolean isWithinCoverage(DemandPoint dp) {
        return distanceTo(dp) <= this.coverageRadius;
    }

    public void resetEvaluation() {
        newlyCoveredPoints.clear();
        redundantPoints.clear();
        newlyCoveredDemand = 0.0;
        redundantDemand = 0.0;
        score = 0.0;
    }

    // Getters and Setters
    public String getCandidateId() { return candidateId; }
    public String getName() { return name; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getCapacity() { return capacity; }
    public double getCoverageRadius() { return coverageRadius; }
    public double getEstimatedCost() { return estimatedCost; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
    public List<DemandPoint> getNewlyCoveredPoints() { return newlyCoveredPoints; }
    public List<DemandPoint> getRedundantPoints() { return redundantPoints; }
    public double getNewlyCoveredDemand() { return newlyCoveredDemand; }
    public void setNewlyCoveredDemand(double newlyCoveredDemand) { this.newlyCoveredDemand = newlyCoveredDemand; }
    public double getRedundantDemand() { return redundantDemand; }
    public void setRedundantDemand(double redundantDemand) { this.redundantDemand = redundantDemand; }

    @Override
    public String toString() {
        return String.format("Candidate[%s, %s, (%.1f, %.1f), score=%.3f, newDemand=%.2f, selected=%b]",
                candidateId, name, x, y, score, newlyCoveredDemand, selected);
    }
}
