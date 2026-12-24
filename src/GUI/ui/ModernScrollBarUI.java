package GUI.ui;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Barra de desplazamiento delgada y redondeada, sin flechas.
 */
public class ModernScrollBarUI extends BasicScrollBarUI {

    @Override
    protected void configureScrollBarColors() {
        thumbColor = Theme.BORDER_STRONG;
        trackColor = Theme.SURFACE;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return zeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return zeroButton();
    }

    private JButton zeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        // Pista transparente para un aspecto limpio.
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isThumbRollover() ? Theme.TEXT_MUTED : Theme.BORDER_STRONG);
        int pad = 2;
        boolean vertical = r.height > r.width;
        double w = vertical ? r.width - pad * 2 : r.width - pad;
        double h = vertical ? r.height - pad : r.height - pad * 2;
        double arc = Math.min(w, h);
        g2.fill(new RoundRectangle2D.Double(r.x + pad, r.y + pad, Math.max(0, w), Math.max(0, h), arc, arc));
        g2.dispose();
    }
}
