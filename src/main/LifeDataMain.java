package main;

import java.io.IOException;
import java.util.Scanner;
import model.PersonalDataStore;
import module1_string.StringAlgorithms;
import module2_suffix.SuffixStructures;
import module3_dp.DynamicProgramming;
import module4_flow.NetworkFlow;
import module5_np.NPCompleteness;
import module6_randomized.RandomizedParallel;
import util.DynamicArray;

/**
 * Interactive console application for LifeData (Eclipse: Run As -> Java Application).
 * Press T to run built-in self-tests across all 6 DSA modules.
 */
public class LifeDataMain {

    public static void main(String[] args) throws Exception {
        String dataDir = "data";
        PersonalDataStore store = DataLoader.loadAll(dataDir);
        Scanner sc = new Scanner(System.in);

        System.out.println("============================================================");
        System.out.println("   LifeData - Personal Analytics Platform (Java DSA-3)");
        System.out.println("   Loaded: " + store.activities.size() + " activities, "
                + store.notes.size() + " notes, " + store.sensors.size() + " sensor readings");
        System.out.println("   Engine Constraint: ZERO java.util.* inside src/util & modules");
        System.out.println("============================================================");

        while (true) {
            System.out.println("\nChoose a module:");
            System.out.println("  1. String Algorithms       (Naive, KMP, Z, Rabin-Karp, Aho-Corasick)");
            System.out.println("  2. Suffix Structures       (Suffix Array, Kasai LCP, SAM, Repeated Phrases)");
            System.out.println("  3. Dynamic Programming     (Edit Distance, Alignment, Matrix Chain, Bitmask TSP)");
            System.out.println("  4. Network Flow            (Ford-Fulkerson, Edmonds-Karp, Dinic, Min-Cut, MCMF)");
            System.out.println("  5. NP-Completeness         (3-SAT, Clique/IS/VC, 2-Approx, Knapsack)");
            System.out.println("  6. Randomized & Parallel   (QuickSort, Miller-Rabin, Reservoir, Blelloch Scan)");
            System.out.println("  T. Run Built-In Self-Tests");
            System.out.println("  S. Start Web API Server (http://localhost:8080)");
            System.out.println("  Q. Quit");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine().trim().toUpperCase();
            if ("Q".equals(choice)) {
                System.out.println("Exiting LifeData. Goodbye!");
                break;
            }
            switch (choice) {
                case "1": demoModule1(store, sc); break;
                case "2": demoModule2(store); break;
                case "3": demoModule3(store, sc); break;
                case "4": demoModule4(store); break;
                case "5": demoModule5(store); break;
                case "6": demoModule6(store); break;
                case "T": runTests(store); break;
                case "S":
                    storage.LifeDataService service = storage.LifeDataService.open(dataDir);
                    com.sun.net.httpserver.HttpServer server = LifeDataServer.startServer(service, 8080);
                    System.out.println("Server running. Press Enter to stop and return to menu...");
                    sc.nextLine();
                    server.stop(0);
                    service.close();
                    break;
                default: System.out.println("Invalid option. Try 1-6, T, S, or Q.");
            }
        }
        sc.close();
    }

    private static void demoModule1(PersonalDataStore store, Scanner sc) {
        System.out.print("Enter keyword to search (default: running): ");
        String pat = sc.nextLine().trim();
        if (pat.isEmpty()) pat = "running";
        String text = store.getCombinedNotesText();
        StringAlgorithms.SearchResult naive = StringAlgorithms.naiveSearch(text, pat, true);
        StringAlgorithms.SearchResult kmp = StringAlgorithms.kmpSearch(text, pat, true);
        StringAlgorithms.SearchResult zf = StringAlgorithms.zFunctionSearch(text, pat, true);
        StringAlgorithms.SearchResult rk = StringAlgorithms.rabinKarpSearch(text, pat, true);
        System.out.println("Keyword '" + pat + "' found " + kmp.positions.length + " times:");
        System.out.println("  Naive      -> comparisons: " + naive.comparisons);
        System.out.println("  KMP        -> comparisons: " + kmp.comparisons);
        System.out.println("  Z-Function -> comparisons: " + zf.comparisons);
        System.out.println("  Rabin-Karp -> comparisons: " + rk.comparisons + " (collisions: " + rk.hashCollisions + ")");
        StringAlgorithms.ACResult ac = StringAlgorithms.ahoCorasickSearch(
                text, new String[]{"running", "yoga", "studying", "cooking"}, true);
        System.out.println("Aho-Corasick total multi-pattern hits: " + ac.totalMatches + " (trie states: " + ac.nodeCount + ")");
    }

