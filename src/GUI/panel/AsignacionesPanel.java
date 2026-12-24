package GUI.panel;

import GUI.NavigationController;
import GUI.ui.Badge;
import GUI.ui.Card;
import GUI.ui.Icons;
import GUI.ui.MessageBar;
import GUI.ui.ModernButton;
import GUI.ui.StatCard;
import GUI.ui.Theme;
import GUI.ui.UI;
import Kernel.Asignacion;
import Kernel.Brigadista;
import Kernel.Incidente;
import Kernel.NoEncontradoException;
import Kernel.SistemaEmergencias;
import Kernel.Usuario;
import PersistenceLayer.AsignacionFileStore;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel de asignaciones brigadista-incidente. El brigadista solo ve las suyas.
 */
public class AsignacionesPanel extends JPanel {

    private static final String KEY_BITACORA = "bitacora";
    private static final int COL_ESTADO = 4;
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SistemaEmergencias sistema;
    private final AsignacionFileStore store;
    private final NavigationController navigation;

    private final DefaultTableModel tableModel;
    private final JTable tabla;
    private final CardLayout contenidoLayout = new CardLayout();
    private final JPanel contenido = UI.transparent(contenidoLayout);
    private final MessageBar mensajes = new MessageBar();
    private final ModernButton btnAbrir;

    private final StatCard statTotal = new StatCard("Asignaciones", "0", Icons.Type.CLIPBOARD, Theme.PRIMARY);
    private final StatCard statActivas = new StatCard("En curso", "0", Icons.Type.SHIELD, Theme.VIOLET);
    private final StatCard statCerradas = new StatCard("Finalizadas", "0", Icons.Type.CHECK, Theme.SUCCESS);

