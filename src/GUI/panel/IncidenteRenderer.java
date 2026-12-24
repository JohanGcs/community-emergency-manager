package GUI.panel;

import GUI.ui.Badge;
import GUI.ui.Theme;
import GUI.ui.UI;
import Kernel.Incidente;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Fila de lista para un incidente: indicador de color, titulo, ubicacion y estado.
 */
class IncidenteRenderer extends JPanel implements ListCellRenderer<Incidente> {

    private final JLabel titulo = UI.title("", 15);
    private final JLabel detalle = UI.text("", 13, Theme.TEXT_SECONDARY);
    private final JLabel prioridad = UI.text("", 12.5f, Theme.TEXT_SECONDARY);
    private final Badge badge = Badge.estado(Incidente.ESTADO_PENDIENTE);
    private Color accent = Theme.PRIMARY;
    private boolean selected;

    IncidenteRenderer() {
        super(new BorderLayout(14, 0));
        setOpaque(false);
        setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(3, 10, 3, 10),
                new EmptyBorder(12, 20, 12, 16)));

        JPanel texts = UI.transparent(null);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.add(titulo);
        texts.add(Box.createVerticalStrut(4));
        texts.add(detalle);

        JPanel right = UI.transparent(null);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        badge.setAlignmentX(Component.RIGHT_ALIGNMENT);
        prioridad.setAlignmentX(Component.RIGHT_ALIGNMENT);
        right.add(badge);
        right.add(Box.createVerticalStrut(5));
        right.add(prioridad);
        JPanel rightWrap = UI.transparent(new GridBagLayout());
        rightWrap.add(right);

        add(texts, BorderLayout.CENTER);
        add(rightWrap, BorderLayout.EAST);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Incidente> list, Incidente value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        selected = isSelected;
        if (value == null) {
            titulo.setText("");
            detalle.setText("");
            return this;
        }
        titulo.setText("#" + value.getId() + "  ·  " + Theme.capitalizar(value.getTipo()));
        detalle.setText(Theme.capitalizar(value.getUbicacion()) + "   •   " + value.getFechaCreacion());
        badge.setEstado(value.getEstado());
        prioridad.setText("Prioridad " + safe(value.getPrioridad()).toLowerCase());
        prioridad.setForeground(Theme.prioridadColor(value.getPrioridad()));
        accent = Theme.estadoColor(value.getEstado());
        return this;
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double x = 10;
        double y = 3;
        double w = getWidth() - 20;
        double h = getHeight() - 6;
        RoundRectangle2D shape = new RoundRectangle2D.Double(x, y, w, h, 18, 18);
        g2.setColor(selected ? Theme.PRIMARY_SOFT : Theme.SURFACE);
        g2.fill(shape);
        g2.setColor(selected ? Theme.mix(Theme.PRIMARY_SOFT, Theme.PRIMARY, 0.35) : Theme.BORDER);
        g2.draw(shape);
        g2.setColor(accent);
        g2.fill(new RoundRectangle2D.Double(x + 8, y + 14, 4, h - 28, 4, 4));
        g2.dispose();
        super.paintComponent(g);
    }
}
