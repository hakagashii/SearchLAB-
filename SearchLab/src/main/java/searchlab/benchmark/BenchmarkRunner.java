package searchlab.benchmark;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import searchlab.algorithms.AlgorithmType;
import searchlab.algorithms.SearchAlgorithm;
import searchlab.data.DatasetGenerator;
import searchlab.data.Distribution;
import searchlab.data.WorkloadGenerator;
import searchlab.model.Counter;

/**
 * Runs the empirical comparison.
 *
 * <p>Methodology (see docs/BENCHMARK_METHODOLOGY.md):</p>
 * <ol>
 *   <li>Global JIT warm-up of every algorithm before any measurement.</li>
 *   <li>For each (distribution, n): one deterministic dataset and one deterministic target sequence,
 *       shared by all algorithms.</li>
 *   <li>Counting pass (untimed): probes, key comparisons and validation of every returned index
 *       against {@link java.util.Arrays#binarySearch} as reference.</li>
 *   <li>Calibration: the target sequence is repeated {@code passes} times so that one measurement lasts at
 *       least {@code minMeasurementNanos}.</li>
 *   <li>Per-cell warm-up rounds, then {@code repetitions} timed measurements with {@link System#nanoTime()};
 *       the algorithm order is rotated every repetition to reduce order effects.</li>
 *   <li>Every returned index is added into a checksum that is published to a volatile field, so the
 *       JIT cannot remove the search calls as dead code.</li>
 * </ol>
 */
public final class BenchmarkRunner {

    /** Receives progress updates (may be called from the worker thread). */
    public interface Listener {
        void progress(int done, int total, String message);
    }

    /** Published checksum: prevents dead-code elimination of benchmarked calls. */
    public static volatile long sink;

    private final AtomicBoolean cancelled = new AtomicBoolean();

    public void cancel() {
        cancelled.set(true);
    }

    public boolean isCancelled() {
        return cancelled.get();
    }

