package searchlab.visualization;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import searchlab.ui.Theme;
import searchlab.utils.Fmt;

/** Shared axis, scale, legend, tooltip and empty-state logic for the Java2D charts. */
public abstract class ChartBase extends JComponent {

    protected record Hit(Shape shape, String text, Color color) {
    }

    protected final List<Hit> hits = new ArrayList<>();
    protected Hit hovered;
    protected int mouseX;
    protected int mouseY;
    protected boolean logScale;
    protected String yTitle = "";
    protected String emptyMessage = "Ekzekutoni një benchmark për të parë rezultatet.";

    protected double yMin;
    protected double yMax;
    protected Rectangle plot = new Rectangle();

    protected ChartBase() {
        setOpaque(false);
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
                Hit h = null;
                for (Hit hit : hits) {
                    if (hit.shape.contains(e.getPoint())) {
                        h = hit;
                    }
                }
                if (h != hovered || h != null) {
                    hovered = h;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = null;
                repaint();
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    public void setLogScale(boolean log) {
        this.logScale = log;
        repaint();
    }

    public void setYTitle(String t) {
        this.yTitle = t;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(600, 340);
    }

    /** Prepares yMin/yMax for the data range (handles log scale). */
    protected void setRange(double minPositive, double max) {
        if (!(max > 0)) {
            max = 1;
        }
        if (logScale) {
            double lo = Math.pow(10, Math.floor(Math.log10(Math.max(minPositive, 1e-3))));
            double hi = Math.pow(10, Math.ceil(Math.log10(max)));
            if (hi <= lo) {
                hi = lo * 10;
            }
            yMin = lo;
            yMax = hi;
        } else {
            yMin = 0;
            double step = niceStep(max / 5.0);
            yMax = Math.ceil(max * 1.08 / step) * step;
        }
    }

    protected double mapY(double v) {
        double t;
        if (logScale) {
            double lv = Math.log10(Math.max(v, yMin));
            t = (lv - Math.log10(yMin)) / (Math.log10(yMax) - Math.log10(yMin));
        } else {
            t = (v - yMin) / (yMax - yMin);
        }
        t = Math.max(0, Math.min(1, t));
        return plot.y + plot.height - t * plot.height;
    }

    protected static double niceStep(double raw) {
        if (raw <= 0) {
            return 1;
        }
        double exp = Math.pow(10, Math.floor(Math.log10(raw)));
        double f = raw / exp;
        double nf = f < 1.5 ? 1 : f < 3 ? 2 : f < 7 ? 5 : 10;
        return nf * exp;
    }

    protected List<Double> ticks() {
        List<Double> t = new ArrayList<>();
        if (logScale) {
            int decades = (int) Math.round(Math.log10(yMax / yMin));
            for (double v = yMin; v <= yMax * 1.0001; v *= 10) {
                t.add(v);
                if (decades <= 2) {
                    if (v * 2 < yMax) {
                        t.add(v * 2);
                    }
                    if (v * 5 < yMax) {
                        t.add(v * 5);
                    }
                }
            }
        } else {
            double step = niceStep((yMax - yMin) / 5.0);
            for (double v = yMin; v <= yMax + step * 0.001; v += step) {
                t.add(v);
            }
        }
        return t;
    }

    protected void drawYAxis(Graphics2D g) {
        g.setFont(Theme.font(Font.PLAIN, 11.5f));
        FontMetrics fm = g.getFontMetrics();
        for (double v : ticks()) {
            float y = (float) mapY(v);
            g.setColor(new Color(115, 199, 255, 22));
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{4f, 4f}, 0f));
            g.draw(new Line2D.Float(plot.x, y, plot.x + plot.width, y));
            String s = Math.abs(v - Math.rint(v)) < 1e-9 ? Fmt.num(Math.round(v)) : Fmt.smart(v);
            g.setColor(Theme.TEXT2);
            g.drawString(s, plot.x - 8 - fm.stringWidth(s), y + fm.getAscent() / 2f - 2);
        }
        g.setStroke(new BasicStroke(1.2f));
        g.setColor(new Color(115, 199, 255, 80));
        g.draw(new Line2D.Float(plot.x, plot.y + plot.height, plot.x + plot.width, plot.y + plot.height));
        g.draw(new Line2D.Float(plot.x, plot.y, plot.x, plot.y + plot.height));
        // y title (rotated)
        Graphics2D r = (Graphics2D) g.create();
        r.setFont(Theme.font(Font.BOLD, 11.5f));
        r.setColor(Theme.LIGHT);
        String title = yTitle + (logScale ? "  (shkallë log)" : "");
        FontMetrics tfm = r.getFontMetrics();
        r.rotate(-Math.PI / 2);
        r.drawString(title, -(plot.y + plot.height / 2f + tfm.stringWidth(title) / 2f), 16);
        r.dispose();
    }

