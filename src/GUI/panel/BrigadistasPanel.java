package GUI.panel;

import GUI.ValidationUI;
import GUI.ui.Badge;
import GUI.ui.Card;
import GUI.ui.Icons;
import GUI.ui.Inputs;
import GUI.ui.MessageBar;
import GUI.ui.ModernButton;
import GUI.ui.StatCard;
import GUI.ui.Theme;
import GUI.ui.UI;
import Kernel.Brigadista;
import Kernel.SistemaEmergencias;
import Kernel.ValidacionException;
import Kernel.Validador;

import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

/**
 * Panel de gestion de brigadistas (solo coordinador).
 */
public class BrigadistasPanel extends JPanel {

    private static final int COL_ESTADO = 4;

    private final SistemaEmergencias sistema;
    private final Validador validador;

    private final DefaultTableModel tableModel;
    private final JTable tabla;
    private final MessageBar mensajes = new MessageBar();
    private final ModernButton btnDisponibilidad;

    private final JTextField txtNombre;
    private final JTextField txtCorreo;
    private final JTextField txtTelefono;
    private final JPasswordField txtPassword;

    private final StatCard statTotal = new StatCard("Brigadistas", "0", Icons.Type.USERS, Theme.PRIMARY);
    private final StatCard statDisponibles = new StatCard("Disponibles", "0", Icons.Type.CHECK, Theme.SUCCESS);
    private final StatCard statOcupados = new StatCard("No disponibles", "0", Icons.Type.CLOCK, Theme.WARNING);

