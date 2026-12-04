package estadisticas;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import deportivo.Encuentro;
import deportivo.EquipoTorneo;
import deportivo.ParticipanteTorneo;
import deportivo.Torneo;
import deportivo.TorneoCompetitivo;
import autenticacion.Usuario;

/**
 * Victorias, derrotas y empates de un jugador o equipo en los torneos (gráfica de pastel).
 * Cuenta solo los encuentros ya jugados. Un jugador se identifica por su usuario (login) y
 * un equipo por su nombre; una pareja cuenta para cada uno de sus dos integrantes.
 */
public class CalculadorResultados {

    public static final String TODAS = "TODAS";
    public static final String COMPETITIVO = "COMPETITIVO";
    public static final String RECREATIVO = "RECREATIVO";
    public static final List<String> TIPOS = List.of(TODAS, COMPETITIVO, RECREATIVO);

    /**
     * Tres puntos, siempre en este orden: "Victorias", "Derrotas", "Empates".
     * Si el participante no jugó ningún encuentro con ese filtro, la gráfica viene vacía.
     */
    public DatosGrafica distribucion(List<Torneo> torneos, String participante, String tipoCompetencia) {
        int victorias = 0;
        int derrotas = 0;
        int empates = 0;
        for (Torneo t : torneos) {
            if (!cumpleTipo(t, tipoCompetencia)) {
                continue;
            }
            for (Encuentro e : t.getEncuentros()) {
                if (!e.isJugado() || e.esDescanso()) {
                    continue;
                }
                boolean local = esDe(e.getLocal(), participante);
                boolean visitante = esDe(e.getVisitante(), participante);
                if (!local && !visitante) {
                    continue;
                }
                if (e.getMarcadorLocal() == e.getMarcadorVisitante()) {
                    empates++;
                } else if ((e.getMarcadorLocal() > e.getMarcadorVisitante()) == local) {
                    victorias++;
                } else {
                    derrotas++;
                }
            }
        }
        String titulo = "Resultados de " + participante;
        if (victorias + derrotas + empates == 0) {
            return new DatosGrafica(titulo, "Resultado", "Partidos", List.of());
        }
        return new DatosGrafica(titulo, "Resultado", "Partidos", List.of(
                new PuntoDato("Victorias", victorias),
                new PuntoDato("Derrotas", derrotas),
                new PuntoDato("Empates", empates)));
    }

    /** Jugadores (por usuario) y equipos (por nombre) que ya jugaron al menos un encuentro. */
    public List<String> participantesConResultados(List<Torneo> torneos) {
        TreeSet<String> nombres = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Torneo t : torneos) {
            for (Encuentro e : t.getEncuentros()) {
                if (!e.isJugado() || e.esDescanso()) {
                    continue;
                }
                agregar(nombres, e.getLocal());
                agregar(nombres, e.getVisitante());
            }
        }
        return new ArrayList<>(nombres);
    }

    private void agregar(TreeSet<String> nombres, ParticipanteTorneo p) {
        if (p instanceof EquipoTorneo) {
            nombres.add(p.darNombre());
        } else {
            for (Usuario u : p.darIntegrantes()) {
                nombres.add(u.getLogin());
            }
        }
    }

    private boolean esDe(ParticipanteTorneo p, String participante) {
        if (p == null) {
            return false;
        }
        if (p instanceof EquipoTorneo) {
            return p.darNombre().equalsIgnoreCase(participante);
        }
        return p.contiene(participante);
    }

    private boolean cumpleTipo(Torneo t, String tipo) {
        if (COMPETITIVO.equals(tipo)) {
            return t instanceof TorneoCompetitivo;
        }
        if (RECREATIVO.equals(tipo)) {
            return !(t instanceof TorneoCompetitivo);
        }
        return true;
    }
}
