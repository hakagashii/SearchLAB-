package searchlab.algorithms;

import java.awt.Color;

/** The three algorithms compared by SearchLab, each with a fixed chart colour. */
public enum AlgorithmType {
    BINARY("Binary Search", "O(log n)", new Color(0x3B82F6), new BinarySearch()),
    INTERPOLATION("Interpolation Search", "O(log log n) mesatarisht · O(n) më keq", new Color(0x00D9FF), new InterpolationSearch()),
    EXPONENTIAL("Exponential Search", "O(log i) · O(log n)", new Color(0xA78BFA), new ExponentialSearch());

    private final String displayName;
    private final String complexity;
    private final Color color;
    private final SearchAlgorithm impl;

    AlgorithmType(String displayName, String complexity, Color color, SearchAlgorithm impl) {
        this.displayName = displayName;
        this.complexity = complexity;
        this.color = color;
        this.impl = impl;
    }

    public String displayName() {
        return displayName;
    }

    public String complexity() {
        return complexity;
    }

    public Color color() {
        return color;
    }

    public SearchAlgorithm impl() {
        return impl;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
