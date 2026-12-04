package interfaz;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import estadisticas.DatosGrafica;
import estadisticas.PuntoDato;
import fachada.FachadaEstadisticas;
import fachada.OperacionRechazadaException;

/**
 * Panel de gráficas del administrador. Tiene un menú a la izquierda con una gráfica por botón:
 * pastel de resultados, barras de ingresos, líneas de ranking y barras de ocupación.
 *
 * Este panel NO calcula nada: le pide un DatosGrafica a la FachadaEstadisticas
 * y lo convierte en una gráfica de JFreeChart. Si no hay datos muestra "Sin datos".
 */
public class PanelGraficas extends JPanel implements PanelActualizable {

    private static final int SEMANAS_RANKING = 6;

    // ---- COLORES DE LAS GRÁFICAS: cámbialos aquí ----
    private static final Color AZUL = new Color(31, 78, 140);
    private static final Color AZUL_CLARO = new Color(120, 170, 225);
    private static final Color VERDE = new Color(60, 160, 90);
    private static final Color FONDO = Color.WHITE;
    private static final Color CUADRICULA = new Color(215, 215, 215);

    private FachadaEstadisticas estadisticas;

    // Pestaña 1: pastel
    private JComboBox<String> cmbParticipante;
    private JComboBox<String> cmbTipo;
    private JPanel zonaPastel;

    // Pestaña 2: ingresos
    private JTextField txtDesdeIngresos;
    private JPanel zonaIngresos;

    // Pestaña 3: ranking
    private JComboBox<String> cmbJugadorRanking;
    private JComboBox<String> cmbDisciplinaRanking;
    private JPanel zonaRanking;

    // Pestaña 4: ocupación
    private JComboBox<String> cmbDisciplinaOcupacion;
    private JTextField txtDesdeOcupacion;
    private JTextField txtHastaOcupacion;
    private JPanel zonaOcupacion;

