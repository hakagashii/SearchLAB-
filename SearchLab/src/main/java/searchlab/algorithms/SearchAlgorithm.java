package searchlab.algorithms;

import searchlab.model.Counter;
import searchlab.model.SearchTrace;

/**
 * A search algorithm on a sorted (non-decreasing) int array.
 * Every implementation offers three entry points that follow exactly the same logic:
 * <ol>
 *   <li>{@link #search} – plain version, used for timing in benchmarks;</li>
 *   <li>{@link #searchCounted} – counts probes and key comparisons;</li>
 *   <li>{@link #trace} – records every state for the step-by-step visualization.</li>
 * </ol>
 * All three return the same index for the same input (verified by the automated tests).
 * When the key occurs several times, any matching index may be returned.
 */
public interface SearchAlgorithm {

    String name();

    /** Returns an index i with a[i] == key, or -1. */
    int search(int[] a, int key);

    int searchCounted(int[] a, int key, Counter counter);

    SearchTrace trace(int[] a, int key);

    /** Pseudocode lines used by the Visual Lab and the theory section. */
    String[] pseudocode();
}
