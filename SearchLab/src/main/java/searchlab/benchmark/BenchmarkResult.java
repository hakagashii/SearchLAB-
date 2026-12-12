package searchlab.benchmark;

import searchlab.algorithms.AlgorithmType;
import searchlab.data.Distribution;

/** Measured results for one (distribution, n, algorithm) cell. All values come from real execution. */
public final class BenchmarkResult {
    public final Distribution distribution;
    public final int n;
    public final AlgorithmType algorithm;
    public final int searches;
    public final int successful;
    public final int unsuccessful;
    public final double avgProbes;
    public final double avgComparisons;
    public final long maxProbes;
    /** Sum of all timed repetitions (ns). */
    public final long totalTimeNanos;
    public final double medianNsPerSearch;
    public final double meanNsPerSearch;
    public final double minNsPerSearch;
    public final double stdevNsPerSearch;
    public final int passesPerMeasurement;
    public final int repetitions;
    public final boolean validated;
    public final long checksum;
    /** Rank 1..k inside its (distribution, n) group for the ranking metric chosen in the UI. */
    public int rank;

    public BenchmarkResult(Distribution distribution, int n, AlgorithmType algorithm, int searches, int successful,
                           int unsuccessful, double avgProbes, double avgComparisons, long maxProbes, long totalTimeNanos,
                           double medianNsPerSearch, double meanNsPerSearch, double minNsPerSearch, double stdevNsPerSearch,
                           int passesPerMeasurement, int repetitions, boolean validated, long checksum) {
        this.distribution = distribution;
        this.n = n;
        this.algorithm = algorithm;
        this.searches = searches;
        this.successful = successful;
        this.unsuccessful = unsuccessful;
        this.avgProbes = avgProbes;
        this.avgComparisons = avgComparisons;
        this.maxProbes = maxProbes;
        this.totalTimeNanos = totalTimeNanos;
        this.medianNsPerSearch = medianNsPerSearch;
        this.meanNsPerSearch = meanNsPerSearch;
        this.minNsPerSearch = minNsPerSearch;
        this.stdevNsPerSearch = stdevNsPerSearch;
        this.passesPerMeasurement = passesPerMeasurement;
        this.repetitions = repetitions;
        this.validated = validated;
        this.checksum = checksum;
    }

    public double metric(Metric m) {
        return switch (m) {
            case PROBES -> avgProbes;
            case COMPARISONS -> avgComparisons;
            case TIME -> medianNsPerSearch;
        };
    }

    /** Metric used for ranking and charts. Lower is better for all of them. */
    public enum Metric {
        PROBES("Probes mesatare", "probes / kërkim"),
        COMPARISONS("Krahasime mesatare", "krahasime / kërkim"),
        TIME("Koha (ns/kërkim)", "ns / kërkim");

        private final String label;
        private final String unit;

        Metric(String label, String unit) {
            this.label = label;
            this.unit = unit;
        }

        public String label() {
            return label;
        }

        public String unit() {
            return unit;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