    public PanelGraficas(FachadaEstadisticas estadisticas) {
        this.estadisticas = estadisticas;
        setLayout(new BorderLayout());

        // Menú izquierdo con los tipos de gráfica y, a la derecha, la gráfica elegida
        final CardLayout tarjetas = new CardLayout();
        final JPanel contenido = new JPanel(tarjetas);
        contenido.add(crearPestanaPastel(), "Resultados");
        contenido.add(crearPestanaIngresos(), "Ingresos");
        contenido.add(crearPestanaRanking(), "Ranking");
        contenido.add(crearPestanaOcupacion(), "Ocupación");

        String[] nombres = { "Resultados", "Ingresos", "Ranking", "Ocupación" };
        String[] subtitulos = { "Pastel", "Barras", "Líneas", "Barras" };
        JPanel menu = new JPanel(new GridLayout(0, 1, 6, 6));
        menu.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        for (int i = 0; i < nombres.length; i++) {
            final String nombre = nombres[i];
            JButton boton = new JButton("<html><b>" + nombre + "</b><br>" + subtitulos[i] + "</html>");
            boton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    tarjetas.show(contenido, nombre);
                }
            });
            menu.add(boton);
        }
        JPanel columnaMenu = new JPanel(new BorderLayout());
        columnaMenu.setPreferredSize(new Dimension(170, 0));
        columnaMenu.add(menu, BorderLayout.NORTH);
        add(columnaMenu, BorderLayout.WEST);
        add(contenido, BorderLayout.CENTER);

        actualizar();
    }

    // ------------------------------------------------------------
    // Armado de las pestañas
    // ------------------------------------------------------------

    private JPanel crearPestanaPastel() {
        cmbParticipante = new JComboBox<String>();
        cmbParticipante.setPrototypeDisplayValue("Equipo Mmmmmmmmmm"); // ancho suficiente para el nombre
        cmbTipo = new JComboBox<String>();
        zonaPastel = new JPanel(new BorderLayout());

        JPanel filtros = nuevaBarraFiltros();
        filtros.add(new JLabel("Jugador o equipo:"));
        filtros.add(cmbParticipante);
        filtros.add(new JLabel("Tipo de competencia:"));
        filtros.add(cmbTipo);
        filtros.add(botonGraficar(new Runnable() {
            public void run() { dibujarPastel(); }
        }));
        return armarPestana(filtros, zonaPastel);
    }

    private JPanel crearPestanaIngresos() {
        LocalDate hoy = LocalDate.now();
        txtDesdeIngresos = new JTextField(hoy.minusDays(4).format(UtilInterfaz.FORMATO_FECHA), 9);
        zonaIngresos = new JPanel(new BorderLayout());

        JPanel filtros = nuevaBarraFiltros();
        filtros.add(new JLabel("Desde (DD/MM/AAAA), se muestran 5 días:"));
        filtros.add(txtDesdeIngresos);
        filtros.add(botonGraficar(new Runnable() {
            public void run() { dibujarIngresos(); }
        }));
        return armarPestana(filtros, zonaIngresos);
    }

    private JPanel crearPestanaRanking() {
        cmbJugadorRanking = new JComboBox<String>();
        cmbJugadorRanking.setPrototypeDisplayValue("Mmmmmmmmmmmmm");
        cmbDisciplinaRanking = new JComboBox<String>();
        zonaRanking = new JPanel(new BorderLayout());

        JPanel filtros = nuevaBarraFiltros();
        filtros.add(new JLabel("Jugador:"));
        filtros.add(cmbJugadorRanking);
        filtros.add(new JLabel("Disciplina:"));
        filtros.add(cmbDisciplinaRanking);
        filtros.add(botonGraficar(new Runnable() {
            public void run() { dibujarRanking(); }
        }));
        return armarPestana(filtros, zonaRanking);
    }

    private JPanel crearPestanaOcupacion() {
        LocalDate hoy = LocalDate.now();
        cmbDisciplinaOcupacion = new JComboBox<String>();
        txtDesdeOcupacion = new JTextField(hoy.minusDays(14).format(UtilInterfaz.FORMATO_FECHA), 9);
        txtHastaOcupacion = new JTextField(hoy.plusDays(14).format(UtilInterfaz.FORMATO_FECHA), 9);
        zonaOcupacion = new JPanel(new BorderLayout());

        JPanel filtros = nuevaBarraFiltros();
        filtros.add(new JLabel("Disciplina:"));
        filtros.add(cmbDisciplinaOcupacion);
        filtros.add(new JLabel("Desde:"));
        filtros.add(txtDesdeOcupacion);
        filtros.add(new JLabel("Hasta:"));
        filtros.add(txtHastaOcupacion);
        filtros.add(botonGraficar(new Runnable() {
            public void run() { dibujarOcupacion(); }
        }));
        return armarPestana(filtros, zonaOcupacion);
    }

    private JPanel nuevaBarraFiltros() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        barra.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        return barra;
    }

    private JPanel armarPestana(JPanel filtros, JPanel zonaGrafica) {
        JPanel pestana = new JPanel(new BorderLayout());
        pestana.add(filtros, BorderLayout.NORTH);
        pestana.add(zonaGrafica, BorderLayout.CENTER);
        return pestana;
    }

    private JButton botonGraficar(final Runnable accion) {
        JButton boton = new JButton("Graficar");
        boton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
        return boton;
    }

    // ------------------------------------------------------------
    // PanelActualizable: recarga los filtros y vuelve a dibujar
    // ------------------------------------------------------------

    @Override
    public void actualizar() {
        llenar(cmbParticipante, estadisticas.listarParticipantesConResultados());
        llenar(cmbTipo, estadisticas.listarTiposDeCompetencia());
        // El ranking es solo de jugadores individuales, los equipos no tienen puntaje
        List<String> jugadores = new java.util.ArrayList<String>();
        for (String nombre : estadisticas.listarParticipantesConResultados()) {
            if (!nombre.startsWith("Equipo ")) {
                jugadores.add(nombre);
            }
        }
        llenar(cmbJugadorRanking, jugadores);
        llenar(cmbDisciplinaRanking, estadisticas.listarDisciplinasConRanking());
        llenar(cmbDisciplinaOcupacion, estadisticas.listarDisciplinasReservables());
        dibujarPastel();
        dibujarIngresos();
        dibujarRanking();
        dibujarOcupacion();
    }

    /** Llena un combo conservando lo que estaba seleccionado, si todavía existe. */
    private void llenar(JComboBox<String> combo, List<String> opciones) {
        Object anterior = combo.getSelectedItem();
        combo.removeAllItems();
        for (String opcion : opciones) {
            combo.addItem(opcion);
        }
        if (anterior != null) {
            combo.setSelectedItem(anterior);
        }
    }

    // ------------------------------------------------------------
    // Una gráfica por método: pedir datos, construir la gráfica, mostrarla
    // ------------------------------------------------------------

    private void dibujarPastel() {
        if (cmbParticipante.getSelectedItem() == null || cmbTipo.getSelectedItem() == null) {
            mostrarMensaje(zonaPastel, "Sin datos para este filtro");
            return;
        }
        try {
            DatosGrafica datos = estadisticas.distribucionResultados(
                    (String) cmbParticipante.getSelectedItem(), (String) cmbTipo.getSelectedItem());
            mostrarGrafica(zonaPastel, datos, crearPastel(datos));
        } catch (OperacionRechazadaException ex) {
            mostrarMensaje(zonaPastel, ex.getMessage());
        }
    }

    private void dibujarIngresos() {
        LocalDate desde = UtilInterfaz.leerFecha(txtDesdeIngresos.getText());
        if (desde == null) {
            mostrarMensaje(zonaIngresos, "La fecha debe tener el formato DD/MM/AAAA");
            return;
        }
        try {
            DatosGrafica datos = estadisticas.ingresosPorFuente(desde);
            mostrarGrafica(zonaIngresos, datos, crearBarras(datos));
        } catch (OperacionRechazadaException ex) {
            mostrarMensaje(zonaIngresos, ex.getMessage());
        }
    }

    private void dibujarRanking() {
        if (cmbJugadorRanking.getSelectedItem() == null || cmbDisciplinaRanking.getSelectedItem() == null) {
            mostrarMensaje(zonaRanking, "Sin datos para este filtro");
            return;
        }
        try {
            DatosGrafica datos = estadisticas.evolucionRanking(
                    (String) cmbJugadorRanking.getSelectedItem(),
                    (String) cmbDisciplinaRanking.getSelectedItem(), SEMANAS_RANKING);
            mostrarGrafica(zonaRanking, datos, crearLineas(datos));
        } catch (OperacionRechazadaException ex) {
            mostrarMensaje(zonaRanking, ex.getMessage());
        }
    }

    private void dibujarOcupacion() {
        LocalDate desde = UtilInterfaz.leerFecha(txtDesdeOcupacion.getText());
        LocalDate hasta = UtilInterfaz.leerFecha(txtHastaOcupacion.getText());
        if (cmbDisciplinaOcupacion.getSelectedItem() == null) {
            mostrarMensaje(zonaOcupacion, "Sin datos para este filtro");
            return;
        }
        if (desde == null || hasta == null) {
            mostrarMensaje(zonaOcupacion, "Las fechas deben tener el formato DD/MM/AAAA");
            return;
        }
        try {
            DatosGrafica datos = estadisticas.ocupacionPorFranja(
                    (String) cmbDisciplinaOcupacion.getSelectedItem(), desde, hasta);
            mostrarGrafica(zonaOcupacion, datos, crearBarras(datos));
        } catch (OperacionRechazadaException ex) {
            mostrarMensaje(zonaOcupacion, ex.getMessage());
        }
    }

    // ------------------------------------------------------------
    // Conversión DatosGrafica -> JFreeChart
    // ------------------------------------------------------------

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private JFreeChart crearPastel(DatosGrafica datos) {
        DefaultPieDataset conjunto = new DefaultPieDataset();
        for (PuntoDato p : datos.getPuntos()) {
            if (p.getValor() > 0) { // una categoría en 0 no se dibuja (ni rebanada ni etiqueta)
                conjunto.setValue(p.getEtiqueta(), p.getValor());
            }
        }
        JFreeChart grafica = ChartFactory.createPieChart(datos.getTitulo(), conjunto, true, true, false);
        PiePlot plot = (PiePlot) grafica.getPlot();
        plot.setBackgroundPaint(FONDO);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setSectionPaint("Victorias", AZUL);
        plot.setSectionPaint("Derrotas", AZUL_CLARO);
        plot.setSectionPaint("Empates", VERDE);
        return grafica;
    }

    private JFreeChart crearBarras(DatosGrafica datos) {
        DefaultCategoryDataset conjunto = new DefaultCategoryDataset();
        for (PuntoDato p : datos.getPuntos()) {
            conjunto.addValue(p.getValor(), "Serie", p.getEtiqueta());
        }
        JFreeChart grafica = ChartFactory.createBarChart(datos.getTitulo(), datos.getEtiquetaEjeX(),
                datos.getEtiquetaEjeY(), conjunto, PlotOrientation.VERTICAL, false, true, false);
        CategoryPlot plot = grafica.getCategoryPlot();
        plot.setBackgroundPaint(FONDO);
        plot.setRangeGridlinePaint(CUADRICULA);
        BarRenderer barras = (BarRenderer) plot.getRenderer();
        barras.setBarPainter(new StandardBarPainter()); // barras planas, sin degradado
        barras.setShadowVisible(false);
        barras.setSeriesPaint(0, AZUL);
        // Etiquetas inclinadas para que "06:00-07:00" no se corte
        plot.getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        return grafica;
    }

    private JFreeChart crearLineas(DatosGrafica datos) {
        DefaultCategoryDataset conjunto = new DefaultCategoryDataset();
        for (PuntoDato p : datos.getPuntos()) {
            conjunto.addValue(p.getValor(), "Puntaje", p.getEtiqueta());
        }
        JFreeChart grafica = ChartFactory.createLineChart(datos.getTitulo(), datos.getEtiquetaEjeX(),
                datos.getEtiquetaEjeY(), conjunto, PlotOrientation.VERTICAL, false, true, false);
        CategoryPlot plot = grafica.getCategoryPlot();
        plot.setBackgroundPaint(FONDO);
        plot.setRangeGridlinePaint(CUADRICULA);
        // El eje Y no tiene que empezar en 0: así se nota la variación del puntaje
        ((NumberAxis) plot.getRangeAxis()).setAutoRangeIncludesZero(false);
        LineAndShapeRenderer linea = (LineAndShapeRenderer) plot.getRenderer();
        linea.setSeriesPaint(0, AZUL);
        linea.setSeriesStroke(0, new BasicStroke(3f));
        linea.setSeriesShapesVisible(0, true);
        return grafica;
    }

    // ------------------------------------------------------------
    // Mostrar el resultado en la zona de la pestaña
    // ------------------------------------------------------------

    private void mostrarGrafica(JPanel zona, DatosGrafica datos, JFreeChart grafica) {
        if (datos.estaVacia() || (datos.total() == 0 && esPastel(grafica))) {
            mostrarMensaje(zona, "Sin datos para este filtro");
            return;
        }
        zona.removeAll();
        zona.add(new ChartPanel(grafica), BorderLayout.CENTER);
        zona.revalidate();
        zona.repaint();
    }

    private boolean esPastel(JFreeChart grafica) {
        return grafica.getPlot() instanceof org.jfree.chart.plot.PiePlot;
    }

    private void mostrarMensaje(JPanel zona, String mensaje) {
        JLabel etiqueta = new JLabel(mensaje, SwingConstants.CENTER);
        etiqueta.setFont(new Font("SansSerif", Font.ITALIC, 16));
        etiqueta.setForeground(Color.GRAY);
        zona.removeAll();
        zona.add(etiqueta, BorderLayout.CENTER);
        zona.revalidate();
        zona.repaint();
    }
}
