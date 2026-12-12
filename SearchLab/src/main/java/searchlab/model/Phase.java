package searchlab.model;

/** Execution phase of a traced search, shown as a badge in the Visual Lab. */
public enum Phase {
    INIT("Fillimi"),
    BINARY("Binary Search"),
    INTERPOLATION("Vlerësim me interpolim"),
    EXPANSION("Faza 1 · Zgjerimi eksponencial"),
    BINARY_STAGE2("Faza 2 · Binary Search"),
    DONE("Përfundimi");

    private final String label;

    Phase(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