    public BrigadistasPanel(SistemaEmergencias sistema) {
        this.sistema = sistema;
        this.validador = new Validador();

        UI.page(this);

        btnDisponibilidad = new ModernButton("Cambiar disponibilidad", ModernButton.Variant.SECONDARY, Icons.Type.REFRESH);
        btnDisponibilidad.addActionListener(e -> cambiarDisponibilidad());
        btnDisponibilidad.setEnabled(false);

        JPanel header = UI.pageHeader("Brigadistas", "Registra brigadistas y gestiona su disponibilidad.",
                btnDisponibilidad);
        JPanel stats = UI.transparent(new GridLayout(1, 3, 16, 0));
        stats.add(statTotal);
        stats.add(statDisponibles);
        stats.add(statOcupados);
        stats.setBorder(new EmptyBorder(0, 0, 20, 0));
        JPanel north = UI.transparent(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(stats, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        // Tabla
        tableModel = new DefaultTableModel(new String[]{"Id", "Nombre", "Correo", "Teléfono", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(tableModel);
        UI.styleTable(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> btnDisponibilidad.setEnabled(tabla.getSelectedRow() >= 0));
        tabla.getColumnModel().getColumn(0).setMaxWidth(70);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(200);
        tabla.getColumnModel().getColumn(3).setMinWidth(130);
        tabla.getColumnModel().getColumn(COL_ESTADO).setCellRenderer(new DisponibilidadRenderer());
        tabla.getColumnModel().getColumn(COL_ESTADO).setMinWidth(150);
        Card tableCard = UI.tableCard(UI.sectionHeader("Equipo de respuesta",
                "Selecciona un brigadista para cambiar su disponibilidad."), tabla);

        // Formulario
        txtNombre = Inputs.text("Nombre completo", Icons.Type.USER);
        txtCorreo = Inputs.text("nombre@correo.com", Icons.Type.MAIL);
        txtTelefono = Inputs.text("Número de contacto", Icons.Type.PHONE);
        txtPassword = Inputs.password("Contraseña de acceso");
        for (JTextField f : new JTextField[]{txtNombre, txtCorreo, txtTelefono, txtPassword}) {
            ValidationUI.attachAutoClear(f);
        }
        ModernButton btnAgregar = new ModernButton("Registrar brigadista", ModernButton.Variant.PRIMARY, Icons.Type.PLUS);
        btnAgregar.addActionListener(e -> agregarBrigadista());

        Card formCard = new Card(new BorderLayout());
        formCard.add(UI.sectionHeader("Nuevo brigadista", "Podrá iniciar sesión con este correo y contraseña."),
                BorderLayout.NORTH);
        formCard.add(new UI.Form()
                .field("Nombre", txtNombre)
                .field("Correo electrónico", txtCorreo)
                .field("Teléfono", txtTelefono)
                .field("Contraseña", txtPassword)
                .add(btnAgregar, 0)
                .build(), BorderLayout.CENTER);

        JPanel columnWrap = new UI.WidthTrackingPanel(new BorderLayout());
        columnWrap.add(formCard, BorderLayout.NORTH);
        JScrollPane columnScroll = UI.pageScroll(columnWrap);
        columnScroll.setPreferredSize(new Dimension(400, 0));

        JPanel center = UI.transparent(new BorderLayout(20, 0));
        center.add(tableCard, BorderLayout.CENTER);
        center.add(columnScroll, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);

        JPanel south = UI.transparent(new BorderLayout());
        south.setBorder(new EmptyBorder(16, 0, 0, 0));
        south.add(mensajes, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                listar();
            }
        });
        listar();
    }

    private void agregarBrigadista() {
        String nombre = validarTextoNoVacio(txtNombre, "nombre");
        if (nombre == null) {
            return;
        }
        String correo = validarTextoNoVacio(txtCorreo, "correo");
        if (correo == null) {
            return;
        }
        try {
            validador.validarEmailBasico(correo);
        } catch (ValidacionException ex) {
            ValidationUI.showFieldError(this, txtCorreo, ex.getMessage());
            return;
        }
        String telefono = validarTextoNoVacio(txtTelefono, "teléfono");
        if (telefono == null) {
            return;
        }
        try {
            validador.validarTelefonoBasico(telefono);
        } catch (ValidacionException ex) {
            ValidationUI.showFieldError(this, txtTelefono, ex.getMessage());
            return;
        }
        String password = new String(txtPassword.getPassword()).trim();
        if (password.length() < 4) {
            ValidationUI.showFieldError(this, txtPassword, "La contraseña debe tener al menos 4 caracteres.");
            return;
        }

        try {
            Brigadista nuevo = sistema.registrarBrigadista(nombre, correo, telefono, password);
            txtNombre.setText("");
            txtCorreo.setText("");
            txtTelefono.setText("");
            txtPassword.setText("");
            listar();
            mensajes.success("Brigadista registrado: " + nuevo.getNombre() + " (id " + nuevo.getId() + ").");
        } catch (ValidacionException ex) {
            ValidationUI.showFieldError(this, txtCorreo, ex.getMessage());
        }
    }

    private void cambiarDisponibilidad() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            mensajes.error("Selecciona un brigadista de la tabla.");
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        Brigadista brigadista = sistema.buscarBrigadistaPorId(id);
        if (brigadista == null) {
            mensajes.error("No se encontró el brigadista con id " + id + ".");
            return;
        }
        try {
            sistema.cambiarDisponibilidadBrigadista(id, !brigadista.isDisponible());
            listar();
            seleccionar(id);
            mensajes.success(brigadista.getNombre() + " ahora está "
                    + (brigadista.isDisponible() ? "disponible." : "no disponible."));
        } catch (ValidacionException ex) {
            mensajes.error(ex.getMessage());
        }
    }

    private void listar() {
        tableModel.setRowCount(0);
        List<Brigadista> brigadistas = sistema.getBrigadistas();
        int disponibles = 0;
        for (Brigadista b : brigadistas) {
            tableModel.addRow(new Object[]{b.getId(), b.getNombre(), b.getCorreo(), b.getTelefono(), b.isDisponible()});
            if (b.isDisponible()) {
                disponibles++;
            }
        }
        statTotal.setValue(String.valueOf(brigadistas.size()));
        statDisponibles.setValue(String.valueOf(disponibles));
        statOcupados.setValue(String.valueOf(brigadistas.size() - disponibles));
        btnDisponibilidad.setEnabled(false);
    }

    private void seleccionar(int id) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (((Integer) tableModel.getValueAt(i, 0)) == id) {
                tabla.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private String validarTextoNoVacio(JTextField field, String campo) {
        try {
            return validador.validarTextoNoVacio(field.getText(), campo);
        } catch (ValidacionException ex) {
            ValidationUI.showFieldError(this, field, ex.getMessage());
            return null;
        }
    }

    private static final class DisponibilidadRenderer implements TableCellRenderer {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        private final Badge badge = new Badge("", Theme.SUCCESS, Theme.SUCCESS_SOFT);

        DisponibilidadRenderer() {
            panel.add(badge);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            boolean disponible = Boolean.TRUE.equals(value);
            badge.setText(disponible ? "Disponible" : "No disponible");
            badge.setColors(disponible ? Theme.SUCCESS : Theme.WARNING,
                    disponible ? Theme.SUCCESS_SOFT : Theme.WARNING_SOFT);
            panel.setBackground(isSelected ? Theme.PRIMARY_SOFT : row % 2 == 0 ? Theme.SURFACE : Theme.SURFACE_ALT);
            return panel;
        }
    }
}
