package module4_flow;

import model.PipelineGraph;
import util.DynamicArray;
import util.IntArray;
import util.IntQueue;
import util.JsonWriter;

/**
 * Module 4: Network Flow — ZERO java.util.* dependency.
 * Implements Ford-Fulkerson (DFS), Edmonds-Karp (BFS), Dinic's (level graph + blocking flow),
 * Min-Cut dual partition, Bipartite Matching via max-flow, Min-Cost Max-Flow (SSP),
 * and Project Selection reduction.
 */
public class NetworkFlow {

    static class Edge {
        int to;
        int rev;
        int cap;
        int origCap;
        int cost;
        boolean forward;

        Edge(int to, int rev, int cap, int cost, boolean forward) {
            this.to = to;
            this.rev = rev;
            this.cap = cap;
            this.origCap = cap;
            this.cost = cost;
            this.forward = forward;
        }
    }

    public static class FlowResult {
        public final String algorithm;
        public final String complexity;
        public final int maxFlow;
        public final int minCutCapacity;
        public final int augmentingSteps;
        public final long runtimeNanos;
        public final boolean[] inSourceCut;
        public final int[][] edgeFlows; // [from, to, flow, cap, cost, isMinCutEdge]

        public FlowResult(String algorithm, String complexity, int maxFlow, int minCutCapacity,
                          int augmentingSteps, long runtimeNanos, boolean[] inSourceCut, int[][] edgeFlows) {
            this.algorithm = algorithm;
            this.complexity = complexity;
            this.maxFlow = maxFlow;
            this.minCutCapacity = minCutCapacity;
            this.augmentingSteps = augmentingSteps;
            this.runtimeNanos = runtimeNanos;
            this.inSourceCut = inSourceCut;
            this.edgeFlows = edgeFlows;
        }

        public String toJson() {
            StringBuilder sb = new StringBuilder();
            sb.append("{\"algorithm\":").append(JsonWriter.escape(algorithm))
              .append(",\"complexity\":").append(JsonWriter.escape(complexity))
              .append(",\"maxFlow\":").append(maxFlow)
              .append(",\"minCutCapacity\":").append(minCutCapacity)
              .append(",\"augmentingSteps\":").append(augmentingSteps)
              .append(",\"runtimeMicros\":").append(JsonWriter.round(runtimeNanos / 1000.0))
              .append(",\"sourceSideCut\":").append(JsonWriter.boolArray(inSourceCut))
              .append(",\"edges\":[");
            for (int i = 0; i < edgeFlows.length; i++) {
                if (i > 0) sb.append(',');
                int[] e = edgeFlows[i];
                sb.append("{\"from\":").append(e[0])
                  .append(",\"to\":").append(e[1])
                  .append(",\"flow\":").append(e[2])
                  .append(",\"capacity\":").append(e[3])
                  .append(",\"cost\":").append(e[4])
                  .append(",\"isMinCut\":").append(e[5] == 1).append('}');
            }
            return sb.append("]}").toString();
        }
    }

    @SuppressWarnings("unchecked")
    private static DynamicArray<Edge>[] buildGraph(PipelineGraph g) {
        DynamicArray<Edge>[] adj = new DynamicArray[g.nodeCount];
        for (int i = 0; i < g.nodeCount; i++) adj[i] = new DynamicArray<>();
        for (int i = 0; i < g.edges.size(); i++) {
            PipelineGraph.EdgeDef e = g.edges.get(i);
            Edge fwd = new Edge(e.to, adj[e.to].size(), e.capacity, e.cost, true);
            Edge bwd = new Edge(e.from, adj[e.from].size(), 0, -e.cost, false);
            adj[e.from].add(fwd);
            adj[e.to].add(bwd);
        }
        return adj;
    }

    private static boolean[] findMinCut(DynamicArray<Edge>[] adj, int source) {
        int n = adj.length;
        boolean[] vis = new boolean[n];
        IntQueue q = new IntQueue();
        vis[source] = true;
        q.enqueue(source);
        while (!q.isEmpty()) {
            int u = q.dequeue();
            for (int i = 0; i < adj[u].size(); i++) {
                Edge e = adj[u].get(i);
                if (e.cap > 0 && !vis[e.to]) {
                    vis[e.to] = true;
                    q.enqueue(e.to);
                }
            }
        }
        return vis;
    }

