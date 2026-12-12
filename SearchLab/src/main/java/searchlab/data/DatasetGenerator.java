package searchlab.data;

import java.util.Arrays;
import java.util.SplittableRandom;

/**
 * Deterministic generator of sorted integer datasets. The same (distribution, n, seed, range, unique)
 * always produces the same array, on every platform.
 */
public final class DatasetGenerator {

    /** Largest value used for the outlier element. */
    public static final int OUTLIER_CAP = 1_000_000_000;

    private DatasetGenerator() {
    }

    /**
     * @param range  values are drawn from [0, range] (the outlier distribution places its last element higher)
     * @param unique if true the array is made strictly increasing by nudging equal neighbours upwards
     */
    public static int[] generate(Distribution d, int n, long seed, int range, boolean unique) {
        if (n < 0) {
            throw new IllegalArgumentException("n < 0");
        }
        if (range < 1) {
            throw new IllegalArgumentException("range < 1");
        }
        int[] a = new int[n];
        if (n == 0) {
            return a;
        }
        SplittableRandom rnd = new SplittableRandom(seed);
        switch (d) {
            case UNIFORM -> {
                for (int i = 0; i < n; i++) {
                    a[i] = rnd.nextInt(range + 1);
                }
            }
            case QUADRATIC -> {
                for (int i = 0; i < n; i++) {
                    double u = rnd.nextDouble();
                    a[i] = (int) Math.floor(u * u * range);
                }
            }
            case CLUSTERED -> {
                int k = Math.max(2, Math.min(6, n / 6 + 1));
                double[] centers = new double[k];
                for (int j = 0; j < k; j++) {
                    centers[j] = (0.06 + 0.88 * rnd.nextDouble()) * range;
                }
                double sigma = Math.max(1.0, range * 0.012);
                for (int i = 0; i < n; i++) {
                    double c = centers[rnd.nextInt(k)];
                    double v = c + gaussian(rnd) * sigma;
                    a[i] = (int) Math.max(0, Math.min(range, Math.round(v)));
                }
            }
            case OUTLIER -> {
                int bulk = Math.max(1, range / 10);
                for (int i = 0; i < n - 1; i++) {
                    a[i] = rnd.nextInt(bulk + 1);
                }
                long big = Math.min((long) OUTLIER_CAP, (long) range * 1000L);
                a[n - 1] = (int) Math.max(big, (long) bulk + n + 1);
            }
            default -> throw new IllegalStateException();
        }
        Arrays.sort(a);
        if (unique) {
            for (int i = 1; i < n; i++) {
                if (a[i] <= a[i - 1]) {
                    a[i] = a[i - 1] + 1;
                }
            }
        }
        return a;
    }

    private static double gaussian(SplittableRandom rnd) {
        // Box–Muller transform (deterministic, independent of java.util.Random internals)
        double u1 = Math.max(1e-12, rnd.nextDouble());
        double u2 = rnd.nextDouble();
        return Math.sqrt(-2.0 * Math.log(u1)) * Math.cos(2.0 * Math.PI * u2);
    }
}
