package src;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * Core Optimizer engine executing the Day 1 - Day 9 algorithms
 * specified in Problem Statement No. 78 PRD.
 */
public class Optimizer {
    private List<Station> existingStations;
    private Map<String, Zone> zones;
    private List<DemandPoint> demandPoints;
    private List<CandidateLocation> candidateLocations;
    private List<CandidateLocation> selectedCandidates;

    // Configuration parameters
    private double defaultCoverageRadius = 5.0; // km
    private double defaultStationCapacity = 220.0; // vehicles/hour
    private int stationLimit = 3;
    private double budget = 100.0; // e.g. lakhs
    private double trafficWeight = 0.6;
    private double populationWeight = 0.4;
    private double redundancyPenalty = 0.25;

    // Coverage Metrics
    private double totalDemandWeight = 0.0;
    private double initialCoveredDemandWeight = 0.0;
    private double finalCoveredDemandWeight = 0.0;
    private double initialCoveragePercentage = 0.0;
    private double finalCoveragePercentage = 0.0;
    private double coverageImprovement = 0.0;

    public Optimizer() {
        this.existingStations = new ArrayList<>();
        this.zones = new LinkedHashMap<>();
        this.demandPoints = new ArrayList<>();
        this.candidateLocations = new ArrayList<>();
        this.selectedCandidates = new ArrayList<>();
    }

