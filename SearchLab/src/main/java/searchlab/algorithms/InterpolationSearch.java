package searchlab.algorithms;

import searchlab.model.Counter;
import searchlab.model.Phase;
import searchlab.model.SearchTrace;
import searchlab.model.StepKind;
import searchlab.model.TraceBuilder;

/**
 * Interpolation Search. The position estimate uses 64-bit arithmetic, so it cannot overflow for any
 * int values, and the equal-boundary case (a[high] == a[low]) avoids division by zero.
 * Because key lies in [a[low], a[high]], the estimate always satisfies low ≤ pos ≤ high.
 */
public final class InterpolationSearch implements SearchAlgorithm {

    static final String[] PSEUDO = {
            "InterpolationSearch(A, key):",
            "  low ← 0;  high ← n − 1",
            "  while low ≤ high ∧ A[low] ≤ key ≤ A[high]:",
            "    if A[high] = A[low]: pos ← low",
            "    else: pos ← low + ⌊(key−A[low])·(high−low)",
            "                        / (A[high]−A[low])⌋",
            "    if A[pos] = key: return pos",
            "    if A[pos] < key: low ← pos + 1",
            "    else: high ← pos − 1",
            "  return −1"
    };

    @Override
    public String name() {
        return "Interpolation Search";
    }

    @Override
    public String[] pseudocode() {
        return PSEUDO.clone();
    }

    /** Estimated position; requires a[lo] ≤ key ≤ a[hi] and lo ≤ hi. */
    static int estimate(int[] a, int key, int lo, int hi) {
        int alo = a[lo];
        int ahi = a[hi];
        if (ahi == alo) {
            return lo;
        }
        long num = ((long) key - alo) * (long) (hi - lo);
        long den = (long) ahi - alo;
        return lo + (int) (num / den);
    }

    @Override
    public int search(int[] a, int key) {
        int lo = 0;
        int hi = a.length - 1;
        while (lo <= hi && key >= a[lo] && key <= a[hi]) {
            int pos = estimate(a, key, lo, hi);
            int v = a[pos];
            if (v == key) {
                return pos;
            }
            if (v < key) {
                lo = pos + 1;
            } else {
                hi = pos - 1;
            }
        }
        return -1;
    }

    @Override
    public int searchCounted(int[] a, int key, Counter c) {
        int lo = 0;
        int hi = a.length - 1;
        while (lo <= hi) {
            c.comparisons++;
            if (key < a[lo]) {
                break;
            }
            c.comparisons++;
            if (key > a[hi]) {
                break;
            }
            int pos = estimate(a, key, lo, hi);
            c.probes++;
            int v = a[pos];
            c.comparisons++;
            if (v == key) {
                return pos;
            }
            c.comparisons++;
            if (v < key) {
                lo = pos + 1;
            } else {
                hi = pos - 1;
            }
        }
        return -1;
    }

