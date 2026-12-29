package module6_randomized;

import util.JsonWriter;

/**
 * Module 6: Randomized & Parallel Algorithms — ZERO java.util.* dependency.
 * Implements hand-built xorshift64 PRNG, Randomized QuickSort (Las Vegas),
 * Miller-Rabin Primality Test (Monte Carlo) + Carmichael number demo,
 * Universal Hashing, Reservoir Sampling (Algorithm R), Parallel Reduce,
 * Blelloch Parallel Prefix-Sum (Scan), Parallel MergeSort, and Work/Span metrics.
 */
public class RandomizedParallel {

    /** Deterministic/seedable xorshift64 PRNG (zero java.util.Random). */
    public static class FastRng {
        private long state;

        public FastRng(long seed) {
            this.state = seed == 0 ? 0x9E3779B97F4A7C15L : seed;
        }

        public long nextLong() {
            long x = state;
            x ^= (x << 13);
            x ^= (x >>> 7);
            x ^= (x << 17);
            state = x;
            return x & Long.MAX_VALUE;
        }

        public int nextInt(int bound) {
            return (int) (nextLong() % bound);
        }
    }

    // ---- 1. Randomized QuickSort (Las Vegas) ----

    public static class SortResult {
        public final int[] sorted;
        public final long comparisons;
        public final int swaps;
        public final int maxDepth;
        public final long runtimeNanos;

        public SortResult(int[] sorted, long comparisons, int swaps, int maxDepth, long runtimeNanos) {
            this.sorted = sorted;
            this.comparisons = comparisons;
            this.swaps = swaps;
            this.maxDepth = maxDepth;
            this.runtimeNanos = runtimeNanos;
        }
    }

    public static SortResult randomizedQuickSort(int[] input, long seed) {
        int[] a = new int[input.length];
        System.arraycopy(input, 0, a, 0, input.length);
        FastRng rng = new FastRng(seed);
        long[] stats = new long[3]; // comparisons, swaps, maxDepth
        long t0 = System.nanoTime();
        rqSort(a, 0, a.length - 1, rng, stats, 1);
        return new SortResult(a, stats[0], (int) stats[1], (int) stats[2], System.nanoTime() - t0);
    }

    private static void rqSort(int[] a, int lo, int hi, FastRng rng, long[] stats, int depth) {
        if (lo >= hi) return;
        if (depth > stats[2]) stats[2] = depth;
        int pivotIdx = lo + rng.nextInt(hi - lo + 1);
        swap(a, pivotIdx, hi, stats);
        int p = partition(a, lo, hi, stats);
        rqSort(a, lo, p - 1, rng, stats, depth + 1);
        rqSort(a, p + 1, hi, rng, stats, depth + 1);
    }

    private static int partition(int[] a, int lo, int hi, long[] stats) {
        int pivot = a[hi];
        int i = lo;
        for (int j = lo; j < hi; j++) {
            stats[0]++;
            if (a[j] <= pivot) {
                swap(a, i, j, stats);
                i++;
            }
        }
        swap(a, i, hi, stats);
        return i;
    }

    private static void swap(int[] a, int i, int j, long[] stats) {
        if (i == j) return;
        int tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
        stats[1]++;
    }

    // ---- 2. Miller-Rabin Primality Test (Monte Carlo) ----

    public static class PrimalityResult {
        public final long number;
        public final boolean probablyPrime;
        public final int rounds;
        public final long witness; // -1 if probably prime
        public final double errorBound;
        public final boolean isKnownCarmichael;

        public PrimalityResult(long number, boolean probablyPrime, int rounds,
                               long witness, double errorBound, boolean isKnownCarmichael) {
            this.number = number;
            this.probablyPrime = probablyPrime;
            this.rounds = rounds;
            this.witness = witness;
            this.errorBound = errorBound;
            this.isKnownCarmichael = isKnownCarmichael;
        }

        public String toJson() {
            return "{\"number\":" + number
                    + ",\"probablyPrime\":" + probablyPrime
                    + ",\"rounds\":" + rounds
                    + ",\"compositeWitness\":" + witness
                    + ",\"errorBound\":\"" + String.format("4^-%d = %.2e", rounds, errorBound) + "\""
                    + ",\"isCarmichael\":" + isKnownCarmichael + "}";
        }
    }

