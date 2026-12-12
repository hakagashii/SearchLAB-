package searchlab.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;

import searchlab.model.SearchStep;
import searchlab.model.SearchTrace;
import searchlab.model.StepKind;
import searchlab.ui.components.Chip;
import searchlab.ui.components.GlassCard;
import searchlab.ui.components.MetricTile;
import searchlab.ui.components.Widgets;
import searchlab.ui.components.WrapText;
import searchlab.utils.Fmt;
import searchlab.visualization.PseudocodeView;

/** Live explanation of the current trace step: narrative, formula, metrics, pseudocode and history. */
public class ExplanationPanel extends GlassCard {
    private final Chip phaseChip = new Chip("Gati", Theme.TEXT2);
    private final JLabel stepLabel = Widgets.label("", 12f, Font.PLAIN, Theme.TEXT2);
    private final WrapText title = new WrapText("Zgjidhni një algoritëm dhe shtypni Start", Theme.font(Font.BOLD, 17f), Theme.TEXT);
    private final WrapText message = new WrapText("", Theme.font(Font.PLAIN, 13.5f), new Color(0xD5E6F8));
    private final WrapText formula = new WrapText("", Theme.mono(Font.PLAIN, 12f), Theme.CYAN);
    private final JPanel formulaBox;
    private final MetricTile probes = new MetricTile("Probes", Theme.ORANGE, 54);
    private final MetricTile comparisons = new MetricTile("Krahasime të çelësit", Theme.LIGHT, 54);
    private final MetricTile interval = new MetricTile("Intervali aktual", Theme.CYAN, 54);
    private final MetricTile current = new MetricTile("Index aktual", Theme.ORANGE, 54);
    private final MetricTile target = new MetricTile("Target", Theme.VIOLET, 54);
    private final MetricTile result = new MetricTile("Rezultati", Theme.TEXT3, 54);
    private final PseudocodeView code = new PseudocodeView();
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> history = new JList<>(historyModel);
    private java.util.function.IntConsumer historyListener;
    private boolean updatingHistory;

