package fachada;

import java.time.LocalDate;
import java.util.List;

import estadisticas.CalculadorIngresos;
import estadisticas.DatosGrafica;
import estadisticas.HistorialRanking;

/**
 * Implementación REAL de FachadaEstadisticas, que se va construyendo gráfica por gráfica.
 * Hoy los ingresos ya salen de los datos reales (ventas y mensualidades). Las demás gráficas y
 * los filtros todavía responden con los datos de prueba de EstadisticasDemo, y se irán
 * reemplazando a medida que existan sus datos (resultados, ranking, reservas).
 */
public class EstadisticasServicio implements FachadaEstadisticas {

    private final OperacionesComercio comercio;
    private final CalculadorIngresos calculadorIngresos = new CalculadorIngresos();
    private final HistorialRanking historial;
    private final EstadisticasDemo pendientes = new EstadisticasDemo(); // se quita al terminar

    public EstadisticasServicio(OperacionesComercio comercio) {
        this(comercio, new HistorialRanking());
    }

    public EstadisticasServicio(OperacionesComercio comercio, HistorialRanking historial) {
        this.comercio = comercio;
        this.historial = historial;
    }

    // ---- REAL
    @Override
    public DatosGrafica ingresosPorFuente(LocalDate desde) {
        if (desde == null) {
            throw new OperacionRechazadaException("Debe indicar la fecha de inicio del rango.");
        }
        return calculadorIngresos.ingresosPorFuente(comercio.darVentas(), comercio.darPagosMensualidad(), desde);
    }

    @Override
    public DatosGrafica evolucionRanking(String jugador, String disciplina, int semanas) {
        if (jugador == null || jugador.trim().isEmpty()) {
            throw new OperacionRechazadaException("Debe indicar el jugador.");
        }
        if (disciplina == null || disciplina.trim().isEmpty()) {
            throw new OperacionRechazadaException("Debe indicar la disciplina.");
        }
        if (semanas < 1) {
            throw new OperacionRechazadaException("Debe pedir al menos una semana.");
        }
        return historial.evolucion(jugador.trim(), disciplina.trim(), semanas);
    }

    @Override
    public List<String> listarDisciplinasConRanking() {
        return historial.disciplinas();
    }

    // ---- TODAVÍA DE PRUEBA
    @Override
    public List<String> listarParticipantesConResultados() { return pendientes.listarParticipantesConResultados(); }

    @Override
    public List<String> listarDisciplinasReservables() { return pendientes.listarDisciplinasReservables(); }

    @Override
    public List<String> listarTiposDeCompetencia() { return pendientes.listarTiposDeCompetencia(); }

    @Override
    public DatosGrafica distribucionResultados(String participante, String tipoCompetencia) {
        return pendientes.distribucionResultados(participante, tipoCompetencia);
    }

    @Override
    public DatosGrafica ocupacionPorFranja(String disciplina, LocalDate desde, LocalDate hasta) {
        return pendientes.ocupacionPorFranja(disciplina, desde, hasta);
    }
}
