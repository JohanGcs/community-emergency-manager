package GUI.panel;

import GUI.NavigationController;
import GUI.ValidationUI;
import GUI.ui.Badge;
import GUI.ui.Card;
import GUI.ui.EstadoStepper;
import GUI.ui.FieldBorder;
import GUI.ui.Icons;
import GUI.ui.Inputs;
import GUI.ui.MessageBar;
import GUI.ui.ModernButton;
import GUI.ui.Theme;
import GUI.ui.UI;
import Kernel.Asignacion;
import Kernel.Bitacora;
import Kernel.Brigadista;
import Kernel.Incidente;
import Kernel.NoEncontradoException;
import Kernel.Residente;
import Kernel.SistemaEmergencias;
import Kernel.Usuario;
import Kernel.ValidacionException;
import Kernel.Validador;
import PersistenceLayer.AsignacionFileStore;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Panel de bitacora: estado del incidente, linea de tiempo y registro de acciones.
 */
public class BitacoraPanel extends JPanel {

    private static final String KEY_INCIDENTES = "incidentes";

    private final SistemaEmergencias sistema;
    private final NavigationController navigation;
    private final String rolUsuario;
    private final Validador validador;

    private final JComboBox<Incidente> cmbIncidente;
    private boolean cargandoCombo;

    private final JLabel lblImagenEstado = new JLabel();
    private final JLabel lblTitulo = UI.title("Selecciona un incidente", 22);
    private final JLabel lblInfo = UI.muted("Elige un incidente en el selector superior para ver su bitácora.");
    private final Badge badgeEstado = Badge.estado(Incidente.ESTADO_PENDIENTE);
    private final EstadoStepper stepper = new EstadoStepper();

    private final DefaultListModel<Bitacora> bitacorasModel = new DefaultListModel<>();
    private final JList<Bitacora> listaBitacoras = new JList<>(bitacorasModel);
    private final CardLayout timelineLayout = new CardLayout();
    private final JPanel timelineCards = UI.transparent(timelineLayout);
    private final MessageBar mensajes = new MessageBar();

    private final JTextField txtAccion;
    private final JTextArea txtDetalle;
    private JScrollPane detalleScroll;
    private final List<ModernButton> botonesEstado = new ArrayList<>();
    private int incidenteSeleccionado;

