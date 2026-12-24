package GUI.panel;

import GUI.ui.Card;
import GUI.ui.Icons;
import GUI.ui.Inputs;
import GUI.ui.Theme;
import GUI.ui.UI;
import Kernel.Guia;
import Kernel.SistemaEmergencias;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel de guias de primeros auxilios: listado de tipos y pasos de la guia elegida.
 */
public class GuiasPanel extends JPanel {

    private final DefaultListModel<Guia> guiasModel = new DefaultListModel<>();
    private final JList<Guia> listaGuias = new JList<>(guiasModel);
    private final JLabel lblTitulo = UI.title("", 24);
    private final JLabel lblSub = UI.muted("");
    private final JPanel pasos = UI.transparent(null);

    public GuiasPanel(SistemaEmergencias sistema) {
        UI.page(this);
        add(UI.pageHeader("Guías de primeros auxilios",
                "Instrucciones básicas para actuar mientras llega la ayuda profesional."), BorderLayout.NORTH);

        for (Guia guia : sistema.getGuias()) {
            guiasModel.addElement(guia);
        }

        // Listado de guias
        Inputs.styleList(listaGuias);
        listaGuias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaGuias.setCellRenderer(new GuiaRenderer());
        listaGuias.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarGuia(listaGuias.getSelectedValue());
            }
        });
        Card listaCard = new Card(new BorderLayout());
        listaCard.padding(20, 10, 10, 10);
        JPanel h = UI.sectionHeader("Tipos de emergencia", null);
        h.setBorder(new EmptyBorder(0, 12, 10, 12));
        listaCard.add(h, BorderLayout.NORTH);
        listaCard.add(UI.scroll(listaGuias), BorderLayout.CENTER);
        listaCard.setPreferredSize(new Dimension(320, 0));

        // Contenido
        pasos.setLayout(new BoxLayout(pasos, BoxLayout.Y_AXIS));
        Card contenido = new Card(new BorderLayout());
        contenido.padding(28, 32, 24, 32);
        JPanel cabecera = UI.transparent(null);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.add(lblTitulo);
        cabecera.add(Box.createVerticalStrut(4));
        cabecera.add(lblSub);
        cabecera.setBorder(new EmptyBorder(0, 0, 22, 0));

        JPanel pasosWrap = new UI.WidthTrackingPanel(new BorderLayout());
        pasosWrap.add(pasos, BorderLayout.NORTH);
        javax.swing.JScrollPane sp = UI.scroll(pasosWrap);

        contenido.add(cabecera, BorderLayout.NORTH);
        contenido.add(sp, BorderLayout.CENTER);
        contenido.add(avisoEmergencia(), BorderLayout.SOUTH);

        JPanel center = UI.transparent(new BorderLayout(20, 0));
        center.add(listaCard, BorderLayout.WEST);
        center.add(contenido, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        if (!guiasModel.isEmpty()) {
            listaGuias.setSelectedIndex(0);
        } else {
            mostrarGuia(null);
        }
    }

    private JPanel avisoEmergencia() {
        Card aviso = new Card(new BorderLayout(14, 0)).fill(Theme.DANGER_SOFT)
                .borderColor(Theme.mix(Theme.DANGER_SOFT, Theme.DANGER, 0.2)).noShadow();
        aviso.padding(14, 18, 14, 18);
        aviso.radius(Theme.RADIUS_SMALL);
        JLabel icon = new JLabel(Icons.of(Icons.Type.PHONE, 22, Theme.DANGER));
        JLabel texto = new JLabel("<html><b>Ante una emergencia grave llama a la Línea 123.</b> "
                + "Estas guías no reemplazan la atención médica profesional.</html>");
        texto.setFont(Theme.regular(13.5f));
        texto.setForeground(Theme.mix(Theme.DANGER, Color.BLACK, 0.35));
        aviso.add(icon, BorderLayout.WEST);
        aviso.add(texto, BorderLayout.CENTER);
        JPanel wrap = UI.transparent(new BorderLayout());
        wrap.setBorder(new EmptyBorder(18, 0, 0, 0));
        wrap.add(aviso);
        return wrap;
    }

    private void mostrarGuia(Guia guia) {
        pasos.removeAll();
        if (guia == null) {
            lblTitulo.setText("Selecciona una guía");
            lblSub.setText("Elige un tipo de emergencia en el listado.");
        } else {
            lblTitulo.setText(guia.getTitulo());
            String[] lineas = guia.getContenido().split("\\r?\\n");
            lblSub.setText("Guía " + guia.getId() + "  ·  " + lineas.length + (lineas.length == 1 ? " paso" : " pasos"));
            int n = 1;
            for (String linea : lineas) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                JPanel paso = paso(n++, linea.trim());
                paso.setAlignmentX(Component.LEFT_ALIGNMENT);
                pasos.add(paso);
                pasos.add(Box.createVerticalStrut(10));
            }
        }
        pasos.revalidate();
        pasos.repaint();
    }

    private JPanel paso(int numero, String texto) {
        JPanel p = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SURFACE_ALT);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 18, 18));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));
        JLabel num = new JLabel(String.valueOf(numero), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.PRIMARY);
                g2.fill(new Ellipse2D.Double(0, 0, getWidth(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        num.setFont(Theme.bold(13));
        num.setForeground(Color.WHITE);
        num.setPreferredSize(new Dimension(30, 30));
        JPanel numWrap = UI.transparent(new BorderLayout());
        numWrap.add(num, BorderLayout.NORTH);
        JLabel t = new JLabel("<html>" + texto.replace("&", "&amp;").replace("<", "&lt;") + "</html>");
        t.setFont(Theme.regular(15));
        t.setForeground(Theme.TEXT);
        p.add(numWrap, BorderLayout.WEST);
        p.add(t, BorderLayout.CENTER);
        return p;
    }

    private static Icons.Type iconoPara(String tipo) {
        String t = tipo == null ? "" : tipo.toLowerCase();
        if (t.contains("incendio")) return Icons.Type.ALERT;
        if (t.contains("sismo")) return Icons.Type.SHIELD;
        if (t.contains("cort")) return Icons.Type.PLUS;
        return Icons.Type.HEART;
    }

    /** Fila de la lista de guias. */
    private static final class GuiaRenderer extends JPanel implements ListCellRenderer<Guia> {
        private final JLabel icon = new JLabel();
        private final JLabel titulo = UI.title("", 14.5f);
        private final JLabel sub = UI.text("", 12.5f, Theme.TEXT_MUTED);
        private boolean selected;

        GuiaRenderer() {
            super(new BorderLayout(12, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(12, 16, 12, 16));
            JPanel texts = UI.transparent(null);
            texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
            texts.add(titulo);
            texts.add(sub);
            icon.setPreferredSize(new Dimension(36, 36));
            icon.setHorizontalAlignment(SwingConstants.CENTER);
            add(icon, BorderLayout.WEST);
            add(texts, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Guia> list, Guia value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            selected = isSelected;
            titulo.setText(value == null ? "" : value.getTitulo());
            int pasos = value == null ? 0 : value.getContenido().split("\\r?\\n").length;
            sub.setText(pasos + (pasos == 1 ? " paso" : " pasos"));
            icon.setIcon(Icons.of(iconoPara(value == null ? "" : value.getTipoEmergencia()), 18,
                    isSelected ? Color.WHITE : Theme.BRAND));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g2.setColor(Theme.PRIMARY_SOFT);
                g2.fill(new RoundRectangle2D.Double(4, 2, getWidth() - 8, getHeight() - 4, 18, 18));
            }
            g2.setColor(selected ? Theme.BRAND : Theme.DANGER_SOFT);
            g2.fill(new RoundRectangle2D.Double(16, (getHeight() - 36) / 2.0, 36, 36, 14, 14));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
