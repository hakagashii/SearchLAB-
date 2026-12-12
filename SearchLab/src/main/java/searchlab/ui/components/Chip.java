package searchlab.ui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import searchlab.ui.Theme;

/** Rounded status badge with a coloured dot. */
public class Chip extends JComponent {
    private String text;
    private Color color;
    private boolean dot = true;

    public Chip(String text, Color color) {
        this.text = text;
        this.color = color;
        setFont(Theme.font(Font.BOLD, 12f));
    }

    public void set(String text, Color color) {
        this.text = text;
        this.color = color;
        revalidate();
        repaint();
    }

    public void setDot(boolean dot) {
        this.dot = dot;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + (dot ? 34 : 22), 28);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hq(g);
        int h = getHeight();
        float ch = 26;
        float y = (h - ch) / 2f;
        RoundRectangle2D.Float r = new RoundRectangle2D.Float(0.5f, y, getWidth() - 1, ch, ch, ch);
        g2.setColor(Theme.alpha(color, 34));
        g2.fill(r);
        g2.setColor(Theme.alpha(color, 120));
        g2.draw(r);
        float x = 11;
        if (dot) {
            g2.setColor(color);
            g2.fill(new Ellipse2D.Float(x, h / 2f - 4, 8, 8));
            x += 14;
        }
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.mix(color, Color.WHITE, 0.55f));
        g2.drawString(text, x, (h - fm.getHeight()) / 2f + fm.getAscent());
        g2.dispose();
    }
}
