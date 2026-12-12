package searchlab.algorithms;

import searchlab.model.Counter;
import searchlab.model.Phase;
import searchlab.model.SearchTrace;
import searchlab.model.StepKind;
import searchlab.model.TraceBuilder;

/**
 * Exponential (galloping) Search.
 * Stage 1 doubles {@code bound} while a[bound] &lt; key; stage 2 runs Binary Search on
 * [⌊bound/2⌋ + 1, min(bound, n − 1)]. Doubling is protected against int overflow.
 */
public final class ExponentialSearch implements SearchAlgorithm {

    static final String[] PSEUDO = {
            "ExponentialSearch(A, key):",
            "  if n = 0: return −1",
            "  if A[0] = key: return 0",
            "  bound ← 1",
            "  while bound < n and A[bound] < key:",
            "    bound ← 2 · bound",
            "  low ← ⌊bound/2⌋ + 1;  high ← min(bound, n−1)",
            "  // Faza 2: Binary Search në [low, high]",
            "  while low ≤ high:",
            "    mid ← low + ⌊(high − low) / 2⌋",
            "    if A[mid] = key: return mid",
            "    if A[mid] < key: low ← mid + 1",
            "    else: high ← mid − 1",
            "  return −1"
    };
    private static final int[] STAGE2_LINES = {9, 10, 11, 12, 13};

    @Override
    public String name() {
        return "Exponential Search";
    }

    @Override
    public String[] pseudocode() {
        return PSEUDO.clone();
    }

    static int nextBound(int bound) {
        return bound > (Integer.MAX_VALUE >> 1) ? Integer.MAX_VALUE : bound << 1;
    }

    @Override
    public int search(int[] a, int key) {
        int n = a.length;
        if (n == 0) {
            return -1;
        }
        if (a[0] == key) {
            return 0;
        }
        int bound = 1;
        while (bound < n && a[bound] < key) {
            bound = nextBound(bound);
        }
        return BinarySearch.range(a, key, (bound >>> 1) + 1, Math.min(bound, n - 1));
    }

    @Override
    public int searchCounted(int[] a, int key, Counter c) {
        int n = a.length;
        if (n == 0) {
            return -1;
        }
        c.probes++;
        c.comparisons++;
        if (a[0] == key) {
            return 0;
        }
        int bound = 1;
        while (bound < n) {
            c.probes++;
            c.comparisons++;
            if (a[bound] < key) {
                bound = nextBound(bound);
            } else {
                break;
            }
        }
        return BinarySearch.rangeCounted(a, key, (bound >>> 1) + 1, Math.min(bound, n - 1), c);
    }

    @Override
    public SearchTrace trace(int[] a, int key) {
        TraceBuilder t = new TraceBuilder(name(), a, key);
        Counter c = t.counter;
        int n = a.length;
        if (n == 0) {
            t.step(StepKind.NOT_FOUND, Phase.DONE).allMuted().line(1)
                    .title("Array është bosh")
                    .msg("Array nuk ka asnjë element, prandaj target = " + key + " nuk mund të gjendet.")
                    .formula("n = 0  →  return −1").commit();
            return t.build(-1);
        }
        t.step(StepKind.INIT, Phase.INIT).active(0, n - 1).muted(0, n - 1).line(0)
                .title("Fillimi i Exponential Search")
                .msg("Algoritmi punon në dy faza: (1) dyfishon bound derisa të gjejë një interval që mund ta përmbajë target-in; (2) ekzekuton Binary Search vetëm brenda atij intervali.")
                .formula("target = " + key + ",  n = " + n).commit();

        c.probes++;
        c.comparisons++;
        int v0 = a[0];
        t.step(StepKind.PROBE, Phase.EXPANSION).active(0, 0).muted(0, n - 1).probe(0, "a[0]").line(2)
                .title("Kontrollohet a[0]")
                .msg("Algoritmi po kontrollon elementin e parë: a[0] = " + v0 + ". Nëse është i barabartë me target, kërkimi përfundon menjëherë.")
                .formula("A[0] = " + v0 + (v0 == key ? " = " : " ≠ ") + key).commit();
        if (v0 == key) {
            t.step(StepKind.FOUND, Phase.DONE).allMuted().probe(0, "a[0]").result(0).line(2)
                    .title("Elementi u gjet")
                    .msg("a[0] = " + v0 + " është i barabartë me target. Elementi u gjet me sukses në index 0.")
                    .formula("A[0] = key   →   return 0").commit();
            return t.build(0);
        }

        int bound = 1;
        while (bound < n) {
            c.probes++;
            c.comparisons++;
            int v = a[bound];
            int prev = bound >>> 1;
            if (v < key) {
                int next = nextBound(bound);
                t.step(StepKind.PROBE, Phase.EXPANSION).active(prev + 1, bound).muted(prev + 1, n - 1)
                        .probe(bound, "bound").bound(bound).line(5)
                        .title("Zgjerim: bound = " + bound)
                        .msg("Algoritmi po kontrollon elementin në index " + bound + ": a[" + bound + "] = " + v + " < " + key
                                + ". Target-i ndodhet më djathtas, prandaj bound dyfishohet nga " + bound + " në " + next + ".")
                        .formula("A[" + bound + "] = " + v + " < " + key + "   →   bound = 2 · " + bound + " = " + next).commit();
                bound = next;
            } else {
                t.step(StepKind.PROBE, Phase.EXPANSION).active(prev + 1, bound).muted(prev + 1, n - 1)
                        .probe(bound, "bound").bound(bound).line(4)
                        .title("Zgjerimi ndalon: bound = " + bound)
                        .msg("Algoritmi po kontrollon elementin në index " + bound + ": a[" + bound + "] = " + v + " ≥ " + key
                                + ". Target-i, nëse ekziston, ndodhet në intervalin (" + prev + ", " + bound + "]. Zgjerimi ndalon.")
                        .formula("A[" + bound + "] = " + v + " ≥ " + key + "   →   ndalo zgjerimin").commit();
                break;
            }
        }
        int lo = (bound >>> 1) + 1;
        int hi = Math.min(bound, n - 1);
        String why = bound >= n
                ? "bound = " + bound + " ≥ n = " + n + ", prandaj kufiri i sipërm kufizohet në n − 1 = " + (n - 1) + ". "
                : "";
        t.step(StepKind.RANGE, Phase.BINARY_STAGE2).interval(lo, hi).bound(Math.min(bound, n - 1)).line(6)
                .title("Faza 1 përfundoi")
                .msg(why + "Intervali [" + lo + ", " + hi + "] u identifikua. Fillon Faza 2: Binary Search vetëm brenda këtij intervali.")
                .formula("low = ⌊" + bound + " / 2⌋ + 1 = " + lo + ",   high = min(" + bound + ", " + (n - 1) + ") = " + hi).commit();
        int r = BinarySearch.traceRange(t, a, key, lo, hi, Phase.BINARY_STAGE2, STAGE2_LINES);
        return t.build(r);
    }
}
