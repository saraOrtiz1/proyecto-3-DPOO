package comercio;

import java.util.ArrayList;
import java.util.List;

/**
 * Sugerencia de un empleado para agregar un snack (cafetería) o un artículo
 * (tienda) al catálogo del club. Nace PENDIENTE y la resuelve el administrador
 * (HU-ADM-03).
 */
public class SugerenciaProducto {

    public static final String SNACK = "SNACK";
    public static final String ARTICULO = "ARTICULO";

    public static final String PENDIENTE = "PENDIENTE";
    public static final String APROBADA = "APROBADA";
    public static final String RECHAZADA = "RECHAZADA";

    private final String id;
    private final String tipo;
    private final String loginEmpleado;
    private final String nombre;
    private final double precio;
    private final String categoria;
    private final List<Alergeno> alergenos = new ArrayList<>();
    private boolean alergenosDeclarados;
    private String estado = PENDIENTE;

    public SugerenciaProducto(String id, String tipo, String loginEmpleado, String nombre, double precio,
            String categoria) {
        this.id = id;
        this.tipo = tipo;
        this.loginEmpleado = loginEmpleado;
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    public String getId() { return id; }
    public String getTipo() { return tipo; }
    public String getLoginEmpleado() { return loginEmpleado; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public String getCategoria() { return categoria; }
    public List<Alergeno> getAlergenos() { return alergenos; }
    public boolean alergenosDeclarados() { return alergenosDeclarados; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public boolean estaPendiente() {
        return PENDIENTE.equals(estado);
    }

    public boolean esSnack() {
        return SNACK.equals(tipo);
    }

    /**
     * Declara los alérgenos del snack. Una lista vacía significa "declaro que no
     * tiene ninguno"; es distinto de no haber declarado nada.
     */
    public void declararAlergenos(List<String> nombres) {
        alergenos.clear();
        for (String n : nombres) {
            if (n != null && !n.trim().isEmpty()) {
                alergenos.add(new Alergeno(n.trim()));
            }
        }
        alergenosDeclarados = true;
    }

    public void marcarAlergenosDeclarados(boolean declarados) {
        this.alergenosDeclarados = declarados;
    }

    public String textoAlergenos() {
        if (!alergenosDeclarados) {
            return "SIN DECLARAR";
        }
        if (alergenos.isEmpty()) {
            return "ninguno";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < alergenos.size(); i++) {
            sb.append(i == 0 ? "" : ", ").append(alergenos.get(i).getNombre());
        }
        return sb.toString();
    }
}
