package GUI.panel;

import GUI.NavigationController;
import GUI.ValidationUI;
import GUI.ui.Badge;
import GUI.ui.Card;
import GUI.ui.FieldBorder;
import GUI.ui.Icons;
import GUI.ui.Inputs;
import GUI.ui.MessageBar;
import GUI.ui.ModernButton;
import GUI.ui.StatCard;
import GUI.ui.Theme;
import GUI.ui.UI;
import Kernel.Asignacion;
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
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel de incidentes: listado, detalle, reporte (residente) y asignacion (coordinador).
 */
public class IncidentesPanel extends JPanel {

    private static final String KEY_BITACORA = "bitacora";
    private static final String[] NIVELES = {"Baja", "Media", "Alta", "Crítica"};
    private static final String[][] FILTROS = {
            {"Todos los estados", null},
            {"Pendientes", Incidente.ESTADO_PENDIENTE},
            {"Asignados", Incidente.ESTADO_ASIGNADO},
            {"En camino", Incidente.ESTADO_EN_CAMINO},
            {"En intervención", Incidente.ESTADO_EN_INTERVENCION},
            {"Finalizados", Incidente.ESTADO_FINALIZADO}
    };

    private final SistemaEmergencias sistema;
    private final NavigationController navigation;
    private final String rolUsuario;
    private final Validador validador;

    private final DefaultListModel<Incidente> incidentesModel;
    private final JList<Incidente> listaIncidentes;
    private final MessageBar mensajes = new MessageBar();
    private final JComboBox<String> cmbFiltro;

    // Indicadores
    private final StatCard statTotal = new StatCard("Total", "0", Icons.Type.ALERT, Theme.PRIMARY);
    private final StatCard statPendientes = new StatCard("Pendientes", "0", Icons.Type.CLOCK, Theme.WARNING);
    private final StatCard statCurso = new StatCard("En atención", "0", Icons.Type.SHIELD, Theme.VIOLET);
    private final StatCard statFinalizados = new StatCard("Finalizados", "0", Icons.Type.CHECK, Theme.SUCCESS);

    // Detalle
    private final CardLayout detalleLayout = new CardLayout();
    private final JPanel detalleCards = UI.transparent(detalleLayout);
    private final JLabel lblDetalleTitulo = UI.title("", 18);
    private final Badge badgeDetalle = Badge.estado(Incidente.ESTADO_PENDIENTE);
    private final JLabel lblSeveridad = valor();
    private final JLabel lblPrioridad = valor();
    private final JLabel lblUbicacion = valor();
    private final JLabel lblFecha = valor();
    private final JLabel lblDescripcion = valor();

    // Formulario de reporte (residente)
    private final JComboBox<String> cmbTipo;
    private final JComboBox<String> cmbSeveridad;
    private final JComboBox<String> cmbPrioridad;
    private final JTextField txtUbicacion;
    private final JTextArea txtDescripcion;
    private JScrollPane descripcionScroll;

    // Asignacion (coordinador)
    private final JComboBox<Brigadista> cmbBrigadista;

    public IncidentesPanel(SistemaEmergencias sistema, String rolUsuario, NavigationController navigation) {
        this.sistema = sistema;
        this.navigation = navigation;
        this.rolUsuario = (rolUsuario == null || rolUsuario.trim().isEmpty())
                ? Usuario.ROL_RESIDENTE
                : rolUsuario;
        this.validador = new Validador();

        UI.page(this);

        // ── Encabezado ───────────────────────────────────────────────────────
        cmbFiltro = new JComboBox<>();
        for (String[] f : FILTROS) {
            cmbFiltro.addItem(f[0]);
        }
        Inputs.style(cmbFiltro);
        cmbFiltro.setPreferredSize(new Dimension(200, Inputs.HEIGHT));
        cmbFiltro.addActionListener(e -> cargarLista());

        ModernButton btnActualizar = new ModernButton("Actualizar", ModernButton.Variant.SECONDARY, Icons.Type.REFRESH);
        btnActualizar.addActionListener(e -> {
            cargarLista();
            mensajes.info("Lista actualizada.");
        });

        String titulo = esResidente() ? "Mis incidentes" : "Incidentes";
        String subtitulo = esResidente()
                ? "Reporta emergencias y sigue el estado de tus reportes."
                : "Supervisa los incidentes reportados y asigna brigadistas.";
        JPanel header = esCoordinador()
                ? UI.pageHeader(titulo, subtitulo, cmbFiltro, btnActualizar)
                : UI.pageHeader(titulo, subtitulo, btnActualizar);

        JPanel stats = UI.transparent(new GridLayout(1, 4, 16, 0));
        stats.add(statTotal);
        stats.add(statPendientes);
        stats.add(statCurso);
        stats.add(statFinalizados);
        stats.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel north = UI.transparent(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(stats, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        // ── Lista ────────────────────────────────────────────────────────────
        incidentesModel = new DefaultListModel<>();
        listaIncidentes = new JList<>(incidentesModel);
        Inputs.styleList(listaIncidentes);
        listaIncidentes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaIncidentes.setCellRenderer(new IncidenteRenderer());
        listaIncidentes.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarDetalle();
            }
        });

