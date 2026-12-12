package searchlab.ui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;
import javax.swing.Timer;

import searchlab.ui.Theme;

/** Gradient progress bar with an animated shimmer while running. */
public class ProgressBar extends JComponent {
    private double value;
    private boolean running;
    private float shimmer;
    private final Timer timer;

    public ProgressBar() {
        timer = new Timer(30, e -> {
            shimmer = (shimmer + 0.02f) % 1.4f;
            repaint();
        });
    }

    public void setValue(double v) {
        value = Math.max(0, Math.min(1, v));
        repaint();
    }

    public void setRunning(boolean r) {
        running = r;
        if (r) {
            timer.start();
        } else {
            timer.stop();
        }
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(200, 8);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hq(g);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(new Color(0x0A1C33));
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        float fw = (float) (w * value);
        if (fw > 0) {
            g2.setPaint(new GradientPaint(0, 0, Theme.BLUE, Math.max(1, fw), 0, Theme.CYAN));
            g2.fill(new RoundRectangle2D.Float(0, 0, fw, h, h, h));
        }
        if (running) {
            float sx = (shimmer - 0.2f) * w;
            g2.setClip(new RoundRectangle2D.Float(0, 0, Math.max(fw, w * 0.04f), h, h, h));
            g2.setPaint(new GradientPaint(sx, 0, new Color(255, 255, 255, 0), sx + w * 0.1f, 0, new Color(255, 255, 255, 120), true));
            g2.fillRect(0, 0, w, h);
        }
        g2.dispose();
    }
}
