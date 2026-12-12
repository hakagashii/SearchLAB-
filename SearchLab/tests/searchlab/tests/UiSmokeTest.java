package searchlab.tests;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.AbstractButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import searchlab.app.SearchLabApp;
import searchlab.ui.MainFrame;
import searchlab.ui.components.BlueButton;
import searchlab.ui.components.WrapText;

/**
 * GUI smoke test: drives the real Swing components (needs a display).
 * Covers repeated Start/Pause/Reset, algorithm switching during execution, invalid input,
 * unsorted custom arrays, window resizing while animating and a benchmark started from the UI.
 */
public final class UiSmokeTest {

    private static final AtomicReference<Throwable> EDT_ERROR = new AtomicReference<>();
    private static int checks;

    private UiSmokeTest() {
    }

    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> EDT_ERROR.compareAndSet(null, e));
        MainFrame[] fr = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            SearchLabApp.installDefaults();
            fr[0] = new MainFrame();
            fr[0].setVisible(true);
        });
        MainFrame f = fr[0];
        Thread.sleep(800);

        // repeated Start / Pause / Reset
        for (int i = 0; i < 15; i++) {
            click(f.visualLab, i % 3 == 0 ? "Start" : i % 3 == 1 ? "Pause" : "Reset");
            Thread.sleep(40);
        }
        // fast playback to completion
        onEdt(() -> {
            for (Component c : all(f.visualLab)) {
                if (c instanceof javax.swing.JSlider s) {
                    s.setValue(10);
                }
            }
        });
        click(f.visualLab, "Start");
        Thread.sleep(3500);
        check(textExists(f.visualLab, "Rinis"), "start button turns into restart at the end");

        // switch algorithm during execution
        click(f.visualLab, "Rinis");
        Thread.sleep(250);
        onEdt(() -> {
            for (Component c : all(f.visualLab)) {
                if (c instanceof searchlab.ui.components.OptionList ol) {
                    ol.setSelected(2, true);
                }
            }
        });
        Thread.sleep(150);
        check(textExists(f.visualLab, "Start"), "switching algorithm resets playback");
        for (int i = 0; i < 12; i++) {
            click(f.visualLab, "Next Step");
        }
        click(f.visualLab, "Prapa");

        // resize while animating
        click(f.visualLab, "Start");
        for (int w = 1180; w <= 1500; w += 80) {
            final int ww = w;
            onEdt(() -> f.setSize(ww, 760 + (ww - 1180) / 4));
            Thread.sleep(120);
        }

        // invalid target
        JTextField[] fields = textFields(f.visualLab);
        JTextField target = fields[fields.length - 1];
        onEdt(() -> target.setText("12abc"));
        click(f.visualLab, "Start");
        Thread.sleep(100);
        check(wrapTextContains(f.visualLab, "nuk është numër i plotë"), "invalid target reported in Albanian");

        // unsorted custom array: not applied silently, explicit sort offered
        JTextField custom = fields[1];
        onEdt(() -> custom.setText("9, 3, 7, 1"));
        click(f.visualLab, "Apliko");
        Thread.sleep(100);
        check(wrapTextContains(f.visualLab, "nuk është i renditur"), "unsorted array reported");
        check(onEdtGet(() -> custom.getText()).equals("9, 3, 7, 1"), "unsorted array not modified silently");
        click(f.visualLab, "Rendite dhe përdore");
        Thread.sleep(100);
        check(onEdtGet(() -> custom.getText()).equals("1, 3, 7, 9"), "array sorted only on explicit request");
        onEdt(() -> target.setText("7"));
        click(f.visualLab, "Start");
        Thread.sleep(3000);
        check(textExists(f.visualLab, "Rinis"), "custom array search completes");

        // invalid characters in custom array
        onEdt(() -> custom.setText("1, 2, x"));
        click(f.visualLab, "Apliko");
        Thread.sleep(100);
        check(wrapTextContains(f.visualLab, "nuk është numër i plotë"), "invalid array token reported");

        // benchmark from the UI (small configuration), UI must stay responsive
        onEdt(() -> f.select(1));
        onEdt(() -> {
            for (Component c : all(f.benchmarkLab)) {
                if (c instanceof JCheckBox cb && (cb.getText().equals("10 000") || cb.getText().equals("100 000"))) {
                    cb.setSelected(false);
                }
            }
            for (Component c : all(f.benchmarkLab)) {
                if (c instanceof JComboBox<?> cb && cb.getItemCount() > 0 && "200".equals(cb.getItemAt(0))) {
                    cb.setSelectedIndex(0);
                }
            }
        });
        click(f.benchmarkLab, "Ekzekuto benchmark");
        AtomicInteger edtPings = new AtomicInteger();
        long maxLatency = 0;
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < 60_000) {
            long p0 = System.nanoTime();
            SwingUtilities.invokeAndWait(edtPings::incrementAndGet);
            maxLatency = Math.max(maxLatency, (System.nanoTime() - p0) / 1_000_000);
            if (onEdtGet(() -> buttonEnabled(f.benchmarkLab, "Eksporto CSV"))) {
                break;
            }
            Thread.sleep(50);
        }
        check(edtPings.get() >= 1 && maxLatency < 250, "EDT responsive during benchmark (max latency " + maxLatency + " ms over " + edtPings.get() + " pings)");
        check(onEdtGet(() -> buttonEnabled(f.benchmarkLab, "Eksporto CSV")), "benchmark finished and export enabled");
        check(onEdtGet(() -> wrapTextContains(f.benchmarkLab, "Përfundoi")), "benchmark completion message");

        onEdt(() -> f.select(2));
        Thread.sleep(300);
        onEdt(f::dispose);
        if (EDT_ERROR.get() != null) {
            System.out.println("[FAIL] uncaught exception: " + EDT_ERROR.get());
            EDT_ERROR.get().printStackTrace(System.out);
            System.exit(1);
        }
        System.out.println("UI smoke test: " + checks + " checks passed, no uncaught exceptions");
        System.exit(0);
    }

    private static void check(boolean c, String msg) {
        if (!c) {
            System.out.println("[FAIL] " + msg);
            System.exit(1);
        }
        checks++;
        System.out.println("[PASS] " + msg);
    }

    private interface Sup<T> {
        T get();
    }

    private static <T> T onEdtGet(Sup<T> s) throws Exception {
        Object[] r = new Object[1];
        SwingUtilities.invokeAndWait(() -> r[0] = s.get());
        @SuppressWarnings("unchecked")
        T t = (T) r[0];
        return t;
    }

    private static void onEdt(Runnable r) throws Exception {
        SwingUtilities.invokeAndWait(r);
    }

    private static void click(Container root, String text) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Component c : all(root)) {
                if (c instanceof BlueButton b && b.getText().equals(text) && b.isShowing() && b.isEnabled()) {
                    b.doClick(0);
                    return;
                }
            }
        });
    }

    private static boolean buttonEnabled(Container root, String text) {
        for (Component c : all(root)) {
            if (c instanceof AbstractButton b && text.equals(b.getText())) {
                return b.isEnabled();
            }
        }
        return false;
    }

    private static boolean textExists(Container root, String text) throws Exception {
        return onEdtGet(() -> {
            for (Component c : all(root)) {
                if (c instanceof BlueButton b && b.getText().equals(text)) {
                    return true;
                }
            }
            return false;
        });
    }

    private static boolean wrapTextContains(Container root, String text) {
        for (Component c : all(root)) {
            if (c instanceof WrapText w && w.getText().contains(text)) {
                return true;
            }
        }
        return false;
    }

    private static JTextField[] textFields(Container root) throws Exception {
        return onEdtGet(() -> all(root).stream().filter(c -> c instanceof JTextField).toArray(JTextField[]::new));
    }

    private static List<Component> all(Container root) {
        List<Component> out = new ArrayList<>();
        for (Component c : root.getComponents()) {
            out.add(c);
            if (c instanceof Container k) {
                out.addAll(all(k));
            }
        }
        return out;
    }
}
