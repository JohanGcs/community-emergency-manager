package GUI;

import GUI.ui.Card;
import GUI.ui.Icons;
import GUI.ui.Inputs;
import GUI.ui.ModernButton;
import GUI.ui.Theme;
import GUI.ui.UI;
import Kernel.SistemaEmergencias;
import Kernel.Usuario;
import Kernel.ValidacionException;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Ventana de ingreso y registro de usuarios.
 */
public class LoginFrame extends JFrame {

    private static final String CARD_LOGIN = "login";
    private static final String CARD_REGISTRO = "registro";

    private final SistemaEmergencias sistema;

    private final JPanel contenedor;
    private final JPanel loginCard;
    private final JPanel registroCard;

    private final JTextField txtLoginCorreo;
    private final JPasswordField txtLoginPassword;

    private final JTextField txtRegNombre;
    private final JTextField txtRegCorreo;
    private final JTextField txtRegTelefono;
    private final JPasswordField txtRegPassword;

    private final List<RoleOption> roleOptions = new ArrayList<>();
    private String rolSeleccionado = Usuario.ROL_RESIDENTE;

    private final JButton btnIngresar;
    private final JButton btnRegistrar;

    public LoginFrame() {
        this.sistema = new SistemaEmergencias();

        setTitle("Gestor Comunitario de Emergencias");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setIconImage(UI.loadImage("/Images/BRIGADE_LOGO.jpg"));

        txtLoginCorreo = Inputs.text("nombre@correo.com", Icons.Type.MAIL);
        txtLoginPassword = Inputs.password("Tu contraseña");
        txtRegNombre = Inputs.text("Nombre completo", Icons.Type.USER);
        txtRegCorreo = Inputs.text("nombre@correo.com", Icons.Type.MAIL);
        txtRegTelefono = Inputs.text("Número de contacto", Icons.Type.PHONE);
        txtRegPassword = Inputs.password("Mínimo 4 caracteres");
        for (JTextField f : new JTextField[]{txtLoginCorreo, txtLoginPassword, txtRegNombre,
                txtRegCorreo, txtRegTelefono, txtRegPassword}) {
            ValidationUI.attachAutoClear(f);
        }

        btnIngresar = new ModernButton("Iniciar sesión", ModernButton.Variant.PRIMARY, Icons.Type.ARROW_RIGHT);
        btnIngresar.setHorizontalTextPosition(SwingConstants.LEFT);
        btnIngresar.addActionListener(e -> iniciarSesion());
        btnRegistrar = new ModernButton("Crear cuenta", ModernButton.Variant.PRIMARY, Icons.Type.CHECK);
        btnRegistrar.addActionListener(e -> registrarCuenta());

        // Solo se agrega la tarjeta visible, asi cada una conserva su propio tamano.
        contenedor = UI.transparent(new BorderLayout());
        loginCard = buildLoginCard();
        registroCard = buildRegistroCard();
        loginCard.setPreferredSize(new Dimension(460, loginCard.getPreferredSize().height));
        registroCard.setPreferredSize(new Dimension(560, registroCard.getPreferredSize().height));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(new BrandPanel(), BorderLayout.WEST);
        root.add(buildFormSide(), BorderLayout.CENTER);

        setContentPane(root);
        mostrar(CARD_LOGIN);
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }

    // ── Construccion de la interfaz ───────────────────────────────────────────

