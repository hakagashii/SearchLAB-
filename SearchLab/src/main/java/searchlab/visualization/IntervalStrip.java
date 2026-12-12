package searchlab.visualization;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import searchlab.model.SearchStep;
import searchlab.model.StepKind;
import searchlab.ui.Theme;

/** Compact horizontal map of the index range 0..n−1 showing the live search interval and the probe. */
public class IntervalStrip extends JComponent {
    private int n;
    private SearchStep step;

    public void setData(int n, SearchStep step) {
        this.n = n;
        this.step = step;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(300, 50);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = Theme.hq(g0);
        int w = getWidth();
        float x0 = 8;
        float x1 = w - 8;
        float ty = 14;
        float th = 10;
        g.setFont(Theme.font(Font.PLAIN, 11f));
        FontMetrics fm = g.getFontMetrics();
        if (n <= 0) {
            g.dispose();
            return;
        }
        float cw = (x1 - x0) / n;
        // track
        g.setColor(new Color(0x0A1C33));
        g.fill(new RoundRectangle2D.Float(x0, ty, x1 - x0, th, th, th));
        SearchStep s = step;
        if (s != null) {
            // eliminated regions
            int mb = Math.max(0, Math.min(n, s.mutedBelow));
            int ma = Math.min(n - 1, s.mutedAbove);
            g.setColor(new Color(0x1C2E44));
            if (mb > 0) {
                g.fill(new RoundRectangle2D.Float(x0, ty, mb * cw, th, th, th));
            }
            if (ma < n - 1) {
                float sx = x0 + Math.max(0, ma + 1) * cw;
                g.fill(new RoundRectangle2D.Float(sx, ty, x1 - sx, th, th, th));
            }
            if (s.hasInterval()) {
                float sx = x0 + s.lo * cw;
                float ex = x0 + (s.hi + 1) * cw;
                g.setPaint(new GradientPaint(sx, 0, new Color(0x0891B2), ex, 0, Theme.CYAN));
                g.fill(new RoundRectangle2D.Float(sx, ty, Math.max(3, ex - sx), th, th, th));
                Theme.glow(g, sx, ty, Math.max(3, ex - sx), th, th, Theme.CYAN, 3, 50);
            }
            if (s.probe >= 0 && s.probe < n) {
                Color pc = s.kind == StepKind.FOUND ? Theme.SUCCESS : s.kind == StepKind.NOT_FOUND ? Theme.ERROR : Theme.ORANGE;
                float px = x0 + (s.probe + 0.5f) * cw;
                g.setColor(pc);
                GeneralPath tri = new GeneralPath();
                tri.moveTo(px - 5, ty - 9);
                tri.lineTo(px + 5, ty - 9);
                tri.lineTo(px, ty - 2);
                tri.closePath();
                g.fill(tri);
                g.setStroke(new BasicStroke(2f));
                g.draw(new Line2D.Float(px, ty - 2, px, ty + th + 2));
            }
        }
        g.setColor(Theme.TEXT3);
        g.drawString("0", x0, ty + th + 16);
        String last = String.valueOf(n - 1);
        g.drawString(last, x1 - fm.stringWidth(last), ty + th + 16);
        if (s != null && s.hasInterval()) {
            String lbl = "intervali [" + s.lo + ", " + s.hi + "] · " + (s.hi - s.lo + 1) + " nga " + n + " elemente";
            g.setColor(Theme.LIGHT);
            g.drawString(lbl, (w - fm.stringWidth(lbl)) / 2f, ty + th + 16);
        } else if (s != null && s.isTerminal()) {
            String lbl = s.kind == StepKind.FOUND ? "kërkimi përfundoi — elementi u gjet" : "kërkimi përfundoi — intervali është bosh";
            g.setColor(s.kind == StepKind.FOUND ? Theme.SUCCESS : Theme.ERROR);
            g.drawString(lbl, (w - fm.stringWidth(lbl)) / 2f, ty + th + 16);
        }
        g.dispose();
    }
}
