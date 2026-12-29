package module3_dp;

import util.IntArray;
import util.JsonWriter;

/**
 * Module 3: Advanced Dynamic Programming — ZERO java.util.* dependency.
 * Implements Levenshtein, Damerau-Levenshtein, Weighted Edit Distance (Wagner-Fischer),
 * Needleman-Wunsch (global), Smith-Waterman (local), Matrix Chain Multiplication,
 * Optimal BST, Bitmask DP (TSP, Hamiltonian Path, Set Cover), Tree DP (diameter + rerooting),
 * and SOS DP (Sum Over Subsets).
 */
public class DynamicProgramming {

    public static int[][] levenshteinTable(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                int cost = Character.toLowerCase(a.charAt(i - 1)) == Character.toLowerCase(b.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = min3(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost);
            }
        }
        return dp;
    }

    public static int levenshtein(String a, String b) {
        int[][] dp = levenshteinTable(a, b);
        return dp[a.length()][b.length()];
    }

    public static int damerauLevenshtein(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                char ca = Character.toLowerCase(a.charAt(i - 1));
                char cb = Character.toLowerCase(b.charAt(j - 1));
                int cost = ca == cb ? 0 : 1;
                dp[i][j] = min3(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost);
                if (i > 1 && j > 1
                        && ca == Character.toLowerCase(b.charAt(j - 2))
                        && Character.toLowerCase(a.charAt(i - 2)) == cb) {
                    dp[i][j] = Math.min(dp[i][j], dp[i - 2][j - 2] + 1);
                }
            }
        }
        return dp[m][n];
    }

    public static int weightedEditDistance(String a, String b, int insCost, int delCost, int subCost) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++) dp[i][0] = i * delCost;
        for (int j = 1; j <= n; j++) dp[0][j] = j * insCost;
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                char ca = Character.toLowerCase(a.charAt(i - 1));
                char cb = Character.toLowerCase(b.charAt(j - 1));
                int sCost = ca == cb ? 0 : subCost;
                dp[i][j] = min3(dp[i - 1][j] + delCost, dp[i][j - 1] + insCost, dp[i - 1][j - 1] + sCost);
            }
        }
        return dp[m][n];
    }

    public static String correctSensorJson(String input, String[] candidates) {
        String best = candidates[0];
        int bestDist = Integer.MAX_VALUE;
        StringBuilder rankSb = new StringBuilder("[");
        for (int i = 0; i < candidates.length; i++) {
            int lev = levenshtein(input, candidates[i]);
            int dam = damerauLevenshtein(input, candidates[i]);
            int wgt = weightedEditDistance(input, candidates[i], 1, 1, 2);
            if (dam < bestDist) {
                bestDist = dam;
                best = candidates[i];
            }
            if (i > 0) rankSb.append(',');
            rankSb.append("{\"candidate\":").append(JsonWriter.escape(candidates[i]))
                  .append(",\"levenshtein\":").append(lev)
                  .append(",\"damerau\":").append(dam)
                  .append(",\"weighted\":").append(wgt).append('}');
        }
        rankSb.append(']');

        int[][] table = levenshteinTable(
                input.length() > 14 ? input.substring(0, 14) : input,
                best.length() > 14 ? best.substring(0, 14) : best);

        return "{\"input\":" + JsonWriter.escape(input)
                + ",\"suggested\":" + JsonWriter.escape(best)
                + ",\"bestDistance\":" + bestDist
                + ",\"rankings\":" + rankSb
                + ",\"dpTable\":" + JsonWriter.intMatrix(table) + "}";
    }

    // ---- Sequence Alignment ----

    public static String alignmentJson(String a, String b, boolean local, int matchScore, int mismatchScore, int gapPenalty) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        int bestScore = local ? 0 : Integer.MIN_VALUE;
        int bestI = m, bestJ = n;

        if (!local) {
            for (int i = 1; i <= m; i++) dp[i][0] = i * gapPenalty;
            for (int j = 1; j <= n; j++) dp[0][j] = j * gapPenalty;
        }
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                int diag = dp[i - 1][j - 1] + (Character.toUpperCase(a.charAt(i - 1)) == Character.toUpperCase(b.charAt(j - 1)) ? matchScore : mismatchScore);
                int up = dp[i - 1][j] + gapPenalty;
                int left = dp[i][j - 1] + gapPenalty;
                int val = max3(diag, up, left);
                if (local && val < 0) val = 0;
                dp[i][j] = val;
                if (local && val >= bestScore) {
                    bestScore = val;
                    bestI = i;
                    bestJ = j;
                }
            }
        }
        if (!local) {
            bestScore = dp[m][n];
            bestI = m;
            bestJ = n;
        }

        // Traceback
        StringBuilder alA = new StringBuilder();
        StringBuilder alB = new StringBuilder();
        StringBuilder mid = new StringBuilder();
        int i = bestI, j = bestJ;
        while ((local ? (i > 0 && j > 0 && dp[i][j] > 0) : (i > 0 || j > 0))) {
            if (i > 0 && j > 0) {
                int diagScore = dp[i - 1][j - 1] + (Character.toUpperCase(a.charAt(i - 1)) == Character.toUpperCase(b.charAt(j - 1)) ? matchScore : mismatchScore);
                if (dp[i][j] == diagScore) {
                    alA.append(a.charAt(i - 1));
                    alB.append(b.charAt(j - 1));
                    mid.append(Character.toUpperCase(a.charAt(i - 1)) == Character.toUpperCase(b.charAt(j - 1)) ? '|' : '.');
                    i--; j--;
                    continue;
                }
            }
            if (i > 0 && dp[i][j] == dp[i - 1][j] + gapPenalty) {
                alA.append(a.charAt(i - 1));
                alB.append('-');
                mid.append(' ');
                i--;
            } else {
                alA.append('-');
                alB.append(b.charAt(j - 1));
                mid.append(' ');
                j--;
            }
        }

        return "{\"mode\":" + JsonWriter.escape(local ? "Smith-Waterman (Local)" : "Needleman-Wunsch (Global)")
                + ",\"seqA\":" + JsonWriter.escape(a)
                + ",\"seqB\":" + JsonWriter.escape(b)
                + ",\"score\":" + bestScore
                + ",\"alignedA\":" + JsonWriter.escape(alA.reverse().toString())
                + ",\"matchLine\":" + JsonWriter.escape(mid.reverse().toString())
                + ",\"alignedB\":" + JsonWriter.escape(alB.reverse().toString())
                + ",\"dpTable\":" + JsonWriter.intMatrix(dp) + "}";
    }

    // ---- Interval DP: Matrix Chain Multiplication ----

    public static String matrixChainJson(int[] dims) {
        int n = dims.length - 1;
        if (n < 1) return "{\"error\":\"Need at least 2 dimensions\"}";
        int[][] dp = new int[n][n];
        int[][] split = new int[n][n];
        for (int len = 2; len <= n; len++) {
            for (int i = 0; i <= n - len; i++) {
                int j = i + len - 1;
                dp[i][j] = Integer.MAX_VALUE;
                for (int k = i; k < j; k++) {
                    int cost = dp[i][k] + dp[k + 1][j] + dims[i] * dims[k + 1] * dims[j + 1];
                    if (cost < dp[i][j]) {
                        dp[i][j] = cost;
                        split[i][j] = k;
                    }
                }
            }
        }
        String parens = buildParens(split, 0, n - 1);
        return "{\"dimensions\":" + JsonWriter.intArray(dims)
                + ",\"matrixCount\":" + n
                + ",\"minMultiplications\":" + dp[0][n - 1]
                + ",\"optimalOrder\":" + JsonWriter.escape(parens)
                + ",\"costTable\":" + JsonWriter.intMatrix(dp) + "}";
    }

    private static String buildParens(int[][] split, int i, int j) {
        if (i == j) return "M" + (i + 1);
        return "(" + buildParens(split, i, split[i][j]) + " × " + buildParens(split, split[i][j] + 1, j) + ")";
    }

    // ---- Interval DP: Optimal Binary Search Tree ----

    public static String optimalBSTJson(String[] keys, int[] freq) {
        int n = keys.length;
        int[][] dp = new int[n][n];
        int[] prefix = new int[n + 1];
        for (int i = 0; i < n; i++) prefix[i + 1] = prefix[i] + freq[i];
        int[][] root = new int[n][n];

        for (int i = 0; i < n; i++) {
            dp[i][i] = freq[i];
            root[i][i] = i;
        }
        for (int len = 2; len <= n; len++) {
            for (int i = 0; i <= n - len; i++) {
                int j = i + len - 1;
                int sum = prefix[j + 1] - prefix[i];
                dp[i][j] = Integer.MAX_VALUE;
                for (int r = i; r <= j; r++) {
                    int cost = (r > i ? dp[i][r - 1] : 0) + (r < j ? dp[r + 1][j] : 0) + sum;
                    if (cost < dp[i][j]) {
                        dp[i][j] = cost;
                        root[i][j] = r;
                    }
                }
            }
        }
        return "{\"keys\":" + JsonWriter.stringArray(keys)
                + ",\"frequencies\":" + JsonWriter.intArray(freq)
                + ",\"optimalCost\":" + dp[0][n - 1]
                + ",\"rootKey\":" + JsonWriter.escape(keys[root[0][n - 1]])
                + ",\"costTable\":" + JsonWriter.intMatrix(dp) + "}";
    }

    // ---- Bitmask DP: Travelling Salesman Problem (Route Optimization) ----

    public static String bitmaskTspJson(String[] locations, int[][] dist) {
        int n = locations.length;
        int full = 1 << n;
        int INF = 1_000_000_000;
        int[][] dp = new int[full][n];
        int[][] parent = new int[full][n];
        for (int m = 0; m < full; m++) {
            for (int i = 0; i < n; i++) {
                dp[m][i] = INF;
                parent[m][i] = -1;
            }
        }
        dp[1][0] = 0;
        for (int mask = 1; mask < full; mask++) {
            for (int u = 0; u < n; u++) {
                if ((mask & (1 << u)) == 0 || dp[mask][u] >= INF) continue;
                for (int v = 0; v < n; v++) {
                    if ((mask & (1 << v)) != 0) continue;
                    int nextMask = mask | (1 << v);
                    int cand = dp[mask][u] + dist[u][v];
                    if (cand < dp[nextMask][v]) {
                        dp[nextMask][v] = cand;
                        parent[nextMask][v] = u;
                    }
                }
            }
        }
        int bestCost = INF, last = 0;
        for (int u = 1; u < n; u++) {
            int c = dp[full - 1][u] + dist[u][0];
            if (c < bestCost) {
                bestCost = c;
                last = u;
            }
        }
        IntArray routeIdx = new IntArray();
        int mask = full - 1, cur = last;
        while (cur != -1) {
            routeIdx.add(cur);
            int prev = parent[mask][cur];
            mask ^= (1 << cur);
            cur = prev;
        }
        routeIdx.reverse();
        routeIdx.add(0); // return to start
        String[] routeNames = new String[routeIdx.size()];
        for (int i = 0; i < routeIdx.size(); i++) routeNames[i] = locations[routeIdx.get(i)];

        boolean hasHamPath = bestCost < INF;
        return "{\"locations\":" + JsonWriter.stringArray(locations)
                + ",\"distanceMatrix\":" + JsonWriter.intMatrix(dist)
                + ",\"optimalTourCost\":" + bestCost
                + ",\"routeIndices\":" + JsonWriter.intArray(routeIdx.toArray())
                + ",\"routeNames\":" + JsonWriter.stringArray(routeNames)
                + ",\"hamiltonianPathExists\":" + hasHamPath
                + ",\"statesExplored\":" + (full * n) + "}";
    }

    // ---- Tree DP: Diameter + Rerooting Sum of Distances ----

    public static String treeDpJson(int n, int[][] edges, int[] weights) {
        int[] head = new int[n];
        for (int i = 0; i < n; i++) head[i] = -1;
        int[] to = new int[edges.length * 2];
        int[] nxt = new int[edges.length * 2];
        int ec = 0;
        for (int[] e : edges) {
            to[ec] = e[1]; nxt[ec] = head[e[0]]; head[e[0]] = ec++;
            to[ec] = e[0]; nxt[ec] = head[e[1]]; head[e[1]] = ec++;
        }

        int[] subSize = new int[n];
        int[] subDist = new int[n];
        int[] allDist = new int[n];
        int[] diameter = new int[]{0};
        int[] depth = new int[n];

        // Post-order DFS
        treeDfs1(0, -1, head, to, nxt, subSize, subDist, depth, diameter);
        allDist[0] = subDist[0];
        treeReroot(0, -1, n, head, to, nxt, subSize, allDist);

        // Find centroid (min sum of distances)
        int bestCenter = 0;
        for (int i = 1; i < n; i++) {
            if (allDist[i] < allDist[bestCenter]) bestCenter = i;
        }

        // Maximum weight independent set on tree (DP on tree)
        int[] take = new int[n];
        int[] skip = new int[n];
        treeIndSet(0, -1, head, to, nxt, weights, take, skip);

        return "{\"nodeCount\":" + n
                + ",\"weights\":" + JsonWriter.intArray(weights)
                + ",\"diameter\":" + diameter[0]
                + ",\"rerootDistanceSum\":" + JsonWriter.intArray(allDist)
                + ",\"centroidNode\":" + bestCenter
                + ",\"maxWeightSubsetSum\":" + Math.max(take[0], skip[0]) + "}";
    }

    private static int treeDfs1(int u, int p, int[] head, int[] to, int[] nxt,
                                int[] subSize, int[] subDist, int[] depth, int[] diameter) {
        subSize[u] = 1;
        subDist[u] = 0;
        int best1 = 0, best2 = 0;
        for (int e = head[u]; e != -1; e = nxt[e]) {
            int v = to[e];
            if (v == p) continue;
            int childDepth = 1 + treeDfs1(v, u, head, to, nxt, subSize, subDist, depth, diameter);
            subSize[u] += subSize[v];
            subDist[u] += subDist[v] + subSize[v];
            if (childDepth > best1) {
                best2 = best1;
                best1 = childDepth;
            } else if (childDepth > best2) {
                best2 = childDepth;
            }
        }
        if (best1 + best2 > diameter[0]) diameter[0] = best1 + best2;
        depth[u] = best1;
        return best1;
    }

    private static void treeReroot(int u, int p, int n, int[] head, int[] to, int[] nxt,
                                   int[] subSize, int[] allDist) {
        for (int e = head[u]; e != -1; e = nxt[e]) {
            int v = to[e];
            if (v == p) continue;
            allDist[v] = allDist[u] - subSize[v] + (n - subSize[v]);
            treeReroot(v, u, n, head, to, nxt, subSize, allDist);
        }
    }

    private static void treeIndSet(int u, int p, int[] head, int[] to, int[] nxt,
                                   int[] w, int[] take, int[] skip) {
        take[u] = w[u];
        skip[u] = 0;
        for (int e = head[u]; e != -1; e = nxt[e]) {
            int v = to[e];
            if (v == p) continue;
            treeIndSet(v, u, head, to, nxt, w, take, skip);
            take[u] += skip[v];
            skip[u] += Math.max(take[v], skip[v]);
        }
    }

    // ---- SOS DP (Sum Over Subsets) ----

    public static String sosDpJson(int bits, int[] values) {
        int size = 1 << bits;
        int[] f = new int[size];
        for (int i = 0; i < size && i < values.length; i++) f[i] = values[i];
        int[] inputCopy = new int[size];
        System.arraycopy(f, 0, inputCopy, 0, size);

        for (int b = 0; b < bits; b++) {
            for (int mask = 0; mask < size; mask++) {
                if ((mask & (1 << b)) != 0) {
                    f[mask] += f[mask ^ (1 << b)];
                }
            }
        }
        return "{\"bits\":" + bits
                + ",\"complexity\":\"O(n * 2^n)\""
                + ",\"input\":" + JsonWriter.intArray(inputCopy)
                + ",\"subsetSums\":" + JsonWriter.intArray(f) + "}";
    }

    private static int min3(int a, int b, int c) {
        return Math.min(a, Math.min(b, c));
    }

    private static int max3(int a, int b, int c) {
        return Math.max(a, Math.max(b, c));
    }
}
