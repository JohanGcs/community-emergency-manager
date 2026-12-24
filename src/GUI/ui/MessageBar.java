package GUI.ui;

import javax.swing.JLabel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Barra de mensajes en linea (informacion, exito, error). Reemplaza las
 * antiguas areas de texto de salida y se oculta sola despues de unos segundos.
 */
public class MessageBar extends JLabel {

    private Color bg = Theme.NEUTRAL_SOFT;
    private Color line = Theme.BORDER;
    private final Timer timer;

    public MessageBar() {
        setFont(Theme.font(java.awt.Font.PLAIN, 13.5f));
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setIconTextGap(10);
        setOpaque(false);
        setVisible(false);
        timer = new Timer(7000, e -> setVisible(false));
        timer.setRepeats(false);
    }

    public void info(String message) {
        show(message, Theme.PRIMARY, Theme.PRIMARY_SOFT, Icons.Type.INFO);
    }

    public void success(String message) {
        show(message, Theme.SUCCESS, Theme.SUCCESS_SOFT, Icons.Type.CHECK);
    }

    public void error(String message) {
        show(message, Theme.DANGER, Theme.DANGER_SOFT, Icons.Type.ALERT);
    }

    public void clear() {
        timer.stop();
        setVisible(false);
    }

    private void show(String message, Color accent, Color soft, Icons.Type icon) {
        if (message == null || message.trim().isEmpty()) {
            clear();
            return;
        }
        this.bg = soft;
        this.line = Theme.mix(soft, accent, 0.25);
        setForeground(Theme.mix(accent, Color.BLACK, 0.3));
        setIcon(Icons.of(icon, 18, accent));
        setText("<html>" + escape(message).replace("\n", "<br>") + "</html>");
        setVisible(true);
        revalidate();
        repaint();
        timer.restart();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int arc = Theme.RADIUS_SMALL * 2;
        RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, arc, arc);
        g2.setColor(bg);
        g2.fill(shape);
        g2.setColor(line);
        g2.draw(shape);
        g2.dispose();
        super.paintComponent(g);
    }
}
