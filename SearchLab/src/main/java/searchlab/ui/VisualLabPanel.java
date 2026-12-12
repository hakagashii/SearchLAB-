package searchlab.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.SplittableRandom;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

import searchlab.algorithms.AlgorithmType;
import searchlab.data.DatasetGenerator;
import searchlab.data.Distribution;
import searchlab.data.WorkloadGenerator;
import searchlab.model.SearchStep;
import searchlab.model.SearchTrace;
import searchlab.model.StepKind;
import searchlab.ui.components.BlueButton;
import searchlab.ui.components.Chip;
import searchlab.ui.components.GlassCard;
import searchlab.ui.components.Glyph;
import searchlab.ui.components.OptionList;
import searchlab.ui.components.ScrollablePanel;
import searchlab.ui.components.Widgets;
import searchlab.ui.components.Widgets.DarkTextField;
import searchlab.ui.components.WrapText;
import searchlab.utils.ArrayParser;
import searchlab.visualization.ArrayView;
import searchlab.visualization.IntervalStrip;

/** Interactive step-by-step demonstration of the three search algorithms. */
public class VisualLabPanel extends JPanel {

    private static final Integer[] SIZES = {10, 15, 20, 30, 40, 50, 75, 100, 150, 200};
    private static final int VALUE_RANGE = 999;

    private final OptionList algoList;
    private final JComboBox<Integer> sizeCombo = Widgets.combo(SIZES);
    private final JComboBox<Distribution> distCombo = Widgets.combo(Distribution.values());
    private final DarkTextField seedField = new DarkTextField("2026", 6);
    private final DarkTextField customField = new DarkTextField("", 10);
    private final BlueButton sortApply = new BlueButton("Rendite dhe përdore", BlueButton.Variant.SECONDARY);
    private final WrapText dataMessage = new WrapText("", Theme.font(Font.PLAIN, 12f), Theme.ERROR);
    private final DarkTextField targetField = new DarkTextField("", 8);
    private final WrapText targetMessage = new WrapText("", Theme.font(Font.PLAIN, 12f), Theme.ERROR);

    private final JLabel stageTitle = Widgets.label("Binary Search", 20f, Font.BOLD, Theme.TEXT);
    private final JLabel stageSubtitle = Widgets.label("", 12.5f, Font.PLAIN, Theme.TEXT2);
    private final Chip status = new Chip("Gati", Theme.TEXT2);
    private final ArrayView arrayView = new ArrayView();
    private final IntervalStrip strip = new IntervalStrip();
    private final ExplanationPanel explanation = new ExplanationPanel();

    private final BlueButton startBtn = new BlueButton("Start", BlueButton.Variant.PRIMARY, Glyph.PLAY);
    private final BlueButton stepBtn = new BlueButton("Next Step", BlueButton.Variant.SECONDARY, Glyph.STEP);
    private final BlueButton backBtn = new BlueButton("Prapa", BlueButton.Variant.SECONDARY, Glyph.BACK);
    private final BlueButton resetBtn = new BlueButton("Reset", BlueButton.Variant.GHOST, Glyph.RESET);
    private final JSlider speed = Widgets.slider(1, 10, 5);
    private final JLabel speedLabel = Widgets.label("", 12f, Font.PLAIN, Theme.TEXT2);

    private int[] values = new int[0];
    private String dataDescription = "";
    private SearchTrace trace;
    private int stepIndex = -1;
    private boolean playing;
    private final Timer timer;
    private boolean suppressTargetEvents;

    public VisualLabPanel() {
        super(new BorderLayout(16, 0));
        setOpaque(false);
        setBorder(new EmptyBorder(16, 18, 18, 18));

        AlgorithmType[] types = AlgorithmType.values();
        String[] titles = new String[types.length];
        String[] subs = new String[types.length];
        Color[] colors = new Color[types.length];
        for (int i = 0; i < types.length; i++) {
            titles[i] = types[i].displayName();
            subs[i] = types[i].complexity();
            colors[i] = types[i].color();
        }
        algoList = new OptionList(titles, subs, colors);

        timer = new Timer(speedDelay(), e -> onTick());
        add(buildControls(), BorderLayout.WEST);
        add(buildStage(), BorderLayout.CENTER);
        add(explanation, BorderLayout.EAST);
        wire();
        installKeys();
        sizeCombo.setSelectedItem(30);
        generate(false);
    }

