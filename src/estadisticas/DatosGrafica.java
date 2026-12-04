package estadisticas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lo que la lógica le entrega a la interfaz para dibujar UNA gráfica.
 * Es una lista de pares (etiqueta, valor) más los textos de título y ejes. La interfaz
 * lo convierte al conjunto de datos de la librería de gráficas (por ejemplo JFreeChart),
 * así la interfaz nunca toca las clases del dominio.
 *
 * Si no hay datos para los filtros elegidos, la lista de puntos viene vacía (nunca null):
 * la interfaz debe mostrar "Sin datos para este filtro".
 */
public class DatosGrafica {

    private final String titulo;
    private final String etiquetaEjeX;
    private final String etiquetaEjeY;
    private final List<PuntoDato> puntos;

    public DatosGrafica(String titulo, String etiquetaEjeX, String etiquetaEjeY, List<PuntoDato> puntos) {
        this.titulo = titulo;
        this.etiquetaEjeX = etiquetaEjeX;
        this.etiquetaEjeY = etiquetaEjeY;
        this.puntos = Collections.unmodifiableList(new ArrayList<>(puntos));
    }

    public String getTitulo() { return titulo; }
    public String getEtiquetaEjeX() { return etiquetaEjeX; }
    public String getEtiquetaEjeY() { return etiquetaEjeY; }
    public List<PuntoDato> getPuntos() { return puntos; }

    public boolean estaVacia() {
        return puntos.isEmpty();
    }

    /** Suma de los valores; sirve para calcular porcentajes en el pastel. */
    public double total() {
        double suma = 0;
        for (PuntoDato p : puntos) {
            suma += p.getValor();
        }
        return suma;
    }
}
