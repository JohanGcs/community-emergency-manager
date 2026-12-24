package GUI.ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Grafico de barras horizontales sencillo, dibujado con Java2D.
 */
public class BarChart extends JComponent {

    private static final int ROW = 46;

    private final List<String> labels = new ArrayList<>();
    private final List<Integer> values = new ArrayList<>();
    private final List<Color> colors = new ArrayList<>();

    public BarChart() {
        setOpaque(false);
    }

    public void clear() {
        labels.clear();
        values.clear();
        colors.clear();
        revalidate();
        repaint();
    }

    public void add(String label, int value, Color color) {
        labels.add(label);
        values.add(value);
        colors.add(color);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(300, Math.max(ROW, labels.size() * ROW));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (labels.isEmpty()) {
            g2.setFont(Theme.regular(13.5f));
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("Sin datos para mostrar.", 0, 24);
            g2.dispose();
            return;
        }
        int max = 1;
        int total = 0;
        for (int v : values) {
            max = Math.max(max, v);
            total += v;
        }
        int w = getWidth();
        int labelW = 140;
        int valueW = 90;
        int barX = labelW;
        int barW = Math.max(40, w - labelW - valueW);

        for (int i = 0; i < labels.size(); i++) {
            int y = i * ROW;
            int cy = y + ROW / 2;
            g2.setFont(Theme.font(java.awt.Font.PLAIN, 13.5f));
            g2.setColor(Theme.TEXT);
            FontMetrics fm = g2.getFontMetrics();
            String label = labels.get(i);
            while (fm.stringWidth(label) > labelW - 12 && label.length() > 3) {
                label = label.substring(0, label.length() - 2) + "…";
            }
            g2.drawString(label, 0, cy + fm.getAscent() / 2 - 2);

            g2.setColor(Theme.NEUTRAL_SOFT);
            g2.fill(new RoundRectangle2D.Double(barX, cy - 7, barW, 14, 14, 14));
            int v = values.get(i);
            double fw = v == 0 ? 0 : Math.max(14, barW * (double) v / max);
            g2.setColor(colors.get(i));
            g2.fill(new RoundRectangle2D.Double(barX, cy - 7, fw, 14, 14, 14));

            String pct = total == 0 ? "0%" : Math.round(v * 100.0 / total) + "%";
            g2.setFont(Theme.bold(13.5f));
            g2.setColor(Theme.TEXT);
            fm = g2.getFontMetrics();
            String num = String.valueOf(v);
            g2.drawString(num, barX + barW + 14, cy + fm.getAscent() / 2 - 2);
            g2.setFont(Theme.regular(12.5f));
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(pct, barX + barW + 22 + fm.stringWidth(num), cy + fm.getAscent() / 2 - 2);
        }
        g2.dispose();
    }
}