    // ==========================================
    // DAY 1: collect_data()
    // Read and validate input data; reject invalid or negative values
    // ==========================================
    public void collectData(String csvFilePath) throws IOException {
        demandPoints.clear();
        existingStations.clear();
        candidateLocations.clear();
        zones.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFilePath))) {
            String line;
            String currentSection = "";
            int lineNum = 0;

            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                if (line.startsWith("[") && line.endsWith("]")) {
                    currentSection = line.substring(1, line.length() - 1).toUpperCase();
                    continue;
                }

                String[] parts = line.split(",");
                for (int i = 0; i < parts.length; i++) parts[i] = parts[i].trim();

                switch (currentSection) {
                    case "CONFIG":
                        if (parts.length >= 2) {
                            String key = parts[0].toLowerCase();
                            double val = Double.parseDouble(parts[1]);
                            if (val < 0) throw new IllegalArgumentException("Config " + key + " cannot be negative at line " + lineNum);
                            if (key.equals("radius")) this.defaultCoverageRadius = val;
                            else if (key.equals("limit")) this.stationLimit = (int) val;
                            else if (key.equals("budget")) this.budget = val;
                            else if (key.equals("traffic_weight")) this.trafficWeight = val;
                            else if (key.equals("pop_weight")) this.populationWeight = val;
                            else if (key.equals("redundancy_penalty")) this.redundancyPenalty = val;
                        }
                        break;

                    case "STATIONS":
                        // id, name, x, y, capacity, radius
                        if (parts.length >= 6) {
                            String id = parts[0];
                            String name = parts[1];
                            double x = Double.parseDouble(parts[2]);
                            double y = Double.parseDouble(parts[3]);
                            double cap = Double.parseDouble(parts[4]);
                            double rad = Double.parseDouble(parts[5]);
                            if (cap < 0 || rad < 0) throw new IllegalArgumentException("Negative station properties at line " + lineNum);
                            existingStations.add(new Station(id, name, x, y, cap, rad));
                        }
                        break;

                    case "DEMAND_POINTS":
                        // id, zoneId, name, x, y, traffic, population
                        if (parts.length >= 7) {
                            String id = parts[0];
                            String zoneId = parts[1];
                            String name = parts[2];
                            double x = Double.parseDouble(parts[3]);
                            double y = Double.parseDouble(parts[4]);
                            double traffic = Double.parseDouble(parts[5]);
                            double pop = Double.parseDouble(parts[6]);
                            if (traffic < 0 || pop < 0) throw new IllegalArgumentException("Negative traffic/population at line " + lineNum);
                            demandPoints.add(new DemandPoint(id, zoneId, name, x, y, traffic, pop));
                        }
                        break;

                    case "CANDIDATES":
                        // id, name, x, y, capacity, radius, cost
                        if (parts.length >= 7) {
                            String id = parts[0];
                            String name = parts[1];
                            double x = Double.parseDouble(parts[2]);
                            double y = Double.parseDouble(parts[3]);
                            double cap = Double.parseDouble(parts[4]);
                            double rad = Double.parseDouble(parts[5]);
                            double cost = Double.parseDouble(parts[6]);
                            if (cap < 0 || rad < 0 || cost < 0) throw new IllegalArgumentException("Negative candidate values at line " + lineNum);
                            candidateLocations.add(new CandidateLocation(id, name, x, y, cap, rad, cost));
                        }
                        break;
                }
            }
        }
    }

    // ==========================================
    // DAY 2: create_zones()
    // Group demand points by zoneId into Zone objects
    // ==========================================
    public Map<String, Zone> createZones() {
        zones.clear();
        for (DemandPoint dp : demandPoints) {
            String zId = dp.getZoneId();
            Zone zone = zones.computeIfAbsent(zId, k -> new Zone(k, "Zone " + k));
            zone.addDemandPoint(dp);
        }
        return zones;
    }

    // ==========================================
    // DAY 3: calculate_demand()
    // Normalize traffic & population and calculate demand weights
    // Formula: demandWeight = trafficWeight * normTraffic + popWeight * normPop
    // ==========================================
    public void calculateDemand() {
        if (demandPoints.isEmpty()) {
            this.totalDemandWeight = 0.0;
            return;
        }

        double maxTraffic = 0.0;
        double maxPop = 0.0;

        for (DemandPoint dp : demandPoints) {
            if (dp.getTraffic() > maxTraffic) maxTraffic = dp.getTraffic();
            if (dp.getPopulation() > maxPop) maxPop = dp.getPopulation();
        }

        totalDemandWeight = 0.0;
        for (DemandPoint dp : demandPoints) {
            double normTraffic = (maxTraffic > 0) ? (dp.getTraffic() / maxTraffic) : 0.0;
            double normPop = (maxPop > 0) ? (dp.getPopulation() / maxPop) : 0.0;
            double weight = (trafficWeight * normTraffic) + (populationWeight * normPop);
            dp.setDemandWeight(weight);
            totalDemandWeight += weight;
        }

        // Recalculate zone totals
        for (Zone z : zones.values()) {
            z.recalculateTotals();
        }
    }

    // ==========================================
    // DAY 4: check_coverage()
    // Check if each demand point is within coverage radius of any existing station
    // ==========================================
    public void checkCoverage() {
        for (DemandPoint dp : demandPoints) {
            dp.setCovered(false);
            dp.setCoveredByStationId(null);

            for (Station st : existingStations) {
                if (st.isWithinCoverage(dp)) {
                    dp.setCovered(true);
                    dp.setCoveredByStationId(st.getStationId());
                    break; // covered by at least one
                }
            }
        }

        initialCoveredDemandWeight = 0.0;
        for (DemandPoint dp : demandPoints) {
            if (dp.isCovered()) {
                initialCoveredDemandWeight += dp.getDemandWeight();
            }
        }

        if (totalDemandWeight > 0) {
            initialCoveragePercentage = (initialCoveredDemandWeight / totalDemandWeight) * 100.0;
        } else {
            initialCoveragePercentage = 0.0;
        }
    }

    // ==========================================
    // DAY 5: find_coverage_gaps()
    // Return uncovered demand points ordered by demand weight descending
    // ==========================================
    public List<DemandPoint> findCoverageGaps() {
        List<DemandPoint> gaps = new ArrayList<>();
        for (DemandPoint dp : demandPoints) {
            if (!dp.isCovered()) {
                gaps.add(dp);
            }
        }
        gaps.sort((a, b) -> Double.compare(b.getDemandWeight(), a.getDemandWeight()));
        return gaps;
    }

    // ==========================================
    // DAY 6: calculate_score()
    // Calculate net candidate score based on newly covered demand & redundancy penalty
    // ==========================================
    public double calculateScore(CandidateLocation candidate) {
        candidate.resetEvaluation();
        double newDemand = 0.0;
        double redundantDemand = 0.0;

        for (DemandPoint dp : demandPoints) {
            if (candidate.isWithinCoverage(dp)) {
                if (!dp.isCovered()) {
                    candidate.getNewlyCoveredPoints().add(dp);
                    newDemand += dp.getDemandWeight();
                } else {
                    candidate.getRedundantPoints().add(dp);
                    redundantDemand += dp.getDemandWeight();
                }
            }
        }

        candidate.setNewlyCoveredDemand(newDemand);
        candidate.setRedundantDemand(redundantDemand);

        // Score formula: net newly covered demand minus weighted penalty for overlap
        double netScore = newDemand - (this.redundancyPenalty * redundantDemand);
        candidate.setScore(Math.max(0.0, netScore));
        return candidate.getScore();
    }

    // ==========================================
    // DAY 7: optimize_locations()
    // Greedy candidate selection updating coverage iteratively
    // ==========================================
    public List<CandidateLocation> optimizeLocations() {
        selectedCandidates.clear();
        for (CandidateLocation c : candidateLocations) {
            c.setSelected(false);
            c.resetEvaluation();
        }

        double remainingBudget = this.budget;
        int stationsChosen = 0;

        while (stationsChosen < stationLimit) {
            CandidateLocation bestCandidate = null;
            double bestScore = 0.0;

            for (CandidateLocation c : candidateLocations) {
                if (c.isSelected()) continue;
                if (c.getEstimatedCost() > remainingBudget) continue;

                double score = calculateScore(c);
                // Must provide meaningful incremental benefit (greater than zero)
                if (score > bestScore) {
                    bestScore = score;
                    bestCandidate = c;
                }
            }

            // Stop if no candidate offers positive incremental coverage
            if (bestCandidate == null || bestScore <= 0.0001) {
                break;
            }

            // Select this candidate
            bestCandidate.setSelected(true);
            selectedCandidates.add(bestCandidate);
            remainingBudget -= bestCandidate.getEstimatedCost();
            stationsChosen++;

            // Update coverage: mark newly covered points as covered
            for (DemandPoint dp : bestCandidate.getNewlyCoveredPoints()) {
                dp.setCovered(true);
                dp.setCoveredByStationId(bestCandidate.getCandidateId());
            }
        }

        return selectedCandidates;
    }

    // ==========================================
    // DAY 8: calculate_coverage()
    // Calculate total, covered, uncovered demand and coverage % before and after
    // ==========================================
    public void calculateCoverage() {
        finalCoveredDemandWeight = 0.0;
        for (DemandPoint dp : demandPoints) {
            if (dp.isCovered()) {
                finalCoveredDemandWeight += dp.getDemandWeight();
            }
        }

        if (totalDemandWeight > 0.0) {
            finalCoveragePercentage = (finalCoveredDemandWeight / totalDemandWeight) * 100.0;
            coverageImprovement = finalCoveragePercentage - initialCoveragePercentage;
        } else {
            finalCoveragePercentage = 0.0;
            coverageImprovement = 0.0;
        }
    }

    // ==========================================
    // DAY 9: display_results()
    // Output comprehensive report
    // ==========================================
    public String displayResults() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================\n");
        sb.append("      ELECTRIC VEHICLE CHARGING STATION PLACEMENT OPTIMIZER            \n");
        sb.append("                Problem Statement No. 78 - Results Report               \n");
        sb.append("========================================================================\n\n");

        sb.append("--- COVERAGE METRICS ---\n");
        sb.append(String.format("Total Demand Weight           : %.3f\n", totalDemandWeight));
        sb.append(String.format("Initial Covered Demand Weight : %.3f (%.2f%%)\n", initialCoveredDemandWeight, initialCoveragePercentage));
        sb.append(String.format("Final Covered Demand Weight   : %.3f (%.2f%%)\n", finalCoveredDemandWeight, finalCoveragePercentage));
        sb.append(String.format("Coverage Improvement          : +%.2f%%\n", coverageImprovement));
        sb.append(String.format("Uncovered Demand Remaining    : %.3f\n\n", Math.max(0, totalDemandWeight - finalCoveredDemandWeight)));

        sb.append("--- RECOMMENDED STATIONS (Selected Candidates) ---\n");
        if (selectedCandidates.isEmpty()) {
            sb.append("No new stations recommended (limit is zero, budget exhausted, or coverage already saturated).\n");
        } else {
            int rank = 1;
            for (CandidateLocation c : selectedCandidates) {
                sb.append(String.format("[%d] %s (%s) at (%.1f, %.1f)\n", rank++, c.getName(), c.getCandidateId(), c.getX(), c.getY()));
                sb.append(String.format("    Score: %.3f | Newly Covered Demand: %.3f | Cost: %.1f Lakhs\n", c.getScore(), c.getNewlyCoveredDemand(), c.getEstimatedCost()));
                sb.append(String.format("    Points newly served: %d points\n", c.getNewlyCoveredPoints().size()));
            }
        }
        sb.append("\n");

        sb.append("--- REMAINING COVERAGE GAPS (Top High-Demand Uncovered Points) ---\n");
        List<DemandPoint> gaps = findCoverageGaps();
        if (gaps.isEmpty()) {
            sb.append("All demand points are 100% covered! No gaps remain.\n");
        } else {
            int count = 0;
            for (DemandPoint dp : gaps) {
                if (count++ >= 5) {
                    sb.append(String.format("... and %d more uncovered points.\n", gaps.size() - 5));
                    break;
                }
                sb.append(String.format("- %s (%s) in %s at (%.1f, %.1f) - Demand: %.3f (Traffic: %.0f, Pop: %.0f)\n",
                        dp.getName(), dp.getPointId(), dp.getZoneId(), dp.getX(), dp.getY(), dp.getDemandWeight(), dp.getTraffic(), dp.getPopulation()));
            }
        }
        sb.append("========================================================================\n");
        return sb.toString();
    }

    // Manual load helper for testing without CSV
    public void addStation(Station s) { existingStations.add(s); }
    public void addDemandPoint(DemandPoint dp) { demandPoints.add(dp); }
    public void addCandidate(CandidateLocation c) { candidateLocations.add(c); }

    // Getters
    public List<Station> getExistingStations() { return existingStations; }
    public Map<String, Zone> getZones() { return zones; }
    public List<DemandPoint> getDemandPoints() { return demandPoints; }
    public List<CandidateLocation> getCandidateLocations() { return candidateLocations; }
    public List<CandidateLocation> getSelectedCandidates() { return selectedCandidates; }
    public double getTotalDemandWeight() { return totalDemandWeight; }
    public double getInitialCoveredDemandWeight() { return initialCoveredDemandWeight; }
    public double getFinalCoveredDemandWeight() { return finalCoveredDemandWeight; }
    public double getInitialCoveragePercentage() { return initialCoveragePercentage; }
    public double getFinalCoveragePercentage() { return finalCoveragePercentage; }
    public double getCoverageImprovement() { return coverageImprovement; }
    public int getStationLimit() { return stationLimit; }
    public void setStationLimit(int limit) { this.stationLimit = limit; }
    public double getCoverageRadius() { return defaultCoverageRadius; }
    public void setCoverageRadius(double radius) { this.defaultCoverageRadius = radius; }
    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }
    public double getTrafficWeight() { return trafficWeight; }
    public void setTrafficWeight(double w) { this.trafficWeight = w; }
    public double getPopulationWeight() { return populationWeight; }
    public void setPopulationWeight(double w) { this.populationWeight = w; }
    public double getRedundancyPenalty() { return redundancyPenalty; }
    public void setRedundancyPenalty(double p) { this.redundancyPenalty = p; }
}
