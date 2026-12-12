package searchlab.visualization;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

import searchlab.ui.Theme;
import searchlab.utils.Fmt;

/** Grouped bar chart: one group per category (distribution), one bar per series (algorithm). */
public class GroupedBarChart extends ChartBase {
    private String[] categories = new String[0];
    private String[] series = new String[0];
    private Color[] colors = new Color[0];
    private double[][] values = new double[0][0];
    private String unit = "";
    private String title = "";

    public void setData(String title, String[] categories, String[] series, Color[] colors, double[][] values, String unit) {
        this.title = title;
        this.categories = categories.clone();
        this.series = series.clone();
        this.colors = colors.clone();
        this.values = values;
        this.unit = unit;
        repaint();
    }

    public void clear() {
        categories = new String[0];
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = Theme.hq(g0);
        hits.clear();
        if (categories.length == 0) {
            drawEmpty(g);
            g.dispose();
            return;
        }
        int w = getWidth();
        int h = getHeight();
        plot.setBounds(78, 46, Math.max(50, w - 78 - 24), Math.max(40, h - 46 - 46));
        double max = 0;
        double minPos = Double.MAX_VALUE;
        for (double[] row : values) {
            for (double v : row) {
                if (!Double.isNaN(v)) {
                    max = Math.max(max, v);
                    if (v > 0) {
                        minPos = Math.min(minPos, v);
                    }
                }
            }
        }
        setRange(minPos == Double.MAX_VALUE ? 1 : minPos, max);

        g.setFont(Theme.font(Font.BOLD, 14f));
        g.setColor(Theme.TEXT);
        g.drawString(title, plot.x, 22);
        int lw = legendWidth(g, series);
        drawLegend(g, series, colors, Math.max(plot.x + 260, w - lw - 24), 22);
        drawYAxis(g);

        int cats = categories.length;
        int ser = series.length;
        double groupW = plot.width / (double) cats;
        double barW = Math.min(46, groupW * 0.72 / ser);
        double inner = barW * ser + (ser - 1) * 6;
        g.setFont(Theme.font(Font.PLAIN, 12.5f));
        FontMetrics fm = g.getFontMetrics();
        for (int c = 0; c < cats; c++) {
            double gx = plot.x + c * groupW + (groupW - inner) / 2;
            for (int s = 0; s < ser; s++) {
                double v = values[c][s];
                if (Double.isNaN(v)) {
                    continue;
                }
                double x = gx + s * (barW + 6);
                double y = mapY(v);
                double bh = plot.y + plot.height - y;
                Color col = colors[s];
                boolean hov = hovered != null && hovered.text().startsWith(series[s] + " · " + categories[c]);
                RoundRectangle2D.Double bar = new RoundRectangle2D.Double(x, y, barW, Math.max(2, bh) + 6, 8, 8);
                Graphics2D clip = (Graphics2D) g.create();
                clip.clipRect(plot.x, plot.y - 4, plot.width + 2, plot.height + 4);
                clip.setPaint(new GradientPaint(0, (float) y, hov ? Theme.mix(col, Color.WHITE, 0.25f) : col, 0,
                        plot.y + plot.height, Theme.mix(col, Theme.BG, 0.55f)));
                clip.fill(bar);
                clip.setPaint(new GradientPaint((float) x, 0, new Color(255, 255, 255, 60), (float) (x + barW * 0.5), 0, new Color(255, 255, 255, 0)));
                clip.fill(new RoundRectangle2D.Double(x, y, barW * 0.5, Math.max(2, bh), 8, 8));
                clip.dispose();
                String label = Fmt.smart(v);
                g.setFont(Theme.font(Font.BOLD, 10.5f));
                FontMetrics vf = g.getFontMetrics();
                if (vf.stringWidth(label) < barW + 14) {
                    g.setColor(Theme.TEXT);
                    g.drawString(label, (float) (x + (barW - vf.stringWidth(label)) / 2), (float) y - 5);
                }
                hits.add(new Hit(new Rectangle2D.Double(x, y - 4, barW, Math.max(6, bh + 4)),
                        series[s] + " · " + categories[c] + "\n" + Fmt.smart(v) + " " + unit, col));
            }
            g.setFont(Theme.font(Font.BOLD, 12.5f));
            fm = g.getFontMetrics();
            g.setColor(Theme.TEXT2);
            String cl = categories[c];
            g.drawString(cl, (float) (plot.x + c * groupW + (groupW - fm.stringWidth(cl)) / 2), plot.y + plot.height + 22);
        }
        drawTooltip(g);
        g.dispose();
    }
}
