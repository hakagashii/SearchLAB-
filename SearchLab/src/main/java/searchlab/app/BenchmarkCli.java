package searchlab.app;

import java.nio.file.Path;
import java.util.Locale;

import searchlab.benchmark.BenchmarkConfig;
import searchlab.benchmark.BenchmarkReport;
import searchlab.benchmark.BenchmarkResult;
import searchlab.benchmark.BenchmarkRunner;
import searchlab.benchmark.CsvExporter;

/**
 * Headless benchmark with the default configuration (same as the Benchmark Lab defaults).
 * Usage: {@code java -cp SearchLab.jar searchlab.app.BenchmarkCli [output.csv]}
 */
public final class BenchmarkCli {

    private BenchmarkCli() {
    }

    public static void main(String[] args) throws Exception {
        BenchmarkConfig cfg = BenchmarkConfig.defaults();
        BenchmarkReport rep = new BenchmarkRunner().run(cfg, (d, t, m) -> System.err.println("[" + d + "/" + t + "] " + m));
        System.out.println(rep.environment);
        System.out.printf(Locale.ROOT, "%-12s %8s %-22s %10s %12s %10s %12s %10s%n",
                "distribution", "n", "algorithm", "avgProbes", "avgCompares", "maxProbes", "median ns", "valid");
        for (BenchmarkResult r : rep.results()) {
            System.out.printf(Locale.ROOT, "%-12s %8d %-22s %10.2f %12.2f %10d %12.1f %10s%n",
                    r.distribution.name(), r.n, r.algorithm.displayName(), r.avgProbes, r.avgComparisons, r.maxProbes,
                    r.medianNsPerSearch, r.validated);
        }
        System.out.printf(Locale.ROOT, "wall time: %.2f s, all validated: %s, checksum: %d%n",
                rep.wallTimeNanos / 1e9, rep.allValidated, rep.checksum);
        if (args.length > 0) {
            CsvExporter.write(rep, Path.of(args[0]));
            System.out.println("CSV: " + Path.of(args[0]).toAbsolutePath());
        }
        System.exit(rep.allValidated ? 0 : 1);
    }
}
