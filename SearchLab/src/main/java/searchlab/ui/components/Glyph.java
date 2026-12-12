package searchlab.ui.components;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

/** Small vector icons drawn with Java2D (no image assets needed). */
public enum Glyph {
    NONE, PLAY, PAUSE, STEP, BACK, RESET, BOLT, DOWNLOAD, SHUFFLE, CHECK, STOP, TARGET;

    /** Paints the glyph centred in a box of the given size, using the current paint. */
    public void paint(Graphics2D g, float cx, float cy, float s) {
        float h = s / 2f;
        g.setStroke(new BasicStroke(Math.max(1.6f, s / 8f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (this) {
            case PLAY -> {
                GeneralPath p = new GeneralPath();
                p.moveTo(cx - h * 0.6f, cy - h * 0.8f);
                p.lineTo(cx + h * 0.8f, cy);
                p.lineTo(cx - h * 0.6f, cy + h * 0.8f);
                p.closePath();
                g.fill(p);
            }
            case PAUSE -> {
                g.fill(new RoundRectangle2D.Float(cx - h * 0.7f, cy - h * 0.8f, h * 0.5f, h * 1.6f, 2, 2));
                g.fill(new RoundRectangle2D.Float(cx + h * 0.2f, cy - h * 0.8f, h * 0.5f, h * 1.6f, 2, 2));
            }
            case STEP -> {
                GeneralPath p = new GeneralPath();
                p.moveTo(cx - h * 0.8f, cy - h * 0.75f);
                p.lineTo(cx + h * 0.35f, cy);
                p.lineTo(cx - h * 0.8f, cy + h * 0.75f);
                p.closePath();
                g.fill(p);
                g.fill(new RoundRectangle2D.Float(cx + h * 0.45f, cy - h * 0.75f, h * 0.35f, h * 1.5f, 2, 2));
            }
            case BACK -> {
                GeneralPath p = new GeneralPath();
                p.moveTo(cx + h * 0.8f, cy - h * 0.75f);
                p.lineTo(cx - h * 0.35f, cy);
                p.lineTo(cx + h * 0.8f, cy + h * 0.75f);
                p.closePath();
                g.fill(p);
                g.fill(new RoundRectangle2D.Float(cx - h * 0.8f, cy - h * 0.75f, h * 0.35f, h * 1.5f, 2, 2));
            }
            case RESET -> {
                g.draw(new Arc2D.Float(cx - h * 0.75f, cy - h * 0.75f, h * 1.5f, h * 1.5f, 70, 290, Arc2D.OPEN));
                GeneralPath p = new GeneralPath();
                p.moveTo(cx + h * 0.05f, cy - h * 1.05f);
                p.lineTo(cx + h * 0.55f, cy - h * 0.72f);
                p.lineTo(cx + h * 0.02f, cy - h * 0.38f);
                g.draw(p);
            }
            case BOLT -> {
                GeneralPath p = new GeneralPath();
                p.moveTo(cx + h * 0.15f, cy - h);
                p.lineTo(cx - h * 0.6f, cy + h * 0.15f);
                p.lineTo(cx - h * 0.02f, cy + h * 0.15f);
                p.lineTo(cx - h * 0.2f, cy + h);
                p.lineTo(cx + h * 0.6f, cy - h * 0.2f);
                p.lineTo(cx + h * 0.02f, cy - h * 0.2f);
                p.closePath();
                g.fill(p);
            }
            case DOWNLOAD -> {
                g.draw(new Line2D.Float(cx, cy - h * 0.85f, cx, cy + h * 0.3f));
                GeneralPath p = new GeneralPath();
                p.moveTo(cx - h * 0.45f, cy - h * 0.1f);
                p.lineTo(cx, cy + h * 0.35f);
                p.lineTo(cx + h * 0.45f, cy - h * 0.1f);
                g.draw(p);
                g.draw(new Line2D.Float(cx - h * 0.8f, cy + h * 0.8f, cx + h * 0.8f, cy + h * 0.8f));
            }
            case SHUFFLE -> {
                g.draw(new RoundRectangle2D.Float(cx - h * 0.8f, cy - h * 0.8f, h * 1.6f, h * 1.6f, h * 0.5f, h * 0.5f));
                float r = Math.max(1.5f, s / 9f);
                g.fill(new java.awt.geom.Ellipse2D.Float(cx - h * 0.4f - r, cy - h * 0.4f - r, 2 * r, 2 * r));
                g.fill(new java.awt.geom.Ellipse2D.Float(cx - r, cy - r, 2 * r, 2 * r));
                g.fill(new java.awt.geom.Ellipse2D.Float(cx + h * 0.4f - r, cy + h * 0.4f - r, 2 * r, 2 * r));
            }
            case CHECK -> {
                GeneralPath p = new GeneralPath();
                p.moveTo(cx - h * 0.7f, cy);
                p.lineTo(cx - h * 0.2f, cy + h * 0.55f);
                p.lineTo(cx + h * 0.75f, cy - h * 0.55f);
                g.draw(p);
            }
            case STOP -> g.fill(new RoundRectangle2D.Float(cx - h * 0.65f, cy - h * 0.65f, h * 1.3f, h * 1.3f, 3, 3));
            case TARGET -> {
                g.draw(new java.awt.geom.Ellipse2D.Float(cx - h * 0.8f, cy - h * 0.8f, h * 1.6f, h * 1.6f));
                g.fill(new java.awt.geom.Ellipse2D.Float(cx - h * 0.25f, cy - h * 0.25f, h * 0.5f, h * 0.5f));
            }
            default -> {
            }
        }
    }
}
