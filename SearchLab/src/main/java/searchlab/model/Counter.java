package searchlab.model;

/**
 * Collects the two metrics used throughout SearchLab.
 *
 * <ul>
 *   <li><b>probe</b>: one inspection of an array element at a position chosen by the algorithm
 *       (mid in Binary Search, pos in Interpolation Search, a[0] / a[bound] / mid in Exponential Search).</li>
 *   <li><b>key comparison</b>: one relational test between the target key and an array element
 *       ({@code ==}, {@code <}, {@code >}). Interpolation Search also counts its two boundary tests
 *       {@code key < a[low]} and {@code key > a[high]}. Comparisons between two array elements
 *       (e.g. {@code a[high] == a[low]}) and index comparisons are not key comparisons.</li>
 * </ul>
 */
public final class Counter {
    public long probes;
    public long comparisons;

    public void reset() {
        probes = 0;
        comparisons = 0;
    }
}