    public AsignacionesPanel(SistemaEmergencias sistema, AsignacionFileStore store, NavigationController navigation) {
        this.sistema = sistema;
        this.store = store;
        this.navigation = navigation;

        UI.page(this);

        ModernButton btnActualizar = new ModernButton("Actualizar", ModernButton.Variant.SECONDARY, Icons.Type.REFRESH);
        btnActualizar.addActionListener(e -> {
            cargarAsignaciones();
            mensajes.info("Asignaciones actualizadas.");
        });
        btnAbrir = new ModernButton("Abrir bitácora", ModernButton.Variant.PRIMARY, Icons.Type.BOOK);
        btnAbrir.addActionListener(e -> abrirBitacora());
        btnAbrir.setEnabled(false);

        boolean brigadista = esBrigadista();
        JPanel header = UI.pageHeader(brigadista ? "Mis asignaciones" : "Asignaciones",
                brigadista ? "Incidentes que te fueron asignados. Abre la bitácora para registrar tu avance."
                        : "Relación de brigadistas asignados a cada incidente.",
                btnActualizar, btnAbrir);

        JPanel stats = UI.transparent(new GridLayout(1, 3, 16, 0));
        stats.add(statTotal);
        stats.add(statActivas);
        stats.add(statCerradas);
        stats.setBorder(new EmptyBorder(0, 0, 20, 0));
        JPanel north = UI.transparent(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(stats, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Incidente", "Tipo", "Ubicación", "Brigadista", "Estado", "Asignado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(tableModel);
        UI.styleTable(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> btnAbrir.setEnabled(tabla.getSelectedRow() >= 0));
        tabla.getColumnModel().getColumn(COL_ESTADO).setCellRenderer(new EstadoRenderer());
        tabla.getColumnModel().getColumn(0).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(COL_ESTADO).setMinWidth(160);
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    abrirBitacora();
                }
            }
        });

        Card tableCard = UI.tableCard(UI.sectionHeader("Listado", "Doble clic en una fila para abrir su bitácora."), tabla);
        contenido.add(tableCard, "tabla");
        Card vacio = new Card(new BorderLayout());
        vacio.add(UI.emptyState(Icons.Type.CLIPBOARD, "No hay asignaciones",
                brigadista ? "Cuando un coordinador te asigne un incidente aparecerá aquí."
                        : "Asigna brigadistas desde el panel de Incidentes."));
        contenido.add(vacio, "vacio");
        add(contenido, BorderLayout.CENTER);

        JPanel south = UI.transparent(new BorderLayout());
        south.setBorder(new EmptyBorder(16, 0, 0, 0));
        south.add(mensajes, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                cargarAsignaciones();
            }
        });
        cargarAsignaciones();
    }

    private void cargarAsignaciones() {
        tableModel.setRowCount(0);
        List<Asignacion> asignaciones = new ArrayList<>();
        try {
            Map<Integer, Brigadista> mapa = new HashMap<>();
            for (Brigadista item : sistema.getBrigadistas()) {
                mapa.put(item.getId(), item);
            }
            asignaciones.addAll(store.cargar(mapa));
        } catch (IOException e) {
            mensajes.error("No se pudieron cargar las asignaciones: " + e.getMessage());
            return;
        }

        Usuario usuario = sistema.getUsuarioActual();
        boolean soloPropias = usuario != null && Usuario.ROL_BRIGADISTA.equalsIgnoreCase(usuario.getRol());
        int activas = 0;
        int cerradas = 0;
        for (int i = asignaciones.size() - 1; i >= 0; i--) {
            Asignacion asignacion = asignaciones.get(i);
            if (soloPropias && asignacion.getBrigadista().getId() != usuario.getId()) {
                continue;
            }
            Incidente incidente = buscarIncidente(asignacion.getIdIncidente());
            String estado = incidente == null ? "" : incidente.getEstado();
            if (Incidente.ESTADO_FINALIZADO.equals(estado)) {
                cerradas++;
            } else {
                activas++;
            }
            tableModel.addRow(new Object[]{
                    "#" + asignacion.getIdIncidente(),
                    incidente == null ? "—" : Theme.capitalizar(incidente.getTipo()),
                    incidente == null ? "—" : Theme.capitalizar(incidente.getUbicacion()),
                    asignacion.getBrigadista().getNombre(),
                    estado,
                    asignacion.getFecha() == null ? "" : asignacion.getFecha().format(FECHA)
            });
        }
        statTotal.setValue(String.valueOf(activas + cerradas));
        statActivas.setValue(String.valueOf(activas));
        statCerradas.setValue(String.valueOf(cerradas));
        contenidoLayout.show(contenido, tableModel.getRowCount() == 0 ? "vacio" : "tabla");
        if (tableModel.getRowCount() > 0) {
            tabla.setRowSelectionInterval(0, 0);
        } else {
            btnAbrir.setEnabled(false);
        }
    }

    private Incidente buscarIncidente(int id) {
        try {
            return sistema.obtenerIncidentePorId(id);
        } catch (NoEncontradoException e) {
            return null;
        }
    }

    private void abrirBitacora() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            mensajes.error("Selecciona una asignación.");
            return;
        }
        int idIncidente = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)).substring(1));
        if (navigation != null) {
            JPanel panel = navigation.getPanel(KEY_BITACORA);
            if (panel instanceof BitacoraPanel) {
                ((BitacoraPanel) panel).setIncidenteId(idIncidente);
            }
            navigation.show(KEY_BITACORA);
        }
    }

    private boolean esBrigadista() {
        Usuario usuario = sistema.getUsuarioActual();
        return usuario != null && Usuario.ROL_BRIGADISTA.equalsIgnoreCase(usuario.getRol());
    }

    private static final class EstadoRenderer implements TableCellRenderer {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        private final Badge badge = Badge.estado(Incidente.ESTADO_PENDIENTE);

        EstadoRenderer() {
            panel.add(badge);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            badge.setEstado(value == null ? "" : value.toString());
            panel.setBackground(isSelected ? Theme.PRIMARY_SOFT : row % 2 == 0 ? Theme.SURFACE : Theme.SURFACE_ALT);
            return panel;
        }
    }
}
