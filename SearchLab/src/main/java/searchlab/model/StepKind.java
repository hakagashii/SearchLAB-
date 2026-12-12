package searchlab.model;

/** Type of a single trace step. */
public enum StepKind {
    /** Initial state before the first probe. */
    INIT,
    /** An element is inspected (probe + equality comparison). */
    PROBE,
    /** The search interval is updated after an ordering comparison. */
    DECISION,
    /** A range was identified (Exponential Search, end of stage 1). */
    RANGE,
    /** The target was found. */
    FOUND,
    /** The search finished without finding the target. */
    NOT_FOUND
}
