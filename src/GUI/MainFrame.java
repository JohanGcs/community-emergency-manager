package GUI;

import GUI.panel.AsignacionesPanel;
import GUI.panel.BitacoraPanel;
import GUI.panel.BrigadistasPanel;
import GUI.panel.GuiasPanel;
import GUI.panel.IncidentesPanel;
import GUI.panel.InventarioPanel;
import GUI.panel.ReportesPanel;
import GUI.ui.Badge;
import GUI.ui.Icons;
import GUI.ui.ModernButton;
import GUI.ui.SidebarButton;
import GUI.ui.Theme;
import GUI.ui.UI;
import Kernel.SistemaEmergencias;
import Kernel.Usuario;
import PersistenceLayer.AsignacionFileStore;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Ventana principal: barra lateral de navegacion, barra superior y paneles de contenido.
 */
public class MainFrame extends JFrame {

    private static final String PANEL_INCIDENTES = "incidentes";
    private static final String PANEL_BITACORA = "bitacora";
    private static final String PANEL_GUIAS = "guias";
    private static final String PANEL_INVENTARIO = "inventario";
    private static final String PANEL_BRIGADISTAS = "brigadistas";
    private static final String PANEL_ASIGNACIONES = "asignaciones";
    private static final String PANEL_REPORTES = "reportes";

    private static final Map<String, String> TITULOS = new LinkedHashMap<>();

    static {
        TITULOS.put(PANEL_INCIDENTES, "Incidentes");
        TITULOS.put(PANEL_BITACORA, "Bitácora");
        TITULOS.put(PANEL_GUIAS, "Guías de primeros auxilios");
        TITULOS.put(PANEL_INVENTARIO, "Inventario");
        TITULOS.put(PANEL_BRIGADISTAS, "Brigadistas");
        TITULOS.put(PANEL_ASIGNACIONES, "Asignaciones");
        TITULOS.put(PANEL_REPORTES, "Reportes");
    }

    private final NavigationController navigation;
    private final String rolUsuario;
    private final SistemaEmergencias sistema;
    private final Map<String, SidebarButton> navButtons = new LinkedHashMap<>();
    private JLabel lblSeccion;

