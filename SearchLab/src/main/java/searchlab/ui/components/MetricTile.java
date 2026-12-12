package searchlab.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import searchlab.ui.Theme;

/** Compact statistic tile: caption on top, large value, accent bar on the left. */
public class MetricTile extends JComponent {
    private final String caption;
    private String value = "—";
    private Color accent;
    private final int height;

    public MetricTile(String caption, Color accent) {
        this(caption, accent, 60);
    }

    public MetricTile(String caption, Color accent, int height) {
        this.caption = caption;
        this.accent = accent;
        this.height = height;
    }

    public void setValue(String v) {
        this.value = v == null ? "—" : v;
        repaint();
    }

    public void setAccent(Color c) {
        this.accent = c;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(120, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hq(g);
        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D.Float r = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 12, 12);
        g2.setPaint(new GradientPaint(0, 0, new Color(0x0D2440), 0, h, new Color(0x091A2F)));
        g2.fill(r);
        g2.setColor(Theme.BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(r);
        g2.setColor(accent);
        g2.fill(new RoundRectangle2D.Float(0, 10, 3.5f, h - 20, 3, 3));
        g2.setFont(Theme.font(Font.PLAIN, 11.5f));
        g2.setColor(Theme.TEXT2);
        g2.drawString(caption, 13, 19);
        float size = h >= 60 ? 19f : 16f;
        Font f = Theme.font(Font.BOLD, size);
        FontMetrics fm = g2.getFontMetrics(f);
        while (fm.stringWidth(value) > w - 22 && size > 10) {
            size -= 1f;
            f = Theme.font(Font.BOLD, size);
            fm = g2.getFontMetrics(f);
        }
        g2.setFont(f);
        g2.setColor(Theme.TEXT);
        g2.drawString(value, 13, h - 13);
        g2.dispose();
    }
}
