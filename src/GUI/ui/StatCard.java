package GUI.ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Tarjeta de indicador: icono de color, valor grande y descripcion.
 */
public class StatCard extends Card {

    private final JLabel value;
    private final JLabel hint;

    public StatCard(String title, String initialValue, Icons.Type icon, Color accent) {
        super(new BorderLayout(14, 0));
        padding(18, 20, 18, 20);

        JLabel iconLabel = new JLabel(Icons.of(icon, 22, accent)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.mix(accent, Color.WHITE, 0.86));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 22, 22));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconLabel.setPreferredSize(new Dimension(48, 48));
        iconLabel.setHorizontalAlignment(JLabel.CENTER);
        JPanel iconWrap = UI.transparent(new java.awt.GridBagLayout());
        iconWrap.add(iconLabel);

        JPanel texts = UI.transparent(null);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel t = UI.caption(title);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        value = UI.title(initialValue, 26);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        hint = UI.text(" ", 12.5f, Theme.TEXT_MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        texts.add(t);
        texts.add(Box.createVerticalStrut(2));
        texts.add(value);
        texts.add(hint);

        add(iconWrap, BorderLayout.WEST);
        add(texts, BorderLayout.CENTER);
    }

    public void setValue(String text) {
        value.setText(text);
    }

    public void setHint(String text) {
        hint.setText(text == null || text.isEmpty() ? " " : text);
    }
}
