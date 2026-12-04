package comercio;

import java.util.ArrayList;
import java.util.List;

import fachada.OperacionRechazadaException;

/**
 * Guarda las sugerencias de productos y aplica sus reglas (HU-ADM-03).
 * Crear el producto cuando se aprueba lo hace OperacionesComercio, que es
 * quien tiene la cafetería y el inventario.
 */
public class GestorSugerencias {

    private final List<SugerenciaProducto> sugerencias = new ArrayList<>();

    public List<SugerenciaProducto> getSugerencias() {
        return sugerencias;
    }

    /** La usa la persistencia al cargar las sugerencias guardadas. */
    public void agregar(SugerenciaProducto sugerencia) {
        if (sugerencia != null) {
            sugerencias.add(sugerencia);
        }
    }

    /**
     * @param alergenos null = el empleado no los declaró; lista vacía = declara que no tiene.
     *                  Solo aplica a los snacks.
     */
    public SugerenciaProducto crear(String loginEmpleado, String tipo, String nombre, double precio,
            String categoria, List<String> alergenos) {
        if (!SugerenciaProducto.SNACK.equals(tipo) && !SugerenciaProducto.ARTICULO.equals(tipo)) {
            throw new OperacionRechazadaException("El tipo de sugerencia debe ser SNACK o ARTICULO.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new OperacionRechazadaException("La sugerencia necesita un nombre.");
        }
        if (precio <= 0) {
            throw new OperacionRechazadaException("El precio debe ser mayor que cero.");
        }
        boolean articulo = SugerenciaProducto.ARTICULO.equals(tipo);
        if (articulo && (categoria == null || categoria.trim().isEmpty())) {
            throw new OperacionRechazadaException("Un artículo de tienda necesita categoría.");
        }
        SugerenciaProducto s = new SugerenciaProducto(siguienteId(), tipo, loginEmpleado, nombre.trim(), precio,
                articulo ? categoria.trim() : "-");
        if (articulo) {
            s.marcarAlergenosDeclarados(true);
        } else if (alergenos != null) {
            s.declararAlergenos(alergenos);
        }
        sugerencias.add(s);
        return s;
    }

    public SugerenciaProducto buscar(String id) {
        for (SugerenciaProducto s : sugerencias) {
            if (s.getId().equalsIgnoreCase(id == null ? "" : id.trim())) {
                return s;
            }
        }
        return null;
    }

    public List<SugerenciaProducto> pendientes() {
        List<SugerenciaProducto> lista = new ArrayList<>();
        for (SugerenciaProducto s : sugerencias) {
            if (s.estaPendiente()) {
                lista.add(s);
            }
        }
        return lista;
    }

    public List<SugerenciaProducto> de(String loginEmpleado) {
        List<SugerenciaProducto> lista = new ArrayList<>();
        for (SugerenciaProducto s : sugerencias) {
            if (s.getLoginEmpleado().equals(loginEmpleado)) {
                lista.add(s);
            }
        }
        return lista;
    }

    /** La sugerencia con ese id, que debe existir y seguir pendiente. */
    public SugerenciaProducto pendiente(String id) {
        SugerenciaProducto s = buscar(id);
        if (s == null) {
            throw new OperacionRechazadaException("La sugerencia " + id + " no existe.");
        }
        if (!s.estaPendiente()) {
            throw new OperacionRechazadaException("La sugerencia " + s.getId() + " ya fue resuelta ("
                    + s.getEstado() + ").");
        }
        return s;
    }

    /** El empleado que la hizo completa los alérgenos de su snack mientras sigue pendiente. */
    public void completarAlergenos(String loginEmpleado, String id, List<String> alergenos) {
        SugerenciaProducto s = pendiente(id);
        if (!s.getLoginEmpleado().equals(loginEmpleado)) {
            throw new OperacionRechazadaException("Solo quien hizo la sugerencia puede completarla.");
        }
        if (!s.esSnack()) {
            throw new OperacionRechazadaException("Solo los snacks llevan alérgenos.");
        }
        if (alergenos == null) {
            throw new OperacionRechazadaException("Debe declarar los alérgenos (o indicar que no tiene).");
        }
        s.declararAlergenos(alergenos);
    }

    private String siguienteId() {
        int n = sugerencias.size() + 1;
        while (buscar("G" + n) != null) {
            n++;
        }
        return "G" + n;
    }
}