        JPanel listaContenido = UI.transparent(new CardLayout());
        listaContenido.add(UI.scroll(listaIncidentes), "lista");
        listaContenido.add(UI.emptyState(Icons.Type.ALERT, "No hay incidentes",
                esResidente() ? "Cuando reportes una emergencia aparecerá aquí." : "No hay incidentes con este filtro."), "vacio");
        listaContenido.setName("listaContenido");

        Card listCard = new Card(new BorderLayout());
        listCard.padding(20, 10, 10, 10);
        JPanel listHeader = UI.sectionHeader("Listado", "Selecciona un incidente para ver su detalle.");
        listHeader.setBorder(new EmptyBorder(0, 12, 12, 12));
        listCard.add(listHeader, BorderLayout.NORTH);
        listCard.add(listaContenido, BorderLayout.CENTER);
        this.listaContenido = listaContenido;

        // ── Columna derecha ──────────────────────────────────────────────────
        cmbTipo = new JComboBox<>();
        for (String tipo : sistema.getTiposConGuia()) {
            cmbTipo.addItem(Theme.capitalizar(tipo));
        }
        cmbTipo.addItem("Otro");
        Inputs.style(cmbTipo);
        cmbSeveridad = Inputs.style(new JComboBox<>(NIVELES));
        cmbPrioridad = Inputs.style(new JComboBox<>(NIVELES));
        cmbSeveridad.setPreferredSize(new Dimension(120, Inputs.HEIGHT));
        cmbPrioridad.setPreferredSize(new Dimension(120, Inputs.HEIGHT));
        txtUbicacion = Inputs.text("Ej. Torre 3, apartamento 402", Icons.Type.MAP_PIN);
        txtDescripcion = new JTextArea();
        ValidationUI.attachAutoClear(txtUbicacion);

