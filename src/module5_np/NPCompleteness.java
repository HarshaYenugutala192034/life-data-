package module5_np;

import model.ConstraintProblem;
import util.DynamicArray;
import util.IntArray;
import util.JsonWriter;

/**
 * Module 5: NP-Completeness & Approximation — ZERO java.util.* dependency.
 * Implements 3-SAT backtracking solver + polynomial verifier,
 * Reduction chain: 3-SAT -> CLIQUE -> INDEPENDENT SET -> VERTEX COVER,
 * Vertex Cover 2-Approximation via maximal matching, Subset Sum & 0/1 Knapsack,
 * and Hamiltonian Cycle -> TSP reduction note & demo.
 */
public class NPCompleteness {

    public static class SatResult {
        public final boolean satisfiable;
        public final boolean[] assignment;
        public final int nodesExplored;
        public final boolean verified;

        public SatResult(boolean satisfiable, boolean[] assignment, int nodesExplored, boolean verified) {
            this.satisfiable = satisfiable;
            this.assignment = assignment;
            this.nodesExplored = nodesExplored;
            this.verified = verified;
        }
    }

    public static SatResult solve3SAT(int numVars, int[][] clauses) {
        int[] assign = new int[numVars + 1]; // 0 = unassigned, 1 = true, -1 = false
        int[] counter = new int[]{0};
        boolean ok = backtrackSat(1, numVars, clauses, assign, counter);
        boolean[] boolAssign = new boolean[numVars];
        if (ok) {
            for (int i = 0; i < numVars; i++) boolAssign[i] = assign[i + 1] == 1;
        }
        boolean verified = ok && verifySat(clauses, boolAssign);
        return new SatResult(ok, boolAssign, counter[0], verified);
    }

    public static boolean verifySat(int[][] clauses, boolean[] assignment) {
        for (int[] clause : clauses) {
            boolean satisfied = false;
            for (int lit : clause) {
                int idx = Math.abs(lit) - 1;
                boolean val = idx >= 0 && idx < assignment.length && assignment[idx];
                if (lit < 0) val = !val;
                if (val) {
                    satisfied = true;
                    break;
                }
            }
            if (!satisfied) return false;
        }
        return true;
    }

    private static boolean backtrackSat(int var, int numVars, int[][] clauses, int[] assign, int[] counter) {
        counter[0]++;
        // Prune early if any clause is already falsified
        for (int[] clause : clauses) {
            boolean hasOpenOrTrue = false;
            for (int lit : clause) {
                int v = Math.abs(lit);
                if (assign[v] == 0) {
                    hasOpenOrTrue = true;
                    break;
                }
                if ((lit > 0 && assign[v] == 1) || (lit < 0 && assign[v] == -1)) {
                    hasOpenOrTrue = true;
                    break;
                }
            }
            if (!hasOpenOrTrue) return false;
        }
        if (var > numVars) return true;
        assign[var] = 1;
        if (backtrackSat(var + 1, numVars, clauses, assign, counter)) return true;
        assign[var] = -1;
        if (backtrackSat(var + 1, numVars, clauses, assign, counter)) return true;
        assign[var] = 0;
        return false;
    }

    // ---- Vertex Cover: Exact vs 2-Approximation via Maximal Matching ----

    public static String vertexCoverCompareJson(int n, int[][] edges) {
        // 2-Approximation via maximal matching
        boolean[] matched = new boolean[n];
        boolean[] approxCover = new boolean[n];
        DynamicArray<int[]> matchingEdges = new DynamicArray<>();
        for (int[] e : edges) {
            if (!matched[e[0]] && !matched[e[1]]) {
                matched[e[0]] = true;
                matched[e[1]] = true;
                approxCover[e[0]] = true;
                approxCover[e[1]] = true;
                matchingEdges.add(e);
            }
        }
        IntArray approxList = new IntArray();
        for (int i = 0; i < n; i++) if (approxCover[i]) approxList.add(i);

        // Exact minimum vertex cover (for small n <= 16)
        int bestMask = (1 << n) - 1;
        int bestSize = n;
        int limit = 1 << Math.min(n, 16);
        for (int mask = 0; mask < limit; mask++) {
            int cnt = Integer.bitCount(mask);
            if (cnt >= bestSize) continue;
            boolean ok = true;
            for (int[] e : edges) {
                if ((mask & (1 << e[0])) == 0 && (mask & (1 << e[1])) == 0) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                bestSize = cnt;
                bestMask = mask;
            }
        }
        IntArray exactList = new IntArray();
        for (int i = 0; i < n; i++) if ((bestMask & (1 << i)) != 0) exactList.add(i);

        double ratio = bestSize == 0 ? 1.0 : (double) approxList.size() / bestSize;
        int[][] matchArr = new int[matchingEdges.size()][];
        for (int i = 0; i < matchArr.length; i++) matchArr[i] = matchingEdges.get(i);

        return "{\"nodeCount\":" + n
                + ",\"edges\":" + JsonWriter.intMatrix(edges)
                + ",\"exactCover\":" + JsonWriter.intArray(exactList.toArray())
                + ",\"exactSize\":" + bestSize
                + ",\"approxCover\":" + JsonWriter.intArray(approxList.toArray())
                + ",\"approxSize\":" + approxList.size()
                + ",\"matchingEdges\":" + JsonWriter.intMatrix(matchArr)
                + ",\"ratio\":" + JsonWriter.round(ratio)
                + ",\"guarantee\":\"<= 2.0 (2-Approximation via Maximal Matching)\"}";
    }

