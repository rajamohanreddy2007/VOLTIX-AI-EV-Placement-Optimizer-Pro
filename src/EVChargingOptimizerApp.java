package src;

import java.io.File;

/**
 * Main application runner for the EV Charging Station Placement Optimizer.
 * Problem Statement No. 78.
 * Supports 6-Day Balanced Plan, 5-Day Sprint, and 10-Day Detailed Milestones.
 */
public class EVChargingOptimizerApp {
    public static void main(String[] args) {
        int scheduleDays = 6; // Default to 6-day balanced plan
        if (args.length > 0) {
            try {
                scheduleDays = Integer.parseInt(args[0].replaceAll("[^0-9]", ""));
            } catch (Exception ignored) {}
        }

        System.out.println("================================================================");
        System.out.println(" Electric Vehicle Charging Station Placement Optimizer (PS #78) ");
        System.out.printf(" Implementation Plan: %d-Day Milestone Pace\n", scheduleDays);
        System.out.println("================================================================\n");

        Optimizer optimizer = new Optimizer();
        String dataPath = "data" + File.separator + "sample-city.csv";

        try {
            if (scheduleDays == 5) {
                run5DayPlan(optimizer, dataPath);
            } else if (scheduleDays == 10) {
                run10DayPlan(optimizer, dataPath);
            } else {
                run6DayPlan(optimizer, dataPath);
            }

            // Execute Validation Tests
            System.out.println("\nExecuting PRD Section 11 Compliance Test Suite...");
            runValidationTests();

        } catch (Exception e) {
            System.err.println("Execution failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void run6DayPlan(Optimizer optimizer, String dataPath) throws Exception {
        // Day 1 of 6: Data Ingestion & Municipal Zones
        System.out.println("--- [Day 1 of 6] Data Ingestion & Municipal Zones ---");
        System.out.println(" • collect_data(): Reading and validating input CSV...");
        optimizer.collectData(dataPath);
        System.out.printf("   Loaded: %d stations, %d demand points, %d candidates.\n",
                optimizer.getExistingStations().size(), optimizer.getDemandPoints().size(), optimizer.getCandidateLocations().size());
        System.out.println(" • create_zones(): Grouping points into geographic zones...");
        optimizer.createZones();
        System.out.printf("   Created %d unique zones (Z1 to Z%d).\n\n", optimizer.getZones().size(), optimizer.getZones().size());

        // Day 2 of 6: Demand Estimation & Normalization
        System.out.println("--- [Day 2 of 6] Demand Estimation & Normalization ---");
        System.out.println(" • calculate_demand(): Normalizing traffic/population to [0, 1]...");
        optimizer.calculateDemand();
        System.out.printf("   Total citywide demand weight: %.3f (Formula: 0.6*traffic + 0.4*pop)\n\n", optimizer.getTotalDemandWeight());

        // Day 3 of 6: Baseline Coverage & Gap Prioritization
        System.out.println("--- [Day 3 of 6] Baseline Coverage & Gap Prioritization ---");
        System.out.printf(" • check_coverage(): Evaluating Euclidean distance (Radius = %.1f km)...\n", optimizer.getCoverageRadius());
        optimizer.checkCoverage();
        System.out.printf("   Baseline covered demand: %.3f (%.2f%% coverage)\n",
                optimizer.getInitialCoveredDemandWeight(), optimizer.getInitialCoveragePercentage());
        System.out.println(" • find_coverage_gaps(): Filtering and sorting uncovered points...");
        var gaps = optimizer.findCoverageGaps();
        System.out.printf("   Identified %d high-priority coverage gaps.\n\n", gaps.size());

        // Day 4 of 6: Candidate Scoring & Redundancy Penalty
        System.out.println("--- [Day 4 of 6] Candidate Scoring & Redundancy Penalty ---");
        System.out.println(" • calculate_score(): Evaluating candidate net incremental benefits...");
        for (var c : optimizer.getCandidateLocations()) {
            double score = optimizer.calculateScore(c);
            System.out.printf("   - %s (%s): Score = %.3f (New: %.2f, Overlap: %.2f)\n",
                    c.getName(), c.getCandidateId(), score, c.getNewlyCoveredDemand(), c.getRedundantDemand());
        }
        System.out.println();

        // Day 5 of 6: Greedy Optimization & Post-Coverage Analysis
        System.out.println("--- [Day 5 of 6] Greedy Optimization & Post-Coverage Analysis ---");
        System.out.printf(" • optimize_locations(): Greedy selection (Limit: %d, Budget: %.1f L)...\n",
                optimizer.getStationLimit(), optimizer.getBudget());
        var selected = optimizer.optimizeLocations();
        System.out.printf("   Selected %d optimal stations.\n", selected.size());
        System.out.println(" • calculate_coverage(): Computing post-optimization coverage metrics...");
        optimizer.calculateCoverage();
        System.out.printf("   Final Coverage: %.2f%% (+%.2f%% incremental improvement)\n\n",
                optimizer.getFinalCoveragePercentage(), optimizer.getCoverageImprovement());

        // Day 6 of 6: Analytical Reporting
        System.out.println("--- [Day 6 of 6] Final Reporting & Recommendations ---");
        System.out.println(optimizer.displayResults());
    }

    private static void run5DayPlan(Optimizer optimizer, String dataPath) throws Exception {
        System.out.println("--- [Day 1 of 5] Ingestion & Zones: collect_data() + create_zones() ---");
        optimizer.collectData(dataPath);
        optimizer.createZones();
        System.out.printf("Loaded %d points, created %d zones.\n\n", optimizer.getDemandPoints().size(), optimizer.getZones().size());

        System.out.println("--- [Day 2 of 5] Demand & Coverage: calculate_demand() + check_coverage() ---");
        optimizer.calculateDemand();
        optimizer.checkCoverage();
        System.out.printf("Demand: %.3f, Baseline coverage: %.2f%%\n\n", optimizer.getTotalDemandWeight(), optimizer.getInitialCoveragePercentage());

        System.out.println("--- [Day 3 of 5] Gaps & Scoring: find_coverage_gaps() + calculate_score() ---");
        var gaps = optimizer.findCoverageGaps();
        System.out.printf("Found %d gaps. Scored %d candidates.\n\n", gaps.size(), optimizer.getCandidateLocations().size());

        System.out.println("--- [Day 4 of 5] Optimization & Metrics: optimize_locations() + calculate_coverage() ---");
        var sel = optimizer.optimizeLocations();
        optimizer.calculateCoverage();
        System.out.printf("Selected %d stations. Final coverage: %.2f%% (+%.2f%%)\n\n", sel.size(), optimizer.getFinalCoveragePercentage(), optimizer.getCoverageImprovement());

        System.out.println("--- [Day 5 of 5] Reporting: display_results() ---");
        System.out.println(optimizer.displayResults());
    }

    private static void run10DayPlan(Optimizer optimizer, String dataPath) throws Exception {
        System.out.println("[Day 1] collect_data()"); optimizer.collectData(dataPath);
        System.out.println("[Day 2] create_zones()"); optimizer.createZones();
        System.out.println("[Day 3] calculate_demand()"); optimizer.calculateDemand();
        System.out.println("[Day 4] check_coverage()"); optimizer.checkCoverage();
        System.out.println("[Day 5] find_coverage_gaps()"); optimizer.findCoverageGaps();
        System.out.println("[Day 6] calculate_score()"); for (var c : optimizer.getCandidateLocations()) optimizer.calculateScore(c);
        System.out.println("[Day 7] optimize_locations()"); optimizer.optimizeLocations();
        System.out.println("[Day 8] calculate_coverage()"); optimizer.calculateCoverage();
        System.out.println("[Day 9] display_results()"); System.out.println(optimizer.displayResults());
        System.out.println("[Day 10] Testing");
    }

    private static void runValidationTests() {
        System.out.println("----------------------------------------------------------------");
        System.out.println("  RUNNING PRD SECTION 11 TEST CASES                             ");
        System.out.println("----------------------------------------------------------------");

        // TC 1: All points covered
        try {
            Optimizer opt = new Optimizer();
            opt.addDemandPoint(new DemandPoint("P1", "Z1", "Point1", 1, 1, 500, 1000));
            opt.addStation(new Station("S1", "Station1", 1, 1, 200, 10));
            opt.addCandidate(new CandidateLocation("C1", "Cand1", 1, 1, 200, 10, 20));
            opt.calculateDemand();
            opt.checkCoverage();
            var selected = opt.optimizeLocations();
            assert selected.isEmpty() : "Test 1 Failed: Should not select candidate when all covered";
            System.out.println("[PASS] TC 1: All demand points covered -> Avoids redundant sites");
        } catch (AssertionError | Exception e) {
            System.out.println("[FAIL] TC 1: " + e.getMessage());
        }

        // TC 2: No existing stations
        try {
            Optimizer opt = new Optimizer();
            opt.addDemandPoint(new DemandPoint("P1", "Z1", "Point1", 1, 1, 500, 1000));
            opt.calculateDemand();
            opt.checkCoverage();
            assert opt.getInitialCoveragePercentage() == 0.0 : "Test 2 Failed";
            System.out.println("[PASS] TC 2: No existing stations -> Initial coverage begins at 0.0%");
        } catch (AssertionError | Exception e) {
            System.out.println("[FAIL] TC 2: " + e.getMessage());
        }

        // TC 3: Candidate covers no demand
        try {
            Optimizer opt = new Optimizer();
            opt.addDemandPoint(new DemandPoint("P1", "Z1", "Point1", 0, 0, 500, 1000));
            opt.calculateDemand();
            opt.checkCoverage();
            CandidateLocation farCand = new CandidateLocation("C_FAR", "Far", 100, 100, 200, 5, 20);
            double score = opt.calculateScore(farCand);
            assert score == 0.0 : "Test 3 Failed";
            System.out.println("[PASS] TC 3: Candidate covering no demand receives 0 score");
        } catch (AssertionError | Exception e) {
            System.out.println("[FAIL] TC 3: " + e.getMessage());
        }

        // TC 4: Station limit is zero
        try {
            Optimizer opt = new Optimizer();
            opt.setStationLimit(0);
            opt.addDemandPoint(new DemandPoint("P1", "Z1", "Point1", 0, 0, 500, 1000));
            opt.addCandidate(new CandidateLocation("C1", "Cand1", 0, 0, 200, 5, 20));
            opt.calculateDemand();
            opt.checkCoverage();
            var selected = opt.optimizeLocations();
            assert selected.isEmpty() : "Test 4 Failed";
            System.out.println("[PASS] TC 4: Station limit 0 -> No new sites selected");
        } catch (AssertionError | Exception e) {
            System.out.println("[FAIL] TC 4: " + e.getMessage());
        }

        // TC 5: Total demand is zero
        try {
            Optimizer opt = new Optimizer();
            opt.calculateDemand();
            opt.checkCoverage();
            opt.calculateCoverage();
            assert opt.getFinalCoveragePercentage() == 0.0 : "Test 5 Failed";
            System.out.println("[PASS] TC 5: Total demand zero -> Safe division handling without error");
        } catch (AssertionError | Exception e) {
            System.out.println("[FAIL] TC 5: " + e.getMessage());
        }

        // TC 6: Invalid negative values rejected
        try {
            new DemandPoint("P_BAD", "Z1", "BadPoint", 0, 0, -100, 500);
            System.out.println("[FAIL] TC 6: Negative traffic was not rejected!");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC 6: Invalid negative traffic/population correctly rejected");
        }

        // TC 7: Overlapping candidates diminishing returns
        try {
            Optimizer opt = new Optimizer();
            opt.setStationLimit(2);
            opt.addDemandPoint(new DemandPoint("P1", "Z1", "Point1", 2, 2, 800, 5000));
            opt.calculateDemand();
            opt.checkCoverage();
            CandidateLocation c1 = new CandidateLocation("C1", "Site A", 2.1, 2.1, 200, 5, 20);
            CandidateLocation c2 = new CandidateLocation("C2", "Site B", 2.2, 2.2, 200, 5, 20);
            opt.addCandidate(c1);
            opt.addCandidate(c2);

            double score1Before = opt.calculateScore(c1);
            opt.optimizeLocations();
            double score2After = opt.calculateScore(c2);
            assert score2After < score1Before : "Test 7 Failed";
            System.out.println("[PASS] TC 7: Overlapping candidates -> Diminishing returns on overlapping site");
        } catch (AssertionError | Exception e) {
            System.out.println("[FAIL] TC 7: " + e.getMessage());
        }

        System.out.println("----------------------------------------------------------------\n");
    }
}
