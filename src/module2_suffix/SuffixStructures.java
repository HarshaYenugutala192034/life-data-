package module2_suffix;

import util.DynamicArray;
import util.IntArray;
import util.JsonWriter;
import util.StringIntMap;

/**
 * Module 2: Suffix Structures — ZERO java.util.* dependency.
 * Implements Suffix Array O(n log^2 n), Kasai LCP array O(n),
 * Repeated Phrase Detection, Suffix Automaton (SAM) with LCS,
 * Document Similarity, and conceptual SA-IS & Suffix Tree previews.
 */
public class SuffixStructures {

    /**
     * Builds suffix array via prefix doubling in O(n log^2 n) using hand-built merge sort.
     */
    public static int[] buildSuffixArray(String s) {
        int n = s.length();
        if (n == 0) return new int[0];
        int[] sa = new int[n];
        int[] rank = new int[n];
        int[] tmp = new int[n];
        int[] buf = new int[n];

        for (int i = 0; i < n; i++) {
            sa[i] = i;
            rank[i] = s.charAt(i);
        }

        for (int k = 1; k < n; k <<= 1) {
            final int gap = k;
            mergeSortSA(sa, buf, 0, n - 1, rank, gap, n);

            tmp[sa[0]] = 0;
            for (int i = 1; i < n; i++) {
                int diff = compareSuffix(sa[i - 1], sa[i], rank, gap, n) != 0 ? 1 : 0;
                tmp[sa[i]] = tmp[sa[i - 1]] + diff;
            }
            System.arraycopy(tmp, 0, rank, 0, n);
            if (rank[sa[n - 1]] == n - 1) break;
        }
        return sa;
    }

    private static int compareSuffix(int a, int b, int[] rank, int gap, int n) {
        if (rank[a] != rank[b]) return rank[a] < rank[b] ? -1 : 1;
        int ra = a + gap < n ? rank[a + gap] : -1;
        int rb = b + gap < n ? rank[b + gap] : -1;
        if (ra == rb) return 0;
        return ra < rb ? -1 : 1;
    }

