package searchlab.ui.components;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import searchlab.ui.Theme;

/** Rounded glass card with soft 3D depth. Content is laid out inside a padded area. */
public class GlassCard extends JPanel {
    private final int arc;
    private final boolean shadow;

    public GlassCard(LayoutManager layout) {
        this(layout, 16, 18, true);
    }

    public GlassCard(LayoutManager layout, int padding, int arc, boolean shadow) {
        super(layout);
        this.arc = arc;
        this.shadow = shadow;
        setOpaque(false);
        int s = shadow ? 6 : 0;
        setBorder(BorderFactory.createEmptyBorder(padding + s / 2, padding + s / 2, padding + s, padding + s / 2));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hq(g);
        int s = shadow ? 6 : 0;
        Theme.paintSurface(g2, s / 2f, s / 2f, getWidth() - s, getHeight() - s * 1.5f, arc, shadow);
        g2.dispose();
    }
}