    // ------------------------------------------------------------------ layout

    private JComponent buildControls() {
        ScrollablePanel col = new ScrollablePanel(null);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        GlassCard algoCard = new GlassCard(new BorderLayout(0, 4));
        algoCard.add(Widgets.section("Algoritmi"), BorderLayout.NORTH);
        algoCard.add(algoList, BorderLayout.CENTER);
        addCard(col, algoCard);
        col.add(Box.createVerticalStrut(12));

        GlassCard dataCard = new GlassCard(new GridBagLayout());
        GridBagConstraints c = gbc();
        dataCard.add(Widgets.section("Të dhënat (array i renditur)"), c);
        c.gridy++;
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setOpaque(false);
        row.add(labeled("Madhësia n", sizeCombo));
        row.add(labeled("Seed", seedField));
        dataCard.add(row, c);
        c.gridy++;
        dataCard.add(labeled("Shpërndarja", distCombo), c);
        c.gridy++;
        c.insets = new Insets(10, 0, 0, 0);
        JPanel gen = new JPanel(new BorderLayout(8, 0));
        gen.setOpaque(false);
        BlueButton genBtn = new BlueButton("Gjenero array", BlueButton.Variant.PRIMARY, Glyph.BOLT);
        BlueButton randBtn = new BlueButton("", BlueButton.Variant.SECONDARY, Glyph.SHUFFLE);
        randBtn.setToolTipText("Seed i ri i rastësishëm dhe gjenerim");
        genBtn.addActionListener(e -> generate(false));
        randBtn.addActionListener(e -> generate(true));
        gen.add(genBtn, BorderLayout.CENTER);
        gen.add(randBtn, BorderLayout.EAST);
        dataCard.add(gen, c);
        c.gridy++;
        c.insets = new Insets(14, 0, 0, 0);
        dataCard.add(Widgets.fieldLabel("Ose shkruani array-n tuaj (p.sh. 2, 5, 9, 14, 20)"), c);
        c.gridy++;
        c.insets = new Insets(0, 0, 0, 0);
        JPanel custom = new JPanel(new BorderLayout(8, 0));
        custom.setOpaque(false);
        BlueButton apply = new BlueButton("Apliko", BlueButton.Variant.SECONDARY, Glyph.CHECK);
        apply.addActionListener(e -> applyCustom(false));
        customField.addActionListener(e -> applyCustom(false));
        custom.add(customField, BorderLayout.CENTER);
        custom.add(apply, BorderLayout.EAST);
        dataCard.add(custom, c);
        c.gridy++;
        c.insets = new Insets(6, 0, 0, 0);
        dataMessage.setFallbackWidth(240);
        dataCard.add(dataMessage, c);
        c.gridy++;
        sortApply.setVisible(false);
        sortApply.addActionListener(e -> applyCustom(true));
        dataCard.add(sortApply, c);
        addCard(col, dataCard);
        col.add(Box.createVerticalStrut(12));

        GlassCard targetCard = new GlassCard(new GridBagLayout());
        c = gbc();
        targetCard.add(Widgets.section("Vlera e kërkuar (target)"), c);
        c.gridy++;
        targetCard.add(targetField, c);
        c.gridy++;
        c.insets = new Insets(8, 0, 0, 0);
        JPanel tb = new JPanel(new GridLayout(1, 2, 8, 0));
        tb.setOpaque(false);
        BlueButton existing = new BlueButton("Ekzistuese", BlueButton.Variant.GHOST, Glyph.TARGET);
        BlueButton missing = new BlueButton("Mungon", BlueButton.Variant.GHOST, Glyph.STOP);
        existing.setToolTipText("Zgjidh rastësisht një vlerë që ndodhet në array");
        missing.setToolTipText("Zgjidh një vlerë që nuk ndodhet në array");
        existing.addActionListener(e -> pickTarget(true));
        missing.addActionListener(e -> pickTarget(false));
        tb.add(existing);
        tb.add(missing);
        targetCard.add(tb, c);
        c.gridy++;
        c.insets = new Insets(6, 0, 0, 0);
        targetMessage.setFallbackWidth(240);
        targetCard.add(targetMessage, c);
        addCard(col, targetCard);
        col.add(Box.createVerticalGlue());

        JScrollPane sp = Widgets.scroll(col, false);
        sp.setPreferredSize(new Dimension(292, 400));
        return sp;
    }

