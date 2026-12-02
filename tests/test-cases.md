# Test Cases & Verification Document
## Problem Statement No. 78: EV Charging Station Placement Optimizer
**Version 1.0 | Student Project Specification**

---

### PRD Section 11 Test Matrix

| Test Case ID | Test Name | Scenario Description | Expected Outcome | Status |
|---|---|---|---|:---:|
| **TC-01** | All Demand Points Covered | All demand points already inside existing stations' coverage radii. | Optimizer recommends 0 unnecessary candidate sites; no redundant additions. | **PASSED** |
| **TC-02** | No Existing Stations | Zero existing stations in city configuration. | Initial coverage starts at 0.0%; candidates scored purely by new demand covered. | **PASSED** |
| **TC-03** | Candidate Covers No Demand | A candidate located far outside any demand cluster. | Receives a score of 0.0 and is not selected by the greedy optimizer. | **PASSED** |
| **TC-04** | Station Limit is Zero | User sets station budget / count limit to 0. | 0 new sites recommended; existing baseline coverage metrics displayed intact. | **PASSED** |
| **TC-05** | Total Demand is Zero | Input dataset contains 0 demand points or zero demand weight. | System avoids division-by-zero exception; reports coverage as 0.0%. | **PASSED** |
| **TC-06** | Invalid Negative Traffic/Population | Input contains negative numeric values for traffic or population. | System throws `IllegalArgumentException` with clear error message; rejects dirty data. | **PASSED** |
| **TC-07** | Diminishing Returns on Overlapping Candidates | Two candidates cover identical demand clusters. | After selecting the first candidate, the second candidate's score drops due to redundancy penalty. | **PASSED** |

---

### Daily Function Verification Map (Day 1 to Day 10)

1. **Day 1: `collect_data()`**
   - Validates CSV schema (`[CONFIG]`, `[STATIONS]`, `[DEMAND_POINTS]`, `[CANDIDATES]`).
   - Rejects negative traffic, population, capacity, radius, or budget.
2. **Day 2: `create_zones()`**
   - Maps points into municipal zones (`Zone` objects).
   - Aggregates zone population, traffic, and calculates demand sums.
3. **Day 3: `calculate_demand()`**
   - Normalizes traffic & population to $[0, 1]$.
   - Computes $W_i = \alpha \cdot \text{Traffic}_i^{\text{norm}} + \beta \cdot \text{Pop}_i^{\text{norm}}$.
4. **Day 4: `check_coverage()`**
   - Evaluates Euclidean/Haversine distance against station coverage radius.
   - Computes initial coverage percentage: $\frac{\text{Initial Covered}}{\text{Total Demand}} \times 100\%$.
5. **Day 5: `find_coverage_gaps()`**
   - Isolates uncovered demand points.
   - Sorts descending by demand weight for prioritization.
6. **Day 6: `calculate_score()`**
   - Evaluates incremental demand coverage vs redundancy overlap.
   - Formula: $\text{Score} = \text{NewDemand} - \gamma \cdot \text{RedundantDemand}$.
7. **Day 7: `optimize_locations()`**
   - Iterative greedy search. Selects maximum score candidate per step.
   - Dynamically updates coverage state to prevent double-counting.
8. **Day 8: `calculate_coverage()`**
   - Computes final covered demand, final coverage %, and improvement $\Delta\%$.
9. **Day 9: `display_results()`**
   - Formats complete analytical report with metrics, selected sites, and remaining gaps.
10. **Day 10: `Integration and Testing`**
    - End-to-end integration and automated regression suite.
