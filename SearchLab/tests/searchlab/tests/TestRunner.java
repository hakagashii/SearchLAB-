package searchlab.tests;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;

import searchlab.algorithms.AlgorithmType;
import searchlab.algorithms.SearchAlgorithm;
import searchlab.benchmark.BenchmarkConfig;
import searchlab.benchmark.BenchmarkReport;
import searchlab.benchmark.BenchmarkResult;
import searchlab.benchmark.BenchmarkRunner;
import searchlab.benchmark.CsvExporter;
import searchlab.data.DatasetGenerator;
import searchlab.data.Distribution;
import searchlab.data.WorkloadGenerator;
import searchlab.model.Counter;
import searchlab.model.SearchStep;
import searchlab.model.SearchTrace;
import searchlab.model.StepKind;
import searchlab.utils.ArrayParser;

/**
 * Dependency-free automated test suite. Run with test.sh / test.bat.
 * Exit code 0 = all tests passed.
 */
public final class TestRunner {

    private static int passed;
    private static int failed;
    private static long assertions;
    private static final List<String> failures = new ArrayList<>();

    private TestRunner() {
    }

    public static void main(String[] args) {
        long t0 = System.nanoTime();
        run("Empty array", TestRunner::emptyArray);
        run("Single-element array", TestRunner::singleElement);
        run("Successful searches at every index (unique values)", TestRunner::everyIndex);
        run("Missing values: below, above and between", TestRunner::missingValues);
        run("Boundary indices (first / last)", TestRunner::boundaries);
        run("Duplicate values", TestRunner::duplicates);
        run("All-equal array (division by zero guard)", TestRunner::allEqual);
        run("Negative integers", TestRunner::negatives);
        run("Extreme int values (overflow safety)", TestRunner::extremeValues);
        run("Randomized cross-check vs Arrays.binarySearch (all distributions)", TestRunner::randomizedCrossCheck);
        run("Plain, counted and traced versions agree", TestRunner::threeVersionsAgree);
        run("Trace consistency invariants", TestRunner::traceInvariants);
        run("Exponential Search trace has two stages", TestRunner::exponentialStages);
        run("Binary Search probe bound ⌊log2 n⌋ + 1", TestRunner::binaryBound);
        run("Exponential Search probe bound", TestRunner::exponentialBound);
        run("Interpolation Search: uniform vs outlier behaviour", TestRunner::interpolationDistribution);
        run("Dataset generator: sorted, deterministic, sizes", TestRunner::generatorTests);
        run("Workload generator: success ratio and absence", TestRunner::workloadTests);
        run("Benchmark run: validation and deterministic counts", TestRunner::benchmarkTests);
        run("CSV export format", TestRunner::csvTests);
        run("Custom array parser", TestRunner::parserTests);
        long ms = (System.nanoTime() - t0) / 1_000_000;
        System.out.println();
        System.out.println("==================================================");
        System.out.printf("Tests: %d passed, %d failed  (%,d assertions, %d ms)%n", passed, failed, assertions, ms);
        System.out.println("Java " + System.getProperty("java.version") + " · " + System.getProperty("os.name"));
        if (failed > 0) {
            System.out.println("FAILURES:");
            failures.forEach(f -> System.out.println("  - " + f));
            System.exit(1);
        }
        System.out.println("ALL TESTS PASSED");
    }

    // ------------------------------------------------------------------ framework

    private static void run(String name, Runnable test) {
        long before = assertions;
        try {
            test.run();
            passed++;
            System.out.printf("[PASS] %-66s (%,d checks)%n", name, assertions - before);
        } catch (Throwable t) {
            failed++;
            failures.add(name + ": " + t);
            System.out.printf("[FAIL] %s -> %s%n", name, t);
        }
    }

