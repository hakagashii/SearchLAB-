package searchlab.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.html.HTMLEditorKit;

import searchlab.algorithms.AlgorithmType;
import searchlab.benchmark.BenchmarkConfig;
import searchlab.benchmark.BenchmarkReport;
import searchlab.benchmark.BenchmarkResult;
import searchlab.benchmark.BenchmarkRunner;
import searchlab.benchmark.CsvExporter;
import searchlab.benchmark.Interpretation;
import searchlab.data.DatasetGenerator;
import searchlab.data.Distribution;
import searchlab.ui.components.BlueButton;
import searchlab.ui.components.GlassCard;
import searchlab.ui.components.Glyph;
import searchlab.ui.components.MetricTile;
import searchlab.ui.components.ProgressBar;
import searchlab.ui.components.ScrollablePanel;
import searchlab.ui.components.SegmentedControl;
import searchlab.ui.components.Widgets;
import searchlab.ui.components.Widgets.DarkTextField;
import searchlab.ui.components.WrapText;
import searchlab.utils.ArrayParser;
import searchlab.utils.Fmt;
import searchlab.visualization.DistributionChart;
import searchlab.visualization.GroupedBarChart;
import searchlab.visualization.LineChart;

/** Empirical comparison of the three algorithms across data distributions and input sizes. */
public class BenchmarkLabPanel extends JPanel {

    private static final int[] SIZE_OPTIONS = {100, 1_000, 10_000, 100_000};
    private static final String[] SEARCH_OPTIONS = {"200", "500", "1 000", "2 000", "5 000"};
    private static final String[] SUCCESS_OPTIONS = {"100%", "80%", "50%", "20%", "0%"};
    private static final String[] REP_OPTIONS = {"3", "5", "10", "20"};
    private static final String[] WARM_OPTIONS = {"1", "3", "5", "10"};

    private final List<JCheckBox> distChecks = new ArrayList<>();
    private final List<JCheckBox> sizeChecks = new ArrayList<>();
    private final List<JCheckBox> algoChecks = new ArrayList<>();
    private final JComboBox<String> searchesCombo = Widgets.combo(SEARCH_OPTIONS);
    private final JComboBox<String> successCombo = Widgets.combo(SUCCESS_OPTIONS);
    private final JComboBox<String> repsCombo = Widgets.combo(REP_OPTIONS);
    private final JComboBox<String> warmCombo = Widgets.combo(WARM_OPTIONS);
    private final DarkTextField seedField = new DarkTextField("42", 6);
    private final JComboBox<BenchmarkResult.Metric> rankCombo = Widgets.combo(BenchmarkResult.Metric.values());

    private final BlueButton runBtn = new BlueButton("Ekzekuto benchmark", BlueButton.Variant.PRIMARY, Glyph.BOLT);
    private final BlueButton cancelBtn = new BlueButton("Anulo", BlueButton.Variant.DANGER, Glyph.STOP);
    private final BlueButton exportBtn = new BlueButton("Eksporto CSV", BlueButton.Variant.SECONDARY, Glyph.DOWNLOAD);
    private final ProgressBar progress = new ProgressBar();
    private final WrapText statusText = new WrapText("Konfiguroni eksperimentin dhe shtypni “Ekzekuto benchmark”.", Theme.font(Font.PLAIN, 12f), Theme.TEXT2);

    private final MetricTile tileTime = new MetricTile("Koha totale e eksperimentit", Theme.CYAN);
    private final MetricTile tileSearches = new MetricTile("Kërkime të matura", Theme.LIGHT);
    private final MetricTile tileValid = new MetricTile("Validimi i rezultateve", Theme.TEXT3);
    private final MetricTile tileChecksum = new MetricTile("Checksum (anti dead-code)", Theme.VIOLET);