    private static void mergeSortSA(int[] sa, int[] buf, int lo, int hi, int[] rank, int gap, int n) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSortSA(sa, buf, lo, mid, rank, gap, n);
        mergeSortSA(sa, buf, mid + 1, hi, rank, gap, n);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) {
            if (compareSuffix(sa[i], sa[j], rank, gap, n) <= 0) buf[k++] = sa[i++];
            else buf[k++] = sa[j++];
        }
        while (i <= mid) buf[k++] = sa[i++];
        while (j <= hi) buf[k++] = sa[j++];
        System.arraycopy(buf, lo, sa, lo, hi - lo + 1);
    }

    /**
     * Kasai's Algorithm: constructs LCP array in O(n) time given suffix array.
     */
    public static int[] buildLCP(String s, int[] sa) {
        int n = s.length();
        int[] lcp = new int[n];
        if (n == 0) return lcp;
        int[] invSA = new int[n];
        for (int i = 0; i < n; i++) invSA[sa[i]] = i;

        int k = 0;
        for (int i = 0; i < n; i++) {
            int pos = invSA[i];
            if (pos == 0) {
                k = 0;
                continue;
            }
            int j = sa[pos - 1];
            while (i + k < n && j + k < n && s.charAt(i + k) == s.charAt(j + k)) {
                k++;
            }
            lcp[pos] = k;
            if (k > 0) k--;
        }
        return lcp;
    }

    /**
     * Binary search for pattern using the suffix array in O(m log n).
     */
    public static int[] searchWithSuffixArray(String text, int[] sa, String pattern) {
        if (pattern.isEmpty() || sa.length == 0) return new int[0];
        int n = sa.length, m = pattern.length();
        int lo = 0, hi = n;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (compareText(text, sa[mid], pattern, m) < 0) lo = mid + 1;
            else hi = mid;
        }
        int start = lo;
        lo = start;
        hi = n;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (compareTextPrefix(text, sa[mid], pattern, m) <= 0) lo = mid + 1;
            else hi = mid;
        }
        int end = lo;
        IntArray out = new IntArray();
        for (int i = start; i < end; i++) out.add(sa[i]);
        // Sort matched indices for clean display
        int[] arr = out.toArray();
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i], j = i - 1;
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
        return arr;
    }

    private static int compareText(String text, int start, String pat, int m) {
        int n = text.length();
        for (int i = 0; i < m; i++) {
            if (start + i >= n) return -1;
            char a = text.charAt(start + i);
            char b = pat.charAt(i);
            if (a != b) return a < b ? -1 : 1;
        }
        return 0;
    }

    private static int compareTextPrefix(String text, int start, String pat, int m) {
        return compareText(text, start, pat, m);
    }

    public static class RepeatedPhrase {
        public final String phrase;
        public final int count;
        public final int length;

        public RepeatedPhrase(String phrase, int count) {
            this.phrase = phrase;
            this.count = count;
            this.length = phrase.length();
        }

        public String toJson() {
            return "{\"phrase\":" + JsonWriter.escape(phrase)
                    + ",\"count\":" + count
                    + ",\"length\":" + length + "}";
        }
    }

    public static RepeatedPhrase[] findRepeatedPhrases(String text, int minLen, int maxResults) {
        String lower = text.toLowerCase();
        int[] sa = buildSuffixArray(lower);
        int[] lcp = buildLCP(lower, sa);

        StringIntMap counts = new StringIntMap();
        for (int i = 1; i < lcp.length; i++) {
            int len = lcp[i];
            if (len >= minLen) {
                // Trim to reasonable display length for readability
                int capped = Math.min(len, 40);
                String sub = lower.substring(sa[i], sa[i] + capped).trim();
                if (sub.length() >= minLen && hasLetter(sub)) {
                    counts.put(sub, counts.getOrDefault(sub, 0) + 1);
                }
            }
        }

        util.StringList keys = counts.keys();
        DynamicArray<RepeatedPhrase> list = new DynamicArray<>();
        for (int i = 0; i < keys.size(); i++) {
            String k = keys.get(i);
            // LCP pair count + 1 approximates total occurrences
            list.add(new RepeatedPhrase(k, counts.getOrDefault(k, 0) + 1));
        }

        // Filter substrings dominated by longer duplicates and sort by (length * count)
        RepeatedPhrase[] all = new RepeatedPhrase[list.size()];
        for (int i = 0; i < all.length; i++) all[i] = list.get(i);
        for (int i = 1; i < all.length; i++) {
            RepeatedPhrase key = all[i];
            int scoreKey = key.length * 2 + key.count * 5;
            int j = i - 1;
            while (j >= 0) {
                int scoreJ = all[j].length * 2 + all[j].count * 5;
                if (scoreJ < scoreKey) {
                    all[j + 1] = all[j];
                    j--;
                } else break;
            }
            all[j + 1] = key;
        }

        DynamicArray<RepeatedPhrase> filtered = new DynamicArray<>();
        for (int i = 0; i < all.length && filtered.size() < maxResults; i++) {
            RepeatedPhrase cand = all[i];
            boolean covered = false;
            for (int j = 0; j < filtered.size(); j++) {
                if (filtered.get(j).phrase.contains(cand.phrase)) {
                    covered = true;
                    break;
                }
            }
            if (!covered) filtered.add(cand);
        }

        RepeatedPhrase[] result = new RepeatedPhrase[filtered.size()];
        for (int i = 0; i < result.length; i++) result[i] = filtered.get(i);
        return result;
    }

    private static boolean hasLetter(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) return true;
        }
        return false;
    }

    // ---- Suffix Automaton (SAM) ----

    public static class SuffixAutomaton {
        private static final int ALPHA = 128;
        private int[] len;
        private int[] link;
        private int[][] next;
        private int size;
        private int last;

        public SuffixAutomaton(String s) {
            int maxStates = Math.max(4, 2 * s.length() + 2);
            len = new int[maxStates];
            link = new int[maxStates];
            next = new int[maxStates][ALPHA];
            for (int i = 0; i < maxStates; i++) {
                for (int c = 0; c < ALPHA; c++) next[i][c] = -1;
            }
            link[0] = -1;
            len[0] = 0;
            size = 1;
            last = 0;
            for (int i = 0; i < s.length(); i++) {
                char ch = s.charAt(i);
                extend(ch < ALPHA ? ch : '?');
            }
        }

        private void extend(int c) {
            int cur = size++;
            len[cur] = len[last] + 1;
            int p = last;
            while (p != -1 && next[p][c] == -1) {
                next[p][c] = cur;
                p = link[p];
            }
            if (p == -1) {
                link[cur] = 0;
            } else {
                int q = next[p][c];
                if (len[p] + 1 == len[q]) {
                    link[cur] = q;
                } else {
                    int clone = size++;
                    len[clone] = len[p] + 1;
                    System.arraycopy(next[q], 0, next[clone], 0, ALPHA);
                    link[clone] = link[q];
                    while (p != -1 && next[p][c] == q) {
                        next[p][c] = clone;
                        p = link[p];
                    }
                    link[q] = link[cur] = clone;
                }
            }
            last = cur;
        }

        public int stateCount() {
            return size;
        }

        public long distinctSubstrings() {
            long total = 0;
            for (int i = 1; i < size; i++) {
                total += len[i] - len[link[i]];
            }
            return total;
        }

        public int transitionCount() {
            int count = 0;
            for (int i = 0; i < size; i++) {
                for (int c = 0; c < ALPHA; c++) {
                    if (next[i][c] != -1) count++;
                }
            }
            return count;
        }

        public String longestCommonSubstring(String other) {
            int v = 0, l = 0, bestLen = 0, bestPos = 0;
            for (int i = 0; i < other.length(); i++) {
                int c = other.charAt(i) < ALPHA ? other.charAt(i) : '?';
                while (v != 0 && next[v][c] == -1) {
                    v = link[v];
                    l = len[v];
                }
                if (next[v][c] != -1) {
                    v = next[v][c];
                    l++;
                }
                if (l > bestLen) {
                    bestLen = l;
                    bestPos = i;
                }
            }
            if (bestLen == 0) return "";
            return other.substring(bestPos - bestLen + 1, bestPos + 1);
        }
    }

    /**
     * Builds a preview JSON of the compressed suffix trie / tree structure for small inputs.
     */
    private static String suffixTreePreviewJson(String text) {
        String sample = text.length() > 14 ? text.substring(0, 14) : text;
        if (!sample.endsWith("$")) sample += "$";
        int[] sa = buildSuffixArray(sample);
        int[] lcp = buildLCP(sample, sa);
        StringBuilder sb = new StringBuilder();
        sb.append("{\"sample\":").append(JsonWriter.escape(sample))
          .append(",\"edges\":[");
        boolean first = true;
        int limit = Math.min(sa.length, 10);
        for (int i = 0; i < limit; i++) {
            String suffix = sample.substring(sa[i]);
            int shared = i == 0 ? 0 : lcp[i];
            String edgeLabel = shared < suffix.length() ? suffix.substring(shared) : "$";
            if (!first) sb.append(',');
            first = false;
            sb.append("{\"suffixIndex\":").append(sa[i])
              .append(",\"sharedPrefixLen\":").append(shared)
              .append(",\"edgeLabel\":").append(JsonWriter.escape(edgeLabel)).append('}');
        }
        return sb.append("]}").toString();
    }

    public static String analyzeJson(String text, String compareText, String query, int minRepeatLen) {
        long t0 = System.nanoTime();
        String lower = text.toLowerCase();
        int[] sa = buildSuffixArray(lower);
        int[] lcp = buildLCP(lower, sa);
        long buildMicros = (System.nanoTime() - t0) / 1000;

        String qLower = query == null ? "" : query.toLowerCase();
        int[] matches = qLower.isEmpty() ? new int[0] : searchWithSuffixArray(lower, sa, qLower);
        RepeatedPhrase[] repeated = findRepeatedPhrases(lower, Math.max(3, minRepeatLen), 12);

        String samInput = lower.length() > 400 ? lower.substring(0, 400) : lower;
        SuffixAutomaton sam = new SuffixAutomaton(samInput);
        String cmp = (compareText == null || compareText.isEmpty())
                ? "morning running and sunrise yoga keep heart rate steady"
                : compareText.toLowerCase();
        String lcs = sam.longestCommonSubstring(cmp);

        // Compute normalized LCS-based + trigram Jaccard similarity
        double similarity = trigramJaccard(lower, cmp);

        // Preview top suffix table entries (first 24)
        StringBuilder tableSb = new StringBuilder("[");
        int previewN = Math.min(sa.length, 24);
        for (int i = 0; i < previewN; i++) {
            if (i > 0) tableSb.append(',');
            int idx = sa[i];
            String slice = lower.substring(idx, Math.min(lower.length(), idx + 28)).replace('\n', ' ');
            tableSb.append("{\"rank\":").append(i)
                   .append(",\"saIndex\":").append(idx)
                   .append(",\"lcp\":").append(lcp[i])
                   .append(",\"suffix\":").append(JsonWriter.escape(slice)).append('}');
        }
        tableSb.append(']');

        StringBuilder repSb = new StringBuilder("[");
        for (int i = 0; i < repeated.length; i++) {
            if (i > 0) repSb.append(',');
            repSb.append(repeated[i].toJson());
        }
        repSb.append(']');

        int maxLcp = 0;
        for (int v : lcp) if (v > maxLcp) maxLcp = v;

        return "{\"textLength\":" + text.length()
                + ",\"buildMicros\":" + buildMicros
                + ",\"maxLcp\":" + maxLcp
                + ",\"query\":" + JsonWriter.escape(query)
                + ",\"queryMatches\":" + JsonWriter.intArray(matches)
                + ",\"suffixTable\":" + tableSb
                + ",\"repeatedPhrases\":" + repSb
                + ",\"sam\":{\"sampleLength\":" + samInput.length()
                + ",\"stateCount\":" + sam.stateCount()
                + ",\"transitionCount\":" + sam.transitionCount()
                + ",\"distinctSubstrings\":" + sam.distinctSubstrings()
                + ",\"longestCommonSubstring\":" + JsonWriter.escape(lcs)
                + ",\"similarityPercent\":" + JsonWriter.round(similarity * 100.0) + "}"
                + ",\"suffixTreePreview\":" + suffixTreePreviewJson(lower)
                + ",\"saisNote\":\"SA-IS achieves O(n) worst-case via induced sorting of LMS substrings; this engine builds SA in O(n log^2 n) with custom prefix doubling + Kasai LCP in O(n).\"}";
    }

    public static double trigramJaccard(String a, String b) {
        if (a.length() < 3 || b.length() < 3) return a.equals(b) ? 1.0 : 0.0;
        StringIntMap setA = new StringIntMap();
        for (int i = 0; i <= a.length() - 3; i++) setA.put(a.substring(i, i + 3), 1);
        StringIntMap setB = new StringIntMap();
        for (int i = 0; i <= b.length() - 3; i++) setB.put(b.substring(i, i + 3), 1);

        util.StringList keysA = setA.keys();
        int inter = 0;
        for (int i = 0; i < keysA.size(); i++) {
            if (setB.containsKey(keysA.get(i))) inter++;
        }
        int union = setA.size() + setB.size() - inter;
        return union == 0 ? 0.0 : (double) inter / union;
    }
}