    // ---- Max Clique & Independent Set on Activity Conflict Graph ----

    public static String cliqueAndIndependentSetJson(int n, String[] labels, int[][] conflictEdges) {
        boolean[][] adj = new boolean[n][n];
        for (int[] e : conflictEdges) {
            adj[e[0]][e[1]] = adj[e[1]][e[0]] = true;
        }
        // Max Clique via brute force bitmask
        int bestCliqueMask = 0, bestCliqueSize = 0;
        int bestIndMask = 0, bestIndSize = 0;
        int limit = 1 << Math.min(n, 14);
        for (int mask = 0; mask < limit; mask++) {
            int sz = Integer.bitCount(mask);
            if (sz > bestCliqueSize && isClique(mask, n, adj)) {
                bestCliqueSize = sz;
                bestCliqueMask = mask;
            }
            if (sz > bestIndSize && isIndependentSet(mask, n, adj)) {
                bestIndSize = sz;
                bestIndMask = mask;
            }
        }
        return "{\"labels\":" + JsonWriter.stringArray(labels)
                + ",\"conflictEdges\":" + JsonWriter.intMatrix(conflictEdges)
                + ",\"maxClique\":" + maskToIndicesJson(bestCliqueMask, n)
                + ",\"maxCliqueNames\":" + maskToNamesJson(bestCliqueMask, n, labels)
                + ",\"maxIndependentSet\":" + maskToIndicesJson(bestIndMask, n)
                + ",\"maxIndependentSetNames\":" + maskToNamesJson(bestIndMask, n, labels)
                + ",\"dualityNote\":\"Vertex Cover = V \\\\ Max Independent Set; Clique in G = Independent Set in complement(G).\"}";
    }

    private static boolean isClique(int mask, int n, boolean[][] adj) {
        for (int i = 0; i < n; i++) {
            if ((mask & (1 << i)) == 0) continue;
            for (int j = i + 1; j < n; j++) {
                if ((mask & (1 << j)) != 0 && !adj[i][j]) return false;
            }
        }
        return true;
    }

    private static boolean isIndependentSet(int mask, int n, boolean[][] adj) {
        for (int i = 0; i < n; i++) {
            if ((mask & (1 << i)) == 0) continue;
            for (int j = i + 1; j < n; j++) {
                if ((mask & (1 << j)) != 0 && adj[i][j]) return false;
            }
        }
        return true;
    }

    private static String maskToIndicesJson(int mask, int n) {
        IntArray out = new IntArray();
        for (int i = 0; i < n; i++) if ((mask & (1 << i)) != 0) out.add(i);
        return JsonWriter.intArray(out.toArray());
    }

