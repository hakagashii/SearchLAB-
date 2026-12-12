package searchlab.benchmark;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Writes the measured benchmark results to CSV (comma separated, dot as decimal separator, UTF-8). */
public final class CsvExporter {

    public static final String HEADER = "distribution,n,algorithm,searches,successful,unsuccessful,avg_probes,"
            + "avg_key_comparisons,max_probes,median_ns_per_search,mean_ns_per_search,min_ns_per_search,"
            + "stdev_ns_per_search,total_timed_ns,passes_per_measurement,repetitions,rank_by_probes,validated,seed";

    private CsvExporter() {
    }

    public static String toCsv(BenchmarkReport report) {
        report.rank(BenchmarkResult.Metric.PROBES);
        StringBuilder sb = new StringBuilder();
        sb.append("# SearchLab benchmark; ").append(report.environment.replace(',', ';')).append('\n');
        sb.append("# warmup_rounds=").append(report.config.warmupRounds)
                .append("; success_ratio=").append(String.format(Locale.ROOT, "%.2f", report.config.successRatio))
                .append("; min_measurement_ns=").append(report.config.minMeasurementNanos)
                .append("; checksum=").append(report.checksum).append('\n');
        sb.append(HEADER).append('\n');
        for (BenchmarkResult r : report.results()) {
            sb.append(r.distribution.name()).append(',')
                    .append(r.n).append(',')
                    .append(r.algorithm.displayName()).append(',')
                    .append(r.searches).append(',')
                    .append(r.successful).append(',')
                    .append(r.unsuccessful).append(',')
                    .append(fmt(r.avgProbes)).append(',')
                    .append(fmt(r.avgComparisons)).append(',')
                    .append(r.maxProbes).append(',')
                    .append(fmt(r.medianNsPerSearch)).append(',')
                    .append(fmt(r.meanNsPerSearch)).append(',')
                    .append(fmt(r.minNsPerSearch)).append(',')
                    .append(fmt(r.stdevNsPerSearch)).append(',')
                    .append(r.totalTimeNanos).append(',')
                    .append(r.passesPerMeasurement).append(',')
                    .append(r.repetitions).append(',')
                    .append(r.rank).append(',')
                    .append(r.validated).append(',')
                    .append(report.config.seed).append('\n');
        }
        return sb.toString();
    }

    public static void write(BenchmarkReport report, Path file) throws IOException {
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write(toCsv(report));
        }
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.4f", v);
    }
}