    public MainFrame(SistemaEmergencias sistema, String rolUsuario) {
        this.sistema = sistema;
        this.rolUsuario = (rolUsuario == null || rolUsuario.trim().isEmpty())
                ? Usuario.ROL_RESIDENTE
                : rolUsuario;
        setTitle("Gestor Comunitario de Emergencias · " + Theme.capitalizar(this.rolUsuario.toLowerCase()));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 760));
        setIconImage(UI.loadImage("/Images/BRIGADE_LOGO.jpg"));

        JPanel content = new JPanel();
        content.setBackground(Theme.BACKGROUND);
        navigation = new NavigationController(content);

        boolean esResidente = Usuario.ROL_RESIDENTE.equalsIgnoreCase(this.rolUsuario);
        boolean esBrigadista = Usuario.ROL_BRIGADISTA.equalsIgnoreCase(this.rolUsuario);
        boolean esCoordinador = Usuario.ROL_COORDINADOR.equalsIgnoreCase(this.rolUsuario);

        if (esResidente) {
            addNav(PANEL_INCIDENTES, "Mis incidentes", Icons.Type.ALERT);
            addNav(PANEL_GUIAS, "Guías", Icons.Type.HEART);
        }
        if (esBrigadista) {
            addNav(PANEL_ASIGNACIONES, "Mis asignaciones", Icons.Type.CLIPBOARD);
            addNav(PANEL_BITACORA, "Bitácora", Icons.Type.BOOK);
            addNav(PANEL_GUIAS, "Guías", Icons.Type.HEART);
        }
        if (esCoordinador) {
            addNav(PANEL_INCIDENTES, "Incidentes", Icons.Type.ALERT);
            addNav(PANEL_BITACORA, "Bitácora", Icons.Type.BOOK);
            addNav(PANEL_ASIGNACIONES, "Asignaciones", Icons.Type.CLIPBOARD);
            addNav(PANEL_BRIGADISTAS, "Brigadistas", Icons.Type.USERS);
            addNav(PANEL_INVENTARIO, "Inventario", Icons.Type.BOX);
            addNav(PANEL_GUIAS, "Guías", Icons.Type.HEART);
            addNav(PANEL_REPORTES, "Reportes", Icons.Type.CHART);
        }

        AsignacionFileStore asignacionStore = new AsignacionFileStore();
        navigation.addPanel(PANEL_INCIDENTES, new IncidentesPanel(sistema, this.rolUsuario, navigation));
        navigation.addPanel(PANEL_BITACORA, new BitacoraPanel(sistema, this.rolUsuario, navigation));
        navigation.addPanel(PANEL_GUIAS, new GuiasPanel(sistema));
        navigation.addPanel(PANEL_INVENTARIO, new InventarioPanel());
        navigation.addPanel(PANEL_BRIGADISTAS, new BrigadistasPanel(sistema));
        navigation.addPanel(PANEL_ASIGNACIONES, new AsignacionesPanel(sistema, asignacionStore, navigation));
        navigation.addPanel(PANEL_REPORTES, new ReportesPanel(sistema));

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BACKGROUND);
        main.add(buildTopBar(), BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(main, BorderLayout.CENTER);

        navigation.addListener((key, canGoBack) -> {
            for (Map.Entry<String, SidebarButton> entry : navButtons.entrySet()) {
                entry.getValue().setActive(entry.getKey().equals(key));
            }
            if (lblSeccion != null) {
                lblSeccion.setText(TITULOS.getOrDefault(key, ""));
            }
        });

        String panelInicial = esBrigadista ? PANEL_ASIGNACIONES : PANEL_INCIDENTES;
        navigation.showDefault(panelInicial, PANEL_INCIDENTES);

        setContentPane(root);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }

    private void addNav(String key, String text, Icons.Type icon) {
        SidebarButton b = new SidebarButton(text, icon);
        b.addActionListener(e -> navigation.show(key));
        navButtons.put(key, b);
    }

    // ── Barra lateral ────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(272, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        // Marca
        JPanel brand = UI.transparent(new BorderLayout(12, 0));
        JLabel logo = new JLabel(UI.scaledIcon("/Images/BRIGADE_LOGO.jpg", 30)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setPreferredSize(new Dimension(42, 42));
        JPanel brandText = UI.transparent(null);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel name = UI.title("Gestor Comunitario", 15.5f);
        name.setForeground(Color.WHITE);
        JLabel sub = UI.text("Emergencias y primeros auxilios", 12, Theme.SIDEBAR_MUTED);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(name);
        brandText.add(sub);
        brand.add(logo, BorderLayout.WEST);
        brand.add(brandText, BorderLayout.CENTER);
        brand.setBorder(new EmptyBorder(0, 6, 28, 0));

        // Navegacion
        JPanel nav = UI.transparent(null);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        JLabel caption = UI.caption("Menú");
        caption.setForeground(Theme.SIDEBAR_MUTED);
        caption.setBorder(new EmptyBorder(0, 14, 10, 0));
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        nav.add(caption);
        for (SidebarButton b : navButtons.values()) {
            nav.add(b);
            nav.add(Box.createVerticalStrut(4));
        }

        JPanel top = UI.transparent(new BorderLayout());
        top.add(brand, BorderLayout.NORTH);
        top.add(nav, BorderLayout.CENTER);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(buildUserBox(), BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildUserBox() {
        Usuario usuario = sistema.getUsuarioActual();
        String nombre = usuario == null ? "Usuario" : usuario.getNombre();
        String correo = usuario == null ? "" : usuario.getCorreo();

        JPanel box = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SIDEBAR_HOVER);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 24, 24));
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel info = UI.transparent(new BorderLayout(12, 0));
        JLabel avatar = new JLabel(UI.circularIcon(getAvatarPath(rolUsuario), 44, new Color(0x334155)));
        JPanel texts = UI.transparent(null);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel lblNombre = UI.title(recortar(nombre, 20), 14);
        lblNombre.setForeground(Color.WHITE);
        lblNombre.setToolTipText(nombre);
        JLabel lblRol = UI.text(Theme.capitalizar(rolUsuario.toLowerCase()), 12.5f, Theme.SIDEBAR_TEXT);
        texts.add(Box.createVerticalStrut(3));
        texts.add(lblNombre);
        texts.add(lblRol);
        info.add(avatar, BorderLayout.WEST);
        info.add(texts, BorderLayout.CENTER);
        info.setToolTipText(correo);

        ModernButton btnCerrar = new ModernButton("Cerrar sesión", ModernButton.Variant.DARK, Icons.Type.LOGOUT);
        btnCerrar.addActionListener(e -> cerrarSesion());

        box.add(info, BorderLayout.CENTER);
        box.add(btnCerrar, BorderLayout.SOUTH);
        return box;
    }

    // ── Barra superior ───────────────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(12, 24, 12, 24)));

        ModernButton btnVolver = new ModernButton("Volver", ModernButton.Variant.SECONDARY, Icons.Type.BACK);
        btnVolver.setEnabled(false);
        btnVolver.addActionListener(e -> navigation.goBack());
        navigation.addListener((key, canGoBack) -> btnVolver.setEnabled(canGoBack));

        JPanel left = UI.transparent(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.add(btnVolver);
        JLabel home = UI.text("Inicio  /", 14, Theme.TEXT_MUTED);
        lblSeccion = UI.title("", 14.5f);
        left.add(home);
        left.add(lblSeccion);

        String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-ES")));
        JLabel lblFecha = UI.text(Theme.capitalizar(fecha), 13.5f, Theme.TEXT_SECONDARY);
        lblFecha.setIcon(Icons.of(Icons.Type.CLOCK, 16, Theme.TEXT_MUTED));
        lblFecha.setIconTextGap(8);

        Badge rol = new Badge(Theme.capitalizar(rolUsuario.toLowerCase()), Theme.BRAND, Theme.DANGER_SOFT);

        ModernButton btnSalir = new ModernButton("Salir", ModernButton.Variant.SOFT_DANGER, Icons.Type.POWER);
        btnSalir.addActionListener(e -> salir());

        JPanel right = UI.transparent(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.add(lblFecha);
        right.add(rol);
        right.add(btnSalir);

        JPanel leftWrap = UI.transparent(new GridBagLayout());
        leftWrap.add(left);
        JPanel rightWrap = UI.transparent(new GridBagLayout());
        rightWrap.add(right);
        bar.add(leftWrap, BorderLayout.WEST);
        bar.add(rightWrap, BorderLayout.EAST);
        return bar;
    }

    // ── Acciones ─────────────────────────────────────────────────────────────

    private void cerrarSesion() {
        int opcion = JOptionPane.showConfirmDialog(this, "¿Deseas cerrar la sesión actual?",
                "Cerrar sesión", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        dispose();
    }

    private void salir() {
        int opcion = JOptionPane.showConfirmDialog(this, "¿Deseas salir de la aplicación?",
                "Confirmar salida", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private static String recortar(String texto, int max) {
        if (texto == null) return "";
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }

    private String getAvatarPath(String rol) {
        if (Usuario.ROL_BRIGADISTA.equalsIgnoreCase(rol)) {
            return "/Images/Brigadista_Avatar.jpg";
        }
        if (Usuario.ROL_COORDINADOR.equalsIgnoreCase(rol)) {
            return "/Images/Coordinador_Avatar.jpg";
        }
        return "/Images/Residente_Avatar.jpg";
    }
}
