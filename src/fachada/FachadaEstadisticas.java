package fachada;

import java.time.LocalDate;
import java.util.List;

import estadisticas.DatosGrafica;

/**
 * Contrato entre la interfaz gráfica (Swing) y la lógica para las gráficas del administrador.
 * La interfaz solo llama estos métodos; la lógica decide cómo calcular los datos.
 *
 * Reglas comunes a todos los métodos:
 * - Devuelven siempre un DatosGrafica (nunca null). Si no hay datos, viene vacío.
 * - Si un parámetro no es válido (participante o disciplina que no existe, fecha nula…),
 *   lanzan OperacionRechazadaException con un mensaje que la interfaz puede mostrar.
 * - Los métodos "listar..." llenan las listas desplegables de los filtros.
 */
public interface FachadaEstadisticas {

    // ------------------------------------------------------------
    // Opciones para los filtros
    // ------------------------------------------------------------

    /** Jugadores o equipos que tienen resultados, para el filtro del pastel y del ranking. */
    List<String> listarParticipantesConResultados();

    /** Disciplinas individuales que tienen ranking (por ejemplo "Tenis", "Pádel"). */
    List<String> listarDisciplinasConRanking();

    /** Disciplinas con instalaciones reservables, para el filtro de la gráfica de ocupación. */
    List<String> listarDisciplinasReservables();

    /** "TODAS", "COMPETITIVO" y "RECREATIVO": el tipo de competencia del filtro del pastel. */
    List<String> listarTiposDeCompetencia();

    // ------------------------------------------------------------
    // Gráficas
    // ------------------------------------------------------------

    /**
     * PASTEL: distribución de resultados de un jugador o equipo en la temporada.
     * Puntos, en este orden y con estas etiquetas exactas: "Victorias", "Derrotas", "Empates".
     * @param tipoCompetencia "TODAS", "COMPETITIVO" o "RECREATIVO".
     */
    DatosGrafica distribucionResultados(String participante, String tipoCompetencia);

    /**
     * BARRAS: ingresos netos (ya descontados los impuestos) en un rango de 5 días: desde
     * la fecha dada hasta cuatro días después, ambos incluidos.
     * Puntos, en este orden y con estas etiquetas exactas: "Tienda", "Cafetería", "Mensualidades".
     * El valor está en pesos.
     */
    DatosGrafica ingresosPorFuente(LocalDate desde);

    /**
     * LÍNEAS: evolución del puntaje de ranking de un jugador de una disciplina individual.
     * Un punto por semana, en orden cronológico, con etiquetas "Semana 1", "Semana 2"…
     * (la más antigua primero). Devuelve a lo sumo las últimas {@code semanas} semanas.
     */
    DatosGrafica evolucionRanking(String jugador, String disciplina, int semanas);

    /**
     * COMPLEMENTARIA, BARRAS: ocupación de las instalaciones de una disciplina por franja
     * horaria, es decir, cuántas reservas hubo en cada franja entre las dos fechas (ambas incluidas).
     * Un punto por franja, con la etiqueta de la franja ("06:00-07:00"…), de la más temprana a la más tarde.
     */
    DatosGrafica ocupacionPorFranja(String disciplina, LocalDate desde, LocalDate hasta);
}
