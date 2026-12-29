package module1_string;

import util.DynamicArray;
import util.IntArray;
import util.IntQueue;
import util.JsonWriter;

/**
 * Module 1: String Algorithms — ZERO java.util.* dependency.
 * Implements Naive, KMP (with LPS table), Z-Function, Rabin-Karp (double rolling hash),
 * and Aho-Corasick (multi-pattern trie with failure links).
 */
public class StringAlgorithms {

    public static class SearchResult {
        public final String algorithm;
        public final String complexity;
        public final String pattern;
        public final int[] positions;
        public final long comparisons;
        public final long runtimeNanos;
        public final int[] auxArray; // LPS for KMP, Z-values for Z-function
        public final String auxLabel;
        public final int hashCollisions;

        public SearchResult(String algorithm, String complexity, String pattern, int[] positions,
                            long comparisons, long runtimeNanos, int[] auxArray, String auxLabel,
                            int hashCollisions) {
            this.algorithm = algorithm;
            this.complexity = complexity;
            this.pattern = pattern;
            this.positions = positions;
            this.comparisons = comparisons;
            this.runtimeNanos = runtimeNanos;
            this.auxArray = auxArray;
            this.auxLabel = auxLabel;
            this.hashCollisions = hashCollisions;
        }

        public String toJson() {
            return "{\"algorithm\":" + JsonWriter.escape(algorithm)
                    + ",\"complexity\":" + JsonWriter.escape(complexity)
                    + ",\"pattern\":" + JsonWriter.escape(pattern)
                    + ",\"matchCount\":" + positions.length
                    + ",\"positions\":" + JsonWriter.intArray(positions)
                    + ",\"comparisons\":" + comparisons
                    + ",\"runtimeMicros\":" + JsonWriter.round(runtimeNanos / 1000.0)
                    + ",\"auxLabel\":" + JsonWriter.escape(auxLabel)
                    + ",\"auxArray\":" + JsonWriter.intArray(auxArray)
                    + ",\"hashCollisions\":" + hashCollisions + "}";
        }
    }

    public static SearchResult naiveSearch(String text, String pattern, boolean caseInsensitive) {
        long start = System.nanoTime();
        String t = caseInsensitive ? text.toLowerCase() : text;
        String p = caseInsensitive ? pattern.toLowerCase() : pattern;
        IntArray matches = new IntArray();
        long comps = 0;

        int n = t.length(), m = p.length();
        if (m > 0 && m <= n) {
            for (int i = 0; i <= n - m; i++) {
                int j = 0;
                while (j < m) {
                    comps++;
                    if (t.charAt(i + j) != p.charAt(j)) break;
                    j++;
                }
                if (j == m) matches.add(i);
            }
        }
        return new SearchResult("Naive", "O(n * m)", pattern, matches.toArray(),
                comps, System.nanoTime() - start, new int[0], "None", 0);
    }