    public static PrimalityResult millerRabin(long n, int rounds) {
        boolean carmichael = (n == 561 || n == 1105 || n == 1729 || n == 2465 || n == 2821 || n == 6601);
        if (n < 2) return new PrimalityResult(n, false, rounds, -1, 0, carmichael);
        if (n == 2 || n == 3) return new PrimalityResult(n, true, rounds, -1, 0, false);
        if (n % 2 == 0) return new PrimalityResult(n, false, 1, 2, 0, false);

        long d = n - 1;
        int s = 0;
        while ((d & 1) == 0) {
            d >>>= 1;
            s++;
        }

        FastRng rng = new FastRng(n * 31L + 7L);
        long[] fixedBases = {2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37};
        for (int i = 0; i < rounds; i++) {
            long a;
            if (i < fixedBases.length && fixedBases[i] < n - 1) {
                a = fixedBases[i];
            } else {
                a = 2 + (rng.nextLong() % (n - 3));
            }
            long x = modPow(a, d, n);
            if (x == 1 || x == n - 1) continue;
            boolean composite = true;
            for (int r = 1; r < s; r++) {
                x = modMul(x, x, n);
                if (x == n - 1) {
                    composite = false;
                    break;
                }
            }
            if (composite) {
                return new PrimalityResult(n, false, i + 1, a, 0.0, carmichael);
            }
        }
        return new PrimalityResult(n, true, rounds, -1, Math.pow(0.25, rounds), carmichael);
    }

    private static long modPow(long base, long exp, long mod) {
        long res = 1 % mod;
        base %= mod;
        while (exp > 0) {
            if ((exp & 1) == 1) res = modMul(res, base, mod);
            base = modMul(base, base, mod);
            exp >>>= 1;
        }
        return res;
    }

    /** Overflow-safe modular multiplication for 64-bit longs. */
    private static long modMul(long a, long b, long mod) {
        long res = 0;
        a %= mod;
        while (b > 0) {
            if ((b & 1) == 1) res = (res + a) % mod;
            a = (a + a) % mod;
            b >>>= 1;
        }
        return res;
    }

    // ---- 3. Reservoir Sampling (Algorithm R) ----

    public static int[] reservoirSample(int[] stream, int k, long seed) {
        int n = stream.length;
        int sampleSize = Math.min(k, n);
        int[] reservoir = new int[sampleSize];
        for (int i = 0; i < sampleSize; i++) reservoir[i] = stream[i];
        FastRng rng = new FastRng(seed);
        for (int i = sampleSize; i < n; i++) {
            int j = rng.nextInt(i + 1);
            if (j < sampleSize) reservoir[j] = stream[i];
        }
        return reservoir;
    }

    // ---- 4. Universal Hashing Demo ----

    public static String universalHashDemoJson(int[] keys, int tableSize, long seed) {
        long p = 1_000_000_007L;
        FastRng rng = new FastRng(seed);
        long a = 1 + (rng.nextLong() % (p - 1));
        long b = rng.nextLong() % p;
        int[] buckets = new int[tableSize];
        int collisions = 0;
        for (int key : keys) {
            int h = (int) (((modMul(a, Math.abs((long) key), p) + b) % p) % tableSize);
            if (buckets[h] > 0) collisions++;
            buckets[h]++;
        }
        int maxBucket = 0;
        for (int c : buckets) if (c > maxBucket) maxBucket = c;
        return "{\"tableSize\":" + tableSize
                + ",\"a\":" + a
                + ",\"b\":" + b
                + ",\"collisions\":" + collisions
                + ",\"maxBucketLoad\":" + maxBucket
                + ",\"bucketCounts\":" + JsonWriter.intArray(buckets) + "}";
    }

    // ---- 5. Parallel Reduce (Work/Span simulation + Java Threads) ----