    private final SegmentedControl chartMode = new SegmentedControl("Probes", "Krahasime", "Koha (ns)", "Shkallëzimi sipas n", "Shpërndarjet");
    private final JComboBox<String> nCombo = Widgets.combo(new String[]{"—"});
    private final JComboBox<Distribution> distCombo = Widgets.combo(Distribution.values());
    private final JComboBox<BenchmarkResult.Metric> scaleMetric = Widgets.combo(BenchmarkResult.Metric.values());
    private final JCheckBox logCheck = Widgets.checkBox("Shkallë log", true);
    private final JLabel nLabel = Widgets.label("n:", 12.5f, Font.PLAIN, Theme.TEXT2);
    private final JLabel distLabel = Widgets.label("Shpërndarja:", 12.5f, Font.PLAIN, Theme.TEXT2);
    private final JLabel metricLabel = Widgets.label("Metrika:", 12.5f, Font.PLAIN, Theme.TEXT2);
    private final CardLayout chartCards = new CardLayout();
    private final JPanel chartHolder = new JPanel(chartCards);
    private final GroupedBarChart barChart = new GroupedBarChart();
    private final LineChart lineChart = new LineChart();
    private final DistributionChart distChart = new DistributionChart();

    private final ResultsModel tableModel = new ResultsModel();
    private final JTable table = new JTable(tableModel);
    private final JEditorPane interpretation = new JEditorPane();
    private final SegmentedControl bottomMode = new SegmentedControl("Tabela e rezultateve", "Interpretimi", "Metodologjia");
    private final CardLayout bottomCards = new CardLayout();
    private final JPanel bottomHolder = new JPanel(bottomCards);

    private BenchmarkReport report;
    private SwingWorker<BenchmarkReport, Object[]> worker;
    private BenchmarkRunner runner;

    public BenchmarkLabPanel() {
        super(new BorderLayout(16, 0));
        setOpaque(false);
        setBorder(new EmptyBorder(16, 18, 18, 18));
        add(buildConfig(), BorderLayout.WEST);
        add(buildResults(), BorderLayout.CENTER);
        wire();
        refreshDistributionChart();
        refreshCharts();
        updateButtons(false);
    }

    // ------------------------------------------------------------------ configuration column

