package GUI.ui;

import javax.swing.Icon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.text.JTextComponent;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.BorderFactory;

/**
 * Campos de entrada modernos: fondo redondeado, texto de ayuda (placeholder)
 * e icono opcional a la izquierda.
 */
public final class Inputs {

    public static final int HEIGHT = 42;

    private Inputs() {
    }

    public static TextField text(String placeholder) {
        return new TextField(placeholder, null);
    }

    public static TextField text(String placeholder, Icons.Type icon) {
        return new TextField(placeholder, icon);
    }

    public static PasswordField password(String placeholder) {
        return new PasswordField(placeholder, Icons.Type.LOCK);
    }

    /**
     * Envuelve un area de texto en un contenedor con el mismo borde que los campos.
     * Los errores de validacion se marcan sobre el contenedor devuelto.
     */
    public static javax.swing.JScrollPane area(javax.swing.JTextArea area, int rows) {
        area.setRows(rows);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.regular(14));
        area.setForeground(Theme.TEXT);
        area.setCaretColor(Theme.PRIMARY);
        area.setSelectionColor(Theme.PRIMARY_SOFT);
        area.setBorder(new EmptyBorder(2, 2, 2, 2));
        javax.swing.JScrollPane sp = new javax.swing.JScrollPane(area);
        sp.setBorder(new FieldBorder(10));
        sp.getViewport().setBackground(Theme.SURFACE);
        sp.setBackground(Theme.SURFACE);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        area.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                sp.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                sp.repaint();
            }
        });
        area.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void clear() {
                if (Boolean.TRUE.equals(sp.getClientProperty(FieldBorder.ERROR_PROPERTY))) {
                    sp.putClientProperty(FieldBorder.ERROR_PROPERTY, Boolean.FALSE);
                    sp.repaint();
                }
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                clear();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                clear();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                clear();
            }
        });
        return sp;
    }

    /** Aplica el estilo moderno a un combo existente. */
    public static <T> JComboBox<T> style(JComboBox<T> combo) {
        combo.setUI(new ModernComboUI());
        combo.setFont(Theme.regular(14));
        combo.setForeground(Theme.TEXT);
        combo.setBackground(Theme.SURFACE);
        combo.setOpaque(false);
        combo.setBorder(new FieldBorder(4));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        combo.setPreferredSize(new Dimension(Math.max(160, combo.getPreferredSize().width), HEIGHT));
        combo.setMaximumRowCount(10);
        ListCellRenderer<? super T> base = combo.getRenderer();
        combo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            Component c = base.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (c instanceof JLabel) {
                JLabel l = (JLabel) c;
                l.setBorder(new EmptyBorder(8, 10, 8, 10));
                l.setFont(Theme.regular(14));
                if (index == -1) {
                    l.setOpaque(false);
                    l.setForeground(combo.isEnabled() ? Theme.TEXT : Theme.TEXT_MUTED);
                } else {
                    l.setOpaque(true);
                    l.setBackground(isSelected ? Theme.PRIMARY_SOFT : Theme.SURFACE);
                    l.setForeground(Theme.TEXT);
                }
            }
            return c;
        });
        combo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                combo.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                combo.repaint();
            }
        });
        return combo;
    }

    static void paintRoundedBackground(JComponent c, Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.isEnabled() ? Theme.SURFACE : Theme.SURFACE_ALT);
        int arc = Theme.RADIUS_SMALL * 2;
        g2.fill(new RoundRectangle2D.Double(1.5, 1.5, c.getWidth() - 3, c.getHeight() - 3, arc, arc));
        g2.dispose();
    }

    static void paintDecorations(JTextComponent c, Graphics g, String placeholder, Icon icon) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (icon != null) {
            int y = (c.getHeight() - icon.getIconHeight()) / 2;
            icon.paintIcon(c, g2, 12, y);
        }
        if (placeholder != null && c.getDocument().getLength() == 0) {
            Insets in = c.getInsets();
            g2.setFont(c.getFont());
            g2.setColor(Theme.TEXT_MUTED);
            int baseline = (c.getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(placeholder, in.left, baseline);
        }
        g2.dispose();
    }

    private static void setup(JTextField field, Icons.Type icon) {
        field.setOpaque(false);
        field.setFont(Theme.regular(14));
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.PRIMARY);
        field.setSelectionColor(Theme.PRIMARY_SOFT);
        field.setSelectedTextColor(Theme.TEXT);
        field.setBorder(new FieldBorder(icon == null ? 12 : 38));
        field.setPreferredSize(new Dimension(260, HEIGHT));
        field.setMinimumSize(new Dimension(120, HEIGHT));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.repaint();
            }
        });
    }

    /** Campo de texto con placeholder e icono. */
    public static class TextField extends JTextField {
        private final String placeholder;
        private final Icon icon;

        public TextField(String placeholder, Icons.Type icon) {
            this.placeholder = placeholder;
            this.icon = icon == null ? null : Icons.of(icon, 17, Theme.TEXT_MUTED);
            setup(this, icon);
        }

        @Override
        protected void paintComponent(Graphics g) {
            paintRoundedBackground(this, g);
            super.paintComponent(g);
            paintDecorations(this, g, placeholder, icon);
        }
    }

    /** Campo de contrasena con placeholder e icono. */
    public static class PasswordField extends JPasswordField {
        private final String placeholder;
        private final Icon icon;

        public PasswordField(String placeholder, Icons.Type icon) {
            this.placeholder = placeholder;
            this.icon = icon == null ? null : Icons.of(icon, 17, Theme.TEXT_MUTED);
            setup(this, icon);
        }

        @Override
        protected void paintComponent(Graphics g) {
            paintRoundedBackground(this, g);
            super.paintComponent(g);
            paintDecorations(this, g, placeholder, icon);
        }
    }

    /** UI de combo plana con flecha minimalista. */
    private static class ModernComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.TEXT_SECONDARY);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    Path2D p = new Path2D.Double();
                    p.moveTo(cx - 4.5, cy - 2);
                    p.lineTo(cx, cy + 2.5);
                    p.lineTo(cx + 4.5, cy - 2);
                    g2.draw(p);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setPreferredSize(new Dimension(32, 32));
            return b;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            paintRoundedBackground(c, g);
            super.paint(g, c);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            // Fondo transparente: lo pinta paintRoundedBackground.
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected void configureList() {
                    super.configureList();
                    list.setSelectionBackground(Theme.PRIMARY_SOFT);
                    list.setSelectionForeground(Theme.TEXT);
                }
            };
            popup.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER_STRONG),
                    new EmptyBorder(4, 0, 4, 0)));
            return popup;
        }
    }

    /** Utilidad para listas: fondo blanco sin borde. */
    public static void styleList(JList<?> list) {
        list.setBackground(Theme.SURFACE);
        list.setForeground(Theme.TEXT);
        list.setSelectionBackground(Theme.PRIMARY_SOFT);
        list.setSelectionForeground(Theme.TEXT);
        list.setBorder(new EmptyBorder(4, 4, 4, 4));
        list.setFixedCellHeight(-1);
    }
}
