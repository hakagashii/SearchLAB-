package searchlab.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper used by the algorithm implementations to record trace steps.
 * The counter is shared with the algorithm so that every step stores the exact
 * cumulative number of probes and key comparisons performed so far.
 */
public final class TraceBuilder {
    private final String algorithmName;
    private final int[] array;
    private final int key;
    private final List<SearchStep> steps = new ArrayList<>();
    public final Counter counter = new Counter();

    public TraceBuilder(String algorithmName, int[] array, int key) {
        this.algorithmName = algorithmName;
        this.array = array.clone();
        this.key = key;
    }

    public int n() {
        return array.length;
    }

    public StepDraft step(StepKind kind, Phase phase) {
        return new StepDraft(this, kind, phase);
    }

    public SearchTrace build(int result) {
        return new SearchTrace(algorithmName, array, key, new ArrayList<>(steps), result, counter.probes, counter.comparisons);
    }

    /** Fluent draft of a step. Defaults: no interval, nothing muted, no probe. */
    public static final class StepDraft {
        private final TraceBuilder owner;
        final StepKind kind;
        final Phase phase;
        int lo = -1, hi = -1;
        int mutedBelow = 0, mutedAbove = Integer.MAX_VALUE;
        int probe = -1;
        String probeLabel = "";
        int bound = -1;
        int result = -1;
        int codeLine = -1;
        String title = "";
        String message = "";
        String formula = "";

        StepDraft(TraceBuilder owner, StepKind kind, Phase phase) {
            this.owner = owner;
            this.kind = kind;
            this.phase = phase;
        }

        /** Sets the active interval and mutes everything outside it. */
        public StepDraft interval(int lo, int hi) {
            this.lo = lo;
            this.hi = hi;
            this.mutedBelow = lo;
            this.mutedAbove = hi;
            return this;
        }

        public StepDraft active(int lo, int hi) {
            this.lo = lo;
            this.hi = hi;
            return this;
        }

        public StepDraft muted(int below, int above) {
            this.mutedBelow = below;
            this.mutedAbove = above;
            return this;
        }

        /** Mutes every element (used for final states). */
        public StepDraft allMuted() {
            this.lo = -1;
            this.hi = -1;
            this.mutedBelow = Integer.MAX_VALUE;
            this.mutedAbove = -1;
            return this;
        }

        public StepDraft probe(int index, String label) {
            this.probe = index;
            this.probeLabel = label;
            return this;
        }

        public StepDraft bound(int b) {
            this.bound = b;
            return this;
        }

        public StepDraft result(int r) {
            this.result = r;
            return this;
        }

        public StepDraft line(int codeLine) {
            this.codeLine = codeLine;
            return this;
        }

        public StepDraft title(String t) {
            this.title = t;
            return this;
        }

        public StepDraft msg(String m) {
            this.message = m;
            return this;
        }

        public StepDraft formula(String f) {
            this.formula = f;
            return this;
        }

        public void commit() {
            owner.steps.add(new SearchStep(this, owner.counter.probes, owner.counter.comparisons));
        }
    }
}
