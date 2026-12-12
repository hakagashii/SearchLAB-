package searchlab.utils;

import java.util.Locale;

/** Number formatting in Albanian style: space as thousands separator, comma as decimal separator. */
public final class Fmt {

    private Fmt() {
    }

    public static String num(long v) {
        return String.format(Locale.ROOT, "%,d", v).replace(',', ' ');
    }

    public static String dec(double v, int digits) {
        String s = String.format(Locale.ROOT, "%,." + digits + "f", v);
        // swap separators: 1,234.56 -> 1 234,56
        return s.replace(',', ' ').replace('.', ',');
    }

    /** Adaptive precision for chart values. */
    public static String smart(double v) {
        double a = Math.abs(v);
        if (a >= 1000) {
            return dec(v, 0);
        }
        if (a >= 100) {
            return dec(v, 1);
        }
        if (a >= 10) {
            return dec(v, 2);
        }
        return dec(v, 2);
    }

    public static String millis(long nanos) {
        return dec(nanos / 1e6, nanos >= 10_000_000_000L ? 0 : 1) + " ms";
    }
}