    private JComponent buildConfig() {
        ScrollablePanel col = new ScrollablePanel(null);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        GlassCard dists = new GlassCard(new GridLayout(0, 1, 0, 0));
        dists.add(Widgets.section("Shpërndarjet e të dhënave"));
        for (Distribution d : Distribution.values()) {
            JCheckBox cb = Widgets.checkBox(d.label(), true);
            cb.setToolTipText("<html><div style='width:260px'>" + d.description() + "</div></html>");
            distChecks.add(cb);
            dists.add(cb);
        }
        addCard(col, dists);
        col.add(Box.createVerticalStrut(12));

        GlassCard sizes = new GlassCard(new GridLayout(0, 2, 6, 0));
        JLabel sl = Widgets.section("Madhësitë n");
        sizes.add(sl);
        sizes.add(new JLabel());
        for (int n : SIZE_OPTIONS) {
            JCheckBox cb = Widgets.checkBox(Fmt.num(n), true);
            sizeChecks.add(cb);
            sizes.add(cb);
        }
        addCard(col, sizes);
        col.add(Box.createVerticalStrut(12));

        GlassCard algos = new GlassCard(new GridLayout(0, 1, 0, 0));
        algos.add(Widgets.section("Algoritmet"));
        for (AlgorithmType t : AlgorithmType.values()) {
            JCheckBox cb = Widgets.checkBox(t.displayName(), true);
            algoChecks.add(cb);
            algos.add(cb);
        }
        addCard(col, algos);
        col.add(Box.createVerticalStrut(12));

        GlassCard params = new GlassCard(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        params.add(Widgets.section("Parametrat e matjes"), c);
        c.gridwidth = 1;
        c.gridy++;
        c.insets = new Insets(0, 0, 0, 6);
        params.add(labeled("Kërkime / test", searchesCombo), c);
        c.gridx = 1;
        c.insets = new Insets(0, 6, 0, 0);
        params.add(labeled("Të suksesshme", successCombo), c);
        c.gridy++;
        c.gridx = 0;
        c.insets = new Insets(0, 0, 0, 6);
        params.add(labeled("Përsëritje", repsCombo), c);
        c.gridx = 1;
        c.insets = new Insets(0, 6, 0, 0);
        params.add(labeled("Warm-up raunde", warmCombo), c);
        c.gridy++;
        c.gridx = 0;
        c.insets = new Insets(0, 0, 0, 6);
        params.add(labeled("Seed", seedField), c);
        c.gridx = 1;
        c.insets = new Insets(0, 6, 0, 0);
        params.add(labeled("Renditja sipas", rankCombo), c);
        searchesCombo.setSelectedIndex(2);
        successCombo.setSelectedIndex(1);
        repsCombo.setSelectedIndex(1);
        warmCombo.setSelectedIndex(1);
        addCard(col, params);
        col.add(Box.createVerticalGlue());

        JScrollPane sp = Widgets.scroll(col, false);

        GlassCard run = new GlassCard(new GridBagLayout());
        GridBagConstraints r = new GridBagConstraints();
        r.gridx = 0;
        r.gridy = 0;
        r.weightx = 1;
        r.fill = GridBagConstraints.HORIZONTAL;
        JPanel btns = new JPanel(new BorderLayout(8, 0));
        btns.setOpaque(false);
        btns.add(runBtn, BorderLayout.CENTER);
        btns.add(cancelBtn, BorderLayout.EAST);
        run.add(btns, r);
        r.gridy++;
        r.insets = new Insets(10, 0, 0, 0);
        run.add(progress, r);
        r.gridy++;
        r.insets = new Insets(8, 0, 0, 0);
        statusText.setFallbackWidth(250);
        run.add(statusText, r);
        r.gridy++;
        r.insets = new Insets(10, 0, 0, 0);
        run.add(exportBtn, r);

        JPanel west = new JPanel(new BorderLayout(0, 12));
        west.setOpaque(false);
        west.add(sp, BorderLayout.CENTER);
        west.add(run, BorderLayout.SOUTH);
        west.setPreferredSize(new Dimension(300, 400));
        return west;
    }

    private static void addCard(JPanel col, JComponent card) {
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(card);
    }

    private static JPanel labeled(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Widgets.fieldLabel(label), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        comp.setPreferredSize(new Dimension(100, 38));
        return p;
    }

    // ------------------------------------------------------------------ results column

    private JComponent buildResults() {
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel tiles = new JPanel(new GridLayout(1, 4, 12, 0));
        tiles.setOpaque(false);
        tiles.add(tileTime);
        tiles.add(tileSearches);
        tiles.add(tileValid);
        tiles.add(tileChecksum);
        center.add(tiles, BorderLayout.NORTH);

        GlassCard chartCard = new GlassCard(new BorderLayout(0, 8), 14, 20, true);
        JPanel toolbar = new JPanel(new Widgets.WrapLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setOpaque(false);
        toolbar.add(chartMode);
        toolbar.add(Box.createHorizontalStrut(6));
        toolbar.add(nLabel);
        nCombo.setPreferredSize(new Dimension(110, 36));
        toolbar.add(nCombo);
        toolbar.add(distLabel);
        distCombo.setPreferredSize(new Dimension(170, 36));
        toolbar.add(distCombo);
        toolbar.add(metricLabel);
        scaleMetric.setPreferredSize(new Dimension(180, 36));
        toolbar.add(scaleMetric);
        toolbar.add(logCheck);
        chartCard.add(toolbar, BorderLayout.NORTH);
        chartHolder.setOpaque(false);
        chartHolder.add(barChart, "bar");
        chartHolder.add(lineChart, "line");
        chartHolder.add(distChart, "dist");
        chartCard.add(chartHolder, BorderLayout.CENTER);
        center.add(chartCard, BorderLayout.CENTER);

        GlassCard bottom = new GlassCard(new BorderLayout(0, 8), 14, 20, true);
        JPanel bt = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bt.setOpaque(false);
        bt.add(bottomMode);
        bottom.add(bt, BorderLayout.NORTH);
        styleTable();
        JScrollPane ts = Widgets.scroll(table, true);
        ts.setColumnHeaderView(table.getTableHeader());
        ts.getColumnHeader().setOpaque(false);
        bottomHolder.setOpaque(false);
        bottomHolder.add(ts, "table");
        interpretation.setEditable(false);
        interpretation.setOpaque(false);
        interpretation.setContentType("text/html");
        HTMLEditorKit kit = new HTMLEditorKit();
        kit.getStyleSheet().addRule("body { font-family: '" + Theme.FAMILY + "'; font-size: 12.5pt; color: #D5E6F8; margin: 4px 6px; }");
        kit.getStyleSheet().addRule("h3 { font-size: 13pt; color: #73C7FF; margin-top: 8px; margin-bottom: 4px; }");
        kit.getStyleSheet().addRule("li { margin-bottom: 4px; } b { color: #FFFFFF; }");
        interpretation.setEditorKit(kit);
        interpretation.setText("<html><body><p>Interpretimi do të shfaqet pasi të ekzekutohet benchmark-u. Ai ndërtohet vetëm nga numrat e matur.</p></body></html>");
        bottomHolder.add(Widgets.scroll(interpretation, false), "interp");
        JEditorPane method = new JEditorPane();
        method.setEditable(false);
        method.setOpaque(false);
        method.setEditorKit(kit);
        method.setText(methodologyHtml());
        method.setCaretPosition(0);
        bottomHolder.add(Widgets.scroll(method, false), "method");
        bottom.add(bottomHolder, BorderLayout.CENTER);
        bottom.setPreferredSize(new Dimension(600, 270));
        center.add(bottom, BorderLayout.SOUTH);
        return center;
    }

    private static String methodologyHtml() {
        return "<html><body>"
                + "<h3>Si matet</h3><ul>"
                + "<li>Për çdo kombinim (shpërndarje, n) gjenerohet <b>një</b> array i renditur dhe <b>një</b> sekuencë target-esh me seed determinist; të gjithë algoritmet kërkojnë saktësisht të njëjtat target-e në të njëjtin array.</li>"
                + "<li>Target-et e pasuksesshme zgjidhen kryesisht në boshllëqet midis vlerave (ndjekin shpërndarjen e të dhënave) dhe pjesërisht jashtë intervalit të vlerave.</li>"
                + "<li><b>Probes</b> dhe <b>krahasimet e çelësit</b> numërohen në një kalim të veçantë, pa matje kohe. Çdo index i kthyer verifikohet me Arrays.binarySearch si referencë.</li>"
                + "<li>Para matjeve bëhet warm-up global i JIT dhe warm-up për çdo kombinim. Sekuenca përsëritet aq herë sa një matje të zgjasë ≥ 2 ms, që rezolucioni i System.nanoTime() të mos ndikojë.</li>"
                + "<li>Çdo matje përsëritet disa herë; renditja e algoritmeve rrotullohet në çdo përsëritje. Raportohet <b>mediana</b> e ns/kërkim, si dhe mesatarja, minimumi dhe devijimi standard.</li>"
                + "<li>Rezultatet e kërkimeve mblidhen në një checksum që publikohet në një fushë volatile, që JIT të mos i eliminojë thirrjet si kod i vdekur.</li>"
                + "<li>Benchmark-u ekzekutohet në një thread në sfond (SwingWorker); ndërfaqja mbetet e përgjegjshme dhe mund të anulohet.</li></ul>"
                + "<h3>Rregulli i numërimit</h3><p><b>Probe</b> = një element i zgjedhur dhe i inspektuar nga algoritmi (mid, pos, a[0] ose a[bound]). "
                + "<b>Krahasim i çelësit</b> = çdo test relacional (==, &lt;, &gt;) midis target-it dhe një elementi të array-t, përfshirë dy testet e kufijve të Interpolation Search. "
                + "Krahasimet midis indekseve ose midis dy elementeve (a[high] = a[low]) nuk numërohen.</p>"
                + "</body></html>";
    }

    private void styleTable() {
        table.setOpaque(false);
        table.setFillsViewportHeight(true);
        table.setBackground(new Color(0, 0, 0, 0));
        table.setForeground(Theme.TEXT);
        table.setGridColor(new Color(115, 199, 255, 22));
        table.setShowVerticalLines(false);
        table.setRowHeight(28);
        table.setFont(Theme.font(Font.PLAIN, 12.5f));
        table.setSelectionBackground(new Color(37, 99, 235, 110));
        table.setSelectionForeground(Theme.TEXT);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.setDefaultRenderer(Object.class, new CellRenderer());
        JTableHeader h = table.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setOpaque(true);
                l.setBackground(new Color(0x0B2038));
                l.setForeground(Theme.LIGHT);
                l.setFont(Theme.font(Font.BOLD, 11.5f));
                l.setHorizontalAlignment(c <= 2 ? SwingConstants.LEFT : SwingConstants.RIGHT);
                l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(115, 199, 255, 60)),
                        new EmptyBorder(6, 8, 6, 8)));
                return l;
            }
        });
        h.setPreferredSize(new Dimension(100, 32));
        int[] widths = {110, 70, 150, 80, 90, 80, 95, 70, 85, 70, 70, 60, 70};
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // ------------------------------------------------------------------ wiring

    private void wire() {
        runBtn.addActionListener(e -> start());
        cancelBtn.addActionListener(e -> {
            if (runner != null) {
                runner.cancel();
            }
            if (worker != null) {
                worker.cancel(true);
            }
        });
        exportBtn.addActionListener(e -> exportCsv());
        chartMode.addSelectionListener(i -> refreshCharts());
        nCombo.addActionListener(e -> refreshCharts());
        distCombo.addActionListener(e -> refreshCharts());
        scaleMetric.addActionListener(e -> refreshCharts());
        logCheck.addActionListener(e -> refreshCharts());
        rankCombo.addActionListener(e -> {
            if (report != null) {
                report.rank((BenchmarkResult.Metric) rankCombo.getSelectedItem());
                tableModel.fireTableDataChanged();
            }
        });
        bottomMode.addSelectionListener(i -> bottomCards.show(bottomHolder, i == 0 ? "table" : i == 1 ? "interp" : "method"));
        seedField.addActionListener(e -> refreshDistributionChart());
    }

    private void updateButtons(boolean running) {
        runBtn.setEnabled(!running);
        cancelBtn.setEnabled(running);
        exportBtn.setEnabled(!running && report != null);
        for (JCheckBox cb : distChecks) {
            cb.setEnabled(!running);
        }
        for (JCheckBox cb : sizeChecks) {
            cb.setEnabled(!running);
        }
        for (JCheckBox cb : algoChecks) {
            cb.setEnabled(!running);
        }
        searchesCombo.setEnabled(!running);
        successCombo.setEnabled(!running);
        repsCombo.setEnabled(!running);
        warmCombo.setEnabled(!running);
        seedField.setEnabled(!running);
    }

    private BenchmarkConfig readConfig() {
        List<Distribution> ds = new ArrayList<>();
        for (int i = 0; i < distChecks.size(); i++) {
            if (distChecks.get(i).isSelected()) {
                ds.add(Distribution.values()[i]);
            }
        }
        List<Integer> ns = new ArrayList<>();
        for (int i = 0; i < sizeChecks.size(); i++) {
            if (sizeChecks.get(i).isSelected()) {
                ns.add(SIZE_OPTIONS[i]);
            }
        }
        List<AlgorithmType> as = new ArrayList<>();
        for (int i = 0; i < algoChecks.size(); i++) {
            if (algoChecks.get(i).isSelected()) {
                as.add(AlgorithmType.values()[i]);
            }
        }
        if (ds.isEmpty()) {
            throw new IllegalArgumentException("Zgjidhni të paktën një shpërndarje të të dhënave.");
        }
        if (ns.isEmpty()) {
            throw new IllegalArgumentException("Zgjidhni të paktën një madhësi n.");
        }
        if (as.isEmpty()) {
            throw new IllegalArgumentException("Zgjidhni të paktën një algoritëm.");
        }
        Integer seed = ArrayParser.parseIntOrNull(seedField.getText());
        if (seed == null) {
            seedField.setError(true);
            throw new IllegalArgumentException("Seed duhet të jetë numër i plotë.");
        }
        seedField.setError(false);
        int searches = Integer.parseInt(((String) searchesCombo.getSelectedItem()).replace(" ", ""));
        double ratio = Integer.parseInt(((String) successCombo.getSelectedItem()).replace("%", "")) / 100.0;
        int reps = Integer.parseInt((String) repsCombo.getSelectedItem());
        int warm = Integer.parseInt((String) warmCombo.getSelectedItem());
        return new BenchmarkConfig(ds, ns.stream().mapToInt(Integer::intValue).toArray(), as, searches, ratio, reps, warm, seed, 2_000_000L);
    }

    private void start() {
        BenchmarkConfig cfg;
        try {
            cfg = readConfig();
        } catch (IllegalArgumentException ex) {
            statusText.setColor(Theme.ERROR);
            statusText.setText(ex.getMessage());
            return;
        }
        runner = new BenchmarkRunner();
        updateButtons(true);
        progress.setValue(0);
        progress.setRunning(true);
        statusText.setColor(Theme.TEXT2);
        statusText.setText("Duke nisur…");
        final BenchmarkRunner r = runner;
        worker = new SwingWorker<>() {
            @Override
            protected BenchmarkReport doInBackground() throws Exception {
                return r.run(cfg, (done, total, msg) -> publish(new Object[]{done, total, msg}));
            }

            @Override
            protected void process(List<Object[]> chunks) {
                Object[] last = chunks.get(chunks.size() - 1);
                int done = (Integer) last[0];
                int total = (Integer) last[1];
                progress.setValue(total == 0 ? 0 : done / (double) total);
                statusText.setText(last[2] + "  (" + done + "/" + total + ")");
            }

            @Override
            protected void done() {
                progress.setRunning(false);
                try {
                    if (isCancelled()) {
                        statusText.setColor(Theme.WARNING);
                        statusText.setText("Benchmark-u u anulua. Rezultatet e mëparshme (nëse ka) mbeten të shfaqura.");
                    } else {
                        setReport(get());
                        progress.setValue(1);
                        statusText.setColor(Theme.SUCCESS);
                        statusText.setText("Përfundoi në " + Fmt.millis(report.wallTimeNanos) + ". " + report.results().size() + " rreshta rezultatesh.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable c = ex.getCause();
                    if (c instanceof InterruptedException) {
                        statusText.setColor(Theme.WARNING);
                        statusText.setText("Benchmark-u u anulua.");
                    } else {
                        statusText.setColor(Theme.ERROR);
                        statusText.setText("Gabim gjatë benchmark-ut: " + (c == null ? ex.getMessage() : c.getMessage()));
                    }
                } finally {
                    updateButtons(false);
                }
            }
        };
        worker.execute();
    }

    /** Shows a finished report (also used by the CLI screenshot tool). */
    public void setReport(BenchmarkReport rep) {
        this.report = rep;
        rep.rank((BenchmarkResult.Metric) rankCombo.getSelectedItem());
        tableModel.fireTableDataChanged();
        int[] sizes = rep.sizes();
        String prev = (String) nCombo.getSelectedItem();
        nCombo.removeAllItems();
        for (int n : sizes) {
            nCombo.addItem(Fmt.num(n));
        }
        if (prev != null && !"—".equals(prev)) {
            nCombo.setSelectedItem(prev);
        }
        if (nCombo.getSelectedIndex() < 0 || "—".equals(prev) || prev == null) {
            nCombo.setSelectedIndex(sizes.length - 1);
        }
        tileTime.setValue(Fmt.millis(rep.wallTimeNanos));
        tileSearches.setValue(Fmt.num(rep.totalSearchesTimed()));
        tileValid.setValue(rep.allValidated ? "✓ Të gjitha korrekte" : "✗ Mospërputhje");
        tileValid.setAccent(rep.allValidated ? Theme.SUCCESS : Theme.ERROR);
        tileChecksum.setValue(Long.toHexString(rep.checksum).toUpperCase());
        interpretation.setText("<html><body>" + Interpretation.html(rep) + "<p style='color:#6A87A6'>Mjedisi: " + rep.environment + "</p></body></html>");
        interpretation.setCaretPosition(0);
        updateButtons(false);
        refreshCharts();
        refreshDistributionChart();
    }

    private void refreshDistributionChart() {
        Integer s = ArrayParser.parseIntOrNull(seedField.getText());
        long seed = s == null ? 42 : s;
        int n = 1000;
        BenchmarkConfig tmp = new BenchmarkConfig(List.of(Distribution.values()), new int[]{n}, List.of(AlgorithmType.values()), 1, 1, 1, 0, seed, 1);
        List<int[]> data = new ArrayList<>();
        for (Distribution d : Distribution.values()) {
            data.add(DatasetGenerator.generate(d, n, tmp.dataSeed(d, n), BenchmarkConfig.rangeFor(n), false));
        }
        distChart.setData(List.of(Distribution.values()), data, n);
    }

    private void refreshCharts() {
        int mode = chartMode.getSelected();
        boolean bar = mode <= 2;
        boolean line = mode == 3;
        nLabel.setVisible(bar);
        nCombo.setVisible(bar);
        distLabel.setVisible(line);
        distCombo.setVisible(line);
        metricLabel.setVisible(line);
        scaleMetric.setVisible(line);
        logCheck.setVisible(mode <= 3);
        chartCards.show(chartHolder, bar ? "bar" : line ? "line" : "dist");
        barChart.setLogScale(logCheck.isSelected());
        lineChart.setLogScale(logCheck.isSelected());
        if (report == null) {
            barChart.clear();
            lineChart.clear();
            revalidate();
            return;
        }
        List<AlgorithmType> algos = report.algorithms();
        String[] series = algos.stream().map(AlgorithmType::displayName).toArray(String[]::new);
        Color[] colors = algos.stream().map(AlgorithmType::color).toArray(Color[]::new);
        int[] sizes = report.sizes();
        if (bar) {
            BenchmarkResult.Metric m = BenchmarkResult.Metric.values()[mode];
            int ni = Math.max(0, nCombo.getSelectedIndex());
            int n = sizes[Math.min(ni, sizes.length - 1)];
            List<Distribution> ds = report.distributions();
            String[] cats = ds.stream().map(Distribution::label).toArray(String[]::new);
            double[][] v = new double[ds.size()][algos.size()];
            for (int c = 0; c < ds.size(); c++) {
                for (int a = 0; a < algos.size(); a++) {
                    final int cc = c;
                    final int aa = a;
                    v[c][a] = report.find(ds.get(cc), n, algos.get(aa)).map(r -> r.metric(m)).orElse(Double.NaN);
                }
            }
            barChart.setYTitle(m.unit());
            barChart.setData(m.label() + " sipas shpërndarjes  ·  n = " + Fmt.num(n), cats, series, colors, v, m.unit());
        } else if (line) {
            Distribution d = (Distribution) distCombo.getSelectedItem();
            BenchmarkResult.Metric m = (BenchmarkResult.Metric) scaleMetric.getSelectedItem();
            String[] xl = new String[sizes.length];
            for (int i = 0; i < sizes.length; i++) {
                xl[i] = Fmt.num(sizes[i]);
            }
            double[][] v = new double[algos.size()][sizes.length];
            for (int a = 0; a < algos.size(); a++) {
                for (int i = 0; i < sizes.length; i++) {
                    final int ii = i;
                    final int aa = a;
                    v[a][i] = report.find(d, sizes[ii], algos.get(aa)).map(r -> r.metric(m)).orElse(Double.NaN);
                }
            }
            lineChart.setYTitle(m.unit());
            lineChart.setData(m.label() + " kundrejt n  ·  " + d.label(), xl, series, colors, v, m.unit());
        }
        revalidate();
        repaint();
    }

    private void exportCsv() {
        if (report == null) {
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        FileDialog fd = new FileDialog(owner, "Eksporto rezultatet në CSV", FileDialog.SAVE);
        fd.setFile("searchlab_benchmark.csv");
        fd.setVisible(true);
        if (fd.getFile() == null) {
            return;
        }
        String name = fd.getFile().toLowerCase().endsWith(".csv") ? fd.getFile() : fd.getFile() + ".csv";
        File f = new File(fd.getDirectory(), name);
        try {
            CsvExporter.write(report, f.toPath());
            statusText.setColor(Theme.SUCCESS);
            statusText.setText("CSV u ruajt: " + f.getAbsolutePath());
        } catch (Exception ex) {
            statusText.setColor(Theme.ERROR);
            statusText.setText("CSV nuk u ruajt: " + ex.getMessage());
        }
    }

    /** Selects a chart for documentation screenshots. */
    public void showChart(int mode, int bottom) {
        chartMode.setSelected(mode, true);
        bottomMode.setSelected(bottom, true);
        refreshCharts();
    }

    // ------------------------------------------------------------------ table

    private final class ResultsModel extends AbstractTableModel {
        private final String[] cols = {"Shpërndarja", "n", "Algoritmi", "Probes mes.", "Krahasime mes.", "Max probes",
                "ns/kërkim (med.)", "± σ (ns)", "Koha totale", "Suksese", "Dështime", "Rendi", "Validimi"};

        @Override
        public int getRowCount() {
            return report == null ? 0 : report.results().size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int c) {
            return cols[c];
        }

        @Override
        public Object getValueAt(int row, int col) {
            BenchmarkResult r = report.results().get(row);
            return switch (col) {
                case 0 -> r.distribution.label();
                case 1 -> Fmt.num(r.n);
                case 2 -> r.algorithm.displayName();
                case 3 -> Fmt.dec(r.avgProbes, 2);
                case 4 -> Fmt.dec(r.avgComparisons, 2);
                case 5 -> Fmt.num(r.maxProbes);
                case 6 -> Fmt.dec(r.medianNsPerSearch, 1);
                case 7 -> Fmt.dec(r.stdevNsPerSearch, 1);
                case 8 -> Fmt.millis(r.totalTimeNanos);
                case 9 -> Fmt.num(r.successful);
                case 10 -> Fmt.num(r.unsuccessful);
                case 11 -> "#" + r.rank;
                case 12 -> r.validated ? "✓" : "✗";
                default -> "";
            };
        }
    }

    private final class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int row, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, row, col);
            BenchmarkResult r = report.results().get(row);
            l.setBorder(new EmptyBorder(0, 8, 0, 8));
            l.setHorizontalAlignment(col <= 2 ? SwingConstants.LEFT : SwingConstants.RIGHT);
            l.setOpaque(true);
            boolean groupStart = row == 0 || report.results().get(row - 1).n != r.n || report.results().get(row - 1).distribution != r.distribution;
            int group = row / Math.max(1, report.algorithms().size());
            Color bg = group % 2 == 0 ? new Color(0x0D2340) : new Color(0x091A2E);
            l.setBackground(sel ? new Color(0x1E4FB8) : bg);
            l.setForeground(Theme.TEXT);
            l.setFont(Theme.font(col == 2 || col == 11 ? Font.BOLD : Font.PLAIN, 12.5f));
            if (col == 2) {
                l.setForeground(Theme.mix(r.algorithm.color(), Color.WHITE, 0.25f));
            } else if (col == 11) {
                l.setForeground(r.rank == 1 ? new Color(0xFACC15) : r.rank == 2 ? new Color(0xCBD5E1) : new Color(0xD97706));
            } else if (col == 12) {
                l.setForeground(r.validated ? Theme.SUCCESS : Theme.ERROR);
            } else if (col <= 1) {
                l.setForeground(groupStart ? Theme.TEXT : Theme.TEXT3);
            }
            return l;
        }
    }
}