    public BenchmarkReport run(BenchmarkConfig cfg, Listener listener) throws InterruptedException {
        cancelled.set(false);
        long wallStart = System.nanoTime();
        long checksum = 0;
        List<BenchmarkResult> results = new ArrayList<>();
        int total = cfg.distributions.size() * cfg.sizes.length;
        int done = 0;

        notify(listener, 0, total, "JVM warm-up (JIT) për të gjithë algoritmet…");
        checksum += globalWarmup(cfg);

        for (Distribution d : cfg.distributions) {
            for (int n : cfg.sizes) {
                checkCancel();
                notify(listener, done, total, "Duke matur: " + d.label() + ", n = " + String.format("%,d", n).replace(',', ' '));
                int[] a = DatasetGenerator.generate(d, n, cfg.dataSeed(d, n), BenchmarkConfig.rangeFor(n), false);
                int[] targets = WorkloadGenerator.targets(a, cfg.searches, cfg.successRatio, cfg.targetSeed(d, n));
                boolean[] expected = new boolean[targets.length];
                for (int i = 0; i < targets.length; i++) {
                    expected[i] = Arrays.binarySearch(a, targets[i]) >= 0;
                }
                int k = cfg.algorithms.size();
                long[] probes = new long[k];
                long[] comps = new long[k];
                long[] maxProbes = new long[k];
                int[] success = new int[k];
                boolean[] valid = new boolean[k];
                int[] passes = new int[k];
                long[][] times = new long[k][cfg.repetitions];

                // 1) counting + validation pass (untimed)
                for (int ai = 0; ai < k; ai++) {
                    SearchAlgorithm alg = cfg.algorithms.get(ai).impl();
                    Counter c = new Counter();
                    boolean ok = true;
                    for (int i = 0; i < targets.length; i++) {
                        long before = c.probes;
                        int r = alg.searchCounted(a, targets[i], c);
                        maxProbes[ai] = Math.max(maxProbes[ai], c.probes - before);
                        int plain = alg.search(a, targets[i]);
                        boolean found = r >= 0;
                        if (found != expected[i] || (found && a[r] != targets[i]) || plain != r) {
                            ok = false;
                        }
                        if (found) {
                            success[ai]++;
                        }
                        checksum += r;
                    }
                    probes[ai] = c.probes;
                    comps[ai] = c.comparisons;
                    valid[ai] = ok;
                }
                checkCancel();

                // 2) calibration: choose passes so that one measurement lasts >= minMeasurementNanos
                for (int ai = 0; ai < k; ai++) {
                    SearchAlgorithm alg = cfg.algorithms.get(ai).impl();
                    long t0 = System.nanoTime();
                    checksum += runPasses(alg, a, targets, 1);
                    long t = Math.max(1, System.nanoTime() - t0);
                    long p = (cfg.minMeasurementNanos + t - 1) / t;
                    passes[ai] = (int) Math.max(1, Math.min(100_000, p));
                }

                // 3) per-cell warm-up
                for (int w = 0; w < cfg.warmupRounds; w++) {
                    checkCancel();
                    for (int ai = 0; ai < k; ai++) {
                        checksum += runPasses(cfg.algorithms.get(ai).impl(), a, targets, passes[ai]);
                    }
                }

                // 4) timed repetitions, algorithm order rotated each repetition
                for (int rep = 0; rep < cfg.repetitions; rep++) {
                    checkCancel();
                    for (int j = 0; j < k; j++) {
                        int ai = (j + rep) % k;
                        SearchAlgorithm alg = cfg.algorithms.get(ai).impl();
                        long t0 = System.nanoTime();
                        long s = runPasses(alg, a, targets, passes[ai]);
                        long t1 = System.nanoTime();
                        checksum += s;
                        times[ai][rep] = t1 - t0;
                    }
                }
                sink = checksum;

                for (int ai = 0; ai < k; ai++) {
                    double perSearch = (double) passes[ai] * targets.length;
                    double[] ns = new double[cfg.repetitions];
                    long totalNs = 0;
                    for (int rep = 0; rep < cfg.repetitions; rep++) {
                        ns[rep] = times[ai][rep] / perSearch;
                        totalNs += times[ai][rep];
                    }
                    double[] sorted = ns.clone();
                    Arrays.sort(sorted);
                    double median = sorted.length % 2 == 1 ? sorted[sorted.length / 2]
                            : (sorted[sorted.length / 2 - 1] + sorted[sorted.length / 2]) / 2.0;
                    double mean = Arrays.stream(ns).average().orElse(0);
                    double var = 0;
                    for (double x : ns) {
                        var += (x - mean) * (x - mean);
                    }
                    double stdev = ns.length > 1 ? Math.sqrt(var / (ns.length - 1)) : 0;
                    results.add(new BenchmarkResult(d, n, cfg.algorithms.get(ai), targets.length, success[ai],
                            targets.length - success[ai], probes[ai] / (double) targets.length,
                            comps[ai] / (double) targets.length, maxProbes[ai], totalNs, median, mean, sorted[0], stdev,
                            passes[ai], cfg.repetitions, valid[ai], checksum));
                }
                done++;
                notify(listener, done, total, "Përfunduar: " + d.label() + ", n = " + n);
            }
        }
        sink = checksum;
        long wall = System.nanoTime() - wallStart;
        return new BenchmarkReport(cfg, results, wall, checksum, environment());
    }

    private static long runPasses(SearchAlgorithm alg, int[] a, int[] targets, int passes) {
        long acc = 0;
        for (int p = 0; p < passes; p++) {
            for (int key : targets) {
                acc += alg.search(a, key);
            }
        }
        return acc;
    }

    private long globalWarmup(BenchmarkConfig cfg) throws InterruptedException {
        long acc = 0;
        int[] a = DatasetGenerator.generate(Distribution.UNIFORM, 4096, 7L, 40_960, false);
        int[] q = WorkloadGenerator.targets(a, 4096, 0.5, 11L);
        int[] b = DatasetGenerator.generate(Distribution.QUADRATIC, 4096, 9L, 40_960, false);
        for (int round = 0; round < 12; round++) {
            checkCancel();
            for (AlgorithmType t : cfg.algorithms) {
                acc += runPasses(t.impl(), a, q, 2);
                acc += runPasses(t.impl(), b, q, 2);
                Counter c = new Counter();
                for (int key : q) {
                    acc += t.impl().searchCounted(a, key, c);
                }
            }
        }
        sink = acc;
        return acc;
    }

    private void checkCancel() throws InterruptedException {
        if (cancelled.get() || Thread.currentThread().isInterrupted()) {
            throw new InterruptedException("Benchmark u anulua");
        }
    }

    private static void notify(Listener l, int done, int total, String msg) {
        if (l != null) {
            l.progress(done, total, msg);
        }
    }

    public static String environment() {
        Runtime rt = Runtime.getRuntime();
        return "Java " + System.getProperty("java.version") + " (" + System.getProperty("java.vm.name") + "), "
                + System.getProperty("os.name") + " " + System.getProperty("os.arch") + ", "
                + rt.availableProcessors() + " CPU logjike, max heap " + (rt.maxMemory() / (1024 * 1024)) + " MB";
    }
}