    public BitacoraPanel(SistemaEmergencias sistema, String rolUsuario, NavigationController navigation) {
        this.sistema = sistema;
        this.navigation = navigation;
        this.rolUsuario = (rolUsuario == null || rolUsuario.trim().isEmpty())
                ? Usuario.ROL_RESIDENTE
                : rolUsuario;
        this.validador = new Validador();
        this.incidenteSeleccionado = -1;

        UI.page(this);

        // ── Encabezado con selector ──────────────────────────────────────────
        cmbIncidente = Inputs.style(new JComboBox<>());
        cmbIncidente.setPreferredSize(new Dimension(320, Inputs.HEIGHT));
        cmbIncidente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBorder(new EmptyBorder(8, 10, 8, 10));
                if (value instanceof Incidente) {
                    Incidente inc = (Incidente) value;
                    l.setText("#" + inc.getId() + "  ·  " + Theme.capitalizar(inc.getTipo()) + "  ·  "
                            + Theme.estadoTexto(inc.getEstado()));
                } else {
                    l.setText("Sin incidentes disponibles");
                }
                l.setOpaque(index >= 0);
                l.setBackground(isSelected && index >= 0 ? Theme.PRIMARY_SOFT : Theme.SURFACE);
                l.setForeground(Theme.TEXT);
                return l;
            }
        });
        cmbIncidente.addActionListener(e -> {
            if (cargandoCombo) {
                return;
            }
            Object item = cmbIncidente.getSelectedItem();
            if (item instanceof Incidente) {
                incidenteSeleccionado = ((Incidente) item).getId();
                cargarIncidente();
            }
        });

        String subtitulo = esResidente()
                ? "Consulta el avance de la atención de tus incidentes."
                : "Registra las acciones realizadas y el avance de cada incidente.";
        add(UI.pageHeader("Bitácora", subtitulo, cmbIncidente), BorderLayout.NORTH);

        // ── Tarjeta de estado ────────────────────────────────────────────────
        Card estadoCard = new Card(new BorderLayout(22, 0));
        estadoCard.padding(22, 24, 20, 24);
        lblImagenEstado.setPreferredSize(new Dimension(84, 84));
        lblImagenEstado.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel textos = UI.transparent(null);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JPanel tituloRow = UI.transparent(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        tituloRow.add(lblTitulo);
        tituloRow.add(Box.createHorizontalStrut(14));
        tituloRow.add(badgeEstado);
        tituloRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblInfo.setFont(Theme.regular(14));
        stepper.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(tituloRow);
        textos.add(Box.createVerticalStrut(6));
        textos.add(lblInfo);
        textos.add(Box.createVerticalStrut(16));
        textos.add(stepper);
        JPanel imgWrap = UI.transparent(new GridBagLayout());
        imgWrap.add(lblImagenEstado);
        estadoCard.add(imgWrap, BorderLayout.WEST);
        estadoCard.add(textos, BorderLayout.CENTER);
        badgeEstado.setVisible(false);

        // ── Linea de tiempo ──────────────────────────────────────────────────
        Inputs.styleList(listaBitacoras);
        listaBitacoras.setCellRenderer(new TimelineRenderer());
        listaBitacoras.setSelectionModel(new javax.swing.DefaultListSelectionModel() {
            @Override
            public void setSelectionInterval(int a, int b) {
                // Lista de solo lectura.
            }
        });
        listaBitacoras.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                // Recalcula la altura de las filas con texto ajustado al ancho.
                listaBitacoras.setFixedCellHeight(10);
                listaBitacoras.setFixedCellHeight(-1);
            }
        });
        timelineCards.add(UI.scroll(listaBitacoras), "lista");
        timelineCards.add(UI.emptyState(Icons.Type.BOOK, "Sin entradas todavía",
                "Las acciones registradas aparecerán aquí en orden."), "vacio");
        timelineLayout.show(timelineCards, "vacio");

        Card timelineCard = new Card(new BorderLayout());
        timelineCard.padding(20, 12, 10, 12);
        JPanel tlHeader = UI.sectionHeader("Línea de tiempo", "Historial de acciones registradas en el incidente.");
        tlHeader.setBorder(new EmptyBorder(0, 10, 12, 10));
        timelineCard.add(tlHeader, BorderLayout.NORTH);
        timelineCard.add(timelineCards, BorderLayout.CENTER);

        // ── Columna de acciones ──────────────────────────────────────────────
        txtAccion = Inputs.text("Ej. Llegada al lugar", Icons.Type.CLIPBOARD);
        txtDetalle = new JTextArea();
        ValidationUI.attachAutoClear(txtAccion);

        JPanel column = UI.transparent(null);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        if (!esResidente()) {
            column.add(crearEntradaCard());
        }
        if (esBrigadista() || esCoordinador()) {
            column.add(Box.createVerticalStrut(16));
            column.add(crearEstadoCard());
        }
        for (Component c : column.getComponents()) {
            if (c instanceof JComponent) {
                ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }

        JPanel center = UI.transparent(new BorderLayout(20, 0));
        center.add(timelineCard, BorderLayout.CENTER);
        if (column.getComponentCount() > 0) {
            JPanel columnWrap = new UI.WidthTrackingPanel(new BorderLayout());
            columnWrap.add(column, BorderLayout.NORTH);
            JScrollPane sp = UI.pageScroll(columnWrap);
            sp.setPreferredSize(new Dimension(400, 0));
            center.add(sp, BorderLayout.EAST);
        }

        JPanel body = UI.transparent(new BorderLayout(0, 20));
        body.add(estadoCard, BorderLayout.NORTH);
        body.add(center, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        JPanel south = UI.transparent(new BorderLayout());
        south.setBorder(new EmptyBorder(16, 0, 0, 0));
        south.add(mensajes, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        habilitarAcciones(false);
        mostrarImagenEstado(null);

        // Refresca el selector cada vez que el panel se muestra.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                recargarSelector();
            }
        });
        recargarSelector();
    }

    private JPanel crearEntradaCard() {
        Card card = new Card(new BorderLayout());
        detalleScroll = Inputs.area(txtDetalle, 4);
        ModernButton btnAgregar = new ModernButton("Agregar entrada", ModernButton.Variant.PRIMARY, Icons.Type.PLUS);
        btnAgregar.addActionListener(e -> registrarBitacora());
        botonesEstado.add(btnAgregar);
        UI.Form form = new UI.Form()
                .field("Acción", txtAccion)
                .field("Detalle", detalleScroll)
                .add(btnAgregar, 0);
        card.add(UI.sectionHeader("Nueva entrada", "Documenta lo que se hizo en el incidente."), BorderLayout.NORTH);
        card.add(form.build(), BorderLayout.CENTER);
        return card;
    }

    private JPanel crearEstadoCard() {
        Card card = new Card(new BorderLayout());
        JPanel botones = UI.transparent(new GridLayout(0, 1, 0, 10));
        botones.add(botonEstado("En camino", Incidente.ESTADO_EN_CAMINO, ModernButton.Variant.SECONDARY, Icons.Type.ARROW_RIGHT));
        botones.add(botonEstado("En intervención", Incidente.ESTADO_EN_INTERVENCION, ModernButton.Variant.SECONDARY, Icons.Type.SHIELD));
        botones.add(botonEstado("Marcar como finalizado", Incidente.ESTADO_FINALIZADO, ModernButton.Variant.SUCCESS, Icons.Type.CHECK));
        card.add(UI.sectionHeader("Actualizar estado", "Informa el avance de la atención."), BorderLayout.NORTH);
        card.add(botones, BorderLayout.CENTER);
        return card;
    }

    private ModernButton botonEstado(String texto, String estado, ModernButton.Variant variant, Icons.Type icon) {
        ModernButton b = new ModernButton(texto, variant, icon);
        b.addActionListener(e -> cambiarEstado(estado));
        botonesEstado.add(b);
        return b;
    }

    private void habilitarAcciones(boolean habilitar) {
        for (ModernButton b : botonesEstado) {
            b.setEnabled(habilitar);
        }
    }

    // ── Datos ────────────────────────────────────────────────────────────────

    public void setIncidenteId(int idIncidente) {
        this.incidenteSeleccionado = idIncidente;
        recargarSelector();
    }

    /** Llena el selector con los incidentes que el usuario puede ver. */
    private void recargarSelector() {
        cargandoCombo = true;
        try {
            cmbIncidente.removeAllItems();
            Incidente aSeleccionar = null;
            for (Incidente incidente : incidentesVisibles()) {
                cmbIncidente.addItem(incidente);
                if (incidente.getId() == incidenteSeleccionado) {
                    aSeleccionar = incidente;
                }
            }
            if (aSeleccionar == null && cmbIncidente.getItemCount() > 0) {
                aSeleccionar = cmbIncidente.getItemAt(0);
            }
            cmbIncidente.setSelectedItem(aSeleccionar);
            incidenteSeleccionado = aSeleccionar == null ? -1 : aSeleccionar.getId();
        } finally {
            cargandoCombo = false;
        }
        cargarIncidente();
    }

    private List<Incidente> incidentesVisibles() {
        List<Incidente> resultado = new ArrayList<>();
        if (esResidente()) {
            Residente residente = sistema.getResidenteActual();
            if (residente != null) {
                for (int i = residente.getCantidadIncidentes() - 1; i >= 0; i--) {
                    if (residente.getIncidentes()[i] != null) {
                        resultado.add(residente.getIncidentes()[i]);
                    }
                }
            }
            return resultado;
        }
        Set<Integer> asignados = esBrigadista() ? idsAsignadosAlBrigadista() : null;
        Incidente[] incidentes = sistema.getIncidentes();
        for (int i = sistema.getCantidadIncidentes() - 1; i >= 0; i--) {
            Incidente incidente = incidentes[i];
            if (incidente == null) {
                continue;
            }
            if (asignados != null && !asignados.contains(incidente.getId())) {
                continue;
            }
            resultado.add(incidente);
        }
        return resultado;
    }

    private Set<Integer> idsAsignadosAlBrigadista() {
        Set<Integer> ids = new HashSet<>();
        Usuario usuario = sistema.getUsuarioActual();
        if (usuario == null) {
            return ids;
        }
        try {
            Map<Integer, Brigadista> mapa = new HashMap<>();
            for (Brigadista b : sistema.getBrigadistas()) {
                mapa.put(b.getId(), b);
            }
            for (Asignacion a : new AsignacionFileStore().cargar(mapa)) {
                if (a.getBrigadista().getId() == usuario.getId()) {
                    ids.add(a.getIdIncidente());
                }
            }
        } catch (IOException e) {
            mensajes.error("No se pudieron cargar las asignaciones: " + e.getMessage());
        }
        return ids;
    }

    private void cargarIncidente() {
        if (incidenteSeleccionado <= 0) {
            mostrarVacio();
            return;
        }
        try {
            Incidente incidente = sistema.obtenerIncidentePorId(incidenteSeleccionado);
            actualizarDetalle(incidente);
            cargarBitacoras(incidente);
            habilitarAcciones(true);
        } catch (NoEncontradoException ex) {
            mostrarVacio();
            mensajes.error(ex.getMessage());
        }
    }

    private void mostrarVacio() {
        lblTitulo.setText("Selecciona un incidente");
        lblInfo.setText(esBrigadista()
                ? "Aún no tienes incidentes asignados."
                : "No hay incidentes para mostrar.");
        badgeEstado.setVisible(false);
        stepper.setEstado(null);
        mostrarImagenEstado(null);
        bitacorasModel.clear();
        timelineLayout.show(timelineCards, "vacio");
        habilitarAcciones(false);
    }

    private void actualizarDetalle(Incidente incidente) {
        String estado = incidente.getEstado();
        lblTitulo.setText("#" + incidente.getId() + "  ·  " + Theme.capitalizar(incidente.getTipo()));
        lblInfo.setText("Prioridad " + safe(incidente.getPrioridad()).toLowerCase() + "   •   "
                + Theme.capitalizar(incidente.getUbicacion()) + "   •   Reportado el " + incidente.getFechaCreacion());
        badgeEstado.setEstado(estado);
        badgeEstado.setVisible(true);
        stepper.setEstado(estado);
        mostrarImagenEstado(estado);
    }

    private void mostrarImagenEstado(String estado) {
        String path;
        if (Incidente.ESTADO_EN_CAMINO.equals(estado)) {
            path = "/Images/EstadoIncidente-EnCamino.jpg";
        } else if (Incidente.ESTADO_EN_INTERVENCION.equals(estado)) {
            path = "/Images/EstadoIncidente-EnIntervencion.jpg";
        } else if (Incidente.ESTADO_FINALIZADO.equals(estado)) {
            path = "/Images/EstadoIncidente-Finalizado.jpg";
        } else if (estado != null) {
            path = "/Images/EstadoIncidente-Pendiente.jpg";
        } else {
            lblImagenEstado.setIcon(Icons.of(Icons.Type.BOOK, 44, Theme.BORDER_STRONG));
            return;
        }
        lblImagenEstado.setIcon(UI.scaledIcon(path, 80));
    }

    private void cargarBitacoras(Incidente incidente) {
        bitacorasModel.clear();
        Bitacora[] bitacoras = incidente.getBitacoras();
        // Las entradas mas recientes primero.
        for (int i = incidente.getCantidadBitacoras() - 1; i >= 0; i--) {
            if (bitacoras[i] != null) {
                bitacorasModel.addElement(bitacoras[i]);
            }
        }
        timelineLayout.show(timelineCards, bitacorasModel.isEmpty() ? "vacio" : "lista");
    }

    // ── Acciones ─────────────────────────────────────────────────────────────

    private void registrarBitacora() {
        if (incidenteSeleccionado <= 0) {
            mensajes.error("Selecciona un incidente primero.");
            return;
        }
        String accion = validarTextoNoVacio(txtAccion, "acción");
        if (accion == null) {
            return;
        }
        String detalle = txtDetalle.getText().trim();
        if (detalle.isEmpty()) {
            detalleScroll.putClientProperty(FieldBorder.ERROR_PROPERTY, Boolean.TRUE);
            detalleScroll.repaint();
            txtDetalle.requestFocusInWindow();
            ValidationUI.showFieldError(this, null, "El campo detalle es obligatorio.");
            return;
        }

        try {
            sistema.registrarBitacora(incidenteSeleccionado, accion, detalle);
            txtAccion.setText("");
            txtDetalle.setText("");
            cargarIncidente();
            refrescarListas();
            mensajes.success("Entrada agregada a la bitácora del incidente #" + incidenteSeleccionado + ".");
        } catch (NoEncontradoException ex) {
            mensajes.error(ex.getMessage());
        }
    }

    private void cambiarEstado(String nuevoEstado) {
        if (incidenteSeleccionado <= 0) {
            mensajes.error("Selecciona un incidente primero.");
            return;
        }
        try {
            Incidente incidente = sistema.obtenerIncidentePorId(incidenteSeleccionado);
            if (nuevoEstado.equals(incidente.getEstado())) {
                mensajes.info("El incidente ya está en estado " + Theme.estadoTexto(nuevoEstado).toLowerCase() + ".");
                return;
            }
            sistema.actualizarEstadoIncidente(incidenteSeleccionado, nuevoEstado);
            // Deja constancia del cambio en la bitacora.
            sistema.registrarBitacora(incidenteSeleccionado, "Cambio de estado",
                    "El incidente pasó a " + Theme.estadoTexto(nuevoEstado).toLowerCase() + ".");
            recargarSelector();
            refrescarListas();
            mensajes.success("Estado actualizado a " + Theme.estadoTexto(nuevoEstado).toLowerCase() + ".");
        } catch (NoEncontradoException ex) {
            mensajes.error(ex.getMessage());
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

    private void refrescarListas() {
        if (navigation == null) {
            return;
        }
        JPanel panel = navigation.getPanel(KEY_INCIDENTES);
        if (panel instanceof IncidentesPanel) {
            ((IncidentesPanel) panel).refrescarLista();
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    private boolean esBrigadista() {
        return Usuario.ROL_BRIGADISTA.equalsIgnoreCase(rolUsuario);
    }

    private boolean esCoordinador() {
        return Usuario.ROL_COORDINADOR.equalsIgnoreCase(rolUsuario);
    }

    private boolean esResidente() {
        return Usuario.ROL_RESIDENTE.equalsIgnoreCase(rolUsuario);
    }

    /** Renderizador de la linea de tiempo: punto, linea vertical, accion, detalle y fecha. */
    private static final class TimelineRenderer extends JPanel implements ListCellRenderer<Bitacora> {
        private final JLabel accion = UI.title("", 14.5f);
        private final JLabel fecha = UI.text("", 12.5f, Theme.TEXT_MUTED);
        private final JLabel detalle = UI.text("", 13.5f, Theme.TEXT_SECONDARY);
        private boolean first;
        private boolean last;
        private int width = 400;

        TimelineRenderer() {
            super(new BorderLayout(0, 4));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 46, 14, 16));
            JPanel top = UI.transparent(new BorderLayout(12, 0));
            top.add(accion, BorderLayout.CENTER);
            top.add(fecha, BorderLayout.EAST);
            add(top, BorderLayout.NORTH);
            add(detalle, BorderLayout.CENTER);
            fecha.setIcon(Icons.of(Icons.Type.CLOCK, 13, Theme.TEXT_MUTED));
            fecha.setIconTextGap(6);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Bitacora> list, Bitacora value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            first = index == 0;
            last = index == list.getModel().getSize() - 1;
            width = Math.max(200, list.getWidth() - 120);
            accion.setText(value == null ? "" : value.getAccion());
            fecha.setText(value == null ? "" : value.getFecha());
            String texto = value == null ? "" : value.getDetalle()
                    .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
            detalle.setText("<html><div style='width:" + width + "px'>" + texto + "</div></html>");
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double cx = 22;
            double cy = 21;
            g2.setColor(Theme.BORDER);
            g2.setStroke(new java.awt.BasicStroke(2f));
            if (!first) {
                g2.draw(new Line2D.Double(cx, 0, cx, cy));
            }
            if (!last) {
                g2.draw(new Line2D.Double(cx, cy, cx, getHeight()));
            }
            g2.setColor(first ? Theme.PRIMARY : Theme.BORDER_STRONG);
            g2.fill(new Ellipse2D.Double(cx - 7, cy - 7, 14, 14));
            g2.setColor(Theme.SURFACE);
            g2.fill(new Ellipse2D.Double(cx - 3, cy - 3, 6, 6));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
