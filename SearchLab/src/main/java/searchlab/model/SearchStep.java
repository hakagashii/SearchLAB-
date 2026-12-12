package searchlab.model;

/**
 * Immutable snapshot of an algorithm's real internal state at one moment of execution.
 * The Visual Lab renders nothing that is not contained in a step.
 */
public final class SearchStep {
    public final StepKind kind;
    public final Phase phase;
    /** Active search interval (cyan). -1 when there is no active interval. */
    public final int lo;
    public final int hi;
    /** Elements with index &lt; mutedBelow or &gt; mutedAbove have been eliminated. */
    public final int mutedBelow;
    public final int mutedAbove;
    /** Currently inspected index (orange) or -1. */
    public final int probe;
    /** Name of the probe pointer: "mid", "pos", "bound" or "a[0]". */
    public final String probeLabel;
    /** Exponential Search bound marker or -1. */
    public final int bound;
    /** Index returned by the algorithm (FOUND step) or -1. */
    public final int result;
    /** Cumulative counters after this step. */
    public final long probes;
    public final long comparisons;
    /** Highlighted pseudocode line (0-based) or -1. */
    public final int codeLine;
    public final String title;
    public final String message;
    public final String formula;

    SearchStep(TraceBuilder.StepDraft d, long probes, long comparisons) {
        this.kind = d.kind;
        this.phase = d.phase;
        this.lo = d.lo;
        this.hi = d.hi;
        this.mutedBelow = d.mutedBelow;
        this.mutedAbove = d.mutedAbove;
        this.probe = d.probe;
        this.probeLabel = d.probeLabel;
        this.bound = d.bound;
        this.result = d.result;
        this.probes = probes;
        this.comparisons = comparisons;
        this.codeLine = d.codeLine;
        this.title = d.title;
        this.message = d.message;
        this.formula = d.formula;
    }

    public boolean isTerminal() {
        return kind == StepKind.FOUND || kind == StepKind.NOT_FOUND;
    }

    public boolean hasInterval() {
        return lo >= 0 && hi >= lo;
    }
}
