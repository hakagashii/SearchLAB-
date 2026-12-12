package searchlab.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** BLUE 3D design tokens and shared Java2D painting helpers. */
public final class Theme {

    public static final Color BG = new Color(0x06101E);
    public static final Color BG2 = new Color(0x0A1930);
    public static final Color CARD = new Color(0x102844);
    public static final Color CARD_HI = new Color(0x15345A);
    public static final Color BLUE = new Color(0x2563EB);
    public static final Color BLUE_DEEP = new Color(0x1D4ED8);
    public static final Color CYAN = new Color(0x00D9FF);
    public static final Color LIGHT = new Color(0x73C7FF);
    public static final Color VIOLET = new Color(0x8B5CF6);
    public static final Color TEXT = new Color(0xF4F8FF);
    public static final Color TEXT2 = new Color(0x94AFCB);
    public static final Color TEXT3 = new Color(0x6A87A6);
    public static final Color SUCCESS = new Color(0x22C55E);
    public static final Color WARNING = new Color(0xF59E0B);
    public static final Color ERROR = new Color(0xEF4444);
    public static final Color ORANGE = new Color(0xFB923C);
    public static final Color BORDER = new Color(115, 199, 255, 38);
    public static final Color BORDER_STRONG = new Color(115, 199, 255, 80);
    public static final Color FIELD = new Color(0x0A1C33);

    public static final String FAMILY;
    public static final String MONO;

    static {
        Set<String> fonts = new HashSet<>(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        FAMILY = pick(fonts, "Segoe UI", "Helvetica Neue", "Inter", "SF Pro Text", "Arial", Font.SANS_SERIF);
        MONO = pick(fonts, "JetBrains Mono", "Menlo", "Consolas", "SF Mono", "DejaVu Sans Mono", Font.MONOSPACED);
    }

    private Theme() {
    }

    private static String pick(Set<String> available, String... names) {
        for (String n : names) {
            if (available.contains(n)) {
                return n;
            }
        }
        return names[names.length - 1];
    }

    public static Font font(int style, float size) {
        return new Font(FAMILY, style, Math.round(size)).deriveFont(size);
    }

    public static Font mono(int style, float size) {
        return new Font(MONO, style, Math.round(size)).deriveFont(size);
    }

    public static Graphics2D hq(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g2;
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Color mix(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t),
                Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }

    /** Soft drop shadow made of stacked translucent rounded rectangles. */
    public static void shadow(Graphics2D g, float x, float y, float w, float h, float arc, int spread, int maxAlpha, float dy) {
        for (int i = spread; i >= 1; i--) {
            int a = (int) (maxAlpha * (1f - (float) i / (spread + 1)) / spread * 2.2f);
            g.setColor(new Color(0, 4, 14, Math.max(0, Math.min(255, a))));
            g.fill(new RoundRectangle2D.Float(x - i, y - i + dy, w + 2 * i, h + 2 * i, arc + 2 * i, arc + 2 * i));
        }
    }

    /** Coloured glow around a rounded rectangle. */
    public static void glow(Graphics2D g, float x, float y, float w, float h, float arc, Color c, int spread, int maxAlpha) {
        for (int i = spread; i >= 1; i--) {
            int a = (int) (maxAlpha * Math.pow(1f - (float) i / (spread + 1), 2));
            g.setColor(alpha(c, a));
            g.setStroke(new BasicStroke(2f));
            g.draw(new RoundRectangle2D.Float(x - i, y - i, w + 2 * i, h + 2 * i, arc + 2 * i, arc + 2 * i));
        }
    }

    /** Glass surface used by all cards. */
    public static void paintSurface(Graphics2D g, float x, float y, float w, float h, float arc, boolean shadow) {
        if (shadow) {
            shadow(g, x, y, w, h, arc, 10, 120, 6);
        }
        RoundRectangle2D.Float r = new RoundRectangle2D.Float(x, y, w, h, arc, arc);
        g.setPaint(new GradientPaint(x, y, new Color(0x13304F), x, y + h, new Color(0x0C1F37)));
        g.fill(r);
        // subtle top light
        g.setPaint(new GradientPaint(x, y, new Color(115, 199, 255, 26), x, y + Math.min(h, 90), new Color(115, 199, 255, 0)));
        g.fill(r);
        g.setStroke(new BasicStroke(1f));
        g.setPaint(new GradientPaint(x, y, new Color(140, 210, 255, 70), x, y + h, new Color(115, 199, 255, 18)));
        g.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, arc, arc));
    }
}
