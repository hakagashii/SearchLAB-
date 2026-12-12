package searchlab.visualization;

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

/** Pseudocode listing with the line of the current trace step highlighted. */
public class PseudocodeView extends JComponent {
    private String[] lines = new String[0];
    private int active = -1;
    private static final int LH = 19;

    public PseudocodeView() {
        setFont(Theme.mono(Font.PLAIN, 11.5f));
    }

    public void setLines(String[] lines) {
        this.lines = lines.clone();
        this.active = -1;
        revalidate();
        repaint();
    }

    public void setActive(int line) {
        this.active = line;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(260, lines.length * LH + 12);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = Theme.hq(g0);
        int w = getWidth();
        g.setColor(new Color(0x071426));
        g.fill(new RoundRectangle2D.Float(0, 0, w, getHeight(), 12, 12));
        g.setColor(Theme.BORDER);
        g.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, getHeight() - 1, 12, 12));
        Font f = getFont();
        FontMetrics fm = g.getFontMetrics(f);
        // shrink to fit the longest line
        int longest = 0;
        for (String l : lines) {
            longest = Math.max(longest, fm.stringWidth(l));
        }
        float size = f.getSize2D();
        while (longest > w - 36 && size > 9.5f) {
            size -= 0.5f;
            f = f.deriveFont(size);
            fm = g.getFontMetrics(f);
            longest = 0;
            for (String l : lines) {
                longest = Math.max(longest, fm.stringWidth(l));
            }
        }
        g.setFont(f);
        for (int i = 0; i < lines.length; i++) {
            float y = 6 + i * LH;
            if (i == active) {
                g.setPaint(new GradientPaint(0, y, new Color(251, 146, 60, 90), w, y, new Color(251, 146, 60, 10)));
                g.fill(new RoundRectangle2D.Float(4, y, w - 8, LH, 6, 6));
                g.setColor(Theme.ORANGE);
                g.fill(new RoundRectangle2D.Float(4, y + 3, 3, LH - 6, 2, 2));
            }
            g.setColor(Theme.TEXT3);
            g.drawString(String.valueOf(i + 1), 9, y + LH / 2f + fm.getAscent() / 2f - 2);
            g.setColor(i == active ? Theme.TEXT : (lines[i].trim().startsWith("//") ? Theme.TEXT3 : Theme.TEXT2));
            g.drawString(lines[i], 28, y + LH / 2f + fm.getAscent() / 2f - 2);
        }
        g.dispose();
    }
}