    protected void drawLegend(Graphics2D g, String[] names, Color[] colors, int x, int y) {
        g.setFont(Theme.font(Font.PLAIN, 12f));
        FontMetrics fm = g.getFontMetrics();
        int cx = x;
        for (int i = 0; i < names.length; i++) {
            g.setColor(colors[i]);
            g.fill(new RoundRectangle2D.Float(cx, y - 9, 12, 12, 4, 4));
            g.setColor(Theme.TEXT);
            g.drawString(names[i], cx + 18, y + 1);
            cx += 18 + fm.stringWidth(names[i]) + 22;
        }
    }

    protected int legendWidth(Graphics2D g, String[] names) {
        FontMetrics fm = g.getFontMetrics(Theme.font(Font.PLAIN, 12f));
        int w = 0;
        for (String n : names) {
            w += 18 + fm.stringWidth(n) + 22;
        }
        return w - 22;
    }

    protected void drawEmpty(Graphics2D g) {
        int w = getWidth();
        int h = getHeight();
        g.setColor(new Color(115, 199, 255, 50));
        g.setStroke(new BasicStroke(2f));
        int bw = 54;
        int bx = w / 2 - bw / 2;
        int by = h / 2 - 54;
        for (int i = 0; i < 4; i++) {
            int bh = 10 + i * 9;
            g.draw(new RoundRectangle2D.Float(bx + i * 14, by + 40 - bh, 9, bh, 3, 3));
        }
        g.setFont(Theme.font(Font.PLAIN, 14f));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Theme.TEXT2);
        g.drawString(emptyMessage, (w - fm.stringWidth(emptyMessage)) / 2f, h / 2f + 14);
    }

    protected void drawTooltip(Graphics2D g) {
        if (hovered == null) {
            return;
        }
        g.setFont(Theme.font(Font.BOLD, 12f));
        FontMetrics fm = g.getFontMetrics();
        String[] lines = hovered.text.split("\n");
        int tw = 0;
        for (String l : lines) {
            tw = Math.max(tw, fm.stringWidth(l));
        }
        int th = lines.length * (fm.getHeight() + 2) + 12;
        int bw = tw + 24;
        int x = Math.min(mouseX + 14, getWidth() - bw - 4);
        int y = Math.max(4, mouseY - th - 8);
        Theme.shadow(g, x, y, bw, th, 10, 6, 140, 3);
        g.setColor(new Color(0x0B2340));
        g.fill(new RoundRectangle2D.Float(x, y, bw, th, 10, 10));
        g.setColor(Theme.alpha(hovered.color, 200));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, bw - 1, th - 1, 10, 10));
        g.setColor(hovered.color);
        g.fill(new Ellipse2D.Float(x + 9, y + 11, 7, 7));
        for (int i = 0; i < lines.length; i++) {
            g.setColor(i == 0 ? Theme.TEXT : Theme.TEXT2);
            g.setFont(Theme.font(i == 0 ? Font.BOLD : Font.PLAIN, 12f));
            g.drawString(lines[i], x + (i == 0 ? 20 : 12), y + 8 + fm.getAscent() + i * (fm.getHeight() + 2));
        }
    }
}