    private static int[][] extractEdgeFlows(DynamicArray<Edge>[] adj, boolean[] cut) {
        DynamicArray<int[]> list = new DynamicArray<>();
        for (int u = 0; u < adj.length; u++) {
            for (int i = 0; i < adj[u].size(); i++) {
                Edge e = adj[u].get(i);
                if (e.forward) {
                    int flow = e.origCap - e.cap;
                    int isCut = (cut[u] && !cut[e.to]) ? 1 : 0;
                    list.add(new int[]{u, e.to, flow, e.origCap, e.cost, isCut});
                }
            }
        }
        int[][] out = new int[list.size()][];
        for (int i = 0; i < out.length; i++) out[i] = list.get(i);
        return out;
    }

    // ---- 1. Ford-Fulkerson (DFS) ----

    public static FlowResult fordFulkerson(PipelineGraph g) {
        long start = System.nanoTime();
        DynamicArray<Edge>[] adj = buildGraph(g);
        int n = g.nodeCount, maxFlow = 0, steps = 0;
        while (true) {
            boolean[] vis = new boolean[n];
            int pushed = ffDfs(adj, g.source, g.sink, Integer.MAX_VALUE, vis);
            if (pushed == 0) break;
            maxFlow += pushed;
            steps++;
        }
        boolean[] cut = findMinCut(adj, g.source);
        int[][] ef = extractEdgeFlows(adj, cut);
        int cutCap = 0;
        for (int[] e : ef) if (e[5] == 1) cutCap += e[3];
        return new FlowResult("Ford-Fulkerson (DFS)", "O(E * maxFlow)", maxFlow, cutCap,
                steps, System.nanoTime() - start, cut, ef);
    }

    private static int ffDfs(DynamicArray<Edge>[] adj, int u, int sink, int pushed, boolean[] vis) {
        if (u == sink) return pushed;
        vis[u] = true;
        for (int i = 0; i < adj[u].size(); i++) {
            Edge e = adj[u].get(i);
            if (!vis[e.to] && e.cap > 0) {
                int f = ffDfs(adj, e.to, sink, Math.min(pushed, e.cap), vis);
                if (f > 0) {
                    e.cap -= f;
                    adj[e.to].get(e.rev).cap += f;
                    return f;
                }
            }
        }
        return 0;
    }

    // ---- 2. Edmonds-Karp (BFS) ----

    public static FlowResult edmondsKarp(PipelineGraph g) {
        long start = System.nanoTime();
        DynamicArray<Edge>[] adj = buildGraph(g);
        int n = g.nodeCount, maxFlow = 0, steps = 0;
        int[] parentNode = new int[n];
        int[] parentEdge = new int[n];

        while (true) {
            for (int i = 0; i < n; i++) parentNode[i] = -1;
            IntQueue q = new IntQueue();
            q.enqueue(g.source);
            parentNode[g.source] = g.source;
            while (!q.isEmpty() && parentNode[g.sink] == -1) {
                int u = q.dequeue();
                for (int i = 0; i < adj[u].size(); i++) {
                    Edge e = adj[u].get(i);
                    if (parentNode[e.to] == -1 && e.cap > 0) {
                        parentNode[e.to] = u;
                        parentEdge[e.to] = i;
                        q.enqueue(e.to);
                    }
                }
            }
            if (parentNode[g.sink] == -1) break;
            int pushed = Integer.MAX_VALUE;
            for (int v = g.sink; v != g.source; v = parentNode[v]) {
                int u = parentNode[v];
                pushed = Math.min(pushed, adj[u].get(parentEdge[v]).cap);
            }
            for (int v = g.sink; v != g.source; v = parentNode[v]) {
                int u = parentNode[v];
                Edge e = adj[u].get(parentEdge[v]);
                e.cap -= pushed;
                adj[v].get(e.rev).cap += pushed;
            }
            maxFlow += pushed;
            steps++;
        }
        boolean[] cut = findMinCut(adj, g.source);
        int[][] ef = extractEdgeFlows(adj, cut);
        int cutCap = 0;
        for (int[] e : ef) if (e[5] == 1) cutCap += e[3];
        return new FlowResult("Edmonds-Karp (BFS)", "O(V * E^2)", maxFlow, cutCap,
                steps, System.nanoTime() - start, cut, ef);
    }

    // ---- 3. Dinic's Algorithm (Level Graph + Blocking Flow) ----

