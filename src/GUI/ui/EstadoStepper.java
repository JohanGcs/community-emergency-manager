package GUI.ui;

import Kernel.Incidente;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

/**
 * Indicador de progreso del ciclo de vida de un incidente.
 */
public class EstadoStepper extends JComponent {

    private static final String[] PASOS = {
            Incidente.ESTADO_PENDIENTE,
            Incidente.ESTADO_ASIGNADO,
            Incidente.ESTADO_EN_CAMINO,
            Incidente.ESTADO_EN_INTERVENCION,
            Incidente.ESTADO_FINALIZADO
    };

    private int actual = -1;

    public EstadoStepper() {
        setPreferredSize(new Dimension(560, 64));
        setOpaque(false);
    }

    public void setEstado(String estado) {
        actual = -1;
        for (int i = 0; i < PASOS.length; i++) {
            if (PASOS[i].equals(estado)) {
                actual = i;
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int n = PASOS.length;
        int w = getWidth();
        double margin = 50;
        double step = (w - margin * 2) / (n - 1);
        double cy = 16;
        double r = 11;

        for (int i = 0; i < n - 1; i++) {
            double x1 = margin + step * i + r + 4;
            double x2 = margin + step * (i + 1) - r - 4;
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(i < actual ? Theme.estadoColor(PASOS[i + 1]) : Theme.BORDER);
            g2.draw(new Line2D.Double(x1, cy, x2, cy));
        }

        g2.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < n; i++) {
            double cx = margin + step * i;
            Color color = Theme.estadoColor(PASOS[i]);
            boolean done = i <= actual;
            Ellipse2D circle = new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2);
            if (done) {
                g2.setColor(color);
                g2.fill(circle);
                if (i < actual || i == n - 1) {
                    Icons.of(Icons.Type.CHECK, 14, Color.WHITE).paintIcon(this, g2, (int) (cx - 7), (int) (cy - 7));
                } else {
                    g2.setColor(Color.WHITE);
                    g2.fill(new Ellipse2D.Double(cx - 4, cy - 4, 8, 8));
                }
                if (i == actual) {
                    g2.setColor(Theme.withAlpha(color, 50));
                    g2.setStroke(new BasicStroke(4f));
                    g2.draw(new Ellipse2D.Double(cx - r - 3, cy - r - 3, (r + 3) * 2, (r + 3) * 2));
                }
            } else {
                g2.setColor(Theme.SURFACE);
                g2.fill(circle);
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(Theme.BORDER_STRONG);
                g2.draw(circle);
            }
            String label = Theme.estadoTexto(PASOS[i]);
            g2.setFont(i == actual ? Theme.bold(12.5f) : Theme.font(java.awt.Font.PLAIN, 12.5f));
            fm = g2.getFontMetrics();
            g2.setColor(i == actual ? Theme.TEXT : done ? Theme.TEXT_SECONDARY : Theme.TEXT_MUTED);
            g2.drawString(label, (float) (cx - fm.stringWidth(label) / 2.0), (float) (cy + r + 22));
        }
        g2.dispose();
    }
}
