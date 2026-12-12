package searchlab.visualization;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;

import searchlab.ui.Theme;
import searchlab.utils.Fmt;

/** Line chart of a metric versus input size n (x positions are equally spaced, i.e. logarithmic in n). */
public class LineChart extends ChartBase {
    private String[] xLabels = new String[0];
    private String[] series = new String[0];
    private Color[] colors = new Color[0];
    private double[][] values = new double[0][0];
    private String unit = "";
    private String title = "";
    private String xTitle = "n (madhësia e array-t)";

    public void setData(String title, String[] xLabels, String[] series, Color[] colors, double[][] values, String unit) {
        this.title = title;
        this.xLabels = xLabels.clone();
        this.series = series.clone();
        this.colors = colors.clone();
        this.values = values;
        this.unit = unit;
        repaint();
    }

    public void clear() {
        xLabels = new String[0];
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = Theme.hq(g0);
        hits.clear();
        if (xLabels.length == 0) {
            drawEmpty(g);
            g.dispose();
            return;
        }
        int w = getWidth();
        int h = getHeight();
        plot.setBounds(78, 46, Math.max(50, w - 78 - 40), Math.max(40, h - 46 - 56));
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
        drawLegend(g, series, colors, Math.max(plot.x + 300, w - lw - 24), 22);
        drawYAxis(g);

        int nx = xLabels.length;
        double step = nx > 1 ? plot.width / (double) (nx - 1) : 0;
        g.setFont(Theme.font(Font.BOLD, 12f));
        FontMetrics fm = g.getFontMetrics();
        for (int i = 0; i < nx; i++) {
            double x = nx > 1 ? plot.x + i * step : plot.x + plot.width / 2.0;
            g.setColor(Theme.TEXT2);
            g.drawString(xLabels[i], (float) (x - fm.stringWidth(xLabels[i]) / 2.0), plot.y + plot.height + 20);
        }
        g.setFont(Theme.font(Font.PLAIN, 11.5f));
        g.setColor(Theme.LIGHT);
        FontMetrics tf = g.getFontMetrics();
        g.drawString(xTitle, plot.x + (plot.width - tf.stringWidth(xTitle)) / 2f, plot.y + plot.height + 42);

        for (int s = 0; s < series.length; s++) {
            GeneralPath p = new GeneralPath();
            boolean started = false;
            for (int i = 0; i < nx; i++) {
                double v = values[s][i];
                if (Double.isNaN(v)) {
                    continue;
                }
                double x = nx > 1 ? plot.x + i * step : plot.x + plot.width / 2.0;
                double y = mapY(v);
                if (!started) {
                    p.moveTo(x, y);
                    started = true;
                } else {
                    p.lineTo(x, y);
                }
            }
            g.setColor(Theme.alpha(colors[s], 60));
            g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(p);
            g.setColor(colors[s]);
            g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(p);
            for (int i = 0; i < nx; i++) {
                double v = values[s][i];
                if (Double.isNaN(v)) {
                    continue;
                }
                double x = nx > 1 ? plot.x + i * step : plot.x + plot.width / 2.0;
                double y = mapY(v);
                boolean hov = hovered != null && hovered.text().startsWith(series[s] + " · n = " + xLabels[i]);
                double r = hov ? 7 : 5;
                g.setColor(Theme.BG);
                g.fill(new Ellipse2D.Double(x - r - 1.5, y - r - 1.5, 2 * r + 3, 2 * r + 3));
                g.setColor(colors[s]);
                g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
                hits.add(new Hit(new Ellipse2D.Double(x - 9, y - 9, 18, 18),
                        series[s] + " · n = " + xLabels[i] + "\n" + Fmt.smart(v) + " " + unit, colors[s]));
            }
        }
        drawTooltip(g);
        g.dispose();
    }
}
