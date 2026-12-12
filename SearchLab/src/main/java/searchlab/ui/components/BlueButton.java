package searchlab.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.ButtonModel;
import javax.swing.JButton;

import searchlab.ui.Theme;

/** Custom painted button with primary / secondary / ghost / danger variants and full state feedback. */
public class BlueButton extends JButton {

    public enum Variant { PRIMARY, SECONDARY, GHOST, DANGER, SUCCESS }

    private Variant variant;
    private Glyph glyph;

    public BlueButton(String text, Variant variant) {
        this(text, variant, Glyph.NONE);
    }

    public BlueButton(String text, Variant variant, Glyph glyph) {
        super(text);
        this.variant = variant;
        this.glyph = glyph;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setFont(Theme.font(java.awt.Font.BOLD, 13f));
        setForeground(Theme.TEXT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setVariant(Variant v) {
        this.variant = v;
        repaint();
    }

    public void setGlyph(Glyph g) {
        this.glyph = g;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = fm.stringWidth(getText()) + 30 + (glyph != Glyph.NONE ? 22 : 0);
        return new Dimension(Math.max(w, 44), 38);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hq(g);
        ButtonModel m = getModel();
        boolean enabled = isEnabled();
        boolean hover = enabled && m.isRollover();
        boolean pressed = enabled && m.isArmed() && m.isPressed();
        int w = getWidth();
        int h = getHeight();
        float y = pressed ? 2 : 1;
        float bh = h - 4;
        float arc = 12;
        RoundRectangle2D.Float r = new RoundRectangle2D.Float(1, y, w - 2, bh, arc, arc);

        Color top;
        Color bottom;
        Color border;
        Color text = Theme.TEXT;
        switch (variant) {
            case PRIMARY -> {
                top = hover ? new Color(0x3B82F6) : Theme.BLUE;
                bottom = hover ? new Color(0x06B6D4) : new Color(0x0891B2);
                border = new Color(140, 220, 255, 120);
            }
            case DANGER -> {
                top = hover ? new Color(0xF87171) : new Color(0xDC2626);
                bottom = new Color(0x991B1B);
                border = new Color(255, 160, 160, 100);
            }
            case SUCCESS -> {
                top = hover ? new Color(0x4ADE80) : new Color(0x16A34A);
                bottom = new Color(0x166534);
                border = new Color(160, 255, 190, 100);
            }
            case GHOST -> {
                top = hover ? new Color(115, 199, 255, 36) : new Color(115, 199, 255, 0);
                bottom = top;
                border = hover ? Theme.BORDER_STRONG : Theme.BORDER;
                text = hover ? Theme.TEXT : Theme.LIGHT;
            }
            default -> {
                top = hover ? new Color(0x1F4673) : new Color(0x18385E);
                bottom = hover ? new Color(0x15325A) : new Color(0x112B4C);
                border = hover ? new Color(115, 199, 255, 110) : new Color(115, 199, 255, 60);
            }
        }
        if (!enabled) {
            top = new Color(0x13263F);
            bottom = new Color(0x0F2036);
            border = new Color(115, 199, 255, 25);
            text = Theme.TEXT3;
        }
        if (enabled && variant == Variant.PRIMARY && !pressed) {
            Theme.glow(g2, 1, y, w - 2, bh, arc, Theme.CYAN, 4, hover ? 70 : 40);
        }
        g2.setPaint(new GradientPaint(0, y, top, 0, y + bh, bottom));
        g2.fill(r);
        if (variant != Variant.GHOST && enabled) {
            g2.setPaint(new GradientPaint(0, y, new Color(255, 255, 255, 46), 0, y + bh * 0.55f, new Color(255, 255, 255, 0)));
            g2.fill(new RoundRectangle2D.Float(2, y + 1, w - 4, bh * 0.55f, arc, arc));
        }
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(border);
        g2.draw(new RoundRectangle2D.Float(1.5f, y + 0.5f, w - 3, bh - 1, arc, arc));
        if (isFocusOwner()) {
            g2.setColor(Theme.alpha(Theme.CYAN, 200));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(2.5f, y + 1.5f, w - 5, bh - 3, arc - 2, arc - 2));
        }

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(getText());
        int gw = glyph != Glyph.NONE ? 22 : 0;
        float tx = (w - tw - gw) / 2f + gw;
        float ty = y + (bh - fm.getHeight()) / 2f + fm.getAscent();
        g2.setColor(text);
        if (glyph != Glyph.NONE) {
            glyph.paint(g2, tx - 13, y + bh / 2f, 13);
        }
        g2.drawString(getText(), tx, ty);
        g2.dispose();
    }
}