    private static void demoModule2(PersonalDataStore store) {
        String text = store.getCombinedNotesText();
        SuffixStructures.RepeatedPhrase[] phrases = SuffixStructures.findRepeatedPhrases(text, 6, 8);
        System.out.println("Top repeated phrases discovered using Suffix Array + Kasai LCP:");
        for (SuffixStructures.RepeatedPhrase p : phrases) {
            System.out.println("  \"" + p.phrase + "\" (count ~" + p.count + ", len=" + p.length + ")");
        }
    }

    private static void demoModule3(PersonalDataStore store, Scanner sc) {
        System.out.print("Enter sensor name to autocorrect (default: H3artRate): ");
        String raw = sc.nextLine().trim();
        if (raw.isEmpty()) raw = "H3artRate";
        String[] dict = store.getCanonicalSensorNames();
        String best = dict[0];
        int bestDist = Integer.MAX_VALUE;
        for (String cand : dict) {
            int d = DynamicProgramming.damerauLevenshtein(raw, cand);
            if (d < bestDist) { bestDist = d; best = cand; }
        }
        System.out.println("Corrected '" + raw + "' -> '" + best + "' (Damerau-Levenshtein distance: " + bestDist + ")");
    }

    private static void demoModule4(PersonalDataStore store) {
        NetworkFlow.FlowResult ff = NetworkFlow.fordFulkerson(store.pipeline);
        NetworkFlow.FlowResult ek = NetworkFlow.edmondsKarp(store.pipeline);
        NetworkFlow.FlowResult dn = NetworkFlow.dinic(store.pipeline);
        System.out.println("Pipeline Max-Flow Analysis:");
        System.out.println("  Ford-Fulkerson: flow=" + ff.maxFlow + ", steps=" + ff.augmentingSteps);
        System.out.println("  Edmonds-Karp:   flow=" + ek.maxFlow + ", steps=" + ek.augmentingSteps);
        System.out.println("  Dinic:          flow=" + dn.maxFlow + ", phases=" + dn.augmentingSteps + ", minCut=" + dn.minCutCapacity);
    }

    private static void demoModule5(PersonalDataStore store) {
        NPCompleteness.SatResult sat = NPCompleteness.solve3SAT(
                store.constraints.variables.length, store.constraints.clausesToArray());
        System.out.println("3-SAT Activity Scheduling Satisfiable: " + sat.satisfiable + " (verified: " + sat.verified + ")");
        if (sat.satisfiable) {
            for (int i = 0; i < store.constraints.variables.length; i++) {
                System.out.println("  " + store.constraints.variables[i] + " = " + sat.assignment[i]);
            }
        }
    }

    private static void demoModule6(PersonalDataStore store) {
        int[] steps = {11420, 7850, 12980, 8430, 9320, 16540, 5210, 13890, 10150, 9640};
        RandomizedParallel.SortResult sr = RandomizedParallel.randomizedQuickSort(steps, 42L);
        System.out.println("Randomized QuickSort completed: " + sr.comparisons + " comparisons, depth=" + sr.maxDepth);
        System.out.println("Parallel Reduce total steps: " + RandomizedParallel.parallelReduce(steps, 4));
        RandomizedParallel.PrimalityResult mr = RandomizedParallel.millerRabin(1000000007L, 12);
        System.out.println("Miller-Rabin(1000000007): probablyPrime=" + mr.probablyPrime);
        RandomizedParallel.PrimalityResult cm = RandomizedParallel.millerRabin(561L, 12);
        System.out.println("Miller-Rabin(561 Carmichael): probablyPrime=" + cm.probablyPrime + ", witness=" + cm.witness);
    }

    private static void runTests(PersonalDataStore store) {
        DynamicArray<SelfTestRunner.TestCaseResult> results = SelfTestRunner.runAll(store);
        int passed = 0;
        System.out.println("\n--- Built-In Self-Test Results ---");
        for (int i = 0; i < results.size(); i++) {
            SelfTestRunner.TestCaseResult r = results.get(i);
            if (r.passed) passed++;
            System.out.println("[" + (r.passed ? "PASS" : "FAIL") + "] " + r.module + " | " + r.name + " -> " + r.detail);
        }
        System.out.println("Summary: " + passed + "/" + results.size() + " tests passed.");
    }
}
