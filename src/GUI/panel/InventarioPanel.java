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
import Kernel.MovimientoInventario;
import Kernel.Suministro;
import Kernel.TipoMovimiento;
import Kernel.ValidacionException;
import Kernel.Validador;
import PersistenceLayer.InventarioFileStore;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Panel de inventario de suministros: tabla, alta/edicion y movimientos de stock.
 */
public class InventarioPanel extends JPanel {

    private static final int COL_ESTADO = 4;

    private final List<Suministro> suministros;
    private final Validador validador;
    private final InventarioFileStore store;

    private final DefaultTableModel tableModel;
    private final JTable tabla;
    private final MessageBar mensajes = new MessageBar();

    private final JTextField txtId;
    private final JTextField txtNombre;
    private final JTextField txtStock;
    private final JTextField txtStockMinimo;
    private final JTextField txtCantidadMovimiento;

    private final StatCard statItems = new StatCard("Suministros", "0", Icons.Type.BOX, Theme.PRIMARY);
    private final StatCard statUnidades = new StatCard("Unidades totales", "0", Icons.Type.CHART, Theme.VIOLET);
    private final StatCard statBajo = new StatCard("Stock bajo", "0", Icons.Type.ALERT, Theme.DANGER);

    public InventarioPanel() {
        this.suministros = new ArrayList<>();
        this.validador = new Validador();
        this.store = new InventarioFileStore();

        UI.page(this);

        ModernButton btnRecargar = new ModernButton("Recargar", ModernButton.Variant.SECONDARY, Icons.Type.REFRESH);
        btnRecargar.addActionListener(e -> {
            cargarInventario();
            mensajes.info("Inventario recargado desde el archivo.");
        });
        JPanel header = UI.pageHeader("Inventario", "Controla los suministros disponibles para atender emergencias.",
                btnRecargar);

        JPanel stats = UI.transparent(new GridLayout(1, 3, 16, 0));
        stats.add(statItems);
        stats.add(statUnidades);
        stats.add(statBajo);
        stats.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel north = UI.transparent(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(stats, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        // ── Tabla ────────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(new String[]{"Código", "Nombre", "Stock", "Mínimo", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(tableModel);
        UI.styleTable(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarDesdeTabla();
            }
        });
        tabla.getColumnModel().getColumn(COL_ESTADO).setCellRenderer(new EstadoStockRenderer());
        tabla.getColumnModel().getColumn(0).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(240);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(COL_ESTADO).setMinWidth(140);

        JPanel tableHeader = UI.sectionHeader("Suministros registrados", "Selecciona una fila para editarla o registrar movimientos.");
        Card tableCard = UI.tableCard(tableHeader, tabla);

        // ── Formularios ──────────────────────────────────────────────────────
        txtId = Inputs.text("Ej. VND-01");
        txtNombre = Inputs.text("Ej. Vendas elásticas");
        txtStock = Inputs.text("0");
        txtStockMinimo = Inputs.text("0");
        txtCantidadMovimiento = Inputs.text("Cantidad de unidades");
        for (JTextField f : new JTextField[]{txtId, txtNombre, txtStock, txtStockMinimo, txtCantidadMovimiento}) {
            ValidationUI.attachAutoClear(f);
        }

        ModernButton btnGuardar = new ModernButton("Guardar", ModernButton.Variant.PRIMARY, Icons.Type.CHECK);
        btnGuardar.addActionListener(e -> guardarSuministro());
        ModernButton btnNuevo = new ModernButton("Nuevo", ModernButton.Variant.SECONDARY, Icons.Type.PLUS);
        btnNuevo.addActionListener(e -> limpiarFormulario());

        Card formCard = new Card(new BorderLayout());
        formCard.add(UI.sectionHeader("Datos del suministro", "Si el código ya existe, se actualiza."), BorderLayout.NORTH);
        formCard.add(new UI.Form()
                .row(UI.stacked("Código", txtId), UI.stacked("Stock actual", txtStock))
                .field("Nombre", txtNombre)
                .field("Stock mínimo", txtStockMinimo)
                .add(UI.buttonRow(btnNuevo, btnGuardar), 0)
                .build(), BorderLayout.CENTER);

        ModernButton btnEntrada = new ModernButton("Entrada", ModernButton.Variant.SUCCESS, Icons.Type.PLUS);
        btnEntrada.addActionListener(e -> aplicarMovimiento(TipoMovimiento.ENTRADA));
        ModernButton btnSalida = new ModernButton("Salida", ModernButton.Variant.SOFT_DANGER, Icons.Type.ARROW_RIGHT);
        btnSalida.addActionListener(e -> aplicarMovimiento(TipoMovimiento.SALIDA));

        Card movCard = new Card(new BorderLayout());
        movCard.add(UI.sectionHeader("Movimiento de stock", "Aplica al suministro seleccionado."), BorderLayout.NORTH);
        movCard.add(new UI.Form()
                .field("Cantidad", txtCantidadMovimiento)
                .add(UI.buttonRow(btnEntrada, btnSalida), 0)
                .build(), BorderLayout.CENTER);

        JPanel column = UI.transparent(null);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(formCard);
        column.add(Box.createVerticalStrut(16));
        column.add(movCard);
        for (Component c : column.getComponents()) {
            if (c instanceof JComponent) {
                ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }
        JPanel columnWrap = new UI.WidthTrackingPanel(new BorderLayout());
        columnWrap.add(column, BorderLayout.NORTH);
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

        cargarInventario();
    }

    // ── Acciones ─────────────────────────────────────────────────────────────

    private void guardarSuministro() {
        String id = validarTextoNoVacio(txtId, "código");
        if (id == null) {
            return;
        }
        String nombre = validarTextoNoVacio(txtNombre, "nombre");
        if (nombre == null) {
            return;
        }
        Integer stock = validarEntero(txtStock, "stock actual");
        if (stock == null || !validarNoNegativo(txtStock, stock, "stock actual")) {
            return;
        }
        Integer stockMinimo = validarEntero(txtStockMinimo, "stock mínimo");
        if (stockMinimo == null || !validarNoNegativo(txtStockMinimo, stockMinimo, "stock mínimo")) {
            return;
        }

        Suministro existente = buscarSuministro(id);
        boolean nuevo = existente == null;
        if (nuevo) {
            existente = new Suministro(id, nombre, stock, stockMinimo);
            suministros.add(existente);
        } else {
            existente.setNombre(nombre);
            existente.setStock(stock);
            existente.setStockMinimo(stockMinimo);
        }
        if (guardarInventario()) {
            refrescarTabla();
            seleccionar(existente.getId());
            mensajes.success((nuevo ? "Suministro agregado: " : "Suministro actualizado: ") + nombre);
        }
    }

    private void aplicarMovimiento(String tipoMovimiento) {
        String id = txtId.getText().trim();
        Suministro suministro = id.isEmpty() ? null : buscarSuministro(id);
        if (suministro == null) {
            mensajes.error("Selecciona un suministro de la tabla antes de registrar el movimiento.");
            return;
        }
        Integer cantidad = validarEnteroPositivo(txtCantidadMovimiento, "cantidad");
        if (cantidad == null) {
            return;
        }
        if (TipoMovimiento.SALIDA.equals(tipoMovimiento) && cantidad > suministro.getStock()) {
            ValidationUI.showFieldError(this, txtCantidadMovimiento,
                    "No hay suficiente stock. Disponible: " + suministro.getStock() + " unidades.");
            return;
        }

        MovimientoInventario movimiento = new MovimientoInventario(tipoMovimiento, cantidad, suministro);
        movimiento.aplicar();
        if (!guardarInventario()) {
            return;
        }
        refrescarTabla();
        seleccionar(suministro.getId());
        txtCantidadMovimiento.setText("");
        String verbo = TipoMovimiento.ENTRADA.equals(tipoMovimiento) ? "Entrada" : "Salida";
        String texto = verbo + " de " + cantidad + " unidades en " + suministro.getNombre()
                + ". Stock actual: " + suministro.getStock() + ".";
        if (suministro.getStock() < suministro.getStockMinimo()) {
            mensajes.error(texto + " Atención: está por debajo del mínimo (" + suministro.getStockMinimo() + ").");
        } else {
            mensajes.success(texto);
        }
    }

    private void limpiarFormulario() {
        tabla.clearSelection();
        txtId.setText("");
        txtNombre.setText("");
        txtStock.setText("");
        txtStockMinimo.setText("");
        txtCantidadMovimiento.setText("");
        txtId.requestFocusInWindow();
    }

    // ── Datos ────────────────────────────────────────────────────────────────

    private void cargarDesdeTabla() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtId.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        txtNombre.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtStock.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        txtStockMinimo.setText(String.valueOf(tableModel.getValueAt(row, 3)));
    }

