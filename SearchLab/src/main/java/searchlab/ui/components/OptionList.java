package searchlab.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import javax.swing.JComponent;

import searchlab.ui.Theme;

/** Vertical list of selectable options with a title, subtitle and colour dot (keyboard: ↑/↓). */
public class OptionList extends JComponent {
    private static final int ROW = 52;
    private static final int GAP = 6;
    private final String[] titles;
    private final String[] subtitles;
    private final Color[] colors;
    private int selected;
    private int hover = -1;
    private final List<IntConsumer> listeners = new ArrayList<>();

    public OptionList(String[] titles, String[] subtitles, Color[] colors) {
        this.titles = titles;
        this.subtitles = subtitles;
        this.colors = colors;
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int h = e.getY() / (ROW + GAP);
                if (h >= titles.length) {
                    h = -1;
                }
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
                int i = e.getY() / (ROW + GAP);
                if (i < titles.length) {
                    setSelected(i, true);
                }
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    setSelected(Math.min(titles.length - 1, selected + 1), true);
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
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
        if (i == selected || i < 0 || i >= titles.length) {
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

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(220, titles.length * (ROW + GAP) - GAP);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hq(g);
        int w = getWidth();
        for (int i = 0; i < titles.length; i++) {
            float y = i * (ROW + GAP);
            RoundRectangle2D.Float r = new RoundRectangle2D.Float(0.5f, y + 0.5f, w - 1, ROW - 1, 12, 12);
            boolean sel = i == selected;
            if (sel) {
                g2.setPaint(new GradientPaint(0, y, new Color(37, 99, 235, 150), w, y, new Color(0, 217, 255, 60)));
                g2.fill(r);
                g2.setColor(Theme.alpha(Theme.CYAN, isFocusOwner() ? 230 : 150));
                g2.setStroke(new BasicStroke(isFocusOwner() ? 1.8f : 1.2f));
                g2.draw(r);
            } else {
                g2.setColor(i == hover ? new Color(115, 199, 255, 30) : new Color(8, 22, 41, 180));
                g2.fill(r);
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(r);
            }
            Color c = colors[i];
            Theme.glow(g2, 14, y + ROW / 2f - 6, 12, 12, 12, c, 3, sel ? 110 : 40);
            g2.setColor(c);
            g2.fill(new Ellipse2D.Float(14, y + ROW / 2f - 6, 12, 12));
            g2.setColor(sel ? Theme.TEXT : Theme.TEXT);
            g2.setFont(Theme.font(Font.BOLD, 14f));
            g2.drawString(titles[i], 36, y + 22);
            g2.setColor(sel ? new Color(0xC9E6FF) : Theme.TEXT2);
            g2.setFont(Theme.font(Font.PLAIN, 11.5f));
            g2.drawString(subtitles[i], 36, y + 39);
        }
        g2.dispose();
    }
}
