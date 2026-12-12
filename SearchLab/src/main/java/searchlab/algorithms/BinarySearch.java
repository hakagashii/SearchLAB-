package searchlab.algorithms;

import searchlab.model.Counter;
import searchlab.model.Phase;
import searchlab.model.SearchTrace;
import searchlab.model.StepKind;
import searchlab.model.TraceBuilder;

/** Iterative Binary Search. mid is computed without overflow. */
public final class BinarySearch implements SearchAlgorithm {

    static final String[] PSEUDO = {
            "BinarySearch(A, key):",
            "  low ← 0;  high ← n − 1",
            "  while low ≤ high:",
            "    mid ← low + ⌊(high − low) / 2⌋",
            "    if A[mid] = key: return mid",
            "    if A[mid] < key: low ← mid + 1",
            "    else: high ← mid − 1",
            "  return −1"
    };
    /** Line map: probe, found, go-right, go-left, not-found. */
    private static final int[] LINES = {3, 4, 5, 6, 7};

    @Override
    public String name() {
        return "Binary Search";
    }

    @Override
    public String[] pseudocode() {
        return PSEUDO.clone();
    }

    @Override
    public int search(int[] a, int key) {
        return range(a, key, 0, a.length - 1);
    }

    static int range(int[] a, int key, int lo, int hi) {
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int v = a[mid];
            if (v == key) {
                return mid;
            }
            if (v < key) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return -1;
    }

    @Override
    public int searchCounted(int[] a, int key, Counter c) {
        return rangeCounted(a, key, 0, a.length - 1, c);
    }

    static int rangeCounted(int[] a, int key, int lo, int hi, Counter c) {
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            c.probes++;
            int v = a[mid];
            c.comparisons++;
            if (v == key) {
                return mid;
            }
            c.comparisons++;
            if (v < key) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return -1;
    }

    @Override
    public SearchTrace trace(int[] a, int key) {
        TraceBuilder t = new TraceBuilder(name(), a, key);
        int n = a.length;
        if (n == 0) {
            t.step(StepKind.NOT_FOUND, Phase.DONE).allMuted().line(7)
                    .title("Array është bosh")
                    .msg("Array nuk ka asnjë element, prandaj target = " + key + " nuk mund të gjendet.")
                    .formula("n = 0  →  return −1").commit();
            return t.build(-1);
        }
        t.step(StepKind.INIT, Phase.INIT).interval(0, n - 1).line(1)
                .title("Fillimi i Binary Search")
                .msg("Kërkimi fillon me gjithë array-n. low = 0 dhe high = " + (n - 1)
                        + ". Në çdo hap kontrollohet elementi në mes dhe gjysma që nuk mund ta përmbajë target-in eliminohet.")
                .formula("low = 0,  high = n − 1 = " + (n - 1) + ",  target = " + key).commit();
        int r = traceRange(t, a, key, 0, n - 1, Phase.BINARY, LINES);
        return t.build(r);
    }

    /**
     * Records a Binary Search on a[lo..hi]. Also used by Exponential Search for its second stage,
     * so its counting is identical to {@link #rangeCounted}.
     */
    static int traceRange(TraceBuilder t, int[] a, int key, int lo, int hi, Phase phase, int[] lines) {
        Counter c = t.counter;
        int lastProbe = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            c.probes++;
            int v = a[mid];
            c.comparisons++;
            lastProbe = mid;
            t.step(StepKind.PROBE, phase).interval(lo, hi).probe(mid, "mid").line(lines[0])
                    .title("Kontrollohet index " + mid)
                    .msg("Algoritmi po kontrollon elementin në index " + mid + ": a[" + mid + "] = " + v
                            + ". Ky element krahasohet me target = " + key + ".")
                    .formula("mid = low + ⌊(high − low) / 2⌋ = " + lo + " + ⌊(" + hi + " − " + lo + ") / 2⌋ = " + mid)
                    .commit();
            if (v == key) {
                t.step(StepKind.FOUND, Phase.DONE).allMuted().probe(mid, "mid").result(mid).line(lines[1])
                        .title("Elementi u gjet")
                        .msg("a[" + mid + "] = " + v + " është i barabartë me target. Elementi u gjet me sukses në index " + mid + ".")
                        .formula("a[" + mid + "] = " + key + "   →   return " + mid).commit();
                return mid;
            }
            c.comparisons++;
            if (v < key) {
                int nlo = mid + 1;
                t.step(StepKind.DECISION, phase).interval(nlo, hi).line(lines[2])
                        .title("Vazhdo djathtas")
                        .msg("a[" + mid + "] = " + v + " < " + key + ": vlera e kërkuar është më e madhe. Kërkimi vazhdon në pjesën e djathtë. "
                                + intervalNote(nlo, hi))
                        .formula("low = mid + 1 = " + nlo + "   →   [" + nlo + ", " + hi + "]").commit();
                lo = nlo;
            } else {
                int nhi = mid - 1;
                t.step(StepKind.DECISION, phase).interval(lo, nhi).line(lines[3])
                        .title("Vazhdo majtas")
                        .msg("a[" + mid + "] = " + v + " > " + key + ": vlera e kërkuar është më e vogël. Kërkimi vazhdon në pjesën e majtë. "
                                + intervalNote(lo, nhi))
                        .formula("high = mid − 1 = " + nhi + "   →   [" + lo + ", " + nhi + "]").commit();
                hi = nhi;
            }
        }
        t.step(StepKind.NOT_FOUND, Phase.DONE).allMuted().probe(lastProbe, "mid").line(lines[4])
                .title("Elementi nuk u gjet")
                .msg("low = " + lo + " > high = " + hi + ", pra intervali i kërkimit është bosh. Elementi " + key + " nuk ekziston në array.")
                .formula("low > high   →   return −1").commit();
        return -1;
    }

    static String intervalNote(int lo, int hi) {
        if (lo > hi) {
            return "Intervali i kërkimit tani është bosh.";
        }
        int count = hi - lo + 1;
        return "Intervali i kërkimit u zvogëlua në [" + lo + ", " + hi + "] (" + count + (count == 1 ? " element)." : " elemente).");
    }
}