    private static String maskToNamesJson(int mask, int n, String[] labels) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (int i = 0; i < n; i++) {
            if ((mask & (1 << i)) != 0) {
                if (!first) sb.append(',');
                first = false;
                sb.append(JsonWriter.escape(labels[i]));
            }
        }
        return sb.append(']').toString();
    }

    // ---- 0/1 Knapsack (Calorie/Time Budget Activity Optimization) ----

    public static String knapsackJson(String[] names, int[] durations, int[] values, int capacity) {
        int n = names.length;
        int[][] dp = new int[n + 1][capacity + 1];
        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= capacity; w++) {
                dp[i][w] = dp[i - 1][w];
                if (durations[i - 1] <= w) {
                    dp[i][w] = Math.max(dp[i][w], dp[i - 1][w - durations[i - 1]] + values[i - 1]);
                }
            }
        }
        IntArray picked = new IntArray();
        int w = capacity;
        for (int i = n; i >= 1; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                picked.add(i - 1);
                w -= durations[i - 1];
            }
        }
        picked.reverse();
        StringBuilder pickedNames = new StringBuilder("[");
        for (int i = 0; i < picked.size(); i++) {
            if (i > 0) pickedNames.append(',');
            pickedNames.append(JsonWriter.escape(names[picked.get(i)]));
        }
        pickedNames.append(']');

        return "{\"budgetMinutes\":" + capacity
                + ",\"maxValue\":" + dp[n][capacity]
                + ",\"selectedActivities\":" + pickedNames
                + ",\"pseudoPolyNote\":\"O(n * W) is pseudo-polynomial in numeric value W, hence Weakly NP-Complete.\"}";
    }

    // ---- Subset Sum ----

    public static boolean subsetSum(int[] nums, int target) {
        if (target < 0) return false;
        boolean[] dp = new boolean[target + 1];
        dp[0] = true;
        for (int num : nums) {
            for (int s = target; s >= num; s--) {
                if (dp[s - num]) dp[s] = true;
            }
        }
        return dp[target];
    }

    public static String fullAnalysisJson(ConstraintProblem cp, int[] customDurations, int budgetMinutes) {
        int[][] clauses = cp.clausesToArray();
        SatResult sat = solve3SAT(cp.variables.length, clauses);

        // Build reduction metadata: 3-SAT -> Clique (3 * k vertices)
        int k = clauses.length;
        int cliqueVertices = k * 3;
        int cliqueEdgesApprox = 0;
        for (int i = 0; i < k; i++) {
            for (int j = i + 1; j < k; j++) {
                for (int a = 0; a < clauses[i].length; a++) {
                    for (int b = 0; b < clauses[j].length; b++) {
                        if (clauses[i][a] != -clauses[j][b]) cliqueEdgesApprox++;
                    }
                }
            }
        }

        // Default activity conflict graph
        String[] actLabels = {"Running", "Yoga", "Studying", "Cooking", "Cycling", "Swimming", "Meditation"};
        int[][] conflicts = {
            {0, 4}, {0, 5}, {4, 5}, {1, 6}, {2, 3}, {0, 1}, {2, 6}
        };

        String[] knapNames = {"Morning Run", "Sunrise Yoga", "DSA Study", "Healthy Cooking", "Mobility", "Core Flow"};
        int[] knapDur = (customDurations != null && customDurations.length == 6)
                ? customDurations : new int[]{42, 35, 90, 55, 25, 40};
        int[] knapVal = {85, 65, 95, 60, 45, 70};

        int[] subsetSample = {15, 25, 30, 42, 55, 60};
        boolean canHit90 = subsetSum(subsetSample, 90);
        boolean canHit97 = subsetSum(subsetSample, 97);

        StringBuilder assignJson = new StringBuilder("[");
        for (int i = 0; i < cp.variables.length; i++) {
            if (i > 0) assignJson.append(',');
            assignJson.append("{\"variable\":").append(JsonWriter.escape(cp.variables[i]))
                      .append(",\"value\":").append(sat.satisfiable && sat.assignment[i]).append('}');
        }
        assignJson.append(']');

        return "{\"sat\":{\"variables\":" + JsonWriter.stringArray(cp.variables)
                + ",\"clauses\":" + JsonWriter.intMatrix(clauses)
                + ",\"satisfiable\":" + sat.satisfiable
                + ",\"verifiedInPolyTime\":" + sat.verified
                + ",\"nodesExplored\":" + sat.nodesExplored
                + ",\"assignment\":" + assignJson + "}"
                + ",\"reductionChain\":{\"satClauses\":" + k
                + ",\"cliqueVertices\":" + cliqueVertices
                + ",\"cliqueEdges\":" + cliqueEdgesApprox
                + ",\"targetCliqueSize\":" + k
                + ",\"chain\":[\"3-SAT\",\"CLIQUE\",\"INDEPENDENT SET\",\"VERTEX COVER\"]}"
                + ",\"conflictGraph\":" + cliqueAndIndependentSetJson(actLabels.length, actLabels, conflicts)
                + ",\"vertexCover\":" + vertexCoverCompareJson(actLabels.length, conflicts)
                + ",\"knapsack\":" + knapsackJson(knapNames, knapDur, knapVal, budgetMinutes)
                + ",\"subsetSum\":{\"numbers\":" + JsonWriter.intArray(subsetSample)
                + ",\"target90\":" + canHit90
                + ",\"target97\":" + canHit97 + "}"
                + ",\"complexityNotes\":{"
                + "\"pVsNp\":\"Verification runs in O(m * 3) polynomial time; solving explores up to 2^n states in worst case.\","
                + "\"fpt\":\"Vertex Cover parameterized by k is FPT in O(1.2738^k + kn) via kernelization.\","
                + "\"ptas\":\"0/1 Knapsack admits an FPTAS (1 + eps) using scaled DP; general MAX-CLIQUE has no PTAS unless P=NP.\"}}";
    }
}
