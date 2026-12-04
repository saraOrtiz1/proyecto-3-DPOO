package estadisticas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import deportivo.GestorInstalacion;
import deportivo.ReservaInstalacion;

/**
 * Gráfica complementaria: cuántas reservas tuvo una disciplina en cada franja horaria
 * entre dos fechas (ambas incluidas). Responde a "¿a qué horas se llena el club?", útil
 * para decidir cuándo abrir más instalaciones o programar mantenimiento.
 */
public class CalculadorOcupacion {

    /**
     * Un punto por cada franja del club, de la más temprana a la más tarde, con su número de
     * reservas (0 si no hubo). Si en el rango no hubo ninguna reserva, la gráfica viene vacía.
     */
    public DatosGrafica ocupacionPorFranja(List<ReservaInstalacion> reservas, String disciplina,
            LocalDate desde, LocalDate hasta) {
        List<String> franjas = GestorInstalacion.FRANJAS;
        int[] conteo = new int[franjas.size()];
        int total = 0;
        for (ReservaInstalacion r : reservas) {
            if (!r.getInstalacion().getDisciplina().equalsIgnoreCase(disciplina)) {
                continue;
            }
            // El bloque tiene la forma "AAAA-MM-DD 08:00-09:00"
            String[] partes = r.getBloqueHorario().split(" ");
            LocalDate fecha = LocalDate.parse(partes[0]);
            if (fecha.isBefore(desde) || fecha.isAfter(hasta)) {
                continue;
            }
            int i = franjas.indexOf(partes[1]);
            if (i >= 0) {
                conteo[i]++;
                total++;
            }
        }
        String titulo = "Ocupación de " + disciplina + " por franja";
        if (total == 0) {
            return new DatosGrafica(titulo, "Franja horaria", "Reservas", List.of());
        }
        List<PuntoDato> puntos = new ArrayList<>();
        for (int i = 0; i < franjas.size(); i++) {
            puntos.add(new PuntoDato(franjas.get(i), conteo[i]));
        }
        return new DatosGrafica(titulo, "Franja horaria", "Reservas", puntos);
    }
}