    private static void check(boolean cond, String msg) {
        assertions++;
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    private static void checkEq(long expected, long actual, String msg) {
        check(expected == actual, msg + " (expected " + expected + ", got " + actual + ")");
    }

    /** A result is correct if it is -1 exactly when key is absent, otherwise a[r] == key. */
    private static void checkResult(int[] a, int key, int r, String ctx) {
        boolean exists = Arrays.binarySearch(a, key) >= 0;
        if (exists) {
            check(r >= 0 && r < a.length && a[r] == key, ctx + ": key " + key + " exists but result " + r);
        } else {
            check(r == -1, ctx + ": key " + key + " absent but result " + r);
        }
    }

    private static void checkAll(int[] a, int key, String ctx) {
        for (AlgorithmType t : AlgorithmType.values()) {
            SearchAlgorithm alg = t.impl();
            int r = alg.search(a, key);
            checkResult(a, key, r, ctx + " " + t.displayName());
            Counter c = new Counter();
            int rc = alg.searchCounted(a, key, c);
            checkEq(r, rc, ctx + " " + t.displayName() + " counted result");
            SearchTrace tr = alg.trace(a, key);
            checkEq(r, tr.result, ctx + " " + t.displayName() + " trace result");
            checkEq(c.probes, tr.probes, ctx + " " + t.displayName() + " trace probes");
            checkEq(c.comparisons, tr.comparisons, ctx + " " + t.displayName() + " trace comparisons");
        }
    }

    // ------------------------------------------------------------------ correctness

    private static void emptyArray() {
        int[] a = {};
        for (int key : new int[]{0, -5, 7, Integer.MAX_VALUE}) {
            checkAll(a, key, "empty");
            for (AlgorithmType t : AlgorithmType.values()) {
                SearchTrace tr = t.impl().trace(a, key);
                check(tr.size() == 1 && tr.step(0).kind == StepKind.NOT_FOUND, "empty trace has single NOT_FOUND step");
                checkEq(0, tr.probes, "empty array: no probes");
            }
        }
    }

    private static void singleElement() {
        int[] a = {42};
        checkAll(a, 42, "single found");
        checkAll(a, 41, "single below");
        checkAll(a, 43, "single above");
        for (AlgorithmType t : AlgorithmType.values()) {
            checkEq(0, t.impl().search(a, 42), t + " single returns 0");
        }
    }

    private static void everyIndex() {
        for (int n : new int[]{2, 3, 7, 10, 16, 17, 30, 31, 64, 100}) {
            int[] a = new int[n];
            for (int i = 0; i < n; i++) {
                a[i] = 3 * i + 1;
            }
            for (int i = 0; i < n; i++) {
                for (AlgorithmType t : AlgorithmType.values()) {
                    checkEq(i, t.impl().search(a, a[i]), t + " n=" + n + " index " + i);
                }
                checkAll(a, a[i], "n=" + n);
            }
        }
    }

    private static void missingValues() {
        int[] a = {2, 4, 8, 16, 32, 64, 128, 256};
        int[] keys = {Integer.MIN_VALUE, -1000, 0, 1, 3, 5, 9, 63, 65, 255, 257, 100_000, Integer.MAX_VALUE};
        for (int k : keys) {
            checkAll(a, k, "missing");
            for (AlgorithmType t : AlgorithmType.values()) {
                checkEq(-1, t.impl().search(a, k), t + " missing " + k);
            }
        }
    }

    private static void boundaries() {
        int[] a = DatasetGenerator.generate(Distribution.UNIFORM, 1000, 5, 100_000, true);
        for (AlgorithmType t : AlgorithmType.values()) {
            checkEq(0, t.impl().search(a, a[0]), t + " first");
            checkEq(a.length - 1, t.impl().search(a, a[a.length - 1]), t + " last");
        }
        checkAll(a, a[0] - 1, "below first");
        checkAll(a, a[a.length - 1] + 1, "above last");
    }

    private static void duplicates() {
        int[] a = {1, 3, 3, 3, 3, 7, 7, 9, 12, 12, 12, 12, 12, 20};
        for (int k : new int[]{3, 7, 12, 1, 20, 9, 4, 0, 21}) {
            checkAll(a, k, "duplicates");
        }
        SplittableRandom rnd = new SplittableRandom(99);
        for (int iter = 0; iter < 400; iter++) {
            int n = 1 + rnd.nextInt(80);
            int[] b = new int[n];
            for (int i = 0; i < n; i++) {
                b[i] = rnd.nextInt(10); // many duplicates
            }
            Arrays.sort(b);
            for (int k = -1; k <= 10; k++) {
                checkAll(b, k, "random duplicates");
            }
        }
    }

    private static void allEqual() {
        for (int n : new int[]{1, 2, 5, 50}) {
            int[] a = new int[n];
            Arrays.fill(a, 7);
            checkAll(a, 7, "all equal");
            checkAll(a, 6, "all equal below");
            checkAll(a, 8, "all equal above");
        }
    }

    private static void negatives() {
        int[] a = {-950, -700, -512, -300, -299, -50, -1, 0, 4, 18, 300};
        for (int v : a) {
            checkAll(a, v, "negatives present");
        }
        for (int k : new int[]{-1000, -600, -2, 1, 301}) {
            checkAll(a, k, "negatives missing");
        }
    }

    private static void extremeValues() {
        int[] a = {Integer.MIN_VALUE, Integer.MIN_VALUE + 1, -1, 0, 1, Integer.MAX_VALUE - 1, Integer.MAX_VALUE};
        for (int v : a) {
            checkAll(a, v, "extreme present");
        }
        for (int k : new int[]{-2, 2, Integer.MIN_VALUE + 2, Integer.MAX_VALUE - 2}) {
            checkAll(a, k, "extreme missing");
        }
        int[] wide = new int[1000];
        for (int i = 0; i < wide.length; i++) {
            wide[i] = (int) (Integer.MIN_VALUE + (long) i * 4_294_967L);
        }
        for (int i = 0; i < wide.length; i += 37) {
            checkAll(wide, wide[i], "wide range");
            checkAll(wide, wide[i] + 1, "wide range missing");
        }
    }

    private static void randomizedCrossCheck() {
        SplittableRandom rnd = new SplittableRandom(20261212L);
        for (Distribution d : Distribution.values()) {
            for (int iter = 0; iter < 60; iter++) {
                int n = rnd.nextInt(1, 3000);
                int[] a = DatasetGenerator.generate(d, n, rnd.nextLong(), Math.max(10, n * (1 + rnd.nextInt(20))), rnd.nextBoolean());
                int[] keys = WorkloadGenerator.targets(a, 200, 0.5, rnd.nextLong());
                for (int k : keys) {
                    for (AlgorithmType t : AlgorithmType.values()) {
                        checkResult(a, k, t.impl().search(a, k), d + " n=" + n + " " + t);
                    }
                }
            }
        }
    }

    private static void threeVersionsAgree() {
        SplittableRandom rnd = new SplittableRandom(7);
        for (Distribution d : Distribution.values()) {
            for (int iter = 0; iter < 25; iter++) {
                int n = rnd.nextInt(1, 400);
                int[] a = DatasetGenerator.generate(d, n, rnd.nextLong(), 999, iter % 2 == 0);
                int[] keys = WorkloadGenerator.targets(a, 40, 0.6, rnd.nextLong());
                for (int k : keys) {
                    checkAll(a, k, d + " n=" + n);
                }
            }
        }
    }

    private static void traceInvariants() {
        SplittableRandom rnd = new SplittableRandom(11);
        for (Distribution d : Distribution.values()) {
            for (int iter = 0; iter < 30; iter++) {
                int n = rnd.nextInt(1, 220);
                int[] a = DatasetGenerator.generate(d, n, rnd.nextLong(), 999, true);
                int[] keys = WorkloadGenerator.targets(a, 20, 0.6, rnd.nextLong());
                for (int k : keys) {
                    for (AlgorithmType t : AlgorithmType.values()) {
                        SearchTrace tr = t.impl().trace(a, k);
                        String ctx = t + " " + d + " n=" + n + " key=" + k;
                        check(tr.size() >= 2, ctx + ": at least INIT and terminal step");
                        check(tr.step(0).kind == StepKind.INIT, ctx + ": first step INIT");
                        SearchStep last = tr.step(tr.size() - 1);
                        check(last.isTerminal(), ctx + ": last step terminal");
                        for (int i = 0; i < tr.size() - 1; i++) {
                            check(!tr.step(i).isTerminal(), ctx + ": only last step terminal");
                        }
                        long probes = 0;
                        long comps = 0;
                        int probeSteps = 0;
                        for (SearchStep s : tr.steps()) {
                            check(s.probes >= probes && s.comparisons >= comps, ctx + ": counters monotonic");
                            probes = s.probes;
                            comps = s.comparisons;
                            check(s.probe >= -1 && s.probe < n, ctx + ": probe index in range");
                            check(s.lo < 0 || (s.lo >= 0 && s.hi < n), ctx + ": interval inside array");
                            check(!s.message.isBlank() && !s.title.isBlank(), ctx + ": every step explained");
                            check(s.codeLine >= 0 && s.codeLine < t.impl().pseudocode().length, ctx + ": pseudocode line valid");
                            if (s.kind == StepKind.PROBE) {
                                probeSteps++;
                                check(s.lo <= s.probe && s.probe <= s.hi, ctx + ": probe inside active interval");
                            }
                        }
                        checkEq(tr.probes, probeSteps, ctx + ": one PROBE step per probe");
                        checkEq(tr.probes, last.probes, ctx + ": final counters equal trace totals");
                        if (last.kind == StepKind.FOUND) {
                            check(a[last.result] == k && last.result == tr.result, ctx + ": FOUND step shows real index");
                        } else {
                            check(tr.result == -1 && Arrays.binarySearch(a, k) < 0, ctx + ": NOT_FOUND only when absent");
                        }
                    }
                }
            }
        }
    }

    private static void exponentialStages() {
        int[] a = new int[30];
        for (int i = 0; i < 30; i++) {
            a[i] = i * 10;
        }
        SearchTrace tr = AlgorithmType.EXPONENTIAL.impl().trace(a, 230);
        boolean sawExpansion = false;
        boolean sawRange = false;
        boolean stage2AfterRange = true;
        for (SearchStep s : tr.steps()) {
            if (s.phase == searchlab.model.Phase.EXPANSION) {
                sawExpansion = true;
                check(!sawRange, "expansion steps come before the range step");
            }
            if (s.kind == StepKind.RANGE) {
                sawRange = true;
                checkEq(17, s.lo, "range low = 16/2+1 ... for bound 32 → ⌊32/2⌋+1");
                checkEq(29, s.hi, "range high = min(32, n-1)");
            }
            if (sawRange && s.kind == StepKind.PROBE) {
                stage2AfterRange &= s.phase == searchlab.model.Phase.BINARY_STAGE2;
            }
        }
        check(sawExpansion && sawRange && stage2AfterRange, "two stages present");
        checkEq(23, tr.result, "result index 23");
    }

    private static void binaryBound() {
        for (int n : new int[]{1, 2, 3, 10, 100, 1000, 4096, 100_000}) {
            int[] a = new int[n];
            for (int i = 0; i < n; i++) {
                a[i] = 2 * i;
            }
            long bound = 64 - Long.numberOfLeadingZeros(n); // floor(log2 n) + 1
            SplittableRandom rnd = new SplittableRandom(n);
            for (int q = 0; q < 300; q++) {
                int k = rnd.nextInt(-2, 2 * n + 2);
                Counter c = new Counter();
                AlgorithmType.BINARY.impl().searchCounted(a, k, c);
                check(c.probes <= bound, "binary probes " + c.probes + " <= " + bound + " for n=" + n);
                check(c.comparisons <= 2 * c.probes, "comparisons <= 2 per probe");
            }
        }
    }

    private static void exponentialBound() {
        for (int n : new int[]{1, 5, 64, 1000, 100_000}) {
            int[] a = new int[n];
            for (int i = 0; i < n; i++) {
                a[i] = i;
            }
            long lg = 64 - Long.numberOfLeadingZeros(n);
            for (int k = 0; k < n; k += Math.max(1, n / 200)) {
                Counter c = new Counter();
                AlgorithmType.EXPONENTIAL.impl().searchCounted(a, k, c);
                check(c.probes <= 2 * lg + 2, "exponential probes " + c.probes + " <= 2·(⌊log2 n⌋+1)+2 for n=" + n);
            }
            Counter c0 = new Counter();
            AlgorithmType.EXPONENTIAL.impl().searchCounted(a, 0, c0);
            checkEq(1, c0.probes, "target at index 0 needs one probe");
        }
    }

    private static void interpolationDistribution() {
        int n = 100_000;
        int[] uniform = new int[n];
        for (int i = 0; i < n; i++) {
            uniform[i] = i * 7;
        }
        long sum = 0;
        for (int i = 0; i < n; i += 97) {
            Counter c = new Counter();
            AlgorithmType.INTERPOLATION.impl().searchCounted(uniform, uniform[i], c);
            sum += c.probes;
            check(c.probes == 1, "perfectly linear data: interpolation hits in one probe");
        }
        check(sum > 0, "measured");
        int[] skew = DatasetGenerator.generate(Distribution.OUTLIER, 10_000, 3, 100_000, true);
        Counter ci = new Counter();
        Counter cb = new Counter();
        int[] keys = WorkloadGenerator.targets(skew, 200, 1.0, 5);
        for (int k : keys) {
            AlgorithmType.INTERPOLATION.impl().searchCounted(skew, k, ci);
            AlgorithmType.BINARY.impl().searchCounted(skew, k, cb);
        }
        check(ci.probes > 10 * cb.probes, "outlier data: interpolation needs far more probes (" + ci.probes + " vs " + cb.probes + ")");
    }

    // ------------------------------------------------------------------ data

    private static void generatorTests() {
        for (Distribution d : Distribution.values()) {
            for (int n : new int[]{0, 1, 2, 10, 30, 1000, 100_000}) {
                int[] a = DatasetGenerator.generate(d, n, 123, BenchmarkConfig.rangeFor(Math.max(1, n)), false);
                int[] b = DatasetGenerator.generate(d, n, 123, BenchmarkConfig.rangeFor(Math.max(1, n)), false);
                checkEq(n, a.length, d + " size");
                check(Arrays.equals(a, b), d + " deterministic for same seed");
                for (int i = 1; i < n; i++) {
                    check(a[i - 1] <= a[i], d + " sorted");
                }
                int[] u = DatasetGenerator.generate(d, n, 7, 999, true);
                for (int i = 1; i < n; i++) {
                    check(u[i - 1] < u[i], d + " unique mode strictly increasing");
                }
            }
            int[] x = DatasetGenerator.generate(d, 500, 1, 5000, false);
            int[] y = DatasetGenerator.generate(d, 500, 2, 5000, false);
            check(!Arrays.equals(x, y), d + " different seeds give different data");
        }
        int[] out = DatasetGenerator.generate(Distribution.OUTLIER, 1000, 1, 10_000, false);
        check(out[out.length - 1] > 100L * out[out.length - 2], "outlier is extreme");
    }

    private static void workloadTests() {
        int[] a = DatasetGenerator.generate(Distribution.CLUSTERED, 10_000, 3, 100_000, false);
        for (double ratio : new double[]{0.0, 0.2, 0.5, 0.8, 1.0}) {
            int[] t = WorkloadGenerator.targets(a, 5000, ratio, 99);
            int[] t2 = WorkloadGenerator.targets(a, 5000, ratio, 99);
            check(Arrays.equals(t, t2), "targets deterministic");
            int hits = 0;
            for (int k : t) {
                if (Arrays.binarySearch(a, k) >= 0) {
                    hits++;
                }
            }
            double observed = hits / 5000.0;
            check(Math.abs(observed - ratio) < 0.03, "success ratio " + ratio + " ≈ " + observed);
        }
        int[] dense = {1, 2, 3, 4, 5};
        SplittableRandom rnd = new SplittableRandom(1);
        for (int i = 0; i < 200; i++) {
            int m = WorkloadGenerator.missingValue(dense, rnd);
            check(Arrays.binarySearch(dense, m) < 0, "missing value really absent in dense array");
        }
    }

    // ------------------------------------------------------------------ benchmark

    private static void benchmarkTests() {
        BenchmarkConfig cfg = new BenchmarkConfig(List.of(Distribution.UNIFORM, Distribution.OUTLIER), new int[]{100, 2000},
                List.of(AlgorithmType.values()), 300, 0.7, 2, 1, 5L, 200_000L);
        try {
            BenchmarkReport r1 = new BenchmarkRunner().run(cfg, null);
            BenchmarkReport r2 = new BenchmarkRunner().run(cfg, null);
            checkEq(2 * 2 * 3, r1.results().size(), "one row per (distribution, n, algorithm)");
            check(r1.allValidated, "all benchmark results validated");
            for (int i = 0; i < r1.results().size(); i++) {
                BenchmarkResult a = r1.results().get(i);
                BenchmarkResult b = r2.results().get(i);
                check(a.avgProbes == b.avgProbes && a.avgComparisons == b.avgComparisons, "probe counts deterministic across runs");
                checkEq(a.searches, a.successful + a.unsuccessful, "successful + unsuccessful = searches");
                check(a.medianNsPerSearch > 0 && a.totalTimeNanos > 0, "timings measured");
                check(a.avgComparisons >= a.avgProbes, "at least one comparison per probe");
                check(a.rank >= 1 && a.rank <= 3, "rank assigned");
            }
            // identical workload: all algorithms find exactly the same number of targets
            for (Distribution d : cfg.distributions) {
                for (int n : cfg.sizes) {
                    int s0 = r1.find(d, n, AlgorithmType.BINARY).orElseThrow().successful;
                    checkEq(s0, r1.find(d, n, AlgorithmType.INTERPOLATION).orElseThrow().successful, "same successes (interp)");
                    checkEq(s0, r1.find(d, n, AlgorithmType.EXPONENTIAL).orElseThrow().successful, "same successes (exp)");
                }
            }
            // cross-check average probes with an independent recomputation
            int n = 2000;
            int[] a = DatasetGenerator.generate(Distribution.UNIFORM, n, cfg.dataSeed(Distribution.UNIFORM, n), BenchmarkConfig.rangeFor(n), false);
            int[] t = WorkloadGenerator.targets(a, cfg.searches, cfg.successRatio, cfg.targetSeed(Distribution.UNIFORM, n));
            Counter c = new Counter();
            for (int k : t) {
                AlgorithmType.BINARY.impl().searchCounted(a, k, c);
            }
            check(Math.abs(c.probes / (double) t.length - r1.find(Distribution.UNIFORM, n, AlgorithmType.BINARY).orElseThrow().avgProbes) < 1e-9,
                    "benchmark avg probes equals independent recomputation");
            BenchmarkRunner cancelled = new BenchmarkRunner();
            cancelled.cancel();
            boolean threw = false;
            try {
                // run() resets the flag, so cancel from another thread right away
                Thread th = new Thread(() -> {
                    try {
                        Thread.sleep(5);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                    cancelled.cancel();
                });
                th.start();
                cancelled.run(BenchmarkConfig.defaults(), null);
            } catch (InterruptedException e) {
                threw = true;
            }
            check(threw, "benchmark can be cancelled");
        } catch (InterruptedException e) {
            throw new AssertionError("interrupted", e);
        }
    }

    private static void csvTests() {
        BenchmarkConfig cfg = new BenchmarkConfig(List.of(Distribution.QUADRATIC), new int[]{100}, List.of(AlgorithmType.values()),
                100, 0.5, 1, 0, 1L, 100_000L);
        try {
            BenchmarkReport r = new BenchmarkRunner().run(cfg, null);
            String csv = CsvExporter.toCsv(r);
            String[] lines = csv.split("\n");
            check(lines[2].equals(CsvExporter.HEADER), "header line");
            checkEq(3 + 3, lines.length, "2 comment lines + header + 3 rows");
            int cols = CsvExporter.HEADER.split(",").length;
            for (int i = 3; i < lines.length; i++) {
                checkEq(cols, lines[i].split(",").length, "column count row " + i);
                check(lines[i].startsWith("QUADRATIC,100,"), "row content");
            }
        } catch (InterruptedException e) {
            throw new AssertionError(e);
        }
    }

    private static void parserTests() {
        ArrayParser.Result ok = ArrayParser.parseArray(" 3, 8 ,15;21  40 ");
        check(ok.ok() && Arrays.equals(ok.values, new int[]{3, 8, 15, 21, 40}), "separators: comma, semicolon, spaces");
        check(ArrayParser.parseArray("-5, -2, 0, 7").ok(), "negative numbers");
        check(ArrayParser.parseArray("−5, 3").ok(), "unicode minus accepted");
        check(ArrayParser.parseArray("1, 1, 2, 2").ok(), "duplicates accepted");
        check(!ArrayParser.parseArray("").ok(), "empty rejected");
        check(!ArrayParser.parseArray("  , ,").ok(), "only separators rejected");
        ArrayParser.Result bad = ArrayParser.parseArray("1, 2, abc, 4");
        check(!bad.ok() && bad.values == null && bad.error.contains("abc"), "invalid token reported");
        ArrayParser.Result big = ArrayParser.parseArray("1, 99999999999");
        check(!big.ok() && big.error.contains("kufijve"), "int overflow reported");
        ArrayParser.Result uns = ArrayParser.parseArray("1, 5, 3, 9");
        check(!uns.ok() && uns.parsedButUnsorted() && uns.unsortedAt == 1, "unsorted detected at index 1");
        check(Arrays.equals(uns.values, new int[]{1, 5, 3, 9}), "unsorted array not silently modified");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <= ArrayParser.MAX_CUSTOM_LENGTH; i++) {
            sb.append(i).append(',');
        }
        check(!ArrayParser.parseArray(sb.toString()).ok(), "length limit enforced");
        check(ArrayParser.parseIntOrNull("2147483647") == Integer.MAX_VALUE, "max int target");
        check(ArrayParser.parseIntOrNull("-2147483648") == Integer.MIN_VALUE, "min int target");
        check(ArrayParser.parseIntOrNull("2147483648") == null, "target overflow rejected");
        check(ArrayParser.parseIntOrNull("12a") == null, "target invalid chars rejected");
        check(ArrayParser.parseIntOrNull(" 17 ") == 17, "target trimmed");
    }
}
