package searchlab.benchmark;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import searchlab.algorithms.AlgorithmType;
import searchlab.data.Distribution;

/** All results of one benchmark run together with its configuration and environment. */
public final class BenchmarkReport {
    public final BenchmarkConfig config;
    private final List<BenchmarkResult> results;
    public final long wallTimeNanos;
    public final long checksum;
    public final String environment;
    public final boolean allValidated;

    public BenchmarkReport(BenchmarkConfig config, List<BenchmarkResult> results, long wallTimeNanos, long checksum, String environment) {
        this.config = config;
        this.results = new ArrayList<>(results);
        this.wallTimeNanos = wallTimeNanos;
        this.checksum = checksum;
        this.environment = environment;
        this.allValidated = results.stream().allMatch(r -> r.validated);
        rank(BenchmarkResult.Metric.PROBES);
    }

    public List<BenchmarkResult> results() {
        return Collections.unmodifiableList(results);
    }

    public Optional<BenchmarkResult> find(Distribution d, int n, AlgorithmType a) {
        return results.stream().filter(r -> r.distribution == d && r.n == n && r.algorithm == a).findFirst();
    }

    /** Assigns rank 1..k inside every (distribution, n) group (ties share the same rank). */
    public void rank(BenchmarkResult.Metric metric) {
        Map<String, List<BenchmarkResult>> groups = new LinkedHashMap<>();
        for (BenchmarkResult r : results) {
            groups.computeIfAbsent(r.distribution + "/" + r.n, k -> new ArrayList<>()).add(r);
        }
        for (List<BenchmarkResult> g : groups.values()) {
            List<BenchmarkResult> sorted = new ArrayList<>(g);
            sorted.sort(Comparator.comparingDouble(r -> r.metric(metric)));
            int rank = 0;
            double prev = Double.NaN;
            for (int i = 0; i < sorted.size(); i++) {
                double v = sorted.get(i).metric(metric);
                if (i == 0 || Math.abs(v - prev) > 1e-9 * Math.max(1, Math.abs(v))) {
                    rank = i + 1;
                }
                sorted.get(i).rank = rank;
                prev = v;
            }
        }
    }

    public int[] sizes() {
        return results.stream().mapToInt(r -> r.n).distinct().sorted().toArray();
    }

    public List<Distribution> distributions() {
        return results.stream().map(r -> r.distribution).distinct().toList();
    }

    public List<AlgorithmType> algorithms() {
        return results.stream().map(r -> r.algorithm).distinct().sorted().toList();
    }

    public long totalSearchesTimed() {
        long s = 0;
        for (BenchmarkResult r : results) {
            s += (long) r.searches * r.passesPerMeasurement * r.repetitions;
        }
        return s;
    }
}
