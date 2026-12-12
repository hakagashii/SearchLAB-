package searchlab.visualization;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import javax.swing.JComponent;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import searchlab.model.SearchStep;
import searchlab.model.StepKind;
import searchlab.ui.Theme;

/**
 * Responsive grid of 3D number cards. The number of columns is derived from the available width and the
 * rows are then balanced (e.g. 30 values → 3 rows × 10 or 2 rows × 15), so values never collapse into one
 * long row and no horizontal scrolling is needed. Card colours always reflect the current {@link SearchStep}.
 */
public class ArrayView extends JComponent implements Scrollable {

    public enum CardState { NEUTRAL, ACTIVE, PROBE, MUTED, FOUND, NOT_FOUND }

    private static final int PAD_X = 18;
    private static final int PAD_Y = 16;
    private static final int TAG_H = 20;
    private static final int ROW_GAP = 10;

    private int[] values = new int[0];
    private SearchStep step;
    private int hover = -1;
    private IntConsumer clickListener;

    // animation state: per card 4 colours × RGBA = 16 floats, plus emphasis and appear
    private float[] cur = new float[0];
    private float[] emph = new float[0];
    private float[] appear = new float[0];
    private long appearStart;
    private final Timer anim;

    public ArrayView() {
        setOpaque(false);
        setToolTipText("");
        anim = new Timer(16, e -> tick());
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int i = indexAt(e.getX(), e.getY());
                if (i != hover) {
                    hover = i;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int i = indexAt(e.getX(), e.getY());
                if (i >= 0 && clickListener != null) {
                    clickListener.accept(i);
                }
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    public void setClickListener(IntConsumer l) {
        this.clickListener = l;
    }

    public void setValues(int[] v) {
        this.values = v.clone();
        int n = values.length;
        cur = new float[n * 16];
        emph = new float[n];
        appear = new float[n];
        float[] neutral = targetColors(CardState.NEUTRAL);
        for (int i = 0; i < n; i++) {
            System.arraycopy(neutral, 0, cur, i * 16, 16);
        }
        appearStart = System.nanoTime();
        step = null;
        hover = -1;
        revalidate();
        repaint();
        anim.start();
    }

    public int[] getValues() {
        return values.clone();
    }

    public void setStep(SearchStep s) {
        this.step = s;
        anim.start();
        repaint();
    }

    // ------------------------------------------------------------------ state

    public CardState stateOf(int i) {
        SearchStep s = step;
        if (s == null) {
            return CardState.NEUTRAL;
        }
        if (s.kind == StepKind.FOUND && i == s.result) {
            return CardState.FOUND;
        }
        if (s.kind == StepKind.NOT_FOUND && i == s.probe) {
            return CardState.NOT_FOUND;
        }
        if (i == s.probe && !s.isTerminal()) {
            return CardState.PROBE;
        }
        if (i < s.mutedBelow || i > s.mutedAbove) {
            return CardState.MUTED;
        }
        if (s.hasInterval() && i >= s.lo && i <= s.hi) {
            return CardState.ACTIVE;
        }
        return CardState.NEUTRAL;
    }

    private static float[] rgba(Color c) {
        return new float[]{c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()};
    }

    /** top, bottom, border, text. */
    static float[] targetColors(CardState s) {
        Color[] c = switch (s) {
            case NEUTRAL -> new Color[]{new Color(0x1E416C), new Color(0x132D4F), new Color(115, 199, 255, 70), Theme.TEXT};
            case ACTIVE -> new Color[]{new Color(0x0E5C84), new Color(0x093659), Theme.CYAN, new Color(0xEAFBFF)};
            case PROBE -> new Color[]{new Color(0xFDBA74), new Color(0xF97316), new Color(0xFFE4C4), new Color(0x2A1300)};
            case MUTED -> new Color[]{new Color(0x10223A), new Color(0x0B192C), new Color(115, 199, 255, 22), new Color(148, 175, 203, 95)};
            case FOUND -> new Color[]{new Color(0x4ADE80), new Color(0x16A34A), new Color(0xBBF7D0), new Color(0x032B12)};
            case NOT_FOUND -> new Color[]{new Color(0xF87171), new Color(0xDC2626), new Color(0xFECACA), Color.WHITE};
        };
        float[] out = new float[16];
        for (int k = 0; k < 4; k++) {
            System.arraycopy(rgba(c[k]), 0, out, k * 4, 4);
        }
        return out;
    }

    private static Color glowColor(CardState s) {
        return switch (s) {
            case PROBE -> Theme.ORANGE;
            case FOUND -> Theme.SUCCESS;
            case NOT_FOUND -> Theme.ERROR;
            case ACTIVE -> Theme.CYAN;
            default -> null;
        };
    }

    private void tick() {
        boolean moving = false;
        int n = values.length;
        float elapsed = (System.nanoTime() - appearStart) / 1e9f;
        for (int i = 0; i < n; i++) {
            CardState st = stateOf(i);
            float[] t = targetColors(st);
            int base = i * 16;
            for (int k = 0; k < 16; k++) {
                float d = t[k] - cur[base + k];
                if (Math.abs(d) > 0.6f) {
                    cur[base + k] += d * 0.2f;
                    moving = true;
                } else {
                    cur[base + k] = t[k];
                }
            }
            float te = (st == CardState.PROBE || st == CardState.FOUND || st == CardState.NOT_FOUND) ? 1f : 0f;
            float de = te - emph[i];
            if (Math.abs(de) > 0.01f) {
                emph[i] += de * 0.2f;
                moving = true;
            } else {
                emph[i] = te;
            }
            float delay = Math.min(0.6f, i * 0.012f);
            float a = Math.max(0f, Math.min(1f, (elapsed - delay) / 0.28f));
            if (a < 1f) {
                moving = true;
            }
            appear[i] = a;
        }
        repaint();
        if (!moving) {
            anim.stop();
        }
    }

    // ------------------------------------------------------------------ geometry

    /** Computed grid geometry for the current width. */
    public static final class Grid {
        public int cardW;
        public int cardH;
        public int gap;
        public int cols;
        public int rows;
        public int x0;
        public int y0;
        public int cellH;
        public int contentH;
    }

    /**
     * Chooses the largest card size (all cards share it) whose balanced grid fits the available width and,
     * when possible, height. Only if even the smallest size does not fit is vertical scrolling used.
     */
    public Grid grid(int width, int height) {
        int n = values.length;
        int max = n <= 30 ? 68 : n <= 60 ? 60 : n <= 120 ? 52 : 46;
        Grid best = null;
        for (int size = max; size >= 40; size -= 4) {
            best = layoutFor(size, width, height);
            if (height <= 0 || best.contentH <= height) {
                break;
            }
        }
        return best;
    }

    private Grid layoutFor(int size, int width, int height) {
        int n = values.length;
        Grid g = new Grid();
        g.cardW = size;
        g.cardH = size;
        g.gap = Math.max(7, size / 6);
        int avail = Math.max(g.cardW, width - 2 * PAD_X);
        int maxCols = Math.max(1, (avail + g.gap) / (g.cardW + g.gap));
        if (n == 0) {
            g.cols = 0;
            g.rows = 0;
        } else {
            g.rows = (n + maxCols - 1) / maxCols;
            g.cols = (n + g.rows - 1) / g.rows; // balance the rows
        }
        g.cellH = g.cardH + TAG_H + ROW_GAP;
        int gridW = g.cols * g.cardW + Math.max(0, g.cols - 1) * g.gap;
        g.contentH = g.rows * g.cellH - ROW_GAP + 2 * PAD_Y + 6;
        g.x0 = Math.max(PAD_X, (width - gridW) / 2);
        g.y0 = PAD_Y + 6 + Math.max(0, (height - g.contentH) / 2);
        return g;
    }

    private Rectangle cardRect(Grid g, int i) {
        int r = i / g.cols;
        int c = i % g.cols;
        return new Rectangle(g.x0 + c * (g.cardW + g.gap), g.y0 + r * g.cellH, g.cardW, g.cardH);
    }

    private int indexAt(int x, int y) {
        if (values.length == 0) {
            return -1;
        }
        Grid g = grid(getWidth(), getHeight());
        for (int i = 0; i < values.length; i++) {
            Rectangle r = cardRect(g, i);
            r.grow(2, 4);
            if (r.contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = indexAt(e.getX(), e.getY());
        if (i < 0) {
            return null;
        }
        return "<html><b>index " + i + "</b> &nbsp;·&nbsp; vlera " + values[i] + "<br><span style='color:#94AFCB'>Kliko për ta vendosur si target</span></html>";
    }

    @Override
    public Dimension getPreferredSize() {
        int w = getWidth() > 0 ? getWidth() : 640;
        int h = 0;
        Container p = getParent();
        if (p instanceof JViewport vp && vp.getWidth() > 0) {
            w = vp.getWidth();
            h = vp.getHeight();
        }
        Grid g = grid(w, h);
        return new Dimension(w, Math.max(120, g.contentH));
    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        int old = getWidth();
        super.setBounds(x, y, w, h);
        if (old != w) {
            revalidate();
        }
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL ? visibleRect.height - 24 : visibleRect.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        Container p = getParent();
        return p instanceof JViewport && p.getHeight() > getPreferredSize().height;
    }

    // ------------------------------------------------------------------ painting

    private Color col(int i, int k) {
        int b = i * 16 + k * 4;
        return new Color(clamp(cur[b]), clamp(cur[b + 1]), clamp(cur[b + 2]), clamp(cur[b + 3]));
    }

    private static int clamp(float v) {
        return Math.max(0, Math.min(255, Math.round(v)));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = Theme.hq(g0);
        int n = values.length;
        if (n == 0) {
            g.setFont(Theme.font(Font.PLAIN, 15f));
            g.setColor(Theme.TEXT2);
            String s = "Array është bosh. Gjeneroni ose shkruani një array të renditur.";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(s, (getWidth() - fm.stringWidth(s)) / 2, getHeight() / 2);
            g.dispose();
            return;
        }
        Grid gr = grid(getWidth(), getHeight());
        Rectangle clip = g.getClipBounds();
        Composite base = g.getComposite();
        for (int i = 0; i < n; i++) {
            Rectangle r = cardRect(gr, i);
            if (clip != null && !clip.intersects(new Rectangle(r.x - 20, r.y - 20, r.width + 40, r.height + TAG_H + 40))) {
                continue;
            }
            float ap = appear.length > i ? appear[i] : 1f;
            if (ap <= 0f) {
                continue;
            }
            if (ap < 1f) {
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, ap));
            }
            float lift = emph[i] * 6f + (i == hover ? 2f : 0f) - (1f - ap) * 12f;
            paintCard(g, gr, i, r.x, r.y - lift, r.width, r.height);
            paintTag(g, gr, i, r);
            if (ap < 1f) {
                g.setComposite(base);
            }
        }
        g.dispose();
    }

    private void paintCard(Graphics2D g, Grid gr, int i, float x, float y, float w, float h) {
        CardState st = stateOf(i);
        Color top = col(i, 0);
        Color bottom = col(i, 1);
        Color border = col(i, 2);
        Color text = col(i, 3);
        float arc = Math.max(10, w * 0.24f);
        // shadow and slab thickness
        Theme.shadow(g, x, y + 2, w, h, arc, 6, 140, 4 + emph[i] * 3);
        g.setColor(Theme.mix(bottom, Color.BLACK, 0.45f));
        g.fill(new RoundRectangle2D.Float(x, y + 4, w, h, arc, arc));
        Color gc = glowColor(st);
        if (gc != null) {
            int strength = st == CardState.ACTIVE ? 26 : (int) (40 + 80 * emph[i]);
            Theme.glow(g, x, y, w, h, arc, gc, st == CardState.ACTIVE ? 3 : 6, strength);
        }
        RoundRectangle2D.Float body = new RoundRectangle2D.Float(x, y, w, h, arc, arc);
        g.setPaint(new GradientPaint(0, y, top, 0, y + h, bottom));
        g.fill(body);
        // gloss
        g.setPaint(new GradientPaint(0, y, new Color(255, 255, 255, 52), 0, y + h * 0.5f, new Color(255, 255, 255, 0)));
        g.fill(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h * 0.5f, arc, arc));
        g.setStroke(new BasicStroke(i == hover ? 1.8f : 1.2f));
        g.setColor(i == hover ? Theme.mix(border, Color.WHITE, 0.35f) : border);
        g.draw(new RoundRectangle2D.Float(x + 0.6f, y + 0.6f, w - 1.2f, h - 1.2f, arc, arc));

        // value, auto-fitted
        String v = String.valueOf(values[i]);
        float size = h * 0.34f;
        Font f = Theme.font(Font.BOLD, size);
        FontMetrics fm = g.getFontMetrics(f);
        while (fm.stringWidth(v) > w - 10 && size > 8) {
            size -= 0.5f;
            f = Theme.font(Font.BOLD, size);
            fm = g.getFontMetrics(f);
        }
        g.setFont(f);
        g.setColor(text);
        g.drawString(v, x + (w - fm.stringWidth(v)) / 2f, y + h * 0.47f + fm.getAscent() / 2f - 2);
        // index
        String idx = String.valueOf(i);
        Font fi = Theme.font(Font.PLAIN, Math.max(9f, h * 0.17f));
        g.setFont(fi);
        FontMetrics fmi = g.getFontMetrics();
        g.setColor(Theme.alpha(text, Math.min(text.getAlpha(), 165)));
        g.drawString(idx, x + (w - fmi.stringWidth(idx)) / 2f, y + h - 6);
    }

    private void paintTag(Graphics2D g, Grid gr, int i, Rectangle r) {
        SearchStep s = step;
        if (s == null) {
            return;
        }
        List<String> labels = new ArrayList<>();
        Color c = Theme.CYAN;
        if (s.hasInterval() && s.lo == i) {
            labels.add("low");
        }
        if (s.probe == i && !s.probeLabel.isEmpty() && !s.isTerminal()) {
            labels.add(s.probeLabel);
            c = Theme.ORANGE;
        }
        if (s.bound == i && s.probe != i) {
            labels.add("bound");
            c = new Color(0xC4B5FD);
        }
        if (s.hasInterval() && s.hi == i) {
            labels.add("high");
        }
        if (s.kind == StepKind.FOUND && s.result == i) {
            labels.clear();
            labels.add("u gjet");
            c = Theme.SUCCESS;
        }
        if (labels.isEmpty()) {
            return;
        }
        float maxW = r.width + gr.gap - 2;
        String text = String.join(" · ", labels);
        float size = 11f;
        Font f = Theme.font(Font.BOLD, size);
        FontMetrics fm = g.getFontMetrics(f);
        while (fm.stringWidth(text) + 10 > maxW && size > 8.5f) {
            size -= 0.5f;
            f = Theme.font(Font.BOLD, size);
            fm = g.getFontMetrics(f);
        }
        if (fm.stringWidth(text) + 10 > maxW) {
            List<String> shortL = new ArrayList<>();
            for (String l : labels) {
                shortL.add(switch (l) {
                    case "low" -> "L";
                    case "high" -> "H";
                    case "mid" -> "M";
                    case "pos" -> "P";
                    case "bound" -> "B";
                    default -> l;
                });
            }
            text = String.join("·", shortL);
        }
        g.setFont(f);
        float tw = fm.stringWidth(text) + 10;
        float tx = r.x + (r.width - tw) / 2f;
        float ty = r.y + r.height + 7;
        g.setColor(Theme.alpha(c, 40));
        g.fill(new RoundRectangle2D.Float(tx, ty, tw, 16, 8, 8));
        g.setColor(Theme.alpha(c, 150));
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Float(tx, ty, tw, 16, 8, 8));
        g.setColor(Theme.mix(c, Color.WHITE, 0.45f));
        g.drawString(text, tx + 5, ty + 8 + fm.getAscent() / 2f - 1.5f);
    }
}