    private void refrescarTabla() {
        tableModel.setRowCount(0);
        int unidades = 0;
        int bajos = 0;
        for (Suministro suministro : suministros) {
            boolean bajo = suministro.getStock() < suministro.getStockMinimo();
            tableModel.addRow(new Object[]{
                    suministro.getId(),
                    suministro.getNombre(),
                    suministro.getStock(),
                    suministro.getStockMinimo(),
                    bajo
            });
            unidades += suministro.getStock();
            if (bajo) {
                bajos++;
            }
        }
        statItems.setValue(String.valueOf(suministros.size()));
        statUnidades.setValue(String.valueOf(unidades));
        statBajo.setValue(String.valueOf(bajos));
        statBajo.setHint(bajos == 0 ? "Todo en orden" : "Requiere reposición");
    }

    private void seleccionar(String id) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (String.valueOf(tableModel.getValueAt(i, 0)).equalsIgnoreCase(id)) {
                tabla.setRowSelectionInterval(i, i);
                tabla.scrollRectToVisible(tabla.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private Suministro buscarSuministro(String id) {
        for (Suministro suministro : suministros) {
            if (suministro.getId().equalsIgnoreCase(id)) {
                return suministro;
            }
        }
        return null;
    }

    private void cargarInventario() {
        try {
            suministros.clear();
            suministros.addAll(store.cargar());
            refrescarTabla();
        } catch (Exception ex) {
            mensajes.error("No se pudo cargar el inventario: " + ex.getMessage());
        }
    }

    private boolean guardarInventario() {
        try {
            store.guardar(suministros);
            return true;
        } catch (Exception ex) {
            mensajes.error("No se pudo guardar el inventario: " + ex.getMessage());
            return false;
        }
    }

    // ── Validaciones ─────────────────────────────────────────────────────────

    private boolean validarNoNegativo(JTextField field, int valor, String campo) {
        if (valor < 0) {
            ValidationUI.showFieldError(this, field, "El campo " + campo + " no puede ser negativo.");
            return false;
        }
        return true;
    }

    private String validarTextoNoVacio(JTextField field, String campo) {
        try {
            return validador.validarTextoNoVacio(field.getText(), campo);
        } catch (ValidacionException ex) {
            ValidationUI.showFieldError(this, field, ex.getMessage());
            return null;
        }
    }

    private Integer validarEntero(JTextField field, String campo) {
        try {
            return validador.convertirEntero(field.getText(), campo);
        } catch (ValidacionException ex) {
            ValidationUI.showFieldError(this, field, ex.getMessage());
            return null;
        }
    }

    private Integer validarEnteroPositivo(JTextField field, String campo) {
        try {
            int valor = validador.convertirEntero(field.getText(), campo);
            validador.validarEnteroPositivo(valor, campo);
            return valor;
        } catch (ValidacionException ex) {
            ValidationUI.showFieldError(this, field, ex.getMessage());
            return null;
        }
    }

    /** Muestra una insignia "Disponible" o "Stock bajo" en la columna de estado. */
    private static final class EstadoStockRenderer implements TableCellRenderer {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        private final Badge badge = new Badge("", Theme.SUCCESS, Theme.SUCCESS_SOFT);

        EstadoStockRenderer() {
            panel.add(badge);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            boolean bajo = Boolean.TRUE.equals(value);
            badge.setText(bajo ? "Stock bajo" : "Disponible");
            badge.setColors(bajo ? Theme.DANGER : Theme.SUCCESS, bajo ? Theme.DANGER_SOFT : Theme.SUCCESS_SOFT);
            panel.setBackground(isSelected ? Theme.PRIMARY_SOFT : row % 2 == 0 ? Theme.SURFACE : Theme.SURFACE_ALT);
            return panel;
        }
    }
}
