package GUI.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.net.URL;

/**
 * Fabrica de componentes y utilidades de maquetacion con el estilo de la aplicacion.
 */
public final class UI {

    private UI() {
    }

    // ── Texto ────────────────────────────────────────────────────────────────

    public static JLabel title(String text, float size) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.bold(size));
        l.setForeground(Theme.TEXT);
        return l;
    }

    public static JLabel text(String text, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.regular(size));
        l.setForeground(color);
        return l;
    }

    public static JLabel muted(String text) {
        return text(text, 13.5f, Theme.TEXT_SECONDARY);
    }

    /** Etiqueta pequena en mayusculas para encabezar campos o secciones. */
    public static JLabel caption(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(Theme.bold(11.5f));
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.bold(13));
        l.setForeground(Theme.TEXT_SECONDARY);
        return l;
    }

    // ── Contenedores ─────────────────────────────────────────────────────────

    public static JPanel transparent(java.awt.LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    /** Encabezado de pagina: titulo, subtitulo y acciones a la derecha. */
    public static JPanel pageHeader(String title, String subtitle, JComponent... actions) {
        JPanel header = transparent(new BorderLayout(16, 0));
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel texts = transparent(null);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel t = title(title, 26);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        texts.add(t);
        if (subtitle != null && !subtitle.isEmpty()) {
            texts.add(Box.createVerticalStrut(4));
            JLabel s = muted(subtitle);
            s.setFont(Theme.regular(14.5f));
            s.setAlignmentX(Component.LEFT_ALIGNMENT);
            texts.add(s);
        }
        header.add(texts, BorderLayout.CENTER);

        if (actions != null && actions.length > 0) {
            JPanel right = transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            for (JComponent a : actions) {
                right.add(a);
            }
            JPanel wrap = transparent(new GridBagLayout());
            wrap.add(right);
            header.add(wrap, BorderLayout.EAST);
        }
        return header;
    }

    /** Titulo de seccion dentro de una tarjeta, con subtitulo opcional. */
    public static JPanel sectionHeader(String title, String subtitle) {
        JPanel p = transparent(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = title(title, 16.5f);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        if (subtitle != null) {
            p.add(Box.createVerticalStrut(3));
            JLabel s = muted(subtitle);
            s.setFont(Theme.regular(13));
            s.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(s);
        }
        p.setBorder(new EmptyBorder(0, 0, 14, 0));
        return p;
    }

    /** Pagina base con fondo gris y margenes generosos. */
    public static void page(JPanel panel) {
        panel.setLayout(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(new EmptyBorder(28, 32, 24, 32));
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setViewportBorder(null);
        sp.getViewport().setBackground(Theme.SURFACE);
        sp.setOpaque(false);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setOpaque(false);
        sp.getHorizontalScrollBar().setOpaque(false);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        return sp;
    }

    /** Panel de pagina desplazable (para formularios largos en pantallas pequenas). */
    public static JScrollPane pageScroll(Component view) {
        JScrollPane sp = scroll(view);
        sp.getViewport().setBackground(Theme.BACKGROUND);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

    /** Panel que se ajusta al ancho del area visible (el texto HTML se ajusta en lineas). */
    public static class WidthTrackingPanel extends JPanel implements javax.swing.Scrollable {
        public WidthTrackingPanel(java.awt.LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    // ── Formularios ──────────────────────────────────────────────────────────

    /** Construye formularios verticales con etiqueta encima de cada campo. */
    public static final class Form {
        private final JPanel panel;
        private final GridBagConstraints gbc;

        public Form() {
            panel = transparent(new GridBagLayout());
            gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.NORTHWEST;
        }

        public Form field(String label, JComponent field) {
            gbc.insets = new Insets(0, 0, 6, 0);
            panel.add(fieldLabel(label), gbc);
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 14, 0);
            panel.add(field, gbc);
            gbc.gridy++;
            return this;
        }

        public Form row(JComponent left, JComponent right) {
            JPanel row = transparent(new java.awt.GridLayout(1, 2, 12, 0));
            row.add(left);
            row.add(right);
            gbc.insets = new Insets(0, 0, 0, 0);
            panel.add(row, gbc);
            gbc.gridy++;
            return this;
        }

        public Form add(Component component, int bottomGap) {
            gbc.insets = new Insets(0, 0, bottomGap, 0);
            panel.add(component, gbc);
            gbc.gridy++;
            return this;
        }

        public JPanel build() {
            return panel;
        }
    }

    /** Bloque etiqueta + campo apilado verticalmente (para usar en filas). */
    public static JPanel stacked(String label, JComponent field) {
        JPanel p = transparent(new BorderLayout(0, 6));
        p.add(fieldLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(0, 0, 14, 0));
        return p;
    }

    /** Fila de botones alineados que se reparten el ancho disponible. */
    public static JPanel buttonRow(JComponent... buttons) {
        JPanel p = transparent(new java.awt.GridLayout(1, buttons.length, 10, 0));
        for (JComponent b : buttons) {
            p.add(b);
        }
        return p;
    }

    // ── Tablas ───────────────────────────────────────────────────────────────

    public static void styleTable(JTable table) {
        table.setRowHeight(46);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(Theme.BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(Theme.PRIMARY_SOFT);
        table.setSelectionForeground(Theme.TEXT);
        table.setFont(Theme.regular(14));
        table.setFillsViewportHeight(true);
        table.setBackground(Theme.SURFACE);
        table.setBorder(null);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 42));
        header.setBackground(Theme.SURFACE_ALT);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, false, false, row, column);
                l.setText(value == null ? "" : value.toString().toUpperCase());
                l.setFont(Theme.bold(11.5f));
                l.setForeground(Theme.TEXT_SECONDARY);
                l.setBackground(Theme.SURFACE_ALT);
                l.setOpaque(true);
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                        new EmptyBorder(0, 16, 0, 16)));
                return l;
            }
        });
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.setDefaultRenderer(Integer.class, new CellRenderer());
    }

    /** Renderizador de celdas con relleno y filas alternas. */
    public static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, false, row, column);
            l.setBorder(new EmptyBorder(0, 16, 0, 16));
            l.setHorizontalAlignment(SwingConstants.LEFT);
            l.setFont(Theme.regular(14));
            l.setForeground(Theme.TEXT);
            if (isSelected) {
                l.setBackground(Theme.PRIMARY_SOFT);
            } else {
                l.setBackground(row % 2 == 0 ? Theme.SURFACE : Theme.SURFACE_ALT);
            }
            return l;
        }
    }

    /** Envuelve un componente (tabla/lista) en una tarjeta con su encabezado. */
    public static Card tableCard(JComponent header, JComponent content) {
        Card card = new Card(new BorderLayout());
        card.padding(18, 0, 0, 0);
        if (header != null) {
            header.setBorder(new EmptyBorder(0, 20, 14, 20));
            card.add(header, BorderLayout.NORTH);
        }
        JScrollPane sp = scroll(content);
        sp.setBorder(new EmptyBorder(0, 1, 10, 1));
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    // ── Estado vacio ─────────────────────────────────────────────────────────

    public static JPanel emptyState(Icons.Type icon, String title, String message) {
        JPanel p = transparent(new GridBagLayout());
        JPanel inner = transparent(null);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        JLabel i = new JLabel(Icons.of(icon, 40, Theme.BORDER_STRONG));
        i.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel t = title(title, 16);
        t.setForeground(Theme.TEXT_SECONDARY);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel m = muted(message);
        m.setForeground(Theme.TEXT_MUTED);
        m.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(i);
        inner.add(Box.createVerticalStrut(12));
        inner.add(t);
        inner.add(Box.createVerticalStrut(4));
        inner.add(m);
        p.add(inner);
        return p;
    }

    // ── Imagenes ─────────────────────────────────────────────────────────────

    public static BufferedImage loadImage(String resourcePath) {
        URL url = UI.class.getResource(resourcePath);
        if (url == null) {
            return null;
        }
        try {
            return javax.imageio.ImageIO.read(url);
        } catch (Exception e) {
            return null;
        }
    }

    /** Escala una imagen de recurso a una altura dada con buena calidad. */
    public static ImageIcon scaledIcon(String resourcePath, int targetHeight) {
        BufferedImage img = loadImage(resourcePath);
        if (img == null || img.getHeight() <= 0) {
            return new ImageIcon();
        }
        int w = (int) Math.round((double) img.getWidth() * targetHeight / img.getHeight());
        Image scaled = img.getScaledInstance(w, targetHeight, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    /** Imagen recortada en circulo con un anillo opcional. */
    public static ImageIcon circularIcon(String resourcePath, int size, Color ring) {
        BufferedImage src = loadImage(resourcePath);
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        int inset = ring == null ? 0 : 2;
        int inner = size - inset * 2;
        if (ring != null) {
            g2.setColor(ring);
            g2.fill(new Ellipse2D.Double(0, 0, size, size));
        }
        g2.setClip(new Ellipse2D.Double(inset, inset, inner, inner));
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, size, size);
        if (src != null) {
            // Ajuste "contener" con un pequeno margen para no recortar las ilustraciones.
            double scale = 0.86 * Math.min((double) inner / src.getWidth(), (double) inner / src.getHeight());
            int w = (int) Math.round(src.getWidth() * scale);
            int h = (int) Math.round(src.getHeight() * scale);
            // ImageIcon espera a que la imagen escalada termine de generarse.
            Image scaled = new ImageIcon(src.getScaledInstance(w, h, Image.SCALE_SMOOTH)).getImage();
            g2.drawImage(scaled, inset + (inner - w) / 2, inset + (inner - h) / 2, null);
        } else {
            g2.setColor(Theme.BORDER);
            g2.fillRect(0, 0, size, size);
        }
        g2.dispose();
        return new ImageIcon(out);
    }
}
