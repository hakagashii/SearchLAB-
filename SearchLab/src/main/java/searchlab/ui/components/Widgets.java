package searchlab.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.plaf.basic.ComboPopup;

import searchlab.ui.Theme;

/** Factory for consistently styled Swing controls. */
public final class Widgets {

    private Widgets() {
    }

    // ---------------------------------------------------------------- labels

    public static JLabel label(String text, float size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        return l;
    }

    /** Small uppercase section heading. */
    public static JLabel section(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(Theme.font(Font.BOLD, 11.5f));
        l.setForeground(Theme.LIGHT);
        l.setBorder(new EmptyBorder(0, 0, 6, 0));
        return l;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.PLAIN, 12.5f));
        l.setForeground(Theme.TEXT2);
        l.setBorder(new EmptyBorder(6, 0, 4, 0));
        return l;
    }

    // ---------------------------------------------------------------- text field

    public static class DarkTextField extends JTextField {
        private boolean error;

        public DarkTextField(String text, int cols) {
            super(text, cols);
            setOpaque(false);
            setForeground(Theme.TEXT);
            setCaretColor(Theme.CYAN);
            setSelectionColor(new Color(37, 99, 235, 170));
            setSelectedTextColor(Theme.TEXT);
            setFont(Theme.mono(Font.PLAIN, 13.5f));
            setBorder(new EmptyBorder(8, 11, 8, 11));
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

        public void setError(boolean error) {
            this.error = error;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.hq(g);
            RoundRectangle2D.Float r = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(isEnabled() ? Theme.FIELD : new Color(0x0B1A2C));
            g2.fill(r);
            g2.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 60), 0, 8, new Color(0, 0, 0, 0)));
            g2.fill(r);
            Color border = error ? Theme.ERROR : isFocusOwner() ? Theme.CYAN : Theme.BORDER_STRONG;
            g2.setColor(error || isFocusOwner() ? Theme.alpha(border, 220) : border);
            g2.setStroke(new BasicStroke(isFocusOwner() || error ? 1.6f : 1f));
            g2.draw(r);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, 38));
        }
    }

    // ---------------------------------------------------------------- combo box

    public static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        c.setUI(new DarkComboUI());
        c.setFont(Theme.font(Font.PLAIN, 13f));
        c.setForeground(Theme.TEXT);
        c.setBackground(Theme.FIELD);
        c.setOpaque(false);
        c.setBorder(new EmptyBorder(0, 0, 0, 0));
        c.setMaximumRowCount(10);
        c.setRenderer(new ComboRenderer<>());
        c.setPreferredSize(new Dimension(120, 38));
        c.setFocusable(true);
        return c;
    }

    private static final class ComboRenderer<T> extends JLabel implements ListCellRenderer<T> {
        ComboRenderer() {
            setOpaque(true);
            setBorder(new EmptyBorder(7, 11, 7, 11));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends T> list, T value, int index, boolean isSelected, boolean cellHasFocus) {
            setText(value == null ? "" : value.toString());
            setFont(Theme.font(Font.PLAIN, 13f));
            if (index < 0) {
                setOpaque(false);
                setForeground(list.isEnabled() ? Theme.TEXT : Theme.TEXT3);
            } else {
                setOpaque(true);
                setBackground(isSelected ? new Color(0x1E4FB8) : new Color(0x0C2038));
                setForeground(Theme.TEXT);
            }
            return this;
        }
    }

    static final class DarkComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Theme.hq(g);
                    int cx = getWidth() / 2 - 4;
                    int cy = getHeight() / 2;
                    GeneralPath p = new GeneralPath();
                    p.moveTo(cx - 4, cy - 2);
                    p.lineTo(cx, cy + 2.5f);
                    p.lineTo(cx + 4, cy - 2);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(comboBox.isEnabled() ? Theme.LIGHT : Theme.TEXT3);
                    g2.draw(p);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusable(false);
            b.setOpaque(false);
            b.setPreferredSize(new Dimension(30, 30));
            return b;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = Theme.hq(g);
            RoundRectangle2D.Float r = new RoundRectangle2D.Float(0.5f, 0.5f, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
            g2.setColor(comboBox.isEnabled() ? Theme.FIELD : new Color(0x0B1A2C));
            g2.fill(r);
            boolean focus = comboBox.hasFocus() || (comboBox.isPopupVisible());
            g2.setColor(focus ? Theme.alpha(Theme.CYAN, 200) : Theme.BORDER_STRONG);
            g2.setStroke(new BasicStroke(focus ? 1.6f : 1f));
            g2.draw(r);
            g2.dispose();
            super.paint(g, c);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // transparent – painted in paint()
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            ListCellRenderer<Object> renderer = comboBox.getRenderer();
            Object value = comboBox.getSelectedItem();
            @SuppressWarnings("unchecked")
            JList<Object> l = (JList<Object>) listBox;
            Component comp = renderer.getListCellRendererComponent(l, value, -1, false, false);
            comp.setFont(comboBox.getFont());
            if (comp instanceof JComponent jc) {
                jc.setOpaque(false);
            }
            comp.setForeground(comboBox.isEnabled() ? Theme.TEXT : Theme.TEXT3);
            currentValuePane.paintComponent(g, comp, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, false);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup p = new BasicComboPopup(comboBox) {
                @Override
                protected JScrollPane createScroller() {
                    JScrollPane sp = super.createScroller();
                    styleScroll(sp);
                    return sp;
                }
            };
            p.setBorder(BorderFactory.createLineBorder(new Color(0x2A5B8F)));
            p.getList().setBackground(new Color(0x0C2038));
            p.getList().setSelectionBackground(new Color(0x1E4FB8));
            p.getList().setSelectionForeground(Theme.TEXT);
            return p;
        }

        @Override
        protected Insets getInsets() {
            return new Insets(2, 2, 2, 2);
        }
    }

    // ---------------------------------------------------------------- checkbox

    public static JCheckBox checkBox(String text, boolean selected) {
        JCheckBox cb = new JCheckBox(text, selected);
        cb.setOpaque(false);
        cb.setForeground(Theme.TEXT);
        cb.setFont(Theme.font(Font.PLAIN, 13f));
        cb.setFocusPainted(false);
        cb.setIconTextGap(9);
        cb.setBorder(new EmptyBorder(4, 0, 4, 0));
        cb.setIcon(new CheckIcon(false, false));
        cb.setSelectedIcon(new CheckIcon(true, false));
        cb.setRolloverIcon(new CheckIcon(false, true));
        cb.setRolloverSelectedIcon(new CheckIcon(true, true));
        cb.setDisabledIcon(new CheckIcon(false, false));
        cb.setDisabledSelectedIcon(new CheckIcon(true, false));
        return cb;
    }

    private record CheckIcon(boolean on, boolean hover) implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.hq(g);
            RoundRectangle2D.Float r = new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, 17, 17, 6, 6);
            if (on) {
                g2.setPaint(new GradientPaint(x, y, Theme.BLUE, x, y + 18, new Color(0x0891B2)));
                g2.fill(r);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                GeneralPath p = new GeneralPath();
                p.moveTo(x + 4.5f, y + 9.5f);
                p.lineTo(x + 7.8f, y + 12.6f);
                p.lineTo(x + 13.5f, y + 5.8f);
                g2.draw(p);
            } else {
                g2.setColor(Theme.FIELD);
                g2.fill(r);
            }
            boolean focus = c instanceof JComponent jc && jc.isFocusOwner();
            g2.setColor(focus ? Theme.CYAN : hover ? Theme.LIGHT : Theme.BORDER_STRONG);
            g2.setStroke(new BasicStroke(focus ? 1.6f : 1f));
            g2.draw(r);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 18;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }
    }

    // ---------------------------------------------------------------- slider

    public static JSlider slider(int min, int max, int value) {
        JSlider s = new JSlider(min, max, value);
        s.setOpaque(false);
        s.setFocusable(true);
        s.setUI(new BasicSliderUI(s) {
            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2 = Theme.hq(g);
                Rectangle t = trackRect;
                int cy = t.y + t.height / 2;
                g2.setColor(new Color(0x0A1C33));
                g2.fill(new RoundRectangle2D.Float(t.x, cy - 3, t.width, 6, 6, 6));
                int tx = thumbRect.x + thumbRect.width / 2;
                g2.setPaint(new GradientPaint(t.x, 0, Theme.BLUE, tx, 0, Theme.CYAN));
                g2.fill(new RoundRectangle2D.Float(t.x, cy - 3, Math.max(0, tx - t.x), 6, 6, 6));
                g2.dispose();
            }

            @Override
            public void paintThumb(Graphics g) {
                Graphics2D g2 = Theme.hq(g);
                Rectangle r = thumbRect;
                float d = 16;
                float x = r.x + (r.width - d) / 2f;
                float y = r.y + (r.height - d) / 2f;
                Theme.glow(g2, x, y, d, d, d, Theme.CYAN, 4, slider.hasFocus() ? 120 : 60);
                g2.setPaint(new GradientPaint(x, y, Color.WHITE, x, y + d, new Color(0xA5E9FF)));
                g2.fill(new Ellipse2D.Float(x, y, d, d));
                g2.dispose();
            }

            @Override
            protected Dimension getThumbSize() {
                return new Dimension(18, 18);
            }

            @Override
            public void paintFocus(Graphics g) {
            }
        });
        return s;
    }

    // ---------------------------------------------------------------- scroll panes

    public static JScrollPane scroll(Component view, boolean horizontal) {
        JScrollPane sp = new JScrollPane(view);
        sp.setHorizontalScrollBarPolicy(horizontal ? JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED : JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        styleScroll(sp);
        return sp;
    }

    public static void styleScroll(JScrollPane sp) {
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setViewportBorder(null);
        for (JScrollBar bar : new JScrollBar[]{sp.getVerticalScrollBar(), sp.getHorizontalScrollBar()}) {
            if (bar == null) {
                continue;
            }
            bar.setUI(new ThinScrollBarUI());
            bar.setOpaque(false);
            bar.setPreferredSize(new Dimension(10, 10));
            bar.setUnitIncrement(18);
        }
    }

    static final class ThinScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(115, 199, 255, 70);
            trackColor = new Color(0, 0, 0, 0);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zero();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zero();
        }

        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) {
                return;
            }
            Graphics2D g2 = Theme.hq(g);
            boolean vertical = scrollbar.getOrientation() == JScrollBar.VERTICAL;
            g2.setColor(isThumbRollover() ? new Color(115, 199, 255, 130) : thumbColor);
            if (vertical) {
                g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6));
            } else {
                g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6));
            }
            g2.dispose();
        }
    }

    // ---------------------------------------------------------------- layout helper

    /** FlowLayout that wraps its components and reports the wrapped height. */
    public static class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension d = layoutSize(target, false);
            d.width -= getHgap() + 1;
            return d;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                Container container = target;
                while (container.getSize().width == 0 && container.getParent() != null) {
                    container = container.getParent();
                }
                targetWidth = container.getSize().width;
                if (targetWidth == 0) {
                    targetWidth = Integer.MAX_VALUE;
                }
                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);
                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;
                for (Component m : target.getComponents()) {
                    if (!m.isVisible()) {
                        continue;
                    }
                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    if (rowWidth + d.width > maxWidth) {
                        dim.width = Math.max(dim.width, rowWidth);
                        dim.height += rowHeight + vgap;
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    if (rowWidth != 0) {
                        rowWidth += hgap;
                    }
                    rowWidth += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                }
                dim.width = Math.max(dim.width, rowWidth);
                dim.height += rowHeight;
                dim.width += insets.left + insets.right + hgap * 2;
                dim.height += insets.top + insets.bottom + vgap * 2;
                if (SwingUtilities.getAncestorOfClass(JScrollPane.class, target) != null && target.isValid()) {
                    dim.width -= hgap + 1;
                }
                return dim;
            }
        }
    }
}
