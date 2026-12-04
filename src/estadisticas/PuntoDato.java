package estadisticas;

/** Un punto de una gráfica: una etiqueta (categoría, semana, franja…) y su valor. */
public class PuntoDato {

    private final String etiqueta;
    private final double valor;

    public PuntoDato(String etiqueta, double valor) {
        this.etiqueta = etiqueta;
        this.valor = valor;
    }

    public String getEtiqueta() { return etiqueta; }
    public double getValor() { return valor; }
}
