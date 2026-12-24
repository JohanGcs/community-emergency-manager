package GUI.ui;

import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Elemento de navegacion de la barra lateral con estado seleccionado.
 */
public class SidebarButton extends JButton {

    private final Icons.Type iconType;
    private boolean hover;
    private boolean active;

    public SidebarButton(String text, Icons.Type icon) {
        super(text);
        this.iconType = icon;
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(Theme.font(java.awt.Font.PLAIN, 14.5f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setIconTextGap(14);
        setBorder(new EmptyBorder(11, 16, 11, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        setAlignmentX(LEFT_ALIGNMENT);
        refreshColors();
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                refreshColors();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                refreshColors();
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        refreshColors();
    }

    public boolean isActive() {
        return active;
    }

    private void refreshColors() {
        Color fg = active ? Color.WHITE : hover ? Color.WHITE : Theme.SIDEBAR_TEXT;
        setForeground(fg);
        setFont(active ? Theme.bold(14.5f) : Theme.font(java.awt.Font.PLAIN, 14.5f));
        setIcon(Icons.of(iconType, 19, active ? Color.WHITE : hover ? Color.WHITE : Theme.SIDEBAR_MUTED));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (active || hover) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(active ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR_HOVER);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
