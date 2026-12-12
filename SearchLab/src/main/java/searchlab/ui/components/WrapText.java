package searchlab.ui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import searchlab.ui.Theme;

/** Word-wrapping text component whose preferred height follows its current width. */
public class WrapText extends JComponent {
    private String text = "";
    private Color color;
    private int fallbackWidth = 260;
    private float lineSpacing = 1.3f;

    public WrapText(String text, Font font, Color color) {
        this.text = text == null ? "" : text;
        this.color = color;
        setFont(font);
    }

    public void setText(String text) {
        String t = text == null ? "" : text;
        if (!t.equals(this.text)) {
            this.text = t;
            revalidate();
            repaint();
        }
    }

    public String getText() {
        return text;
    }

    public void setColor(Color c) {
        this.color = c;
        repaint();
    }

    public void setFallbackWidth(int w) {
        this.fallbackWidth = w;
    }

    public void setLineSpacing(float s) {
        this.lineSpacing = s;
    }

    private List<String> lines(int width) {
        FontMetrics fm = getFontMetrics(getFont());
        List<String> out = new ArrayList<>();
        for (String para : text.split("\n", -1)) {
            String[] words = para.split(" ");
            StringBuilder line = new StringBuilder();
            for (String w : words) {
                String candidate = line.length() == 0 ? w : line + " " + w;
                if (fm.stringWidth(candidate) <= width || line.length() == 0) {
                    if (line.length() == 0 && fm.stringWidth(w) > width) {
                        // hard-break very long tokens
                        String rest = w;
                        while (fm.stringWidth(rest) > width && rest.length() > 1) {
                            int cut = rest.length() - 1;
                            while (cut > 1 && fm.stringWidth(rest.substring(0, cut)) > width) {
                                cut--;
                            }
                            out.add(rest.substring(0, cut));
                            rest = rest.substring(cut);
                        }
                        line = new StringBuilder(rest);
                    } else {
                        line = new StringBuilder(candidate);
                    }
                } else {
                    out.add(line.toString());
                    line = new StringBuilder(w);
                }
            }
            out.add(line.toString());
        }
        return out;
    }

    private int lineHeight() {
        return Math.round(getFontMetrics(getFont()).getHeight() * lineSpacing);
    }

    @Override
    public Dimension getPreferredSize() {
        int w = getWidth() > 0 ? getWidth() : fallbackWidth;
        int n = text.isEmpty() ? 0 : lines(w).size();
        return new Dimension(Math.min(w, fallbackWidth), n * lineHeight());
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(40, getPreferredSize().height);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        int old = getWidth();
        super.setBounds(x, y, w, h);
        if (old != w) {
            revalidate();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hq(g);
        g2.setFont(getFont());
        g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        int lh = lineHeight();
        int y = fm.getAscent() + (lh - fm.getHeight()) / 2;
        for (String l : lines(getWidth())) {
            g2.drawString(l, 0, y);
            y += lh;
        }
        g2.dispose();
    }
}
