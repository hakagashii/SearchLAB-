package searchlab.model;

import java.util.Collections;
import java.util.List;

/** Complete, replayable record of one search execution. */
public final class SearchTrace {
    public final String algorithmName;
    private final int[] array;
    public final int key;
    private final List<SearchStep> steps;
    public final int result;
    public final long probes;
    public final long comparisons;

    SearchTrace(String algorithmName, int[] array, int key, List<SearchStep> steps, int result, long probes, long comparisons) {
        this.algorithmName = algorithmName;
        this.array = array;
        this.key = key;
        this.steps = Collections.unmodifiableList(steps);
        this.result = result;
        this.probes = probes;
        this.comparisons = comparisons;
    }

    public int[] array() {
        return array.clone();
    }

    public int length() {
        return array.length;
    }

    public int valueAt(int i) {
        return array[i];
    }

    public List<SearchStep> steps() {
        return steps;
    }

    public int size() {
        return steps.size();
    }

    public SearchStep step(int i) {
        return steps.get(i);
    }

    public boolean found() {
        return result >= 0;
    }
}