    private JPanel buildFormSide() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.BACKGROUND);

        JPanel center = UI.transparent(new GridBagLayout());
        center.add(contenedor);
        side.add(UI.pageScroll(center), BorderLayout.CENTER);

        JLabel creditos = UI.text("Hecho por Johan Garavito", 12.5f, Theme.TEXT_MUTED);
        creditos.setHorizontalAlignment(SwingConstants.RIGHT);
        creditos.setBorder(new EmptyBorder(8, 0, 16, 28));
        side.add(creditos, BorderLayout.SOUTH);
        return side;
    }

    private JPanel buildLoginCard() {
        Card card = new Card(new BorderLayout());
        card.padding(36, 40, 32, 40);

        JPanel head = header("Bienvenido de nuevo", "Inicia sesión para acceder a tu panel.");

        UI.Form form = new UI.Form()
                .field("Correo electrónico", txtLoginCorreo)
                .field("Contraseña", txtLoginPassword);
        form.add(Box.createVerticalStrut(6), 0);
        form.add(btnIngresar, 18);
        form.add(divider("¿No tienes una cuenta?"), 18);

        ModernButton btnIrRegistro = new ModernButton("Crear una cuenta nueva", ModernButton.Variant.SECONDARY, Icons.Type.PLUS);
        btnIrRegistro.addActionListener(e -> mostrar(CARD_REGISTRO));
        form.add(btnIrRegistro, 10);

        ModernButton btnSalir = new ModernButton("Salir de la aplicación", ModernButton.Variant.GHOST, Icons.Type.POWER);
        btnSalir.addActionListener(e -> salir());
        form.add(btnSalir, 0);

        card.add(head, BorderLayout.NORTH);
        card.add(form.build(), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRegistroCard() {
        Card card = new Card(new BorderLayout());
        card.padding(32, 40, 28, 40);

        JPanel head = header("Crear cuenta", "Completa tus datos y elige tu rol en la comunidad.");

        JPanel roles = UI.transparent(new GridLayout(1, 3, 10, 0));
        roles.add(new RoleOption(Usuario.ROL_RESIDENTE, "Residente", "/Images/Residente_Avatar.jpg"));
        roles.add(new RoleOption(Usuario.ROL_BRIGADISTA, "Brigadista", "/Images/Brigadista_Avatar.jpg"));
        roles.add(new RoleOption(Usuario.ROL_COORDINADOR, "Coordinador", "/Images/Coordinador_Avatar.jpg"));
        actualizarRoles();

        UI.Form form = new UI.Form();
        form.add(UI.fieldLabel("Rol"), 8);
        form.add(roles, 18);
        form.field("Nombre completo", txtRegNombre);
        form.row(UI.stacked("Correo electrónico", txtRegCorreo), UI.stacked("Teléfono", txtRegTelefono));
        form.field("Contraseña", txtRegPassword);
        form.add(Box.createVerticalStrut(4), 0);
        form.add(btnRegistrar, 12);

        ModernButton btnVolver = new ModernButton("Ya tengo una cuenta", ModernButton.Variant.GHOST, Icons.Type.BACK);
        btnVolver.addActionListener(e -> mostrar(CARD_LOGIN));
        form.add(btnVolver, 0);

        card.add(head, BorderLayout.NORTH);
        card.add(form.build(), BorderLayout.CENTER);
        return card;
    }

    private JPanel header(String title, String subtitle) {
        JPanel head = UI.transparent(null);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = UI.title(title, 26);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel s = UI.muted(subtitle);
        s.setFont(Theme.regular(14.5f));
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.add(t);
        head.add(Box.createVerticalStrut(6));
        head.add(s);
        head.setBorder(new EmptyBorder(0, 0, 26, 0));
        return head;
    }

    private JPanel divider(String text) {
        JPanel p = UI.transparent(new BorderLayout(12, 0));
        JLabel l = UI.text(text, 12.5f, Theme.TEXT_MUTED);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(line(), BorderLayout.WEST);
        p.add(l, BorderLayout.CENTER);
        p.add(line(), BorderLayout.EAST);
        return p;
    }

    private JPanel line() {
        JPanel l = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.BORDER);
                g.fillRect(0, getHeight() / 2, getWidth(), 1);
            }
        };
        l.setOpaque(false);
        l.setPreferredSize(new Dimension(80, 10));
        return l;
    }

    private void mostrar(String card) {
        contenedor.removeAll();
        contenedor.add(CARD_LOGIN.equals(card) ? loginCard : registroCard, BorderLayout.CENTER);
        contenedor.revalidate();
        contenedor.repaint();
        if (CARD_LOGIN.equals(card)) {
            ValidationUI.setDefaultButton(getRootPane(), btnIngresar);
            txtLoginCorreo.requestFocusInWindow();
        } else {
            ValidationUI.setDefaultButton(getRootPane(), btnRegistrar);
            txtRegNombre.requestFocusInWindow();
        }
    }

    private void actualizarRoles() {
        for (RoleOption option : roleOptions) {
            option.repaint();
        }
    }

    // ── Logica ────────────────────────────────────────────────────────────────

    private boolean validarEmailBasico(String correo) {
        if (correo == null) return false;
        int arroba = correo.indexOf('@');
        return arroba > 0 && correo.indexOf('.', arroba) > arroba + 1 && !correo.endsWith(".");
    }

    private void iniciarSesion() {
        String correo = txtLoginCorreo.getText().trim();
        if (correo.isEmpty() || !validarEmailBasico(correo)) {
            ValidationUI.showFieldError(this, txtLoginCorreo, "Ingresa un correo electrónico válido.");
            return;
        }
        String password = new String(txtLoginPassword.getPassword()).trim();
        if (password.isEmpty()) {
            ValidationUI.showFieldError(this, txtLoginPassword, "La contraseña es obligatoria.");
            return;
        }
        try {
            Usuario usuario = sistema.login(correo, password);
            abrirPrincipal(usuario);
        } catch (ValidacionException ex) {
            ValidationUI.markError(txtLoginPassword);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo iniciar sesión", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarCuenta() {
        String nombre = txtRegNombre.getText().trim();
        if (nombre.isEmpty()) {
            ValidationUI.showFieldError(this, txtRegNombre, "El nombre es obligatorio.");
            return;
        }
        String correo = txtRegCorreo.getText().trim();
        if (correo.isEmpty() || !validarEmailBasico(correo)) {
            ValidationUI.showFieldError(this, txtRegCorreo, "Ingresa un correo electrónico válido.");
            return;
        }
        String telefono = txtRegTelefono.getText().trim();
        if (!telefono.isEmpty() && !telefono.matches("[0-9 +()-]{7,20}")) {
            ValidationUI.showFieldError(this, txtRegTelefono, "El teléfono debe tener al menos 7 dígitos.");
            return;
        }
        String password = new String(txtRegPassword.getPassword()).trim();
        if (password.length() < 4) {
            ValidationUI.showFieldError(this, txtRegPassword, "La contraseña debe tener al menos 4 caracteres.");
            return;
        }
        try {
            Usuario usuario = sistema.registrarUsuario(nombre, correo, telefono, password, rolSeleccionado);
            abrirPrincipal(usuario);
        } catch (ValidacionException ex) {
            ValidationUI.markError(txtRegCorreo);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo crear la cuenta", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirPrincipal(Usuario usuario) {
        MainFrame mainFrame = new MainFrame(sistema, usuario.getRol());
        mainFrame.setVisible(true);
        dispose();
    }

    private void salir() {
        int opcion = JOptionPane.showConfirmDialog(this, "¿Deseas salir de la aplicación?",
                "Confirmar salida", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    // ── Componentes internos ─────────────────────────────────────────────────

    /** Tarjeta seleccionable para escoger el rol al registrarse. */
    private final class RoleOption extends JPanel {
        private final String rol;
        private boolean hover;

        RoleOption(String rol, String titulo, String avatar) {
            this.rol = rol;
            roleOptions.add(this);
            setOpaque(false);
            setLayout(new BorderLayout(0, 8));
            setBorder(new EmptyBorder(14, 8, 12, 8));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel img = new JLabel(UI.circularIcon(avatar, 64, null));
            img.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel name = UI.title(titulo, 13.5f);
            name.setHorizontalAlignment(SwingConstants.CENTER);
            add(img, BorderLayout.CENTER);
            add(name, BorderLayout.SOUTH);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    rolSeleccionado = RoleOption.this.rol;
                    actualizarRoles();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            boolean selected = rol.equals(rolSeleccionado);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D shape = new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 22, 22);
            g2.setColor(selected ? Theme.PRIMARY_SOFT : hover ? Theme.SURFACE_ALT : Theme.SURFACE);
            g2.fill(shape);
            g2.setStroke(new java.awt.BasicStroke(selected ? 2f : 1f));
            g2.setColor(selected ? Theme.PRIMARY : Theme.BORDER);
            g2.draw(shape);
            if (selected) {
                g2.setColor(Theme.PRIMARY);
                g2.fill(new Ellipse2D.Double(getWidth() - 26, 8, 18, 18));
                Icons.of(Icons.Type.CHECK, 12, Color.WHITE).paintIcon(this, g2, getWidth() - 23, 11);
            }
            g2.dispose();
        }
    }

    /** Panel de marca con degradado, logos y descripcion del sistema. */
    private static final class BrandPanel extends JPanel {

        BrandPanel() {
            setLayout(new GridBagLayout());
            setPreferredSize(new Dimension(580, 0));
            setBorder(new EmptyBorder(48, 52, 48, 52));

            JPanel content = UI.transparent(null);
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

            JPanel logos = UI.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
            logos.add(logoChip("/Images/BRIGADE_LOGO.jpg"));
            logos.add(Box.createHorizontalStrut(14));
            logos.add(logoChip("/Images/LogoUD.png"));
            logos.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(logos);
            content.add(Box.createVerticalStrut(44));

            JLabel kicker = UI.text("PLATAFORMA COMUNITARIA", 12.5f, new Color(0x93C5FD));
            kicker.setFont(Theme.bold(12.5f));
            kicker.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(kicker);
            content.add(Box.createVerticalStrut(12));

            JLabel title = new JLabel("<html>Gestor Comunitario de<br>Emergencias y<br>Primeros Auxilios</html>");
            title.setFont(Theme.bold(34));
            title.setForeground(Color.WHITE);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(title);
            content.add(Box.createVerticalStrut(16));

            JLabel desc = new JLabel("<html><div style='width:360px'>Reporta incidentes, coordina a los "
                    + "brigadistas y lleva el control de los suministros de tu comunidad desde un solo lugar.</div></html>");
            desc.setFont(Theme.regular(15.5f));
            desc.setForeground(new Color(0xCBD5E1));
            desc.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(desc);
            content.add(Box.createVerticalStrut(34));

            content.add(feature(Icons.Type.ALERT, "Reporte y seguimiento de incidentes"));
            content.add(Box.createVerticalStrut(14));
            content.add(feature(Icons.Type.USERS, "Asignación de brigadistas y bitácoras"));
            content.add(Box.createVerticalStrut(14));
            content.add(feature(Icons.Type.HEART, "Guías de primeros auxilios paso a paso"));

            add(content);
        }

        private static JLabel logoChip(String path) {
            JLabel chip = new JLabel(UI.scaledIcon(path, 58)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Color.WHITE);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 24, 24));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            chip.setBorder(new EmptyBorder(10, 12, 10, 12));
            return chip;
        }

        private static JPanel feature(Icons.Type icon, String text) {
            JPanel row = UI.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
            JLabel ic = new JLabel(Icons.of(icon, 18, new Color(0x93C5FD))) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(255, 255, 255, 22));
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            ic.setPreferredSize(new Dimension(38, 38));
            ic.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel l = UI.text(text, 15, new Color(0xE2E8F0));
            l.setBorder(new EmptyBorder(0, 14, 0, 0));
            row.add(ic);
            row.add(l);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            // Evita que el layout recorte la fila cuando el espacio es justo.
            row.setMinimumSize(row.getPreferredSize());
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            return row;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0x0F172A), w, h, new Color(0x1E3A8A)));
            g2.fillRect(0, 0, w, h);
            // Formas decorativas suaves.
            g2.setColor(new Color(255, 255, 255, 10));
            g2.fill(new Ellipse2D.Double(w - 260, -140, 420, 420));
            g2.fill(new Ellipse2D.Double(-160, h - 220, 380, 380));
            g2.setColor(new Color(220, 38, 38, 28));
            g2.fill(new Ellipse2D.Double(w - 170, h - 170, 260, 260));
            g2.dispose();
        }
    }
}