    public static FlowResult dinic(PipelineGraph g) {
        long start = System.nanoTime();
        DynamicArray<Edge>[] adj = buildGraph(g);
        int n = g.nodeCount, maxFlow = 0, phases = 0;
        int[] level = new int[n];
        int[] ptr = new int[n];

        while (dinicBfs(adj, g.source, g.sink, level)) {
            phases++;
            for (int i = 0; i < n; i++) ptr[i] = 0;
            int pushed;
            while ((pushed = dinicDfs(adj, g.source, g.sink, Integer.MAX_VALUE, level, ptr)) > 0) {
                maxFlow += pushed;
            }
        }
        boolean[] cut = findMinCut(adj, g.source);
        int[][] ef = extractEdgeFlows(adj, cut);
        int cutCap = 0;
        for (int[] e : ef) if (e[5] == 1) cutCap += e[3];
        return new FlowResult("Dinic's Algorithm", "O(V^2 * E)", maxFlow, cutCap,
                phases, System.nanoTime() - start, cut, ef);
    }

    private static boolean dinicBfs(DynamicArray<Edge>[] adj, int s, int t, int[] level) {
        for (int i = 0; i < level.length; i++) level[i] = -1;
        IntQueue q = new IntQueue();
        level[s] = 0;
        q.enqueue(s);
        while (!q.isEmpty()) {
            int u = q.dequeue();
            for (int i = 0; i < adj[u].size(); i++) {
                Edge e = adj[u].get(i);
                if (e.cap > 0 && level[e.to] == -1) {
                    level[e.to] = level[u] + 1;
                    q.enqueue(e.to);
                }
            }
        }
        return level[t] != -1;
    }

    private static int dinicDfs(DynamicArray<Edge>[] adj, int u, int t, int pushed, int[] level, int[] ptr) {
        if (pushed == 0 || u == t) return pushed;
        for (; ptr[u] < adj[u].size(); ptr[u]++) {
            Edge e = adj[u].get(ptr[u]);
            if (level[e.to] == level[u] + 1 && e.cap > 0) {
                int tr = dinicDfs(adj, e.to, t, Math.min(pushed, e.cap), level, ptr);
                if (tr > 0) {
                    e.cap -= tr;
                    adj[e.to].get(e.rev).cap += tr;
                    return tr;
                }
            }
        }
        return 0;
    }

    // ---- 4. Min-Cost Max-Flow (Successive Shortest Augmenting Path / Bellman-Ford) ----

    public static String minCostMaxFlowJson(PipelineGraph g) {
        DynamicArray<Edge>[] adj = buildGraph(g);
        int n = g.nodeCount;
        int INF = 1_000_000_000;
        int flow = 0, cost = 0, steps = 0;
        int[] dist = new int[n];
        int[] pv = new int[n];
        int[] pe = new int[n];
        boolean[] inQ = new boolean[n];

        while (true) {
            for (int i = 0; i < n; i++) {
                dist[i] = INF;
                pv[i] = -1;
                inQ[i] = false;
            }
            IntQueue q = new IntQueue();
            dist[g.source] = 0;
            q.enqueue(g.source);
            inQ[g.source] = true;
            while (!q.isEmpty()) {
                int u = q.dequeue();
                inQ[u] = false;
                for (int i = 0; i < adj[u].size(); i++) {
                    Edge e = adj[u].get(i);
                    if (e.cap > 0 && dist[u] + e.cost < dist[e.to]) {
                        dist[e.to] = dist[u] + e.cost;
                        pv[e.to] = u;
                        pe[e.to] = i;
                        if (!inQ[e.to]) {
                            q.enqueue(e.to);
                            inQ[e.to] = true;
                        }
                    }
                }
            }
            if (dist[g.sink] >= INF) break;
            int pushed = Integer.MAX_VALUE;
            for (int v = g.sink; v != g.source; v = pv[v]) {
                pushed = Math.min(pushed, adj[pv[v]].get(pe[v]).cap);
            }
            for (int v = g.sink; v != g.source; v = pv[v]) {
                Edge e = adj[pv[v]].get(pe[v]);
                e.cap -= pushed;
                adj[v].get(e.rev).cap += pushed;
                cost += pushed * e.cost;
            }
            flow += pushed;
            steps++;
        }
        return "{\"maxFlow\":" + flow + ",\"minCost\":" + cost + ",\"augmentingPaths\":" + steps + "}";
    }

    // ---- 5. Bipartite Matching Reduction (Activities -> Time Slots) ----