    public ExplanationPanel() {
        super(new BorderLayout(), 16, 18, true);
        JPanel col = new searchlab.ui.components.ScrollablePanel(null);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBorder(new EmptyBorder(0, 0, 0, 10));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.add(phaseChip, BorderLayout.WEST);
        top.add(stepLabel, BorderLayout.EAST);
        add(col, top);
        col.add(Box.createVerticalStrut(12));
        add(col, title);
        col.add(Box.createVerticalStrut(8));
        add(col, message);
        col.add(Box.createVerticalStrut(10));

        formulaBox = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = Theme.hq(g);
                g2.setColor(new Color(0x071426));
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(new Color(0, 217, 255, 60));
                g2.draw(new java.awt.geom.RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 10, 10));
                g2.dispose();
            }

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        formulaBox.setOpaque(false);
        formulaBox.setBorder(new EmptyBorder(9, 11, 9, 11));
        formulaBox.add(formula);
        add(col, formulaBox);
        col.add(Box.createVerticalStrut(12));

        JPanel metrics = new JPanel(new GridLayout(3, 2, 8, 8)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        metrics.setOpaque(false);
        metrics.add(probes);
        metrics.add(comparisons);
        metrics.add(interval);
        metrics.add(current);
        metrics.add(target);
        metrics.add(result);
        add(col, metrics);
        col.add(Box.createVerticalStrut(6));
        WrapText rule = new WrapText("Probe = një element i inspektuar (mid / pos / bound). Krahasim i çelësit = çdo test ==, <, > midis target-it dhe një elementi.",
                Theme.font(Font.PLAIN, 11f), Theme.TEXT3);
        add(col, rule);
        col.add(Box.createVerticalStrut(12));
        add(col, Widgets.section("Pseudocode"));
        add(col, code);
        col.add(Box.createVerticalStrut(12));
        add(col, Widgets.section("Historiku i hapave"));

        history.setOpaque(false);
        history.setBackground(new Color(0, 0, 0, 0));
        history.setCellRenderer(new HistoryRenderer());
        history.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updatingHistory && historyListener != null && history.getSelectedIndex() >= 0) {
                historyListener.accept(history.getSelectedIndex());
            }
        });
        JScrollPane hs = Widgets.scroll(history, false);
        hs.setPreferredSize(new Dimension(200, 110));
        hs.setMinimumSize(new Dimension(100, 70));
        hs.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(hs);

        JScrollPane outer = Widgets.scroll(col, false);
        outer.getViewport().addChangeListener(e -> col.revalidate());
        add(outer, BorderLayout.CENTER);
        setPreferredSize(new Dimension(350, 600));
    }

    private static void add(JPanel col, JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(c);
    }

    public void setHistoryListener(java.util.function.IntConsumer l) {
        this.historyListener = l;
    }

    public void setPseudocode(String[] lines) {
        code.setLines(lines);
    }

    /** Shows the state before execution. */
    public void showIdle(String algorithm, int n, Integer targetValue) {
        phaseChip.set("Gati", Theme.TEXT2);
        stepLabel.setText("");
        title.setText(algorithm);
        message.setText("Array ka " + n + " elemente. Shtypni Start për ekzekutim automatik ose Next Step për ta ndjekur algoritmin hap pas hapi. "
                + "Mund të klikoni çdo kartelë për ta zgjedhur vlerën e saj si target.");
        formula.setText("Space = Start/Pause   → = Next Step   ← = Prapa   R = Reset");
        probes.setValue("0");
        comparisons.setValue("0");
        interval.setValue(n > 0 ? "[0, " + (n - 1) + "]" : "—");
        current.setValue("—");
        target.setValue(targetValue == null ? "—" : String.valueOf(targetValue));
        result.setValue("—");
        result.setAccent(Theme.TEXT3);
        code.setActive(-1);
        updatingHistory = true;
        historyModel.clear();
        updatingHistory = false;
    }

    public void showStep(SearchTrace trace, int index) {
        SearchStep s = trace.step(index);
        Color pc = switch (s.kind) {
            case FOUND -> Theme.SUCCESS;
            case NOT_FOUND -> Theme.ERROR;
            default -> switch (s.phase) {
                case EXPANSION -> new Color(0xC4B5FD);
                case BINARY_STAGE2, BINARY -> Theme.LIGHT;
                case INTERPOLATION -> Theme.CYAN;
                default -> Theme.TEXT2;
            };
        };
        phaseChip.set(s.phase.label(), pc);
        stepLabel.setText("Hapi " + (index + 1) + " / " + trace.size());
        title.setText(s.title);
        title.setColor(s.kind == StepKind.FOUND ? new Color(0x86EFAC) : s.kind == StepKind.NOT_FOUND ? new Color(0xFCA5A5) : Theme.TEXT);
        message.setText(s.message);
        formula.setText(s.formula);
        probes.setValue(Fmt.num(s.probes));
        comparisons.setValue(Fmt.num(s.comparisons));
        interval.setValue(s.hasInterval() ? "[" + s.lo + ", " + s.hi + "]" : s.kind == StepKind.FOUND ? "—" : "bosh");
        current.setValue(s.probe >= 0 ? s.probeLabel + " = " + s.probe : "—");
        target.setValue(String.valueOf(trace.key));
        if (s.kind == StepKind.FOUND) {
            result.setValue("index " + s.result);
            result.setAccent(Theme.SUCCESS);
        } else if (s.kind == StepKind.NOT_FOUND) {
            result.setValue("nuk u gjet (−1)");
            result.setAccent(Theme.ERROR);
        } else {
            result.setValue("në kërkim…");
            result.setAccent(Theme.TEXT3);
        }
        code.setActive(s.codeLine);
        updatingHistory = true;
        while (historyModel.size() > index + 1) {
            historyModel.remove(historyModel.size() - 1);
        }
        for (int i = historyModel.size(); i <= index; i++) {
            SearchStep h = trace.step(i);
            historyModel.addElement((i + 1) + ". " + h.title);
        }
        history.setSelectedIndex(index);
        history.ensureIndexIsVisible(index);
        updatingHistory = false;
    }

    private static final class HistoryRenderer extends JLabel implements ListCellRenderer<String> {
        HistoryRenderer() {
            setBorder(new EmptyBorder(4, 8, 4, 8));
            setFont(Theme.font(Font.PLAIN, 12f));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends String> list, String value, int index, boolean isSelected, boolean cellHasFocus) {
            setText(value);
            setOpaque(isSelected);
            setBackground(new Color(37, 99, 235, 90));
            setForeground(isSelected ? Theme.TEXT : Theme.TEXT2);
            setBorder(isSelected ? BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.CYAN), new EmptyBorder(4, 6, 4, 8))
                    : new EmptyBorder(4, 9, 4, 8));
            return this;
        }
    }
}