    private static void addCard(JPanel col, JComponent card) {
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(card);
    }

    private static GridBagConstraints gbc() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        return c;
    }

    private static JPanel labeled(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Widgets.fieldLabel(label), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JComponent buildStage() {
        GlassCard stage = new GlassCard(new BorderLayout(0, 10), 18, 20, true);

        JPanel header = new JPanel(new BorderLayout(10, 6));
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(stageTitle);
        titles.add(Box.createVerticalStrut(2));
        titles.add(stageSubtitle);
        header.add(titles, BorderLayout.CENTER);
        JPanel chipWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        chipWrap.setOpaque(false);
        chipWrap.add(status);
        header.add(chipWrap, BorderLayout.EAST);

        JPanel legend = new JPanel(new Widgets.WrapLayout(FlowLayout.LEFT, 12, 2));
        legend.setOpaque(false);
        legend.add(new LegendItem(ArrayView.CardState.NEUTRAL, "Pa vizituar"));
        legend.add(new LegendItem(ArrayView.CardState.ACTIVE, "Intervali aktiv"));
        legend.add(new LegendItem(ArrayView.CardState.PROBE, "Index i kontrolluar"));
        legend.add(new LegendItem(ArrayView.CardState.MUTED, "I eliminuar"));
        legend.add(new LegendItem(ArrayView.CardState.FOUND, "U gjet"));
        legend.add(new LegendItem(ArrayView.CardState.NOT_FOUND, "Nuk u gjet"));
        header.add(legend, BorderLayout.SOUTH);
        stage.add(header, BorderLayout.NORTH);

        JScrollPane arrScroll = Widgets.scroll(arrayView, false);
        arrScroll.getViewport().addChangeListener(e -> arrayView.revalidate());
        JPanel arrWrap = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.hq(g);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x081A30), 0, getHeight(), new Color(0x061427)));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(new Color(115, 199, 255, 26));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 16, 16));
                g2.dispose();
            }
        };
        arrWrap.setOpaque(false);
        arrWrap.setBorder(new EmptyBorder(4, 4, 4, 4));
        arrWrap.add(arrScroll);
        stage.add(arrWrap, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(strip, BorderLayout.NORTH);
        JPanel controls = new JPanel(new Widgets.WrapLayout(FlowLayout.LEFT, 0, 4));
        controls.setOpaque(false);
        startBtn.setToolTipText("Start / Pause (Space)");
        stepBtn.setToolTipText("Një hap përpara (→)");
        backBtn.setToolTipText("Një hap prapa (←)");
        resetBtn.setToolTipText("Kthehu në gjendjen fillestare (R)");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(fixedWidth(startBtn, 100));
        buttons.add(stepBtn);
        buttons.add(backBtn);
        buttons.add(resetBtn);
        controls.add(buttons);
        JPanel sp = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        sp.setOpaque(false);
        sp.setBorder(new EmptyBorder(0, 14, 0, 0));
        sp.add(Widgets.label("Shpejtësia", 12f, Font.PLAIN, Theme.TEXT2));
        speed.setPreferredSize(new Dimension(120, 34));
        sp.add(speed);
        speedLabel.setPreferredSize(new Dimension(44, 20));
        sp.add(speedLabel);
        controls.add(sp);
        south.add(controls, BorderLayout.CENTER);
        stage.add(south, BorderLayout.SOUTH);
        return stage;
    }

    private static JComponent fixedWidth(JComponent c, int w) {
        c.setPreferredSize(new Dimension(w, c.getPreferredSize().height));
        c.setMinimumSize(c.getPreferredSize());
        return c;
    }

    // ------------------------------------------------------------------ wiring

    private void wire() {
        algoList.addSelectionListener(i -> {
            invalidateTrace();
            updateHeader();
        });
        startBtn.addActionListener(e -> togglePlay());
        stepBtn.addActionListener(e -> {
            pause();
            next();
        });
        backBtn.addActionListener(e -> {
            pause();
            back();
        });
        resetBtn.addActionListener(e -> reset());
        speed.addChangeListener(e -> {
            timer.setDelay(speedDelay());
            speedLabel.setText(String.format("%.1f s", speedDelay() / 1000.0).replace('.', ','));
        });
        speedLabel.setText(String.format("%.1f s", speedDelay() / 1000.0).replace('.', ','));
        targetField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onTargetEdited();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onTargetEdited();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onTargetEdited();
            }
        });
        targetField.addActionListener(e -> togglePlay());
        arrayView.setClickListener(i -> {
            setTarget(values[i]);
            targetMessage.setColor(Theme.LIGHT);
            targetMessage.setText("Target u vendos nga kartela në index " + i + ".");
        });
        explanation.setHistoryListener(i -> {
            if (trace != null && i < trace.size() && i != stepIndex) {
                pause();
                stepIndex = i;
                showCurrentStep();
            }
        });
        sizeCombo.addActionListener(e -> generate(false));
        distCombo.addActionListener(e -> generate(false));
        seedField.addActionListener(e -> generate(false));
    }

    private void installKeys() {
        bind(KeyEvent.VK_SPACE, "play", this::togglePlay);
        bind(KeyEvent.VK_RIGHT, "next", () -> {
            pause();
            next();
        });
        bind(KeyEvent.VK_LEFT, "back", () -> {
            pause();
            back();
        });
        bind(KeyEvent.VK_R, "reset", this::reset);
    }

    private void bind(int key, String name, Runnable r) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0), name);
        getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                if (!isShowing() || focus instanceof JTextComponent || focus instanceof JSlider || focus instanceof JComboBox) {
                    return;
                }
                r.run();
            }
        });
    }

    private int speedDelay() {
        return 1700 - (speed.getValue() - 1) * 165;
    }

    private AlgorithmType algorithm() {
        return AlgorithmType.values()[algoList.getSelected()];
    }

    // ------------------------------------------------------------------ data

    private void generate(boolean newSeed) {
        long seed;
        if (newSeed) {
            seed = new SplittableRandom().nextInt(1, 100_000);
            seedField.setText(String.valueOf(seed));
        } else {
            Integer s = ArrayParser.parseIntOrNull(seedField.getText());
            if (s == null) {
                seedField.setError(true);
                dataMessage.setColor(Theme.ERROR);
                dataMessage.setText("Seed duhet të jetë numër i plotë (p.sh. 2026).");
                return;
            }
            seed = s;
        }
        seedField.setError(false);
        int n = (Integer) sizeCombo.getSelectedItem();
        Distribution d = (Distribution) distCombo.getSelectedItem();
        int[] a = DatasetGenerator.generate(d, n, seed, VALUE_RANGE, true);
        dataDescription = d.label() + " · n = " + n + " · seed " + seed;
        setValues(a);
        dataMessage.setColor(Theme.TEXT3);
        dataMessage.setText("U gjenerua një array i renditur me " + n + " vlera unike (" + d.label().toLowerCase() + ").");
        sortApply.setVisible(false);
        customField.setError(false);
        // deterministic default target: an existing value about two thirds into the array
        setTarget(a[Math.min(a.length - 1, (int) (a.length * 0.68))]);
    }

    private void applyCustom(boolean sortFirst) {
        ArrayParser.Result r = ArrayParser.parseArray(customField.getText());
        if (r.ok() || (sortFirst && r.parsedButUnsorted())) {
            int[] a = r.values.clone();
            String note;
            if (!r.ok()) {
                java.util.Arrays.sort(a);
                customField.setText(ArrayParser.join(a));
                note = "Array u rendit sipas kërkesës suaj dhe u aplikua (" + a.length + " elemente).";
            } else {
                note = "Array i personalizuar u aplikua (" + a.length + " elemente).";
            }
            boolean dup = false;
            for (int i = 1; i < a.length; i++) {
                if (a[i] == a[i - 1]) {
                    dup = true;
                    break;
                }
            }
            if (dup) {
                note += " Ka vlera të përsëritura: nëse target përsëritet, mund të kthehet cilido index që e përmban.";
            }
            customField.setError(false);
            sortApply.setVisible(false);
            dataMessage.setColor(Theme.SUCCESS);
            dataMessage.setText(note);
            dataDescription = "Array i personalizuar · n = " + a.length;
            setValues(a);
            setTarget(a[a.length / 2]);
        } else {
            customField.setError(true);
            dataMessage.setColor(Theme.ERROR);
            dataMessage.setText(r.error);
            sortApply.setVisible(r.parsedButUnsorted());
        }
        revalidate();
    }

    private void setValues(int[] a) {
        pause();
        values = a.clone();
        arrayView.setValues(values);
        invalidateTrace();
        updateHeader();
    }

    private void pickTarget(boolean existing) {
        if (values.length == 0) {
            return;
        }
        SplittableRandom rnd = new SplittableRandom();
        int v = existing ? values[rnd.nextInt(values.length)] : WorkloadGenerator.missingValue(values, rnd);
        setTarget(v);
        targetMessage.setColor(existing ? Theme.LIGHT : Theme.WARNING);
        targetMessage.setText(existing ? "Target ekziston në array." : "Kjo vlerë nuk ekziston në array — kërkimi do të përfundojë pa sukses.");
    }

    private void setTarget(int v) {
        suppressTargetEvents = true;
        targetField.setText(String.valueOf(v));
        suppressTargetEvents = false;
        targetField.setError(false);
        targetMessage.setText("");
        invalidateTrace();
    }

    private void onTargetEdited() {
        if (suppressTargetEvents) {
            return;
        }
        Integer v = ArrayParser.parseIntOrNull(targetField.getText());
        if (v == null && !targetField.getText().isBlank()) {
            targetField.setError(true);
            targetMessage.setColor(Theme.ERROR);
            targetMessage.setText(ArrayParser.targetError(targetField.getText()));
        } else {
            targetField.setError(false);
            targetMessage.setText("");
        }
        invalidateTrace();
    }

    private Integer target() {
        return ArrayParser.parseIntOrNull(targetField.getText());
    }

    // ------------------------------------------------------------------ playback

    private void invalidateTrace() {
        pause();
        trace = null;
        stepIndex = -1;
        arrayView.setStep(null);
        strip.setData(values.length, null);
        explanation.setPseudocode(algorithm().impl().pseudocode());
        explanation.showIdle(algorithm().displayName(), values.length, target());
        updateStatus();
    }

    private boolean ensureTrace() {
        if (trace != null) {
            return true;
        }
        Integer key = target();
        if (key == null) {
            targetField.setError(true);
            targetMessage.setColor(Theme.ERROR);
            targetMessage.setText(ArrayParser.targetError(targetField.getText()));
            targetField.requestFocusInWindow();
            return false;
        }
        if (values.length == 0) {
            dataMessage.setColor(Theme.ERROR);
            dataMessage.setText("Array është bosh. Gjeneroni ose shkruani një array.");
            return false;
        }
        trace = algorithm().impl().trace(values, key);
        stepIndex = -1;
        return true;
    }

    private void togglePlay() {
        if (playing) {
            pause();
            return;
        }
        if (!ensureTrace()) {
            return;
        }
        if (stepIndex >= trace.size() - 1) {
            stepIndex = -1;
        }
        playing = true;
        next();
        if (playing) {
            timer.setInitialDelay(speedDelay());
            timer.restart();
        }
        updateStatus();
    }

    private void pause() {
        playing = false;
        if (timer != null) {
            timer.stop();
        }
        updateStatus();
    }

    private void onTick() {
        if (!playing) {
            timer.stop();
            return;
        }
        next();
    }

    private void next() {
        if (!ensureTrace()) {
            pause();
            return;
        }
        if (stepIndex < trace.size() - 1) {
            stepIndex++;
            showCurrentStep();
        }
        if (stepIndex >= trace.size() - 1) {
            playing = false;
            timer.stop();
        }
        updateStatus();
    }

    private void back() {
        if (trace == null || stepIndex <= 0) {
            return;
        }
        stepIndex--;
        showCurrentStep();
        updateStatus();
    }

    private void reset() {
        pause();
        trace = null;
        stepIndex = -1;
        arrayView.setStep(null);
        strip.setData(values.length, null);
        explanation.showIdle(algorithm().displayName(), values.length, target());
        updateStatus();
    }

    private void showCurrentStep() {
        SearchStep s = trace.step(stepIndex);
        arrayView.setStep(s);
        strip.setData(values.length, s);
        explanation.showStep(trace, stepIndex);
    }

    private void updateHeader() {
        stageTitle.setText(algorithm().displayName());
        stageSubtitle.setText(dataDescription);
    }

    private void updateStatus() {
        boolean atEnd = trace != null && stepIndex >= trace.size() - 1;
        if (playing) {
            status.set("Në ekzekutim", Theme.CYAN);
            startBtn.setText("Pause");
            startBtn.setGlyph(Glyph.PAUSE);
        } else {
            startBtn.setText(atEnd ? "Rinis" : "Start");
            startBtn.setGlyph(atEnd ? Glyph.RESET : Glyph.PLAY);
            if (trace == null || stepIndex < 0) {
                status.set("Gati", Theme.TEXT2);
            } else if (atEnd) {
                SearchStep last = trace.step(stepIndex);
                if (last.kind == StepKind.FOUND) {
                    status.set("U gjet në index " + last.result, Theme.SUCCESS);
                } else {
                    status.set("Nuk u gjet", Theme.ERROR);
                }
            } else {
                status.set("Pauzë · hapi " + (stepIndex + 1), Theme.WARNING);
            }
        }
        backBtn.setEnabled(trace != null && stepIndex > 0);
        stepBtn.setEnabled(!atEnd);
        resetBtn.setEnabled(trace != null && stepIndex >= 0);
        revalidate();
    }

    // ------------------------------------------------------------------ test hooks (used by screenshot tool)

    /** Advances the demo to a given step for documentation screenshots. */
    public void demo(int algorithmIndex, int size, Distribution d, int steps) {
        algoList.setSelected(algorithmIndex, true);
        distCombo.setSelectedItem(d);
        sizeCombo.setSelectedItem(size);
        generate(false);
        for (int i = 0; i < steps; i++) {
            next();
        }
        arrayView.setStep(trace == null ? null : trace.step(stepIndex));
    }

    /** Legend swatch drawn like a miniature card. */
    private static final class LegendItem extends JComponent {
        private final ArrayView.CardState state;
        private final String text;

        LegendItem(ArrayView.CardState state, String text) {
            this.state = state;
            this.text = text;
            setFont(Theme.font(Font.PLAIN, 12f));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(22 + fm.stringWidth(text), 20);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.hq(g);
            Color[] c = switch (state) {
                case NEUTRAL -> new Color[]{new Color(0x1E416C), new Color(115, 199, 255, 90)};
                case ACTIVE -> new Color[]{new Color(0x0E5C84), Theme.CYAN};
                case PROBE -> new Color[]{new Color(0xFB923C), new Color(0xFFE4C4)};
                case MUTED -> new Color[]{new Color(0x10223A), new Color(115, 199, 255, 40)};
                case FOUND -> new Color[]{new Color(0x22C55E), new Color(0xBBF7D0)};
                case NOT_FOUND -> new Color[]{new Color(0xEF4444), new Color(0xFECACA)};
            };
            g2.setColor(c[0]);
            g2.fill(new RoundRectangle2D.Float(0, 3, 14, 14, 5, 5));
            g2.setColor(c[1]);
            g2.draw(new RoundRectangle2D.Float(0.5f, 3.5f, 13, 13, 5, 5));
            g2.setFont(getFont());
            g2.setColor(Theme.TEXT2);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, 20, 10 + fm.getAscent() / 2f - 1);
            g2.dispose();
        }
    }
}