    public static String bipartiteMatchingJson() {
        String[] left = {"Running", "Yoga", "Studying", "Cooking", "Cycling"};
        String[] right = {"6AM", "7AM", "9AM", "6PM", "8PM"};
        int L = left.length, R = right.length;
        int S = 0, T = L + R + 1;
        DynamicArray<PipelineGraph.EdgeDef> edges = new DynamicArray<>();
        for (int i = 0; i < L; i++) edges.add(new PipelineGraph.EdgeDef(S, 1 + i, 1, 0));
        for (int j = 0; j < R; j++) edges.add(new PipelineGraph.EdgeDef(1 + L + j, T, 1, 0));
        int[][] prefs = {
            {0, 1},       // Running: 6AM, 7AM
            {1, 3},       // Yoga: 7AM, 6PM
            {2, 4},       // Studying: 9AM, 8PM
            {3, 4},       // Cooking: 6PM, 8PM
            {0, 3}        // Cycling: 6AM, 6PM
        };
        for (int i = 0; i < L; i++) {
            for (int j : prefs[i]) edges.add(new PipelineGraph.EdgeDef(1 + i, 1 + L + j, 1, 1));
        }
        String[] labels = new String[T + 1];
        labels[S] = "S";
        labels[T] = "T";
        for (int i = 0; i < L; i++) labels[1 + i] = left[i];
        for (int j = 0; j < R; j++) labels[1 + L + j] = right[j];
        PipelineGraph pg = new PipelineGraph(T + 1, labels, S, T, edges);
        FlowResult res = dinic(pg);

        StringBuilder pairs = new StringBuilder("[");
        boolean first = true;
        for (int[] e : res.edgeFlows) {
            if (e[0] >= 1 && e[0] <= L && e[1] >= 1 + L && e[1] <= L + R && e[2] == 1) {
                if (!first) pairs.append(',');
                first = false;
                pairs.append("{\"activity\":").append(JsonWriter.escape(left[e[0] - 1]))
                     .append(",\"slot\":").append(JsonWriter.escape(right[e[1] - 1 - L])).append('}');
            }
        }
        pairs.append(']');
        return "{\"matchedCount\":" + res.maxFlow
                + ",\"totalActivities\":" + L
                + ",\"assignments\":" + pairs + "}";
    }

    // ---- 6. Project Selection Reduction (Min-Cut) ----

    public static String projectSelectionJson() {
        String[] names = {"WearableSync", "SleepDashboard", "VoiceNotes", "CustomCloud", "MLCoach"};
        int[] profit = {50, 40, 25, -35, -30};
        // Dependencies: WearableSync->CustomCloud, SleepDashboard->CustomCloud, MLCoach->WearableSync
        int[][] deps = {{0, 3}, {1, 3}, {4, 0}};
        int n = names.length, S = n, T = n + 1, INF = 10000;
        int totalPositive = 0;
        DynamicArray<PipelineGraph.EdgeDef> edges = new DynamicArray<>();
        for (int i = 0; i < n; i++) {
            if (profit[i] > 0) {
                totalPositive += profit[i];
                edges.add(new PipelineGraph.EdgeDef(S, i, profit[i], 0));
            } else {
                edges.add(new PipelineGraph.EdgeDef(i, T, -profit[i], 0));
            }
        }
        for (int[] d : deps) edges.add(new PipelineGraph.EdgeDef(d[0], d[1], INF, 0));
        PipelineGraph pg = new PipelineGraph(n + 2, new String[n + 2], S, T, edges);
        FlowResult res = dinic(pg);
        int maxProfit = totalPositive - res.maxFlow;
        IntArray selected = new IntArray();
        StringBuilder selNames = new StringBuilder("[");
        boolean first = true;
        for (int i = 0; i < n; i++) {
            if (res.inSourceCut[i]) {
                selected.add(i);
                if (!first) selNames.append(',');
                first = false;
                selNames.append(JsonWriter.escape(names[i]));
            }
        }
        selNames.append(']');
        return "{\"totalPossiblePositive\":" + totalPositive
                + ",\"minCutLoss\":" + res.maxFlow
                + ",\"maxNetProfit\":" + maxProfit
                + ",\"selectedProjects\":" + selNames + "}";
    }

    public static String compareAllJson(PipelineGraph g) {
        FlowResult ff = fordFulkerson(g);
        FlowResult ek = edmondsKarp(g);
        FlowResult dn = dinic(g);
        String mcmf = minCostMaxFlowJson(g);
        return "{\"graph\":" + g.toJson()
                + ",\"algorithms\":[" + ff.toJson() + "," + ek.toJson() + "," + dn.toJson() + "]"
                + ",\"minCostMaxFlow\":" + mcmf
                + ",\"bipartiteMatching\":" + bipartiteMatchingJson()
                + ",\"projectSelection\":" + projectSelectionJson() + "}";
    }
}
