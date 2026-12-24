package GUI.ui;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel tipo "tarjeta": fondo blanco, esquinas redondeadas, borde suave y sombra ligera.
 */
public class Card extends JPanel {

    private static final int SHADOW = 3;

    private Color fill = Theme.SURFACE;
    private Color borderColor = Theme.BORDER;
    private int radius = Theme.RADIUS;
    private boolean shadow = true;

    public Card() {
        this(new BorderLayout());
    }

    public Card(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(20, 22, 20 + SHADOW, 22));
    }

    public Card padding(int top, int left, int bottom, int right) {
        setBorder(new EmptyBorder(top, left, bottom + (shadow ? SHADOW : 0), right));
        return this;
    }

    public Card fill(Color color) {
        this.fill = color;
        repaint();
        return this;
    }

    public Card borderColor(Color color) {
        this.borderColor = color;
        repaint();
        return this;
    }

    public Card radius(int radius) {
        this.radius = radius;
        repaint();
        return this;
    }

    public Card noShadow() {
        Insets in = getInsets();
        this.shadow = false;
        setBorder(new EmptyBorder(in.top, in.left, Math.max(0, in.bottom - SHADOW), in.right));
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight() - (shadow ? SHADOW : 0);
        int arc = radius * 2;

        if (shadow) {
            for (int i = SHADOW; i >= 1; i--) {
                g2.setColor(new Color(15, 23, 42, 7 + (SHADOW - i) * 3));
                g2.fill(new RoundRectangle2D.Double(0, i, w, h, arc, arc));
            }
        }
        RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, arc, arc);
        g2.setColor(fill);
        g2.fill(shape);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.draw(shape);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
