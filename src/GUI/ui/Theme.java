package GUI.ui;

import Kernel.Incidente;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;
import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Paleta de colores, tipografia y configuracion global de Swing.
 * Centraliza el aspecto visual de toda la aplicacion.
 */
public final class Theme {

    // ── Superficies ──────────────────────────────────────────────────────────
    public static final Color BACKGROUND = new Color(0xF1F5F9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(0xF8FAFC);
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color BORDER_STRONG = new Color(0xCBD5E1);

    // ── Barra lateral ────────────────────────────────────────────────────────
    public static final Color SIDEBAR = new Color(0x0F172A);
    public static final Color SIDEBAR_HOVER = new Color(0x1E293B);
    public static final Color SIDEBAR_ACTIVE = new Color(0x1D4ED8);
    public static final Color SIDEBAR_TEXT = new Color(0xCBD5E1);
    public static final Color SIDEBAR_MUTED = new Color(0x64748B);

    // ── Texto ────────────────────────────────────────────────────────────────
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color TEXT_SECONDARY = new Color(0x475569);
    public static final Color TEXT_MUTED = new Color(0x94A3B8);

    // ── Acentos ──────────────────────────────────────────────────────────────
    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color PRIMARY_HOVER = new Color(0x1D4ED8);
    public static final Color PRIMARY_SOFT = new Color(0xDBEAFE);
    public static final Color BRAND = new Color(0xDC2626);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color DANGER_HOVER = new Color(0xB91C1C);
    public static final Color DANGER_SOFT = new Color(0xFEE2E2);
    public static final Color SUCCESS = new Color(0x16A34A);
    public static final Color SUCCESS_HOVER = new Color(0x15803D);
    public static final Color SUCCESS_SOFT = new Color(0xDCFCE7);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color WARNING_SOFT = new Color(0xFEF3C7);
    public static final Color INFO = new Color(0x0891B2);
    public static final Color INFO_SOFT = new Color(0xCFFAFE);
    public static final Color VIOLET = new Color(0x7C3AED);
    public static final Color VIOLET_SOFT = new Color(0xEDE9FE);
    public static final Color NEUTRAL_SOFT = new Color(0xF1F5F9);

    public static final int RADIUS = 14;
    public static final int RADIUS_SMALL = 10;

    private static final String FONT_FAMILY = resolveFontFamily();

    private Theme() {
    }

    private static String resolveFontFamily() {
        try {
            Set<String> disponibles = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String candidata : new String[]{"Segoe UI", "Inter", "Helvetica Neue", "Roboto", "Arial"}) {
                if (disponibles.contains(candidata)) {
                    return candidata;
                }
            }
        } catch (Exception ignored) {
            // Entorno sin fuentes disponibles: se usa la fuente logica.
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) {
        return new Font(FONT_FAMILY, style, Math.round(size));
    }

    public static Font regular(float size) {
        return font(Font.PLAIN, size);
    }

    public static Font bold(float size) {
        return font(Font.BOLD, size);
    }

    /** Mezcla dos colores; ratio 0 devuelve a, ratio 1 devuelve b. */
    public static Color mix(Color a, Color b, double ratio) {
        double r = Math.max(0, Math.min(1, ratio));
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * r),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * r),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * r));
    }

    public static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    // ── Colores por estado / prioridad ───────────────────────────────────────

    public static Color estadoColor(String estado) {
        if (Incidente.ESTADO_PENDIENTE.equals(estado)) return WARNING;
        if (Incidente.ESTADO_ASIGNADO.equals(estado)) return PRIMARY;
        if (Incidente.ESTADO_EN_CAMINO.equals(estado)) return INFO;
        if (Incidente.ESTADO_EN_INTERVENCION.equals(estado)) return VIOLET;
        if (Incidente.ESTADO_FINALIZADO.equals(estado)) return SUCCESS;
        if (Incidente.ESTADO_CANCELADO.equals(estado)) return TEXT_MUTED;
        return TEXT_SECONDARY;
    }

    public static Color estadoSoft(String estado) {
        if (Incidente.ESTADO_PENDIENTE.equals(estado)) return WARNING_SOFT;
        if (Incidente.ESTADO_ASIGNADO.equals(estado)) return PRIMARY_SOFT;
        if (Incidente.ESTADO_EN_CAMINO.equals(estado)) return INFO_SOFT;
        if (Incidente.ESTADO_EN_INTERVENCION.equals(estado)) return VIOLET_SOFT;
        if (Incidente.ESTADO_FINALIZADO.equals(estado)) return SUCCESS_SOFT;
        return NEUTRAL_SOFT;
    }

    /** Texto legible para un estado almacenado (p. ej. EN_CAMINO -> En camino). */
    public static String estadoTexto(String estado) {
        if (estado == null || estado.isEmpty()) return "Sin estado";
        if (Incidente.ESTADO_EN_INTERVENCION.equals(estado)) return "En intervención";
        String t = estado.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    public static Color prioridadColor(String prioridad) {
        String p = prioridad == null ? "" : prioridad.trim().toLowerCase();
        if (p.startsWith("crit") || p.startsWith("crít")) return DANGER;
        if (p.startsWith("alt")) return new Color(0xEA580C);
        if (p.startsWith("med")) return WARNING;
        if (p.startsWith("baj")) return SUCCESS;
        return TEXT_SECONDARY;
    }

    public static String capitalizar(String texto) {
        if (texto == null || texto.trim().isEmpty()) return "";
        String t = texto.trim();
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    /** Aplica valores por defecto de Swing coherentes con el tema. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Se mantiene el look and feel por defecto.
        }
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        FontUIResource base = new FontUIResource(regular(14));
        for (String key : new String[]{
                "Label.font", "Button.font", "TextField.font", "PasswordField.font", "TextArea.font",
                "ComboBox.font", "List.font", "Table.font", "TableHeader.font", "ToolTip.font",
                "OptionPane.messageFont", "OptionPane.buttonFont", "CheckBox.font", "RadioButton.font",
                "TitledBorder.font", "Menu.font", "MenuItem.font", "PopupMenu.font", "TabbedPane.font"}) {
            UIManager.put(key, base);
        }

        ColorUIResource bg = new ColorUIResource(BACKGROUND);
        ColorUIResource surface = new ColorUIResource(SURFACE);
        ColorUIResource text = new ColorUIResource(TEXT);

        UIManager.put("Panel.background", bg);
        UIManager.put("OptionPane.background", surface);
        UIManager.put("OptionPane.messageForeground", text);
        UIManager.put("Label.foreground", text);
        UIManager.put("Viewport.background", surface);
        UIManager.put("ScrollPane.background", surface);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());

        UIManager.put("TextField.background", surface);
        UIManager.put("TextField.foreground", text);
        UIManager.put("TextField.caretForeground", new ColorUIResource(PRIMARY));
        UIManager.put("TextField.selectionBackground", new ColorUIResource(PRIMARY_SOFT));
        UIManager.put("TextField.selectionForeground", text);
        UIManager.put("PasswordField.background", surface);
        UIManager.put("PasswordField.selectionBackground", new ColorUIResource(PRIMARY_SOFT));
        UIManager.put("PasswordField.selectionForeground", text);
        UIManager.put("TextArea.background", surface);
        UIManager.put("TextArea.selectionBackground", new ColorUIResource(PRIMARY_SOFT));
        UIManager.put("TextArea.selectionForeground", text);

        UIManager.put("ComboBox.background", surface);
        UIManager.put("ComboBox.foreground", text);
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(PRIMARY_SOFT));
        UIManager.put("ComboBox.selectionForeground", text);
        UIManager.put("ComboBox.buttonBackground", surface);
        UIManager.put("ComboBox.disabledBackground", new ColorUIResource(SURFACE_ALT));

        UIManager.put("List.background", surface);
        UIManager.put("List.selectionBackground", new ColorUIResource(PRIMARY_SOFT));
        UIManager.put("List.selectionForeground", text);

        UIManager.put("Table.background", surface);
        UIManager.put("Table.foreground", text);
        UIManager.put("Table.selectionBackground", new ColorUIResource(PRIMARY_SOFT));
        UIManager.put("Table.selectionForeground", text);
        UIManager.put("Table.gridColor", new ColorUIResource(BORDER));
        UIManager.put("Table.focusCellHighlightBorder", BorderFactory.createEmptyBorder(0, 12, 0, 12));
        UIManager.put("TableHeader.background", new ColorUIResource(SURFACE_ALT));
        UIManager.put("TableHeader.foreground", new ColorUIResource(TEXT_SECONDARY));

        UIManager.put("ToolTip.background", new ColorUIResource(SIDEBAR));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));

        UIManager.put("Button.background", surface);
        UIManager.put("Button.focus", new ColorUIResource(new Color(0, 0, 0, 0)));
        UIManager.put("Button.margin", new InsetsUIResource(8, 16, 8, 16));
        UIManager.put("Button.select", new ColorUIResource(BORDER));
        UIManager.put("Button.disabledText", new ColorUIResource(TEXT_MUTED));
        UIManager.put("Label.disabledForeground", new ColorUIResource(TEXT_MUTED));

        UIManager.put("ScrollBar.width", 10);
        UIManager.put("SplitPane.background", bg);
    }
}
