package searchlab.utils;

import java.util.ArrayList;
import java.util.List;

/** Parses and validates user-entered integer arrays and target values, with Albanian error messages. */
public final class ArrayParser {

    public static final int MAX_CUSTOM_LENGTH = 200;

    private ArrayParser() {
    }

    /** Result of parsing a custom array. */
    public static final class Result {
        public final int[] values;
        public final String error;
        /** -1 if sorted, otherwise the first index i with a[i] &gt; a[i+1]. */
        public final int unsortedAt;

        Result(int[] values, String error, int unsortedAt) {
            this.values = values;
            this.error = error;
            this.unsortedAt = unsortedAt;
        }

        public boolean ok() {
            return error == null;
        }

        public boolean parsedButUnsorted() {
            return values != null && unsortedAt >= 0;
        }
    }

    public static Result parseArray(String text) {
        if (text == null || text.isBlank()) {
            return new Result(null, "Array është bosh. Shkruani të paktën një numër të plotë, p.sh. 3, 8, 15, 21.", -1);
        }
        String[] tokens = text.trim().split("[\\s,;]+");
        List<Integer> list = new ArrayList<>();
        int position = 0;
        for (String raw : tokens) {
            if (raw.isEmpty()) {
                continue;
            }
            position++;
            String tok = raw.replace('−', '-');
            Integer v = parseIntOrNull(tok);
            if (v == null) {
                if (tok.matches("[+-]?\\d+")) {
                    return new Result(null, "Vlera \"" + raw + "\" (pozicioni " + position + ") del jashtë kufijve të int ("
                            + Integer.MIN_VALUE + " … " + Integer.MAX_VALUE + ").", -1);
                }
                return new Result(null, "Vlera \"" + raw + "\" (pozicioni " + position
                        + ") nuk është numër i plotë i vlefshëm. Përdorni vetëm shifra, shenjën − dhe presje ose hapësira si ndarës.", -1);
            }
            list.add(v);
            if (list.size() > MAX_CUSTOM_LENGTH) {
                return new Result(null, "Array i personalizuar mund të ketë deri në " + MAX_CUSTOM_LENGTH + " elemente për vizualizim.", -1);
            }
        }
        if (list.isEmpty()) {
            return new Result(null, "Array është bosh. Shkruani të paktën një numër të plotë.", -1);
        }
        int[] a = new int[list.size()];
        for (int i = 0; i < a.length; i++) {
            a[i] = list.get(i);
        }
        for (int i = 0; i + 1 < a.length; i++) {
            if (a[i] > a[i + 1]) {
                return new Result(a, "Array nuk është i renditur: a[" + i + "] = " + a[i] + " > a[" + (i + 1) + "] = " + a[i + 1]
                        + ". Të tre algoritmet kërkojnë array të renditur në rend rritës.", i);
            }
        }
        return new Result(a, null, -1);
    }

    /** Parses a target value; returns null if invalid. */
    public static Integer parseIntOrNull(String text) {
        if (text == null) {
            return null;
        }
        String t = text.trim().replace('−', '-');
        if (!t.matches("[+-]?\\d{1,11}")) {
            return null;
        }
        try {
            long v = Long.parseLong(t);
            if (v < Integer.MIN_VALUE || v > Integer.MAX_VALUE) {
                return null;
            }
            return (int) v;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String targetError(String text) {
        if (text == null || text.isBlank()) {
            return "Shkruani vlerën e kërkuar (target).";
        }
        String t = text.trim().replace('−', '-');
        if (t.matches("[+-]?\\d+")) {
            return "Target-i del jashtë kufijve të int (" + Integer.MIN_VALUE + " … " + Integer.MAX_VALUE + ").";
        }
        return "Target-i \"" + text.trim() + "\" nuk është numër i plotë i vlefshëm.";
    }

    public static String join(int[] a) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < a.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(a[i]);
        }
        return sb.toString();
    }
}