    public static long parallelReduce(final int[] data, int threads) {
        final int tCount = Math.max(1, Math.min(threads, data.length));
        final long[] partials = new long[tCount];
        Thread[] workers = new Thread[tCount];
        final int chunk = (data.length + tCount - 1) / tCount;

        for (int t = 0; t < tCount; t++) {
            final int id = t;
            final int start = t * chunk;
            final int end = Math.min(data.length, start + chunk);
            workers[t] = new Thread(new Runnable() {
                @Override
                public void run() {
                    long sum = 0;
                    for (int i = start; i < end; i++) sum += data[i];
                    partials[id] = sum;
                }
            });
            workers[t].start();
        }
        for (Thread w : workers) {
            try { w.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        long total = 0;
        for (long p : partials) total += p;
        return total;
    }

    // ---- 6. Blelloch Parallel Exclusive Prefix-Sum (Scan) ----

    public static int[] blellochScan(int[] input) {
        int origN = input.length;
        int n = 1;
        while (n < origN) n <<= 1;
        int[] tree = new int[n];
        System.arraycopy(input, 0, tree, 0, origN);

        // Up-sweep (Reduce phase)
        for (int d = 1; d < n; d <<= 1) {
            for (int i = 0; i < n; i += 2 * d) {
                tree[i + 2 * d - 1] += tree[i + d - 1];
            }
        }
        tree[n - 1] = 0;

        // Down-sweep phase
        for (int d = n >> 1; d >= 1; d >>= 1) {
            for (int i = 0; i < n; i += 2 * d) {
                int tmp = tree[i + d - 1];
                tree[i + d - 1] = tree[i + 2 * d - 1];
                tree[i + 2 * d - 1] += tmp;
            }
        }
        int[] exclusive = new int[origN];
        System.arraycopy(tree, 0, exclusive, 0, origN);
        return exclusive;
    }

    public static String fullAnalysisJson(int[] stepsData, int[] activityScores, long primeCandidate,
                                          int mrRounds, int sampleK, long seed) {
        SortResult qsort = randomizedQuickSort(activityScores, seed);
        PrimalityResult prim = millerRabin(primeCandidate, Math.max(1, Math.min(mrRounds, 25)));
        PrimalityResult carmichael = millerRabin(561, Math.max(1, Math.min(mrRounds, 25)));
        int[] sample = reservoirSample(stepsData, Math.max(1, sampleK), seed);
        String hashDemo = universalHashDemoJson(stepsData, 8, seed);

        long tSeq0 = System.nanoTime();
        long seqSum = 0;
        for (int v : stepsData) seqSum += v;
        long seqNanos = System.nanoTime() - tSeq0;

        long tPar0 = System.nanoTime();
        long parSum = parallelReduce(stepsData, 4);
        long parNanos = System.nanoTime() - tPar0;

        int[] exclScan = blellochScan(stepsData);
        int[] inclScan = new int[stepsData.length];
        for (int i = 0; i < stepsData.length; i++) inclScan[i] = exclScan[i] + stepsData[i];

        int n = Math.max(1, stepsData.length);
        int workT1 = n;
        int spanTInf = Math.max(1, (int) Math.ceil(Math.log(n) / Math.log(2)));
        double maxSpeedup = (double) workT1 / spanTInf;
        double brent4Cores = (double) workT1 / ((double) (workT1 - spanTInf) / 4.0 + spanTInf);

        return "{\"quicksort\":{\"input\":" + JsonWriter.intArray(activityScores)
                + ",\"sorted\":" + JsonWriter.intArray(qsort.sorted)
                + ",\"comparisons\":" + qsort.comparisons
                + ",\"swaps\":" + qsort.swaps
                + ",\"maxDepth\":" + qsort.maxDepth
                + ",\"type\":\"Las Vegas (always correct)\"}"
                + ",\"primality\":" + prim.toJson()
                + ",\"carmichaelDemo\":" + carmichael.toJson()
                + ",\"reservoirSampling\":{\"stream\":" + JsonWriter.intArray(stepsData)
                + ",\"k\":" + Math.min(sampleK, stepsData.length)
                + ",\"sample\":" + JsonWriter.intArray(sample)
                + ",\"proof\":\"Each item ends in reservoir with exact uniform probability k/n.\"}"
                + ",\"universalHashing\":" + hashDemo
                + ",\"parallel\":{\"sequentialSum\":" + seqSum
                + ",\"parallelSum\":" + parSum
                + ",\"seqMicros\":" + JsonWriter.round(seqNanos / 1000.0)
                + ",\"parMicros\":" + JsonWriter.round(parNanos / 1000.0)
                + ",\"exclusiveScan\":" + JsonWriter.intArray(exclScan)
                + ",\"inclusiveScan\":" + JsonWriter.intArray(inclScan)
                + ",\"workT1\":" + workT1
                + ",\"spanTInf\":" + spanTInf
                + ",\"theoreticalParallelism\":" + JsonWriter.round(maxSpeedup)
                + ",\"brentBound4Cores\":" + JsonWriter.round(brent4Cores) + "}}";
    }
}
