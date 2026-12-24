package GUI;

import GUI.ui.FieldBorder;
import GUI.ui.Inputs;
import GUI.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JRootPane;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.Component;
import java.awt.Dimension;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Utilidades de validacion visual: marca campos con error y muestra mensajes.
 */
public final class ValidationUI {

    private static final Map<JComponent, Border> ORIGINAL_BORDERS = new WeakHashMap<>();

    /** Tamano estandar para todos los campos de texto del sistema. */
    private static final Dimension FIELD_SIZE = new Dimension(260, Inputs.HEIGHT);

    private ValidationUI() {
    }

    /**
     * Aplica el tamano y fuente estandar a un campo de texto.
     * Usar en todos los paneles para garantizar consistencia visual.
     */
    public static void configureField(JTextField field) {
        if (field == null) return;
        field.setPreferredSize(FIELD_SIZE);
        field.setMinimumSize(new Dimension(120, Inputs.HEIGHT));
        field.setFont(Theme.regular(14));
    }

    public static void showFieldError(Component parent, JComponent field, String message) {
        if (field != null) {
            markError(field);
            field.requestFocusInWindow();
        }
        JOptionPane.showMessageDialog(parent, message, "Revise los datos", JOptionPane.WARNING_MESSAGE);
    }

    public static void markError(JComponent field) {
        if (field == null) {
            return;
        }
        if (field.getBorder() instanceof FieldBorder) {
            field.putClientProperty(FieldBorder.ERROR_PROPERTY, Boolean.TRUE);
            field.repaint();
            return;
        }
        ORIGINAL_BORDERS.putIfAbsent(field, field.getBorder());
        field.setBorder(BorderFactory.createLineBorder(Theme.DANGER, 2));
    }

    public static void clearError(JComponent field) {
        if (field == null) {
            return;
        }
        if (Boolean.TRUE.equals(field.getClientProperty(FieldBorder.ERROR_PROPERTY))) {
            field.putClientProperty(FieldBorder.ERROR_PROPERTY, Boolean.FALSE);
            field.repaint();
        }
        Border original = ORIGINAL_BORDERS.remove(field);
        if (original != null) {
            field.setBorder(original);
        }
    }

    public static void attachAutoClear(JTextComponent field) {
        if (field == null) {
            return;
        }
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                clearError(field);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                clearError(field);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                clearError(field);
            }
        });
    }

    public static void attachAutoClear(JPasswordField field) {
        if (field == null) {
            return;
        }
        attachAutoClear((JTextComponent) field);
    }

    public static void attachAutoClear(JComboBox<?> combo) {
        if (combo == null) {
            return;
        }
        combo.addActionListener(e -> clearError(combo));
    }

    public static void setDefaultButton(JRootPane rootPane, JButton button) {
        if (rootPane == null || button == null) {
            return;
        }
        rootPane.setDefaultButton(button);
    }
}
