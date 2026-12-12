package searchlab.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import javax.swing.JComponent;

import searchlab.ui.Theme;

/** Horizontal pill switch (keyboard: ←/→). */
public class SegmentedControl extends JComponent {
    private final String[] options;
    private int selected;
    private int hover = -1;
    private final List<IntConsumer> listeners = new ArrayList<>();

    public SegmentedControl(String... options) {
        this.options = options;
        setFocusable(true);
        setFont(Theme.font(Font.BOLD, 12.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int h = indexAt(e.getX());
                if (h != hover) {
                    hover = h;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (!isEnabled()) {
                    return;
                }
                requestFocusInWindow();
                setSelected(indexAt(e.getX()), true);
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!isEnabled()) {
                    return;
                }
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    setSelected(Math.min(options.length - 1, selected + 1), true);
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    setSelected(Math.max(0, selected - 1), true);
                    e.consume();
                }
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    public void addSelectionListener(IntConsumer l) {
        listeners.add(l);
    }

    public int getSelected() {
        return selected;
    }

    public void setSelected(int i, boolean fire) {
        if (i < 0 || i >= options.length || i == selected) {
            return;
        }
        selected = i;
        repaint();
        if (fire) {
            for (IntConsumer l : listeners) {
                l.accept(i);
            }
        }
    }

    private float[] widths() {
        FontMetrics fm = getFontMetrics(getFont());
        float[] w = new float[options.length];
        float total = 0;
        for (int i = 0; i < options.length; i++) {
            w[i] = fm.stringWidth(options[i]) + 26;
            total += w[i];
        }
        float extra = Math.max(0, (getWidth() - 8 - total) / options.length);
        for (int i = 0; i < w.length; i++) {
            w[i] += extra;
        }
        return w;
    }

    private int indexAt(int x) {
        float[] w = widths();
        float cx = 4;
        for (int i = 0; i < w.length; i++) {
            if (x >= cx && x < cx + w[i]) {
                return i;
            }
            cx += w[i];
        }
        return -1;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = 8;
        for (String o : options) {
            w += fm.stringWidth(o) + 26;
        }
        return new Dimension(w, 36);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hq(g);
        int h = getHeight();
        g2.setColor(new Color(0x081629));
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), h, h, h));
        g2.setColor(isFocusOwner() ? Theme.alpha(Theme.CYAN, 140) : Theme.BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, h - 1, h, h));
        float[] w = widths();
        float x = 4;
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < options.length; i++) {
            RoundRectangle2D.Float pill = new RoundRectangle2D.Float(x, 4, w[i], h - 8, h - 8, h - 8);
            if (i == selected) {
                g2.setPaint(new GradientPaint(0, 4, Theme.BLUE, 0, h - 4, new Color(0x0E7490)));
                g2.fill(pill);
                g2.setColor(new Color(160, 230, 255, 110));
                g2.draw(pill);
            } else if (i == hover && isEnabled()) {
                g2.setColor(new Color(115, 199, 255, 28));
                g2.fill(pill);
            }
            Color tc = !isEnabled() ? Theme.TEXT3 : (i == selected ? Theme.TEXT : Theme.TEXT2);
            g2.setColor(tc);
            float tx = x + (w[i] - fm.stringWidth(options[i])) / 2f;
            float ty = (h - fm.getHeight()) / 2f + fm.getAscent();
            g2.drawString(options[i], tx, ty);
            x += w[i];
        }
        g2.dispose();
    }
}
