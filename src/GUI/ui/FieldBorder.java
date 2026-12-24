package GUI.ui;

import javax.swing.JComponent;
import javax.swing.border.AbstractBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Borde redondeado para campos de entrada. Cambia de color con el foco y
 * muestra un anillo rojo cuando el componente tiene la propiedad de error.
 */
public class FieldBorder extends AbstractBorder {

    /** Propiedad de cliente que marca un campo con error de validacion. */
    public static final String ERROR_PROPERTY = "cem.fieldError";

    private final int leftPadding;

    public FieldBorder() {
        this(12);
    }

    public FieldBorder(int leftPadding) {
        this.leftPadding = leftPadding;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean error = c instanceof JComponent
                && Boolean.TRUE.equals(((JComponent) c).getClientProperty(ERROR_PROPERTY));
        boolean focus = c.hasFocus();
        if (!focus && c instanceof javax.swing.JScrollPane) {
            Component view = ((javax.swing.JScrollPane) c).getViewport().getView();
            focus = view != null && view.hasFocus();
        }
        int arc = Theme.RADIUS_SMALL * 2;

        Color ring = null;
        Color line;
        if (error) {
            ring = Theme.withAlpha(Theme.DANGER, 40);
            line = Theme.DANGER;
        } else if (focus) {
            ring = Theme.withAlpha(Theme.PRIMARY, 40);
            line = Theme.PRIMARY;
        } else {
            line = Theme.BORDER_STRONG;
        }
        if (ring != null) {
            g2.setColor(ring);
            g2.setStroke(new java.awt.BasicStroke(3f));
            g2.draw(new RoundRectangle2D.Double(x + 1.5, y + 1.5, width - 3, height - 3, arc, arc));
        }
        g2.setStroke(new java.awt.BasicStroke(1f));
        g2.setColor(line);
        g2.draw(new RoundRectangle2D.Double(x + 1.5, y + 1.5, width - 3, height - 3, arc, arc));
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(8, leftPadding, 8, 12);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.top = 8;
        insets.left = leftPadding;
        insets.bottom = 8;
        insets.right = 12;
        return insets;
    }
}
