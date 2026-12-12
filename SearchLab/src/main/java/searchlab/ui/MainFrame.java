package searchlab.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** Main application window: header with navigation and the three sections. */
public class MainFrame extends JFrame {

    private static final String[] TABS = {"Visual Lab", "Benchmark Lab", "Teoria & Udhëzuesi"};

    private final CardLayout cards = new CardLayout();
    private final FadePanel content = new FadePanel(cards);
    private final NavTabs nav = new NavTabs();
    public final VisualLabPanel visualLab = new VisualLabPanel();
    public final BenchmarkLabPanel benchmarkLab = new BenchmarkLabPanel();
    public final TheoryPanel theory = new TheoryPanel();

    public MainFrame() {
        super("SearchLab — BLUE 3D");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        BackgroundPanel root = new BackgroundPanel();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(14, 22, 2, 22));
        header.add(new Logo(), BorderLayout.WEST);
        JPanel navWrap = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));
        navWrap.setOpaque(false);
        navWrap.add(nav);
        header.add(navWrap, BorderLayout.CENTER);
        JComponent balance = new JComponent() {
            @Override
            public Dimension getPreferredSize() {
                return new Logo().getPreferredSize();
            }
        };
        header.add(balance, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        content.setOpaque(false);
        content.add(visualLab, TABS[0]);
        content.add(benchmarkLab, TABS[1]);
        content.add(theory, TABS[2]);
        root.add(content, BorderLayout.CENTER);

        int mask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, mask), "tab" + i);
            root.getActionMap().put("tab" + i, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    select(idx);
                }
            });
        }

        setIconImages(icons());
        setMinimumSize(new Dimension(1180, 720));
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = Math.min(1500, Math.max(1180, (int) (screen.width * 0.92)));
        int h = Math.min(940, Math.max(720, (int) (screen.height * 0.92)));
        setSize(Math.min(w, screen.width), Math.min(h, screen.height));
        setLocationRelativeTo(null);
    }

    public void select(int i) {
        nav.setSelected(i);
        cards.show(content, TABS[i]);
        content.fade();
    }

    private static List<Image> icons() {
        List<Image> list = new ArrayList<>();
        for (int s : new int[]{16, 32, 64, 128, 256}) {
            BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = Theme.hq(img.getGraphics());
            Logo.paintMark(g, 0, 0, s);
            g.dispose();
            list.add(img);
        }
        return list;
    }

    // ------------------------------------------------------------------ background

    private static final class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, Theme.BG2, 0, h, Theme.BG));
            g2.fillRect(0, 0, w, h);
            float r1 = Math.max(w, h) * 0.55f;
            g2.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.12f, h * 0.05f), r1, new float[]{0f, 1f},
                    new Color[]{new Color(37, 99, 235, 70), new Color(37, 99, 235, 0)}));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.92f, h * 0.95f), r1 * 0.9f, new float[]{0f, 1f},
                    new Color[]{new Color(139, 92, 246, 42), new Color(139, 92, 246, 0)}));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.6f, h * 0.0f), r1 * 0.5f, new float[]{0f, 1f},
                    new Color[]{new Color(0, 217, 255, 26), new Color(0, 217, 255, 0)}));
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        }
    }

    /** Card container that fades in the newly shown section. */
    private static final class FadePanel extends JPanel {
        private float overlay;
        private final Timer timer;

        FadePanel(CardLayout layout) {
            super(layout);
            timer = new Timer(16, e -> {
                overlay -= 0.08f;
                if (overlay <= 0) {
                    overlay = 0;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
        }

        void fade() {
            overlay = 0.85f;
            timer.restart();
        }

        @Override
        public void paint(Graphics g) {
            super.paint(g);
            if (overlay > 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, overlay));
                g2.setColor(Theme.BG2);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        }
    }

    // ------------------------------------------------------------------ logo

    private static final class Logo extends JComponent {
        Logo() {
            setFont(Theme.font(Font.BOLD, 20f));
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(250, 46);
        }

        static void paintMark(Graphics2D g, float x, float y, float s) {
            // isometric cube mark
            float cx = x + s / 2f;
            float top = y + s * 0.08f;
            float hw = s * 0.42f;
            float hh = s * 0.24f;
            GeneralPath topFace = new GeneralPath();
            topFace.moveTo(cx, top);
            topFace.lineTo(cx + hw, top + hh);
            topFace.lineTo(cx, top + 2 * hh);
            topFace.lineTo(cx - hw, top + hh);
            topFace.closePath();
            GeneralPath left = new GeneralPath();
            left.moveTo(cx - hw, top + hh);
            left.lineTo(cx, top + 2 * hh);
            left.lineTo(cx, y + s * 0.92f);
            left.lineTo(cx - hw, y + s * 0.92f - hh);
            left.closePath();
            GeneralPath right = new GeneralPath();
            right.moveTo(cx + hw, top + hh);
            right.lineTo(cx, top + 2 * hh);
            right.lineTo(cx, y + s * 0.92f);
            right.lineTo(cx + hw, y + s * 0.92f - hh);
            right.closePath();
            g.setPaint(new GradientPaint(cx - hw, top, new Color(0x7DE3FF), cx + hw, top + 2 * hh, Theme.CYAN));
            g.fill(topFace);
            g.setPaint(new GradientPaint(cx - hw, top + hh, Theme.BLUE, cx, y + s, new Color(0x1E3A8A)));
            g.fill(left);
            g.setPaint(new GradientPaint(cx, top + hh, new Color(0x3B82F6), cx + hw, y + s, new Color(0x6D28D9)));
            g.fill(right);
            g.setColor(new Color(255, 255, 255, 90));
            g.setStroke(new BasicStroke(Math.max(1f, s / 40f)));
            g.draw(topFace);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.hq(g);
            Theme.glow(g2, 6, 8, 30, 30, 10, Theme.CYAN, 5, 40);
            paintMark(g2, 2, 4, 38);
            g2.setFont(Theme.font(Font.BOLD, 21f));
            FontMetrics fm = g2.getFontMetrics();
            String a = "SEARCH";
            String b = "LAB";
            g2.setColor(Theme.TEXT);
            g2.drawString(a, 50, 25);
            int aw = fm.stringWidth(a);
            g2.setPaint(new GradientPaint(50 + aw, 0, Theme.CYAN, 50 + aw + fm.stringWidth(b), 0, Theme.LIGHT));
            g2.drawString(b, 50 + aw, 25);
            g2.setFont(Theme.font(Font.PLAIN, 11.5f));
            g2.setColor(Theme.TEXT2);
            g2.drawString("Laborator i algoritmeve të kërkimit", 51, 41);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ navigation

    private final class NavTabs extends JComponent {
        private int selected;
        private int hover = -1;
        private final int[] widths = new int[TABS.length];

        NavTabs() {
            setFont(Theme.font(Font.BOLD, 14f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFocusable(true);
            MouseAdapter ma = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int h = indexAt(e.getX());
                    if (h != hover) {
                        hover = h;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = -1;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    int i = indexAt(e.getX());
                    if (i >= 0) {
                        select(i);
                    }
                }
            };
            addMouseListener(ma);
            addMouseMotionListener(ma);
            getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "r");
            getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "l");
            getActionMap().put("r", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    select(Math.min(TABS.length - 1, selected + 1));
                }
            });
            getActionMap().put("l", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    select(Math.max(0, selected - 1));
                }
            });
        }

        void setSelected(int i) {
            selected = i;
            repaint();
        }

        private void computeWidths() {
            FontMetrics fm = getFontMetrics(getFont());
            for (int i = 0; i < TABS.length; i++) {
                widths[i] = fm.stringWidth(TABS[i]) + 44;
            }
        }

        private int indexAt(int x) {
            computeWidths();
            int cx = 5;
            for (int i = 0; i < TABS.length; i++) {
                if (x >= cx && x < cx + widths[i]) {
                    return i;
                }
                cx += widths[i] + 4;
            }
            return -1;
        }

        @Override
        public Dimension getPreferredSize() {
            computeWidths();
            int w = 10;
            for (int x : widths) {
                w += x + 4;
            }
            return new Dimension(w, 48);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.hq(g);
            computeWidths();
            int h = getHeight();
            RoundRectangle2D.Float track = new RoundRectangle2D.Float(0.5f, 2.5f, getWidth() - 1, h - 5, h - 5, h - 5);
            g2.setColor(new Color(8, 22, 41, 200));
            g2.fill(track);
            g2.setColor(isFocusOwner() ? Theme.alpha(Theme.CYAN, 140) : Theme.BORDER);
            g2.draw(track);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = 5;
            for (int i = 0; i < TABS.length; i++) {
                RoundRectangle2D.Float pill = new RoundRectangle2D.Float(x, 7, widths[i], h - 14, h - 14, h - 14);
                if (i == selected) {
                    Theme.glow(g2, x, 7, widths[i], h - 14, h - 14, Theme.CYAN, 4, 45);
                    g2.setPaint(new GradientPaint(0, 7, Theme.BLUE, 0, h - 7, new Color(0x0E7490)));
                    g2.fill(pill);
                    g2.setPaint(new GradientPaint(0, 7, new Color(255, 255, 255, 60), 0, h / 2f, new Color(255, 255, 255, 0)));
                    g2.fill(pill);
                    g2.setColor(new Color(170, 235, 255, 120));
                    g2.draw(pill);
                } else if (i == hover) {
                    g2.setColor(new Color(115, 199, 255, 30));
                    g2.fill(pill);
                }
                g2.setColor(i == selected ? Theme.TEXT : i == hover ? Theme.TEXT : Theme.TEXT2);
                g2.drawString(TABS[i], x + (widths[i] - fm.stringWidth(TABS[i])) / 2f, (h - fm.getHeight()) / 2f + fm.getAscent());
                x += widths[i] + 4;
            }
            g2.dispose();
        }
    }
}