        cmbBrigadista = Inputs.style(new JComboBox<>());
        cmbBrigadista.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBorder(new EmptyBorder(8, 10, 8, 10));
                l.setText(value instanceof Brigadista
                        ? ((Brigadista) value).getNombre() + "  (#" + ((Brigadista) value).getId() + ")"
                        : "No hay brigadistas disponibles");
                l.setBackground(isSelected && index >= 0 ? Theme.PRIMARY_SOFT : Theme.SURFACE);
                l.setOpaque(index >= 0);
                return l;
            }
        });

        JPanel column = UI.transparent(null);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        if (esResidente()) {
            // Para el residente, reportar es la accion principal: va primero.
            column.add(crearReporteCard());
            column.add(Box.createVerticalStrut(16));
        }
        column.add(crearDetalleCard());
        if (esCoordinador()) {
            column.add(Box.createVerticalStrut(16));
            column.add(crearAsignacionCard());
        }
        for (Component c : column.getComponents()) {
            if (c instanceof JComponent) {
                ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }
        JPanel columnWrap = new UI.WidthTrackingPanel(new BorderLayout());
        columnWrap.add(column, BorderLayout.NORTH);
        JScrollPane columnScroll = UI.pageScroll(columnWrap);
        columnScroll.setPreferredSize(new Dimension(420, 0));

        JPanel center = UI.transparent(new BorderLayout(20, 0));
        center.add(listCard, BorderLayout.CENTER);
        center.add(columnScroll, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);

        mensajes.setBorder(new EmptyBorder(10, 14, 10, 14));
        JPanel south = UI.transparent(new BorderLayout());
        south.setBorder(new EmptyBorder(16, 0, 0, 0));
        south.add(mensajes, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        cargarLista();
    }

    private final JPanel listaContenido;

    // ── Tarjetas ─────────────────────────────────────────────────────────────

    private static JLabel valor() {
        JLabel l = UI.text("", 14, Theme.TEXT);
        return l;
    }

    private JPanel crearDetalleCard() {
        Card card = new Card(new BorderLayout());

        JPanel vacio = UI.emptyState(Icons.Type.INFO, "Sin selección", "Elige un incidente del listado.");
        vacio.setPreferredSize(new Dimension(0, 200));

        JPanel lleno = UI.transparent(new BorderLayout());
        JPanel top = UI.transparent(new BorderLayout(10, 0));
        top.add(lblDetalleTitulo, BorderLayout.CENTER);
        JPanel badgeWrap = UI.transparent(new java.awt.GridBagLayout());
        badgeWrap.add(badgeDetalle);
        top.add(badgeWrap, BorderLayout.EAST);
        top.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel grid = UI.transparent(new GridLayout(2, 2, 16, 14));
        grid.add(kv("Severidad", lblSeveridad));
        grid.add(kv("Prioridad", lblPrioridad));
        grid.add(kv("Ubicación", lblUbicacion));
        grid.add(kv("Fecha de reporte", lblFecha));

        JPanel desc = kv("Descripción", lblDescripcion);
        desc.setBorder(new EmptyBorder(14, 0, 18, 0));

        ModernButton btnVerBitacora = new ModernButton("Ver bitácora", ModernButton.Variant.PRIMARY, Icons.Type.BOOK);
        btnVerBitacora.addActionListener(e -> abrirBitacora());

        JPanel body = UI.transparent(new BorderLayout());
        body.add(grid, BorderLayout.NORTH);
        body.add(desc, BorderLayout.CENTER);
        body.add(btnVerBitacora, BorderLayout.SOUTH);

        lleno.add(top, BorderLayout.NORTH);
        lleno.add(body, BorderLayout.CENTER);

        detalleCards.add(vacio, "vacio");
        detalleCards.add(lleno, "detalle");

        card.add(UI.sectionHeader("Detalle del incidente", null), BorderLayout.NORTH);
        card.add(detalleCards, BorderLayout.CENTER);
        return card;
    }

    private JPanel kv(String label, JLabel value) {
        JPanel p = UI.transparent(new BorderLayout(0, 4));
        p.add(UI.caption(label), BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private JPanel crearReporteCard() {
        Card card = new Card(new BorderLayout());
        descripcionScroll = Inputs.area(txtDescripcion, 3);

        ModernButton btnReportar = new ModernButton("Reportar incidente", ModernButton.Variant.DANGER, Icons.Type.ALERT);
        btnReportar.addActionListener(e -> reportarIncidente());

        UI.Form form = new UI.Form()
                .field("Tipo de emergencia", cmbTipo)
                .row(UI.stacked("Severidad", cmbSeveridad), UI.stacked("Prioridad", cmbPrioridad))
                .field("Ubicación", txtUbicacion)
                .field("Descripción", descripcionScroll)
                .add(btnReportar, 0);

        card.add(UI.sectionHeader("Reportar un incidente", "Describe la emergencia con el mayor detalle posible."),
                BorderLayout.NORTH);
        card.add(form.build(), BorderLayout.CENTER);
        return card;
    }

    private JPanel crearAsignacionCard() {
        Card card = new Card(new BorderLayout());
        ModernButton btnAsignar = new ModernButton("Asignar brigadista", ModernButton.Variant.PRIMARY, Icons.Type.USERS);
        btnAsignar.addActionListener(e -> asignarBrigadista());
        UI.Form form = new UI.Form()
                .field("Brigadista disponible", cmbBrigadista)
                .add(btnAsignar, 0);
        card.add(UI.sectionHeader("Asignar brigadista", "Envía un brigadista al incidente seleccionado."),
                BorderLayout.NORTH);
        card.add(form.build(), BorderLayout.CENTER);
        return card;
    }

    // ── Datos ────────────────────────────────────────────────────────────────

    private void cargarLista() {
        Incidente seleccionado = listaIncidentes.getSelectedValue();
        int idSeleccionado = seleccionado == null ? -1 : seleccionado.getId();

        incidentesModel.clear();
        List<Incidente> todos = obtenerIncidentes(false);
        List<Incidente> lista = obtenerIncidentes(true);
        // Mas recientes primero.
        for (int i = lista.size() - 1; i >= 0; i--) {
            incidentesModel.addElement(lista.get(i));
        }
        actualizarIndicadores(todos);

        ((CardLayout) listaContenido.getLayout()).show(listaContenido, incidentesModel.isEmpty() ? "vacio" : "lista");

        int indice = 0;
        for (int i = 0; i < incidentesModel.size(); i++) {
            if (incidentesModel.get(i).getId() == idSeleccionado) {
                indice = i;
                break;
            }
        }
        if (!incidentesModel.isEmpty()) {
            listaIncidentes.setSelectedIndex(indice);
            listaIncidentes.ensureIndexIsVisible(indice);
        } else {
            actualizarDetalle();
        }
        cargarBrigadistasDisponibles();
    }

    private void actualizarIndicadores(List<Incidente> incidentes) {
        int pendientes = 0;
        int curso = 0;
        int finalizados = 0;
        for (Incidente incidente : incidentes) {
            String estado = incidente.getEstado();
            if (Incidente.ESTADO_PENDIENTE.equals(estado)) {
                pendientes++;
            } else if (Incidente.ESTADO_FINALIZADO.equals(estado)) {
                finalizados++;
            } else if (!Incidente.ESTADO_CANCELADO.equals(estado)) {
                curso++;
            }
        }
        statTotal.setValue(String.valueOf(incidentes.size()));
        statPendientes.setValue(String.valueOf(pendientes));
        statCurso.setValue(String.valueOf(curso));
        statFinalizados.setValue(String.valueOf(finalizados));
    }

    private List<Incidente> obtenerIncidentes(boolean aplicarFiltro) {
        List<Incidente> resultado = new ArrayList<>();
        if (esResidente()) {
            Residente residente = sistema.getResidenteActual();
            if (residente == null) {
                return resultado;
            }
            for (int i = 0; i < residente.getCantidadIncidentes(); i++) {
                Incidente incidente = residente.getIncidentes()[i];
                if (incidente != null) {
                    resultado.add(incidente);
                }
            }
            return resultado;
        }

        String estadoFiltro = null;
        if (aplicarFiltro && esCoordinador() && cmbFiltro.getSelectedIndex() >= 0) {
            estadoFiltro = FILTROS[cmbFiltro.getSelectedIndex()][1];
        }
        int total = sistema.getCantidadIncidentes();
        Incidente[] incidentes = sistema.getIncidentes();
        for (int i = 0; i < total; i++) {
            Incidente incidente = incidentes[i];
            if (incidente == null) {
                continue;
            }
            if (estadoFiltro != null && !estadoFiltro.equals(incidente.getEstado())) {
                continue;
            }
            resultado.add(incidente);
        }
        return resultado;
    }

    private void cargarBrigadistasDisponibles() {
        if (!esCoordinador()) {
            return;
        }
        Object previo = cmbBrigadista.getSelectedItem();
        cmbBrigadista.removeAllItems();
        for (Brigadista b : sistema.getBrigadistas()) {
            if (b.isDisponible()) {
                cmbBrigadista.addItem(b);
            }
        }
        if (previo != null) {
            cmbBrigadista.setSelectedItem(previo);
        }
    }

    private void actualizarDetalle() {
        Incidente incidente = listaIncidentes.getSelectedValue();
        if (incidente == null) {
            detalleLayout.show(detalleCards, "vacio");
            return;
        }
        lblDetalleTitulo.setText("#" + incidente.getId() + "  ·  " + Theme.capitalizar(incidente.getTipo()));
        badgeDetalle.setEstado(incidente.getEstado());
        lblSeveridad.setText(Theme.capitalizar(incidente.getSeveridad()));
        lblPrioridad.setText(Theme.capitalizar(incidente.getPrioridad()));
        lblPrioridad.setForeground(Theme.prioridadColor(incidente.getPrioridad()));
        lblUbicacion.setText(html(Theme.capitalizar(incidente.getUbicacion())));
        lblFecha.setText(incidente.getFechaCreacion());
        lblDescripcion.setText(html(incidente.getDescripcion()));
        detalleLayout.show(detalleCards, "detalle");
    }

    private static String html(String texto) {
        String t = texto == null ? "" : texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><div style='width:280px'>" + t.replace("\n", "<br>") + "</div></html>";
    }

    // ── Acciones ─────────────────────────────────────────────────────────────

    private void reportarIncidente() {
        String tipo = String.valueOf(cmbTipo.getSelectedItem()).toLowerCase();
        String severidad = String.valueOf(cmbSeveridad.getSelectedItem());
        String prioridad = String.valueOf(cmbPrioridad.getSelectedItem());
        String ubicacion = validarTextoNoVacio(txtUbicacion, "ubicación");
        if (ubicacion == null) {
            return;
        }
        String descripcion = txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            descripcionScroll.putClientProperty(FieldBorder.ERROR_PROPERTY, Boolean.TRUE);
            descripcionScroll.repaint();
            txtDescripcion.requestFocusInWindow();
            ValidationUI.showFieldError(this, null, "El campo descripción es obligatorio.");
            return;
        }

        try {
            Incidente incidente = sistema.reportarIncidente(tipo, severidad, prioridad, ubicacion, descripcion);
            limpiarFormulario();
            cargarLista();
            listaIncidentes.setSelectedIndex(0);
            mensajes.success("Incidente #" + incidente.getId() + " reportado. Un coordinador lo revisará pronto.");
        } catch (ValidacionException ex) {
            mensajes.error(ex.getMessage());
        }
    }

    private void asignarBrigadista() {
        Incidente incidente = listaIncidentes.getSelectedValue();
        if (incidente == null) {
            mensajes.error("Selecciona un incidente del listado.");
            return;
        }
        if (Incidente.ESTADO_FINALIZADO.equals(incidente.getEstado())) {
            mensajes.error("El incidente #" + incidente.getId() + " ya fue finalizado.");
            return;
        }
        Object item = cmbBrigadista.getSelectedItem();
        if (!(item instanceof Brigadista)) {
            mensajes.error("No hay brigadistas disponibles. Cambia la disponibilidad en el panel Brigadistas.");
            return;
        }
        Brigadista brigadista = (Brigadista) item;

        AsignacionFileStore store = new AsignacionFileStore();
        List<Asignacion> asignaciones = new ArrayList<>();
        try {
            Map<Integer, Brigadista> mapa = new HashMap<>();
            for (Brigadista b : sistema.getBrigadistas()) {
                mapa.put(b.getId(), b);
            }
            asignaciones.addAll(store.cargar(mapa));
        } catch (IOException e) {
            mensajes.error("No se pudieron cargar las asignaciones: " + e.getMessage());
            return;
        }

        if (existeAsignacion(asignaciones, incidente.getId(), brigadista.getId())) {
            mensajes.error(brigadista.getNombre() + " ya está asignado al incidente #" + incidente.getId() + ".");
            return;
        }

        asignaciones.add(new Asignacion(brigadista, incidente.getId()));
        try {
            store.guardar(asignaciones);
            if (Incidente.ESTADO_PENDIENTE.equals(incidente.getEstado())) {
                sistema.actualizarEstadoIncidente(incidente.getId(), Incidente.ESTADO_ASIGNADO);
            }
        } catch (IOException e) {
            mensajes.error("No se pudo guardar la asignación: " + e.getMessage());
            return;
        } catch (NoEncontradoException e) {
            mensajes.error(e.getMessage());
            return;
        }
        cargarLista();
        mensajes.success(brigadista.getNombre() + " fue asignado al incidente #" + incidente.getId() + ".");
    }

    private boolean existeAsignacion(List<Asignacion> asignaciones, int idIncidente, int idBrigadista) {
        for (Asignacion asignacion : asignaciones) {
            if (asignacion.getIdIncidente() == idIncidente
                    && asignacion.getBrigadista().getId() == idBrigadista) {
                return true;
            }
        }
        return false;
    }

    private void abrirBitacora() {
        Incidente incidente = listaIncidentes.getSelectedValue();
        if (incidente == null) {
            mensajes.error("Selecciona un incidente para ver su bitácora.");
            return;
        }
        if (navigation != null) {
            JPanel panel = navigation.getPanel(KEY_BITACORA);
            if (panel instanceof BitacoraPanel) {
                ((BitacoraPanel) panel).setIncidenteId(incidente.getId());
            }
            navigation.show(KEY_BITACORA);
        }
    }

    private void limpiarFormulario() {
        cmbTipo.setSelectedIndex(0);
        cmbSeveridad.setSelectedIndex(0);
        cmbPrioridad.setSelectedIndex(0);
        txtUbicacion.setText("");
        txtDescripcion.setText("");
    }

    private boolean esResidente() {
        return Usuario.ROL_RESIDENTE.equalsIgnoreCase(rolUsuario);
    }

    private boolean esCoordinador() {
        return Usuario.ROL_COORDINADOR.equalsIgnoreCase(rolUsuario);
    }

    public void refrescarLista() {
        cargarLista();
    }

    private String validarTextoNoVacio(JTextField field, String campo) {
        try {
            return validador.validarTextoNoVacio(field.getText(), campo);
        } catch (ValidacionException ex) {
            ValidationUI.showFieldError(this, field, ex.getMessage());
            return null;
        }
    }
}
