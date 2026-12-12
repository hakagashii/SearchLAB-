package searchlab.data;

/** Distributions of sorted data studied by SearchLab. */
public enum Distribution {
    UNIFORM("Uniforme", "Vlerat shpërndahen afërsisht në mënyrë të barabartë në të gjithë intervalin numerik."),
    QUADRATIC("Kuadratike", "Vlera = u² · R për u uniforme në [0, 1): boshllëqet rriten drejt fundit të array-t (jo-uniforme)."),
    CLUSTERED("E grupuar", "Vlerat përqendrohen në disa grupe (clusters) të ngushta, me boshllëqe të mëdha midis tyre."),
    OUTLIER("Me vlerë ekstreme", "Të gjitha vlerat janë uniforme në një interval të vogël, përveç elementit të fundit që është shumë i madh (outlier).");

    private final String label;
    private final String description;

    Distribution(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String label() {
        return label;
    }

    public String description() {
        return description;
    }

    @Override
    public String toString() {
        return label;
    }
}
