package GUI.panel;

import GUI.ui.BarChart;
import GUI.ui.Card;
import GUI.ui.Icons;
import GUI.ui.MessageBar;
import GUI.ui.ModernButton;
import GUI.ui.StatCard;
import GUI.ui.Theme;
import GUI.ui.UI;
import Kernel.Incidente;
import Kernel.SistemaEmergencias;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel de reportes: indicadores generales y distribucion de incidentes.
 */
public class ReportesPanel extends JPanel {

    private static final Color[] PALETA = {
            Theme.PRIMARY, Theme.DANGER, Theme.VIOLET, Theme.INFO, Theme.WARNING, Theme.SUCCESS,
            new Color(0xDB2777), new Color(0x0D9488)
    };

    private final SistemaEmergencias sistema;
    private final MessageBar mensajes = new MessageBar();

    private final StatCard statTotal = new StatCard("Total incidentes", "0", Icons.Type.ALERT, Theme.PRIMARY);
    private final StatCard statAbiertos = new StatCard("Abiertos", "0", Icons.Type.CLOCK, Theme.WARNING);
    private final StatCard statFinalizados = new StatCard("Finalizados", "0", Icons.Type.CHECK, Theme.SUCCESS);
    private final StatCard statBitacoras = new StatCard("Entradas de bitácora", "0", Icons.Type.BOOK, Theme.VIOLET);

    private final BarChart chartTipo = new BarChart();
    private final BarChart chartEstado = new BarChart();
    private final BarChart chartPrioridad = new BarChart();

    public ReportesPanel(SistemaEmergencias sistema) {
        this.sistema = sistema;
        UI.page(this);

        ModernButton btnGenerar = new ModernButton("Actualizar reporte", ModernButton.Variant.PRIMARY, Icons.Type.REFRESH);
        btnGenerar.addActionListener(e -> {
            generarReporte();
            mensajes.success("Reporte actualizado con los datos más recientes.");
        });

        JPanel stats = UI.transparent(new GridLayout(1, 4, 16, 0));
        stats.add(statTotal);
        stats.add(statAbiertos);
        stats.add(statFinalizados);
        stats.add(statBitacoras);
        stats.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel north = UI.transparent(new BorderLayout());
        north.add(UI.pageHeader("Reportes", "Resumen general de la actividad de emergencias en la comunidad.",
                btnGenerar), BorderLayout.NORTH);
        north.add(stats, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JPanel charts = UI.transparent(new GridLayout(1, 2, 20, 0));
        charts.add(chartCard("Incidentes por tipo", "Distribución según el tipo de emergencia.", chartTipo));
        JPanel right = UI.transparent(new GridLayout(2, 1, 0, 20));
        right.add(chartCard("Incidentes por estado", "Etapa actual de atención.", chartEstado));
        right.add(chartCard("Incidentes por prioridad", "Nivel de urgencia reportado.", chartPrioridad));
        charts.add(right);

        JPanel chartsWrap = new UI.WidthTrackingPanel(new BorderLayout());
        chartsWrap.add(charts, BorderLayout.CENTER);
        add(UI.pageScroll(chartsWrap), BorderLayout.CENTER);

        JPanel south = UI.transparent(new BorderLayout());
        south.setBorder(new EmptyBorder(16, 0, 0, 0));
        south.add(mensajes, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                generarReporte();
            }
        });
        generarReporte();
    }

    private Card chartCard(String title, String subtitle, BarChart chart) {
        Card card = new Card(new BorderLayout());
        card.add(UI.sectionHeader(title, subtitle), BorderLayout.NORTH);
        JPanel wrap = UI.transparent(new BorderLayout());
        wrap.add(chart, BorderLayout.NORTH);
        card.add(wrap, BorderLayout.CENTER);
        return card;
    }

    private void generarReporte() {
        Map<String, Integer> porTipo = new LinkedHashMap<>();
        Map<String, Integer> porEstado = new LinkedHashMap<>();
        Map<String, Integer> porPrioridad = new LinkedHashMap<>();
        for (String estado : new String[]{Incidente.ESTADO_PENDIENTE, Incidente.ESTADO_ASIGNADO,
                Incidente.ESTADO_EN_CAMINO, Incidente.ESTADO_EN_INTERVENCION, Incidente.ESTADO_FINALIZADO}) {
            porEstado.put(estado, 0);
        }

        int total = 0;
        int finalizados = 0;
        int bitacoras = 0;
        Incidente[] incidentes = sistema.getIncidentes();
        for (int i = 0; i < sistema.getCantidadIncidentes(); i++) {
            Incidente incidente = incidentes[i];
            if (incidente == null) {
                continue;
            }
            total++;
            bitacoras += incidente.getCantidadBitacoras();
            if (Incidente.ESTADO_FINALIZADO.equals(incidente.getEstado())) {
                finalizados++;
            }
            sumar(porTipo, Theme.capitalizar(minusculas(incidente.getTipo())));
            sumar(porEstado, incidente.getEstado());
            sumar(porPrioridad, Theme.capitalizar(minusculas(incidente.getPrioridad())));
        }

        statTotal.setValue(String.valueOf(total));
        statAbiertos.setValue(String.valueOf(total - finalizados));
        statFinalizados.setValue(String.valueOf(finalizados));
        statFinalizados.setHint(total == 0 ? "" : Math.round(finalizados * 100.0 / total) + "% del total");
        statBitacoras.setValue(String.valueOf(bitacoras));

        chartTipo.clear();
        int c = 0;
        for (Map.Entry<String, Integer> e : ordenar(porTipo)) {
            chartTipo.add(e.getKey(), e.getValue(), PALETA[c++ % PALETA.length]);
        }
        chartEstado.clear();
        for (Map.Entry<String, Integer> e : porEstado.entrySet()) {
            chartEstado.add(Theme.estadoTexto(e.getKey()), e.getValue(), Theme.estadoColor(e.getKey()));
        }
        chartPrioridad.clear();
        for (Map.Entry<String, Integer> e : ordenar(porPrioridad)) {
            Color color = Theme.prioridadColor(e.getKey());
            chartPrioridad.add(e.getKey(), e.getValue(), color.equals(Theme.TEXT_SECONDARY) ? Theme.PRIMARY : color);
        }
        if (total == 0) {
            chartTipo.clear();
            chartEstado.clear();
            chartPrioridad.clear();
        }
    }

    private static String minusculas(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    private static void sumar(Map<String, Integer> mapa, String clave) {
        String k = clave == null || clave.isEmpty() ? "Sin dato" : clave;
        mapa.put(k, mapa.getOrDefault(k, 0) + 1);
    }

    private static List<Map.Entry<String, Integer>> ordenar(Map<String, Integer> mapa) {
        List<Map.Entry<String, Integer>> lista = new ArrayList<>(mapa.entrySet());
        lista.sort((a, b) -> b.getValue() - a.getValue());
        return lista;
    }
}
