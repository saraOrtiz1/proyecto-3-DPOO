package fachada;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import deportivo.Disciplina;
import deportivo.GestorInstalacion;
import deportivo.GestorTorneos;
import estadisticas.CalculadorIngresos;
import estadisticas.CalculadorOcupacion;
import estadisticas.CalculadorResultados;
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
    private final GestorTorneos torneos; // puede ser null en pruebas: entonces el pastel es de prueba
    private final GestorInstalacion instalaciones; // puede ser null en pruebas
    private final CalculadorOcupacion calculadorOcupacion = new CalculadorOcupacion();
    private final CalculadorResultados calculadorResultados = new CalculadorResultados();
    private final EstadisticasDemo pendientes = new EstadisticasDemo(); // se quita al terminar

    public EstadisticasServicio(OperacionesComercio comercio) {
        this(comercio, new HistorialRanking());
    }

    public EstadisticasServicio(OperacionesComercio comercio, HistorialRanking historial) {
        this(comercio, historial, null);
    }

    public EstadisticasServicio(OperacionesComercio comercio, HistorialRanking historial, GestorTorneos torneos) {
        this(comercio, historial, torneos, null);
    }

    public EstadisticasServicio(OperacionesComercio comercio, HistorialRanking historial, GestorTorneos torneos,
            GestorInstalacion instalaciones) {
        this.comercio = comercio;
        this.historial = historial;
        this.torneos = torneos;
        this.instalaciones = instalaciones;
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

    @Override
    public DatosGrafica distribucionResultados(String participante, String tipoCompetencia) {
        if (torneos == null) {
            return pendientes.distribucionResultados(participante, tipoCompetencia);
        }
        if (participante == null || participante.trim().isEmpty()) {
            throw new OperacionRechazadaException("Debe indicar el jugador o equipo.");
        }
        if (tipoCompetencia == null || !CalculadorResultados.TIPOS.contains(tipoCompetencia)) {
            throw new OperacionRechazadaException("El tipo de competencia \"" + tipoCompetencia + "\" no es válido.");
        }
        return calculadorResultados.distribucion(torneos.listar(), participante.trim(), tipoCompetencia);
    }

    @Override
    public List<String> listarParticipantesConResultados() {
        if (torneos == null) {
            return pendientes.listarParticipantesConResultados();
        }
        return calculadorResultados.participantesConResultados(torneos.listar());
    }

    @Override
    public List<String> listarTiposDeCompetencia() { return CalculadorResultados.TIPOS; }

    @Override
    public DatosGrafica ocupacionPorFranja(String disciplina, LocalDate desde, LocalDate hasta) {
        if (instalaciones == null) {
            return pendientes.ocupacionPorFranja(disciplina, desde, hasta);
        }
        if (desde == null || hasta == null || hasta.isBefore(desde)) {
            throw new OperacionRechazadaException("El rango de fechas no es válido.");
        }
        Disciplina d = instalaciones.buscarDisciplina(disciplina); // rechaza si no existe
        return calculadorOcupacion.ocupacionPorFranja(instalaciones.getReservasActivas(), d.getNombre(), desde, hasta);
    }

    @Override
    public List<String> listarDisciplinasReservables() {
        if (instalaciones == null) {
            return pendientes.listarDisciplinasReservables();
        }
        List<String> nombres = new ArrayList<>();
        for (Disciplina d : instalaciones.getDisciplinas()) {
            nombres.add(d.getNombre());
        }
        return nombres;
    }

    // ---- TODAVÍA DE PRUEBA (solo cuando se crea sin los datos reales, en pruebas)
}
