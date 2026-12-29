package main;

import model.PersonalDataStore;
import module1_string.StringAlgorithms;
import module2_suffix.SuffixStructures;
import module3_dp.DynamicProgramming;
import module4_flow.NetworkFlow;
import module5_np.NPCompleteness;
import module6_randomized.RandomizedParallel;
import util.DynamicArray;
import util.JsonWriter;

public class SelfTestRunner {

    public static class TestCaseResult {
        public final String module;
        public final String name;
        public final boolean passed;
        public final String detail;
        public final long runtimeMicros;

        public TestCaseResult(String module, String name, boolean passed, String detail, long runtimeMicros) {
            this.module = module;
            this.name = name;
            this.passed = passed;
            this.detail = detail;
            this.runtimeMicros = runtimeMicros;
        }

        public String toJson() {
            return "{\"module\":" + JsonWriter.escape(module)
                    + ",\"name\":" + JsonWriter.escape(name)
                    + ",\"passed\":" + passed
                    + ",\"detail\":" + JsonWriter.escape(detail)
                    + ",\"runtimeMicros\":" + runtimeMicros + "}";
        }
    }

    public static DynamicArray<TestCaseResult> runAll(PersonalDataStore store) {
        DynamicArray<TestCaseResult> results = new DynamicArray<>();
        // Fixed text keeps algorithm tests reproducible as personal notes change.
        String notesText = "running yoga studying cooking | running yoga studying cooking | "
                + "running yoga studying cooking | running yoga studying cooking";

        // Module 1 tests
        long t0 = System.nanoTime();
        StringAlgorithms.SearchResult naive = StringAlgorithms.naiveSearch(notesText, "running", true);
        StringAlgorithms.SearchResult kmp = StringAlgorithms.kmpSearch(notesText, "running", true);
        StringAlgorithms.SearchResult zf = StringAlgorithms.zFunctionSearch(notesText, "running", true);
        StringAlgorithms.SearchResult rk = StringAlgorithms.rabinKarpSearch(notesText, "running", true);
        boolean m1Agree = sameArray(naive.positions, kmp.positions)
                && sameArray(kmp.positions, zf.positions)
                && sameArray(zf.positions, rk.positions)
                && kmp.positions.length > 0;
        results.add(new TestCaseResult("Module 1", "Naive / KMP / Z / Rabin-Karp exact agreement",
                m1Agree, "Found " + kmp.positions.length + " occurrences of 'running' identically",
                (System.nanoTime() - t0) / 1000));

        t0 = System.nanoTime();
        StringAlgorithms.ACResult ac = StringAlgorithms.ahoCorasickSearch(
                notesText, new String[]{"running", "yoga", "studying", "cooking"}, true);
        results.add(new TestCaseResult("Module 1", "Aho-Corasick multi-pattern scan",
                ac.totalMatches >= 15, "Matched " + ac.totalMatches + " keywords in 1 linear pass",
                (System.nanoTime() - t0) / 1000));

        // Module 2 tests
        t0 = System.nanoTime();
        String sample = "banana$";
        int[] sa = SuffixStructures.buildSuffixArray(sample);
        int[] lcp = SuffixStructures.buildLCP(sample, sa);
        boolean saOk = sa.length == 7 && sa[0] == 6 && sa[1] == 5 && sa[2] == 3 && sa[3] == 1 && lcp[3] == 3;
        results.add(new TestCaseResult("Module 2", "Suffix Array + Kasai LCP on 'banana$'",
                saOk, "Max LCP = 3 ('ana'), SA verified", (System.nanoTime() - t0) / 1000));

        t0 = System.nanoTime();
        SuffixStructures.SuffixAutomaton sam = new SuffixAutomatonWrapper("ababa").sam;
        long distinct = sam.distinctSubstrings();
        String lcs = sam.longestCommonSubstring("babac");
        results.add(new TestCaseResult("Module 2", "Suffix Automaton distinct substrings & LCS",
                distinct == 9 && "baba".equals(lcs), "Distinct=9, LCS='baba'", (System.nanoTime() - t0) / 1000));

        // Module 3 tests
        t0 = System.nanoTime();
        int ed1 = DynamicProgramming.levenshtein("H3artRate", "HeartRate");
        int ed2 = DynamicProgramming.damerauLevenshtein("HaertRate", "HeartRate");
        results.add(new TestCaseResult("Module 3", "Edit distance & Damerau transposition",
                ed1 == 1 && ed2 == 1, "Levenshtein('H3artRate','HeartRate')=1, Damerau=1",
                (System.nanoTime() - t0) / 1000));

        t0 = System.nanoTime();
        String mc = DynamicProgramming.matrixChainJson(new int[]{10, 30, 5, 60});
        results.add(new TestCaseResult("Module 3", "Interval DP Matrix Chain Multiplication",
                mc.contains("4500"), "Optimal scalar multiplications = 4500",
                (System.nanoTime() - t0) / 1000));

        t0 = System.nanoTime();
        String tsp = DynamicProgramming.bitmaskTspJson(
                new String[]{"A", "B", "C", "D"},
                new int[][]{{0, 10, 15, 20}, {10, 0, 35, 25}, {15, 35, 0, 30}, {20, 25, 30, 0}});
        results.add(new TestCaseResult("Module 3", "Bitmask DP TSP tour",
                tsp.contains("\"optimalTourCost\":80"), "Optimal cycle cost = 80",
                (System.nanoTime() - t0) / 1000));

        // Module 4 tests
        t0 = System.nanoTime();
        NetworkFlow.FlowResult ff = NetworkFlow.fordFulkerson(store.pipeline);
        NetworkFlow.FlowResult ek = NetworkFlow.edmondsKarp(store.pipeline);
        NetworkFlow.FlowResult dn = NetworkFlow.dinic(store.pipeline);
        boolean flowOk = ff.maxFlow == ek.maxFlow && ek.maxFlow == dn.maxFlow && dn.maxFlow == dn.minCutCapacity;
        results.add(new TestCaseResult("Module 4", "Max-Flow / Min-Cut theorem (FF = EK = Dinic)",
                flowOk, "MaxFlow = MinCut = " + dn.maxFlow, (System.nanoTime() - t0) / 1000));

        t0 = System.nanoTime();
        String bm = NetworkFlow.bipartiteMatchingJson();
        results.add(new TestCaseResult("Module 4", "Bipartite Matching via Dinic flow",
                bm.contains("\"matchedCount\":5"), "Perfect matching of 5 activities to time slots",
                (System.nanoTime() - t0) / 1000));

        // Module 5 tests
        t0 = System.nanoTime();
        NPCompleteness.SatResult sat = NPCompleteness.solve3SAT(
                store.constraints.variables.length, store.constraints.clausesToArray());
        results.add(new TestCaseResult("Module 5", "3-SAT solver & polynomial verifier",
                sat.satisfiable && sat.verified, "Solved & verified in " + sat.nodesExplored + " nodes",
                (System.nanoTime() - t0) / 1000));

        t0 = System.nanoTime();
        boolean subOk = NPCompleteness.subsetSum(new int[]{15, 25, 30, 42, 55}, 97)
                && !NPCompleteness.subsetSum(new int[]{10, 20, 30}, 15);
        results.add(new TestCaseResult("Module 5", "Subset Sum decision check",
                subOk, "Verified true(97) and false(15)", (System.nanoTime() - t0) / 1000));

        // Module 6 tests
        t0 = System.nanoTime();
        RandomizedParallel.SortResult sr = RandomizedParallel.randomizedQuickSort(
                new int[]{42, 11, 99, 3, 55, 28, 7}, 123L);
        boolean sortedOk = true;
        for (int i = 1; i < sr.sorted.length; i++) if (sr.sorted[i] < sr.sorted[i - 1]) sortedOk = false;
        results.add(new TestCaseResult("Module 6", "Randomized QuickSort (Las Vegas)",
                sortedOk, "Sorted correctly with " + sr.comparisons + " comparisons",
                (System.nanoTime() - t0) / 1000));

        t0 = System.nanoTime();
        RandomizedParallel.PrimalityResult p1 = RandomizedParallel.millerRabin(1000000007L, 12);
        RandomizedParallel.PrimalityResult p2 = RandomizedParallel.millerRabin(561L, 12);
        results.add(new TestCaseResult("Module 6", "Miller-Rabin prime & Carmichael 561 rejection",
                p1.probablyPrime && !p2.probablyPrime,
                "1000000007=PRIME, 561(Carmichael)=COMPOSITE (witness " + p2.witness + ")",
                (System.nanoTime() - t0) / 1000));

        t0 = System.nanoTime();
        int[] arr = {10, 20, 30, 40, 50};
        long parSum = RandomizedParallel.parallelReduce(arr, 4);
        int[] scan = RandomizedParallel.blellochScan(arr);
        boolean parOk = parSum == 150 && scan[0] == 0 && scan[4] == 100;
        results.add(new TestCaseResult("Module 6", "Parallel Reduce & Blelloch Exclusive Scan",
                parOk, "Reduce=150, Scan=[0,10,30,60,100]", (System.nanoTime() - t0) / 1000));

        return results;
    }

    public static String runAllJson(PersonalDataStore store) {
        DynamicArray<TestCaseResult> results = runAll(store);
        int passed = 0;
        StringBuilder sb = new StringBuilder();
        sb.append("{\"tests\":[");
        for (int i = 0; i < results.size(); i++) {
            TestCaseResult r = results.get(i);
            if (r.passed) passed++;
            if (i > 0) sb.append(',');
            sb.append(r.toJson());
        }
        sb.append("],\"total\":").append(results.size())
          .append(",\"passed\":").append(passed)
          .append(",\"failed\":").append(results.size() - passed)
          .append(",\"allPassed\":").append(passed == results.size()).append('}');
        return sb.toString();
    }

    private static boolean sameArray(int[] a, int[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i] != b[i]) return false;
        return true;
    }

    private static class SuffixAutomatonWrapper {
        final SuffixStructures.SuffixAutomaton sam;
        SuffixAutomatonWrapper(String s) { this.sam = new SuffixStructures.SuffixAutomaton(s); }
    }
}