    @Override
    public SearchTrace trace(int[] a, int key) {
        TraceBuilder t = new TraceBuilder(name(), a, key);
        Counter c = t.counter;
        int n = a.length;
        if (n == 0) {
            t.step(StepKind.NOT_FOUND, Phase.DONE).allMuted().line(9)
                    .title("Array është bosh")
                    .msg("Array nuk ka asnjë element, prandaj target = " + key + " nuk mund të gjendet.")
                    .formula("n = 0  →  return −1").commit();
            return t.build(-1);
        }
        int lo = 0;
        int hi = n - 1;
        t.step(StepKind.INIT, Phase.INIT).interval(lo, hi).line(1)
                .title("Fillimi i Interpolation Search")
                .msg("Në vend që të zgjedhë mesin, algoritmi vlerëson ku duhet të jetë target-i duke supozuar se vlerat rriten afërsisht në mënyrë lineare midis a[low] dhe a[high].")
                .formula("low = 0,  high = " + hi + ",  target = " + key).commit();
        int lastProbe = -1;
        while (lo <= hi) {
            c.comparisons++;
            if (key < a[lo]) {
                t.step(StepKind.NOT_FOUND, Phase.DONE).allMuted().probe(lastProbe, "pos").line(9)
                        .title("Target jashtë intervalit")
                        .msg("target = " + key + " < a[low] = a[" + lo + "] = " + a[lo]
                                + ". Vlera e kërkuar është jashtë intervalit aktual të vlerave. Elementi nuk ekziston në array.")
                        .formula("key < A[low]   →   return −1").commit();
                return t.build(-1);
            }
            c.comparisons++;
            if (key > a[hi]) {
                t.step(StepKind.NOT_FOUND, Phase.DONE).allMuted().probe(lastProbe, "pos").line(9)
                        .title("Target jashtë intervalit")
                        .msg("target = " + key + " > a[high] = a[" + hi + "] = " + a[hi]
                                + ". Vlera e kërkuar është jashtë intervalit aktual të vlerave. Elementi nuk ekziston në array.")
                        .formula("key > A[high]   →   return −1").commit();
                return t.build(-1);
            }
            int pos = estimate(a, key, lo, hi);
            String formula;
            int line;
            if (a[hi] == a[lo]) {
                formula = "A[high] = A[low] = " + a[lo] + "  →  pjesëtimi me zero shmanget:  pos = low = " + pos;
                line = 3;
            } else {
                formula = "pos = " + lo + " + ⌊(" + key + " − " + a[lo] + ")·(" + hi + " − " + lo + ") / ("
                        + a[hi] + " − " + a[lo] + ")⌋ = " + pos;
                line = 4;
            }
            c.probes++;
            int v = a[pos];
            c.comparisons++;
            lastProbe = pos;
            t.step(StepKind.PROBE, Phase.INTERPOLATION).interval(lo, hi).probe(pos, "pos").line(line)
                    .title("Pozicioni i vlerësuar: " + pos)
                    .msg("Kushti a[" + lo + "] = " + a[lo] + " ≤ " + key + " ≤ a[" + hi + "] = " + a[hi]
                            + " plotësohet. Algoritmi po kontrollon elementin në index " + pos + ": a[" + pos + "] = " + v + ".")
                    .formula(formula).commit();
            if (v == key) {
                t.step(StepKind.FOUND, Phase.DONE).allMuted().probe(pos, "pos").result(pos).line(6)
                        .title("Elementi u gjet")
                        .msg("a[" + pos + "] = " + v + " është i barabartë me target. Elementi u gjet me sukses në index " + pos + ".")
                        .formula("a[" + pos + "] = " + key + "   →   return " + pos).commit();
                return t.build(pos);
            }
            c.comparisons++;
            if (v < key) {
                int nlo = pos + 1;
                t.step(StepKind.DECISION, Phase.INTERPOLATION).interval(nlo, hi).line(7)
                        .title("Vazhdo djathtas")
                        .msg("a[" + pos + "] = " + v + " < " + key + ": vlerësimi ra pak majtas. Vlera e kërkuar është më e madhe, prandaj kërkimi vazhdon djathtas. "
                                + BinarySearch.intervalNote(nlo, hi))
                        .formula("low = pos + 1 = " + nlo + "   →   [" + nlo + ", " + hi + "]").commit();
                lo = nlo;
            } else {
                int nhi = pos - 1;
                t.step(StepKind.DECISION, Phase.INTERPOLATION).interval(lo, nhi).line(8)
                        .title("Vazhdo majtas")
                        .msg("a[" + pos + "] = " + v + " > " + key + ": vlerësimi ra pak djathtas. Vlera e kërkuar është më e vogël, prandaj kërkimi vazhdon majtas. "
                                + BinarySearch.intervalNote(lo, nhi))
                        .formula("high = pos − 1 = " + nhi + "   →   [" + lo + ", " + nhi + "]").commit();
                hi = nhi;
            }
        }
        t.step(StepKind.NOT_FOUND, Phase.DONE).allMuted().probe(lastProbe, "pos").line(9)
                .title("Elementi nuk u gjet")
                .msg("low = " + lo + " > high = " + hi + ", pra intervali i kërkimit është bosh. Elementi " + key + " nuk ekziston në array.")
                .formula("low > high   →   return −1").commit();
        return t.build(-1);
    }
}
