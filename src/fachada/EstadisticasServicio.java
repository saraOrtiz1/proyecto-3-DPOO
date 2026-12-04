package fachada;

import java.time.LocalDate;
import java.util.List;

import estadisticas.CalculadorIngresos;
import estadisticas.DatosGrafica;

/**
 * Implementación REAL de FachadaEstadisticas, que se va construyendo gráfica por gráfica.
 * Hoy los ingresos ya salen de los datos reales (ventas y mensualidades). Las demás gráficas y
 * los filtros todavía responden con los datos de prueba de EstadisticasDemo, y se irán
 * reemplazando a medida que existan sus datos (resultados, ranking, reservas).
 */
public class EstadisticasServicio implements FachadaEstadisticas {

    private final OperacionesComercio comercio;
    private final CalculadorIngresos calculadorIngresos = new CalculadorIngresos();
    private final EstadisticasDemo pendientes = new EstadisticasDemo(); // se quita al terminar

    public EstadisticasServicio(OperacionesComercio comercio) {
        this.comercio = comercio;
    }

    // ---- REAL
    @Override
    public DatosGrafica ingresosPorFuente(LocalDate desde) {
        if (desde == null) {
            throw new OperacionRechazadaException("Debe indicar la fecha de inicio del rango.");
        }
        return calculadorIngresos.ingresosPorFuente(comercio.darVentas(), comercio.darPagosMensualidad(), desde);
    }

    // ---- TODAVÍA DE PRUEBA
    @Override
    public List<String> listarParticipantesConResultados() { return pendientes.listarParticipantesConResultados(); }

    @Override
    public List<String> listarDisciplinasConRanking() { return pendientes.listarDisciplinasConRanking(); }

    @Override
    public List<String> listarDisciplinasReservables() { return pendientes.listarDisciplinasReservables(); }

    @Override
    public List<String> listarTiposDeCompetencia() { return pendientes.listarTiposDeCompetencia(); }

    @Override
    public DatosGrafica distribucionResultados(String participante, String tipoCompetencia) {
        return pendientes.distribucionResultados(participante, tipoCompetencia);
    }

    @Override
    public DatosGrafica evolucionRanking(String jugador, String disciplina, int semanas) {
        return pendientes.evolucionRanking(jugador, disciplina, semanas);
    }

    @Override
    public DatosGrafica ocupacionPorFranja(String disciplina, LocalDate desde, LocalDate hasta) {
        return pendientes.ocupacionPorFranja(disciplina, desde, hasta);
    }
}
