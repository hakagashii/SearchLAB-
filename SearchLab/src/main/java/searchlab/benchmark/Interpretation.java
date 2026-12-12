package searchlab.benchmark;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import searchlab.algorithms.AlgorithmType;
import searchlab.data.Distribution;

/**
 * Builds a textual interpretation strictly from measured numbers. It states only facts present in the
 * report (values, ratios, rankings) and the standard caveats about timing measurements.
 */
public final class Interpretation {

    private Interpretation() {
    }

    /** Returns HTML paragraphs (body content only). */
    public static String html(BenchmarkReport rep) {
        StringBuilder sb = new StringBuilder();
        int[] sizes = rep.sizes();
        if (sizes.length == 0) {
            return "<p>Nuk ka rezultate.</p>";
        }
        int nMax = sizes[sizes.length - 1];
        int nMin = sizes[0];
        sb.append("<h3>Përfundime nga matjet (n = ").append(num(nMax)).append(")</h3>");
        boolean hasB = rep.algorithms().contains(AlgorithmType.BINARY);
        boolean hasI = rep.algorithms().contains(AlgorithmType.INTERPOLATION);
        boolean hasE = rep.algorithms().contains(AlgorithmType.EXPONENTIAL);
        sb.append("<ul>");
        for (Distribution d : rep.distributions()) {
            Optional<BenchmarkResult> b = rep.find(d, nMax, AlgorithmType.BINARY);
            Optional<BenchmarkResult> i = rep.find(d, nMax, AlgorithmType.INTERPOLATION);
            Optional<BenchmarkResult> e = rep.find(d, nMax, AlgorithmType.EXPONENTIAL);
            sb.append("<li><b>").append(d.label()).append(":</b> ");
            List<String> parts = new ArrayList<>();
            if (hasI && hasB && i.isPresent() && b.isPresent()) {
                double ip = i.get().avgProbes;
                double bp = b.get().avgProbes;
                if (ip < bp) {
                    parts.add("Interpolation Search kreu mesatarisht <b>" + dec(ip) + "</b> probes për kërkim, ndërsa Binary Search <b>"
                            + dec(bp) + "</b> (" + dec(bp / ip) + "× më pak probes).");
                } else if (ip > bp) {
                    parts.add("Interpolation Search kreu mesatarisht <b>" + dec(ip) + "</b> probes për kërkim, ndërsa Binary Search <b>"
                            + dec(bp) + "</b> (" + dec(ip / bp) + "× më shumë probes). Vlerësimi linear i pozicionit nuk përputhet mirë me formën e këtyre të dhënave.");
                } else {
                    parts.add("Interpolation Search dhe Binary Search kryen të njëjtin numër mesatar probes (" + dec(ip) + ").");
                }
                if (i.get().maxProbes > 4L * b.get().maxProbes) {
                    parts.add("Rasti më i keq i matur për Interpolation Search ishte <b>" + num(i.get().maxProbes)
                            + "</b> probes në një kërkim të vetëm (Binary Search: " + num(b.get().maxProbes) + ").");
                }
            }
            if (hasE && hasB && e.isPresent() && b.isPresent()) {
                double ep = e.get().avgProbes;
                double bp = b.get().avgProbes;
                parts.add("Exponential Search: <b>" + dec(ep) + "</b> probes mesatarisht (" + (ep >= bp ? dec(ep / bp) + "× e Binary Search" : dec(bp / ep) + "× më pak se Binary Search") + ").");
            }
            Optional<BenchmarkResult> fastest = rep.results().stream().filter(r -> r.distribution == d && r.n == nMax)
                    .min((x, y) -> Double.compare(x.medianNsPerSearch, y.medianNsPerSearch));
            fastest.ifPresent(f -> parts.add("Koha mediane më e ulët e matur: " + f.algorithm.displayName() + " (" + dec(f.medianNsPerSearch) + " ns/kërkim)."));
            sb.append(String.join(" ", parts)).append("</li>");
        }
        sb.append("</ul>");

        if (sizes.length > 1) {
            sb.append("<h3>Si ndryshon numri i probes me rritjen e n (").append(num(nMin)).append(" → ").append(num(nMax)).append(")</h3><ul>");
            double theoryB = log2(nMax) / log2(nMin);
            for (Distribution d : rep.distributions()) {
                List<String> parts = new ArrayList<>();
                for (AlgorithmType t : rep.algorithms()) {
                    Optional<BenchmarkResult> s = rep.find(d, nMin, t);
                    Optional<BenchmarkResult> l = rep.find(d, nMax, t);
                    if (s.isPresent() && l.isPresent() && s.get().avgProbes > 0) {
                        parts.add(t.displayName() + ": " + dec(s.get().avgProbes) + " → " + dec(l.get().avgProbes)
                                + " (×" + dec(l.get().avgProbes / s.get().avgProbes) + ")");
                    }
                }
                sb.append("<li><b>").append(d.label()).append(":</b> ").append(String.join("; ", parts)).append(".</li>");
            }
            sb.append("</ul><p>Për krahasim: kur n rritet nga ").append(num(nMin)).append(" në ").append(num(nMax))
                    .append(", log₂ n rritet ×").append(dec(theoryB))
                    .append(". Një rritje e ngjashme tregon sjellje logaritmike; një rritje shumë më e vogël përputhet me O(log log n), ndërsa një rritje afër ×")
                    .append(num(Math.round((double) nMax / nMin))).append(" tregon sjellje lineare.</p>");
        }

        // probe ranking vs time ranking
        int disagreements = 0;
        int groups = 0;
        for (Distribution d : rep.distributions()) {
            for (int n : sizes) {
                Optional<BenchmarkResult> byProbe = rep.results().stream().filter(r -> r.distribution == d && r.n == n)
                        .min((x, y) -> Double.compare(x.avgProbes, y.avgProbes));
                Optional<BenchmarkResult> byTime = rep.results().stream().filter(r -> r.distribution == d && r.n == n)
                        .min((x, y) -> Double.compare(x.medianNsPerSearch, y.medianNsPerSearch));
                if (byProbe.isPresent() && byTime.isPresent()) {
                    groups++;
                    if (byProbe.get().algorithm != byTime.get().algorithm) {
                        disagreements++;
                    }
                }
            }
        }
        sb.append("<h3>Probes kundrejt kohës reale</h3><p>Në ").append(disagreements).append(" nga ").append(groups)
                .append(" kombinime (shpërndarje × n), algoritmi me më pak probes <b>nuk</b> ishte edhe ai me kohën mediane më të ulët. ")
                .append("Një probe e Interpolation Search kushton më shumë se një probe e Binary Search (shumëzim dhe pjesëtim 64-bit), ")
                .append("prandaj numri i probes dhe koha nuk janë e njëjta masë.</p>");
        sb.append("<p><b>Kujdes metodologjik:</b> kohët janë matur me System.nanoTime() pas warm-up të JIT, me ")
                .append(rep.config.repetitions).append(" përsëritje dhe raportohet mediana. Ato varen nga procesori, cache, JVM dhe ngarkesa e sistemit; ")
                .append("diferencat e vogla (rreth 10% ose më pak) nuk duhen interpretuar si provë se një algoritëm është gjithmonë më i shpejtë. ")
                .append("Numri i probes dhe i krahasimeve është determinist dhe i përsëritshëm me të njëjtin seed (")
                .append(rep.config.seed).append(").</p>");
        sb.append("<p>Validimi i rezultateve: ").append(rep.allValidated
                ? "<span style='color:#22C55E'><b>i suksesshëm</b></span> — çdo index i kthyer u verifikua me një implementim referencë."
                : "<span style='color:#EF4444'><b>u gjetën mospërputhje</b></span>.").append("</p>");
        return sb.toString();
    }

    static String dec(double v) {
        if (v >= 100) {
            return String.format(Locale.ROOT, "%,.0f", v).replace(',', ' ');
        }
        return String.format(Locale.ROOT, "%.2f", v).replace('.', ',');
    }

    static String num(long v) {
        return String.format(Locale.ROOT, "%,d", v).replace(',', ' ');
    }

    private static double log2(double x) {
        return Math.log(x) / Math.log(2);
    }
}
