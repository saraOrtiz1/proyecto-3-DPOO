package fachada;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import deportivo.GestorInstalacion;
import estadisticas.DatosGrafica;
import estadisticas.PuntoDato;

/**
 * Implementación de PRUEBA de FachadaEstadisticas: devuelve datos inventados pero con la
 * forma exacta que promete el contrato. Sirve para que la interfaz Swing se construya y
 * se pruebe sin esperar a la lógica real. Los mismos datos salen siempre para los mismos
 * parámetros. Cuando la lógica real esté lista, la interfaz solo cambia esta clase por la real.
 */
public class EstadisticasDemo implements FachadaEstadisticas {

    private static final List<String> PARTICIPANTES = List.of("socio1", "socio2", "socio3", "socio4");
    private static final List<String> DISCIPLINAS_RANKING = List.of("Tenis", "Pádel", "Tenis de mesa");
    private static final List<String> DISCIPLINAS_RESERVABLES = List.of("Pádel", "Tenis", "Tenis de mesa");
    private static final List<String> TIPOS = List.of("TODAS", "COMPETITIVO", "RECREATIVO");

    @Override
    public List<String> listarParticipantesConResultados() { return PARTICIPANTES; }

    @Override
    public List<String> listarDisciplinasConRanking() { return DISCIPLINAS_RANKING; }

    @Override
    public List<String> listarDisciplinasReservables() { return DISCIPLINAS_RESERVABLES; }

    @Override
    public List<String> listarTiposDeCompetencia() { return TIPOS; }

    @Override
    public DatosGrafica distribucionResultados(String participante, String tipoCompetencia) {
        exigir(PARTICIPANTES, participante, "El participante");
        exigir(TIPOS, tipoCompetencia, "El tipo de competencia");
        Random r = new Random((participante + tipoCompetencia).hashCode());
        return new DatosGrafica("Resultados de " + participante, "Resultado", "Partidos", List.of(
                new PuntoDato("Victorias", 4 + r.nextInt(8)),
                new PuntoDato("Derrotas", 2 + r.nextInt(6)),
                new PuntoDato("Empates", r.nextInt(4))));
    }

    @Override
    public DatosGrafica ingresosPorFuente(LocalDate desde) {
        if (desde == null) {
            throw new OperacionRechazadaException("Debe indicar la fecha de inicio del rango.");
        }
        Random r = new Random(desde.toEpochDay());
        return new DatosGrafica("Ingresos netos del " + desde + " al " + desde.plusDays(4), "Fuente", "Pesos", List.of(
                new PuntoDato("Tienda", 400000 + r.nextInt(300000)),
                new PuntoDato("Cafetería", 150000 + r.nextInt(150000)),
                new PuntoDato("Mensualidades", 900000 + r.nextInt(500000))));
    }

    @Override
    public DatosGrafica evolucionRanking(String jugador, String disciplina, int semanas) {
        exigir(PARTICIPANTES, jugador, "El jugador");
        exigir(DISCIPLINAS_RANKING, disciplina, "La disciplina");
        if (semanas < 1) {
            throw new OperacionRechazadaException("Debe pedir al menos una semana.");
        }
        Random r = new Random((jugador + disciplina).hashCode());
        List<PuntoDato> puntos = new ArrayList<>();
        int puntaje = 1000;
        for (int s = 1; s <= semanas; s++) {
            puntaje += r.nextInt(41) - 15;
            puntos.add(new PuntoDato("Semana " + s, puntaje));
        }
        return new DatosGrafica("Ranking de " + jugador + " en " + disciplina, "Semana", "Puntaje", puntos);
    }

    @Override
    public DatosGrafica ocupacionPorFranja(String disciplina, LocalDate desde, LocalDate hasta) {
        exigir(DISCIPLINAS_RESERVABLES, disciplina, "La disciplina");
        if (desde == null || hasta == null || hasta.isBefore(desde)) {
            throw new OperacionRechazadaException("El rango de fechas no es válido.");
        }
        Random r = new Random((disciplina + desde).hashCode());
        List<PuntoDato> puntos = new ArrayList<>();
        for (String franja : GestorInstalacion.FRANJAS) {
            puntos.add(new PuntoDato(franja, r.nextInt(12)));
        }
        return new DatosGrafica("Ocupación de " + disciplina + " por franja", "Franja horaria", "Reservas", puntos);
    }

    private void exigir(List<String> validos, String valor, String que) {
        if (valor == null || !validos.contains(valor)) {
            throw new OperacionRechazadaException(que + " \"" + valor + "\" no es válido.");
        }
    }
}
