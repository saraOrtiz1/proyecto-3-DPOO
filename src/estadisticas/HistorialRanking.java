package estadisticas;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Historial del puntaje de ranking de cada jugador por disciplina. Cada vez que se registra
 * un resultado se guarda el puntaje que quedó; de ahí sale la gráfica de líneas por semana.
 * No lee archivos: la persistencia lo llena y lo guarda.
 */
public class HistorialRanking {

    private final List<RegistroRanking> registros = new ArrayList<>();

    public List<RegistroRanking> getRegistros() {
        return registros;
    }

    public void registrar(String login, String disciplina, LocalDate fecha, int puntaje) {
        registros.add(new RegistroRanking(login, disciplina, fecha, puntaje));
    }

    /** Disciplinas que tienen al menos un registro, en orden alfabético. */
    public List<String> disciplinas() {
        TreeSet<String> nombres = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (RegistroRanking r : registros) {
            nombres.add(r.getDisciplina());
        }
        return new ArrayList<>(nombres);
    }

    /**
     * Un punto por semana (de lunes a domingo), con el último puntaje de esa semana. Si el jugador
     * no jugó en una semana, conserva el puntaje de la anterior. Devuelve como máximo las últimas
     * {@code semanas} semanas, de la más antigua a la más reciente, etiquetadas "Semana 1", "Semana 2"…
     * Sin registros del jugador en esa disciplina, la gráfica viene vacía.
     */
    public DatosGrafica evolucion(String login, String disciplina, int semanas) {
        List<RegistroRanking> propios = new ArrayList<>();
        for (RegistroRanking r : registros) {
            if (r.getLogin().equals(login) && r.getDisciplina().equalsIgnoreCase(disciplina)) {
                propios.add(r);
            }
        }
        String titulo = "Ranking de " + login + " en " + disciplina;
        if (propios.isEmpty()) {
            return new DatosGrafica(titulo, "Semana", "Puntaje", List.of());
        }

        LocalDate primera = lunes(propios.get(0).getFecha());
        LocalDate ultima = primera;
        for (RegistroRanking r : propios) {
            if (lunes(r.getFecha()).isBefore(primera)) primera = lunes(r.getFecha());
            if (lunes(r.getFecha()).isAfter(ultima)) ultima = lunes(r.getFecha());
        }
        int total = (int) ChronoUnit.WEEKS.between(primera, ultima) + 1;

        int[] puntajePorSemana = new int[total];
        boolean[] hayDato = new boolean[total];
        // Los registros están en el orden en que ocurrieron; el último de la semana es el que vale
        for (RegistroRanking r : propios) {
            int i = (int) ChronoUnit.WEEKS.between(primera, lunes(r.getFecha()));
            puntajePorSemana[i] = r.getPuntaje();
            hayDato[i] = true;
        }
        for (int i = 1; i < total; i++) {
            if (!hayDato[i]) {
                puntajePorSemana[i] = puntajePorSemana[i - 1];
            }
        }

        int desde = Math.max(0, total - semanas);
        List<PuntoDato> puntos = new ArrayList<>();
        for (int i = desde; i < total; i++) {
            puntos.add(new PuntoDato("Semana " + (i - desde + 1), puntajePorSemana[i]));
        }
        return new DatosGrafica(titulo, "Semana", "Puntaje", puntos);
    }

    private LocalDate lunes(LocalDate fecha) {
        return fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
