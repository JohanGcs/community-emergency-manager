package GUI.ui;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Boton con esquinas redondeadas, estados hover/presionado y variantes de color.
 */
public class ModernButton extends JButton {

    /** DARK: boton para fondos oscuros (barra lateral). */
    public enum Variant { PRIMARY, SECONDARY, DANGER, SUCCESS, GHOST, SOFT_DANGER, DARK }

    private Variant variant;
    private boolean hover;
    private boolean pressed;
    private final int radius;

    public ModernButton(String text) {
        this(text, Variant.PRIMARY, null);
    }

    public ModernButton(String text, Variant variant) {
        this(text, variant, null);
    }

    public ModernButton(String text, Variant variant, Icons.Type icon) {
        super(text);
        this.variant = variant;
        this.radius = Theme.RADIUS_SMALL;
        setFont(Theme.bold(13.5f));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(10, 18, 10, 18));
        setIconTextGap(8);
        if (icon != null) {
            setIcon(Icons.of(icon, 16, foregroundFor(variant)));
            setDisabledIcon(Icons.of(icon, 16, Theme.TEXT_MUTED));
        }
        setForeground(foregroundFor(variant));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public void setVariant(Variant variant) {
        this.variant = variant;
        setForeground(foregroundFor(variant));
        repaint();
    }

    private static Color foregroundFor(Variant variant) {
        switch (variant) {
            case SECONDARY:
                return Theme.TEXT;
            case GHOST:
                return Theme.TEXT_SECONDARY;
            case SOFT_DANGER:
                return Theme.DANGER;
            case DARK:
                return Theme.SIDEBAR_TEXT;
            default:
                return Color.WHITE;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, radius * 2, radius * 2);

        Color fill;
        Color border = null;
        boolean enabled = isEnabled();
        switch (variant) {
            case SECONDARY:
                fill = !enabled ? Theme.SURFACE_ALT : pressed ? Theme.BORDER : hover ? Theme.SURFACE_ALT : Theme.SURFACE;
                border = hover && enabled ? Theme.BORDER_STRONG : Theme.BORDER;
                break;
            case GHOST:
                fill = pressed ? Theme.BORDER : hover && enabled ? Theme.NEUTRAL_SOFT : new Color(0, 0, 0, 0);
                break;
            case DARK:
                fill = pressed ? Theme.SIDEBAR : hover ? new Color(0x334155) : new Color(0x253246);
                break;
            case SOFT_DANGER:
                fill = !enabled ? Theme.SURFACE_ALT : pressed ? Theme.mix(Theme.DANGER_SOFT, Theme.DANGER, 0.2)
                        : hover ? Theme.mix(Theme.DANGER_SOFT, Theme.DANGER, 0.1) : Theme.DANGER_SOFT;
                break;
            case DANGER:
                fill = shade(Theme.DANGER, Theme.DANGER_HOVER, enabled);
                break;
            case SUCCESS:
                fill = shade(Theme.SUCCESS, Theme.SUCCESS_HOVER, enabled);
                break;
            default:
                fill = shade(Theme.PRIMARY, Theme.PRIMARY_HOVER, enabled);
                break;
        }

        if (enabled && hover && (variant == Variant.PRIMARY || variant == Variant.DANGER || variant == Variant.SUCCESS)) {
            g2.setColor(Theme.withAlpha(fill, 45));
            g2.fill(new RoundRectangle2D.Double(1, 3, w - 2, h - 2, radius * 2, radius * 2));
        }
        g2.setColor(fill);
        g2.fill(shape);
        if (border != null) {
            g2.setColor(border);
            g2.draw(shape);
        }
        g2.dispose();

        super.paintComponent(g);
    }

    private Color shade(Color normal, Color hoverColor, boolean enabled) {
        if (!enabled) {
            return Theme.BORDER;
        }
        if (pressed) {
            return Theme.mix(hoverColor, Color.BLACK, 0.12);
        }
        return hover ? hoverColor : normal;
    }
}
