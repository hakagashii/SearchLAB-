package searchlab.data;

import java.util.Arrays;
import java.util.SplittableRandom;

/**
 * Builds deterministic target sequences. Successful targets are values taken from random positions;
 * unsuccessful targets are values absent from the array, chosen mostly inside gaps of the data
 * (so they follow the same distribution) and sometimes outside the value range.
 */
public final class WorkloadGenerator {

    private WorkloadGenerator() {
    }

    public static int[] targets(int[] sorted, int count, double successRatio, long seed) {
        int[] out = new int[count];
        int n = sorted.length;
        SplittableRandom rnd = new SplittableRandom(seed);
        for (int i = 0; i < count; i++) {
            if (n > 0 && rnd.nextDouble() < successRatio) {
                out[i] = sorted[rnd.nextInt(n)];
            } else {
                out[i] = missingValue(sorted, rnd);
            }
        }
        return out;
    }

    /** Returns a value that does not occur in the sorted array. */
    public static int missingValue(int[] a, SplittableRandom rnd) {
        int n = a.length;
        if (n == 0) {
            return rnd.nextInt(1000);
        }
        if (rnd.nextDouble() < 0.85) {
            for (int attempt = 0; attempt < 64; attempt++) {
                int i = rnd.nextInt(Math.max(1, n - 1));
                if (i + 1 >= n) {
                    break;
                }
                long gap = (long) a[i + 1] - a[i];
                if (gap > 1) {
                    long v = a[i] + 1 + rnd.nextLong(gap - 1);
                    return (int) v;
                }
            }
        }
        // outside the value range
        boolean below = rnd.nextBoolean();
        if (below && a[0] > Integer.MIN_VALUE) {
            long span = Math.max(1, Math.min(1000L, (long) a[0] - Integer.MIN_VALUE));
            return (int) (a[0] - 1 - rnd.nextLong(span));
        }
        if (a[n - 1] < Integer.MAX_VALUE) {
            long span = Math.max(1, Math.min(1000L, (long) Integer.MAX_VALUE - a[n - 1]));
            return (int) (a[n - 1] + 1 + rnd.nextLong(span));
        }
        if (a[0] > Integer.MIN_VALUE) {
            return a[0] - 1;
        }
        // array spans the full int range: scan for any gap
        for (int i = 0; i + 1 < n; i++) {
            if ((long) a[i + 1] - a[i] > 1) {
                return a[i] + 1;
            }
        }
        throw new IllegalStateException("Array përmban çdo vlerë të mundshme");
    }

    public static boolean contains(int[] sorted, int key) {
        return Arrays.binarySearch(sorted, key) >= 0;
    }
}
