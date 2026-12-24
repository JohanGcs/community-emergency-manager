package GUI.ui;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Etiqueta en forma de "pildora" con punto de color, usada para estados.
 */
public class Badge extends JLabel {

    private Color fg;
    private Color bg;

    public Badge(String text, Color fg, Color bg) {
        super(text);
        setColors(fg, bg);
        setFont(Theme.bold(12));
        setBorder(new EmptyBorder(4, 20, 4, 10));
        setOpaque(false);
    }

    public static Badge estado(String estado) {
        return new Badge(Theme.estadoTexto(estado), Theme.estadoColor(estado), Theme.estadoSoft(estado));
    }

    public void setColors(Color fg, Color bg) {
        this.fg = fg;
        this.bg = bg;
        setForeground(Theme.mix(fg, Color.BLACK, 0.15));
        repaint();
    }

    public void setEstado(String estado) {
        setText(Theme.estadoTexto(estado));
        setColors(Theme.estadoColor(estado), Theme.estadoSoft(estado));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int h = getHeight();
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), h, h, h));
        g2.setColor(fg);
        double d = 7;
        g2.fill(new Ellipse2D.Double(9, (h - d) / 2.0, d, d));
        g2.dispose();
        super.paintComponent(g);
    }
}
