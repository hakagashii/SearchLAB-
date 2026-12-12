package searchlab.visualization;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

import searchlab.data.Distribution;
import searchlab.ui.Theme;
import searchlab.utils.Fmt;

/**
 * Small multiples of "value versus index" for each distribution. Interpolation Search assumes this curve is
 * a straight line (dashed diagonal); the further the real curve is from it, the worse its estimates.
 */
public class DistributionChart extends ChartBase {
    private List<Distribution> distributions = List.of();
    private List<int[]> data = List.of();
    private int n;

    public void setData(List<Distribution> distributions, List<int[]> data, int n) {
        this.distributions = List.copyOf(distributions);
        this.data = List.copyOf(data);
        this.n = n;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = Theme.hq(g0);
        hits.clear();
        if (distributions.isEmpty()) {
            drawEmpty(g);
            g.dispose();
            return;
        }
        int w = getWidth();
        int h = getHeight();
        g.setFont(Theme.font(Font.BOLD, 14f));
        g.setColor(Theme.TEXT);
        g.drawString("Forma e të dhënave: vlera a[i] kundrejt index i  (n = " + Fmt.num(n) + ")", 16, 22);
        g.setFont(Theme.font(Font.PLAIN, 12f));
        g.setColor(Theme.TEXT2);
        g.drawString("Vija e ndërprerë = supozimi linear i Interpolation Search. Sa më afër saj, aq më të sakta janë vlerësimet e pozicionit.", 16, 40);

        int k = distributions.size();
        int cols = k <= 2 ? k : (w > 900 ? Math.min(4, k) : 2);
        int rows = (k + cols - 1) / cols;
        int top = 54;
        int gap = 14;
        double cw = (w - 16 - 16 - (cols - 1) * gap) / (double) cols;
        double ch = (h - top - 12 - (rows - 1) * gap) / (double) rows;
        for (int idx = 0; idx < k; idx++) {
            int r = idx / cols;
            int c = idx % cols;
            double x = 16 + c * (cw + gap);
            double y = top + r * (ch + gap);
            paintPanel(g, distributions.get(idx), data.get(idx), x, y, cw, ch);
        }
        drawTooltip(g);
        g.dispose();
    }

    private void paintPanel(Graphics2D g, Distribution d, int[] a, double x, double y, double w, double h) {
        g.setColor(new Color(0x081a30));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 12, 12));
        g.setColor(Theme.BORDER);
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, 12, 12));
        g.setFont(Theme.font(Font.BOLD, 12.5f));
        g.setColor(Theme.TEXT);
        g.drawString(d.label(), (float) x + 12, (float) y + 20);
        double px = x + 12;
        double py = y + 30;
        double pw = w - 24;
        double ph = h - 42;
        if (a.length < 2 || pw < 10 || ph < 10) {
            return;
        }
        long min = a[0];
        long max = a[a.length - 1];
        double span = Math.max(1, max - min);
        // diagonal
        g.setColor(new Color(255, 255, 255, 70));
        g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{5f, 5f}, 0f));
        g.draw(new Line2D.Double(px, py + ph, px + pw, py));
        // curve
        GeneralPath p = new GeneralPath();
        GeneralPath area = new GeneralPath();
        int samples = (int) Math.min(a.length, Math.max(2, pw));
        area.moveTo(px, py + ph);
        for (int s = 0; s < samples; s++) {
            int i = (int) Math.round((double) s * (a.length - 1) / (samples - 1));
            double vx = px + pw * i / (a.length - 1.0);
            double vy = py + ph - ph * (a[i] - min) / span;
            if (s == 0) {
                p.moveTo(vx, vy);
            } else {
                p.lineTo(vx, vy);
            }
            area.lineTo(vx, vy);
        }
        area.lineTo(px + pw, py + ph);
        area.closePath();
        g.setPaint(new GradientPaint(0, (float) py, new Color(0, 217, 255, 70), 0, (float) (py + ph), new Color(37, 99, 235, 0)));
        g.fill(area);
        g.setColor(Theme.CYAN);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(p);
        g.setFont(Theme.font(Font.PLAIN, 10.5f));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Theme.TEXT3);
        String mx = "max " + Fmt.num(max);
        g.drawString(mx, (float) (px + pw - fm.stringWidth(mx)), (float) y + 20);
        hits.add(new Hit(new Rectangle2D.Double(x, y, w, h), d.label() + "\n" + d.description() .replaceAll("(.{1,60})(\\s|$)", "$1\n").trim()
                + "\nmin = " + Fmt.num(min) + ", max = " + Fmt.num(max), Theme.CYAN));
    }
}
