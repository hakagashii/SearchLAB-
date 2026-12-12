package searchlab.benchmark;

import java.util.List;

import searchlab.algorithms.AlgorithmType;
import searchlab.data.Distribution;

/** Parameters of one benchmark experiment. */
public final class BenchmarkConfig {
    public final List<Distribution> distributions;
    public final int[] sizes;
    public final List<AlgorithmType> algorithms;
    public final int searches;
    public final double successRatio;
    public final int repetitions;
    public final int warmupRounds;
    public final long seed;
    /** Minimum duration of a single timed measurement; the target sequence is repeated until reached. */
    public final long minMeasurementNanos;

    public BenchmarkConfig(List<Distribution> distributions, int[] sizes, List<AlgorithmType> algorithms,
                           int searches, double successRatio, int repetitions, int warmupRounds, long seed,
                           long minMeasurementNanos) {
        if (distributions.isEmpty()) {
            throw new IllegalArgumentException("Zgjidhni të paktën një shpërndarje.");
        }
        if (sizes.length == 0) {
            throw new IllegalArgumentException("Zgjidhni të paktën një madhësi.");
        }
        if (algorithms.isEmpty()) {
            throw new IllegalArgumentException("Zgjidhni të paktën një algoritëm.");
        }
        if (searches < 1 || repetitions < 1 || warmupRounds < 0) {
            throw new IllegalArgumentException("Parametra të pavlefshëm.");
        }
        this.distributions = List.copyOf(distributions);
        this.sizes = sizes.clone();
        this.algorithms = List.copyOf(algorithms);
        this.searches = searches;
        this.successRatio = successRatio;
        this.repetitions = repetitions;
        this.warmupRounds = warmupRounds;
        this.seed = seed;
        this.minMeasurementNanos = minMeasurementNanos;
    }

    public static BenchmarkConfig defaults() {
        return new BenchmarkConfig(List.of(Distribution.values()), new int[]{100, 1_000, 10_000, 100_000},
                List.of(AlgorithmType.values()), 1000, 0.8, 5, 3, 42L, 2_000_000L);
    }

    /** Seed used for the dataset of one (distribution, n) cell. */
    public long dataSeed(Distribution d, int n) {
        return seed * 1_000_003L + d.ordinal() * 7_919L + n;
    }

    public long targetSeed(Distribution d, int n) {
        return dataSeed(d, n) ^ 0x5DEECE66DL;
    }

    /** Value range used by the benchmark datasets. */
    public static int rangeFor(int n) {
        return Math.max(1000, n * 10);
    }
}