    public static int[] computeLPS(String pattern) {
        int m = pattern.length();
        int[] lps = new int[m];
        int len = 0;
        int i = 1;
        while (i < m) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else if (len != 0) {
                len = lps[len - 1];
            } else {
                lps[i] = 0;
                i++;
            }
        }
        return lps;
    }

    public static SearchResult kmpSearch(String text, String pattern, boolean caseInsensitive) {
        long start = System.nanoTime();
        String t = caseInsensitive ? text.toLowerCase() : text;
        String p = caseInsensitive ? pattern.toLowerCase() : pattern;
        IntArray matches = new IntArray();
        long comps = 0;
        int[] lps = p.length() == 0 ? new int[0] : computeLPS(p);

        int n = t.length(), m = p.length();
        if (m > 0 && m <= n) {
            int i = 0, j = 0;
            while (i < n) {
                comps++;
                if (t.charAt(i) == p.charAt(j)) {
                    i++;
                    j++;
                    if (j == m) {
                        matches.add(i - j);
                        j = lps[j - 1];
                    }
                } else if (j != 0) {
                    j = lps[j - 1];
                } else {
                    i++;
                }
            }
        }
        return new SearchResult("KMP", "O(n + m)", pattern, matches.toArray(),
                comps, System.nanoTime() - start, lps, "LPS (Failure Function)", 0);
    }

    public static int[] computeZArray(String s) {
        int n = s.length();
        int[] z = new int[n];
        int l = 0, r = 0;
        for (int i = 1; i < n; i++) {
            if (i < r) {
                int k = i - l;
                z[i] = Math.min(r - i, z[k]);
            }
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) {
                z[i]++;
            }
            if (i + z[i] > r) {
                l = i;
                r = i + z[i];
            }
        }
        return z;
    }

    public static SearchResult zFunctionSearch(String text, String pattern, boolean caseInsensitive) {
        long start = System.nanoTime();
        String t = caseInsensitive ? text.toLowerCase() : text;
        String p = caseInsensitive ? pattern.toLowerCase() : pattern;
        IntArray matches = new IntArray();
        long comps = 0;
        int[] previewZ = new int[0];

        int m = p.length();
        if (m > 0 && m <= t.length()) {
            char sentinel = '\u0001';
            String combined = p + sentinel + t;
            int n = combined.length();
            int[] z = new int[n];
            int l = 0, r = 0;
            for (int i = 1; i < n; i++) {
                if (i < r) {
                    z[i] = Math.min(r - i, z[i - l]);
                }
                while (i + z[i] < n) {
                    comps++;
                    if (combined.charAt(z[i]) == combined.charAt(i + z[i])) {
                        z[i]++;
                    } else {
                        break;
                    }
                }
                if (i + z[i] > r) {
                    l = i;
                    r = i + z[i];
                }
                if (i > m && z[i] == m) {
                    matches.add(i - m - 1);
                }
            }
            int limit = Math.min(n, Math.max(m + 24, 32));
            previewZ = new int[limit];
            System.arraycopy(z, 0, previewZ, 0, limit);
        }
        return new SearchResult("Z-Function", "O(n + m)", pattern, matches.toArray(),
                comps, System.nanoTime() - start, previewZ, "Z-Array (Pattern + Sentinel + Text prefix)", 0);
    }

    public static SearchResult rabinKarpSearch(String text, String pattern, boolean caseInsensitive) {
        long start = System.nanoTime();
        String t = caseInsensitive ? text.toLowerCase() : text;
        String p = caseInsensitive ? pattern.toLowerCase() : pattern;
        IntArray matches = new IntArray();
        long comps = 0;
        int collisions = 0;

        int n = t.length(), m = p.length();
        if (m > 0 && m <= n) {
            final long MOD1 = 1_000_000_007L;
            final long MOD2 = 1_000_000_009L;
            final long BASE = 257L;

            long pow1 = 1, pow2 = 1;
            for (int i = 0; i < m - 1; i++) {
                pow1 = (pow1 * BASE) % MOD1;
                pow2 = (pow2 * BASE) % MOD2;
            }

            long pHash1 = 0, pHash2 = 0;
            long tHash1 = 0, tHash2 = 0;
            for (int i = 0; i < m; i++) {
                int pc = p.charAt(i) + 1;
                int tc = t.charAt(i) + 1;
                pHash1 = (pHash1 * BASE + pc) % MOD1;
                pHash2 = (pHash2 * BASE + pc) % MOD2;
                tHash1 = (tHash1 * BASE + tc) % MOD1;
                tHash2 = (tHash2 * BASE + tc) % MOD2;
            }

            for (int i = 0; i <= n - m; i++) {
                comps++;
                if (pHash1 == tHash1 && pHash2 == tHash2) {
                    boolean exact = true;
                    for (int j = 0; j < m; j++) {
                        comps++;
                        if (t.charAt(i + j) != p.charAt(j)) {
                            exact = false;
                            break;
                        }
                    }
                    if (exact) matches.add(i);
                    else collisions++;
                }
                if (i < n - m) {
                    int outC = t.charAt(i) + 1;
                    int inC = t.charAt(i + m) + 1;
                    tHash1 = ((tHash1 - outC * pow1) % MOD1 + MOD1) % MOD1;
                    tHash1 = (tHash1 * BASE + inC) % MOD1;
                    tHash2 = ((tHash2 - outC * pow2) % MOD2 + MOD2) % MOD2;
                    tHash2 = (tHash2 * BASE + inC) % MOD2;
                }
            }
            int[] hashInfo = new int[]{
                (int) (pHash1 % 100000), (int) (pHash2 % 100000), m
            };
            return new SearchResult("Rabin-Karp (Double Hash)", "O(n + m) avg", pattern,
                    matches.toArray(), comps, System.nanoTime() - start, hashInfo,
                    "Double Hash Mod 10^5 [h1, h2, len]", collisions);
        }
        return new SearchResult("Rabin-Karp (Double Hash)", "O(n + m) avg", pattern,
                matches.toArray(), comps, System.nanoTime() - start, new int[0], "Hash", 0);
    }

    // ---- Aho-Corasick Multi-Pattern Matching ----

    private static class ACNode {
        final int[] next = new int[128];
        int fail;
        final IntArray output = new IntArray();
        final char ch;
        final int depth;

        ACNode(char ch, int depth) {
            this.ch = ch;
            this.depth = depth;
            for (int i = 0; i < 128; i++) next[i] = -1;
            this.fail = 0;
        }
    }

    public static class ACResult {
        public final String[] patterns;
        public final int[][] positionsPerPattern;
        public final int nodeCount;
        public final int totalMatches;
        public final long runtimeNanos;
        public final int[] failLinksSample;
        public final String[] nodeLabelsSample;

        public ACResult(String[] patterns, int[][] positionsPerPattern, int nodeCount,
                        int totalMatches, long runtimeNanos, int[] failLinksSample,
                        String[] nodeLabelsSample) {
            this.patterns = patterns;
            this.positionsPerPattern = positionsPerPattern;
            this.nodeCount = nodeCount;
            this.totalMatches = totalMatches;
            this.runtimeNanos = runtimeNanos;
            this.failLinksSample = failLinksSample;
            this.nodeLabelsSample = nodeLabelsSample;
        }

        public String toJson() {
            StringBuilder sb = new StringBuilder();
            sb.append("{\"algorithm\":\"Aho-Corasick\",\"complexity\":\"O(n + sum(m) + matches)\"")
              .append(",\"nodeCount\":").append(nodeCount)
              .append(",\"totalMatches\":").append(totalMatches)
              .append(",\"runtimeMicros\":").append(JsonWriter.round(runtimeNanos / 1000.0))
              .append(",\"matches\":[");
            for (int i = 0; i < patterns.length; i++) {
                if (i > 0) sb.append(',');
                sb.append("{\"pattern\":").append(JsonWriter.escape(patterns[i]))
                  .append(",\"count\":").append(positionsPerPattern[i].length)
                  .append(",\"positions\":").append(JsonWriter.intArray(positionsPerPattern[i]))
                  .append('}');
            }
            sb.append("],\"failLinksSample\":").append(JsonWriter.intArray(failLinksSample))
              .append(",\"nodeLabelsSample\":").append(JsonWriter.stringArray(nodeLabelsSample))
              .append('}');
            return sb.toString();
        }
    }

    public static ACResult ahoCorasickSearch(String text, String[] patterns, boolean caseInsensitive) {
        long start = System.nanoTime();
        DynamicArray<ACNode> trie = new DynamicArray<>();
        trie.add(new ACNode('\0', 0));

        String[] cleanPatterns = new String[patterns.length];
        IntArray[] hits = new IntArray[patterns.length];
        for (int pIdx = 0; pIdx < patterns.length; pIdx++) {
            String raw = patterns[pIdx] == null ? "" : patterns[pIdx].trim();
            cleanPatterns[pIdx] = raw;
            hits[pIdx] = new IntArray();
            if (raw.isEmpty()) continue;
            String p = caseInsensitive ? raw.toLowerCase() : raw;
            int node = 0;
            for (int i = 0; i < p.length(); i++) {
                int c = p.charAt(i);
                if (c >= 128) c = '?';
                if (trie.get(node).next[c] == -1) {
                    trie.get(node).next[c] = trie.size();
                    trie.add(new ACNode((char) c, trie.get(node).depth + 1));
                }
                node = trie.get(node).next[c];
            }
            trie.get(node).output.add(pIdx);
        }

        // BFS to build failure links
        IntQueue q = new IntQueue();
        ACNode root = trie.get(0);
        for (int c = 0; c < 128; c++) {
            int nxt = root.next[c];
            if (nxt != -1) {
                trie.get(nxt).fail = 0;
                q.enqueue(nxt);
            } else {
                root.next[c] = 0;
            }
        }
        while (!q.isEmpty()) {
            int u = q.dequeue();
            ACNode un = trie.get(u);
            for (int c = 0; c < 128; c++) {
                int v = un.next[c];
                if (v != -1) {
                    int f = trie.get(un.fail).next[c];
                    trie.get(v).fail = f;
                    IntArray fOut = trie.get(f).output;
                    for (int k = 0; k < fOut.size(); k++) {
                        trie.get(v).output.add(fOut.get(k));
                    }
                    q.enqueue(v);
                } else {
                    un.next[c] = trie.get(un.fail).next[c];
                }
            }
        }

        // Scan text in a single linear pass
        String t = caseInsensitive ? text.toLowerCase() : text;
        int state = 0;
        int totalMatches = 0;
        for (int i = 0; i < t.length(); i++) {
            int c = t.charAt(i);
            if (c >= 128) c = '?';
            state = trie.get(state).next[c];
            IntArray out = trie.get(state).output;
            for (int k = 0; k < out.size(); k++) {
                int pIdx = out.get(k);
                int pos = i - cleanPatterns[pIdx].length() + 1;
                hits[pIdx].add(pos);
                totalMatches++;
            }
        }

        int[][] positions = new int[patterns.length][];
        for (int i = 0; i < patterns.length; i++) {
            positions[i] = hits[i].toArray();
        }
        int sampleN = Math.min(trie.size(), 18);
        int[] failSample = new int[sampleN];
        String[] labelSample = new String[sampleN];
        for (int i = 0; i < sampleN; i++) {
            failSample[i] = trie.get(i).fail;
            labelSample[i] = i == 0 ? "ROOT" : String.valueOf(trie.get(i).ch) + "(d" + trie.get(i).depth + ")";
        }
        return new ACResult(cleanPatterns, positions, trie.size(), totalMatches,
                System.nanoTime() - start, failSample, labelSample);
    }

    public static String compareAllJson(String text, String pattern, boolean caseInsensitive) {
        SearchResult naive = naiveSearch(text, pattern, caseInsensitive);
        SearchResult kmp = kmpSearch(text, pattern, caseInsensitive);
        SearchResult z = zFunctionSearch(text, pattern, caseInsensitive);
        SearchResult rk = rabinKarpSearch(text, pattern, caseInsensitive);

        return "{\"textLength\":" + text.length()
                + ",\"pattern\":" + JsonWriter.escape(pattern)
                + ",\"caseInsensitive\":" + caseInsensitive
                + ",\"algorithms\":["
                + naive.toJson() + ","
                + kmp.toJson() + ","
                + z.toJson() + ","
                + rk.toJson() + "]}";
    }
}
