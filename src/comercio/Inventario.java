package comercio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import fachada.OperacionRechazadaException;

/**
 * Inventario del club: las tiendas y los productos que vende cada una.
 * Aquí vive el traslado de productos entre tiendas (HU-ADM-01).
 */
public class Inventario {

    private final Map<String, Tienda> tiendas = new LinkedHashMap<>();

    public Inventario() {
    }

    public List<Tienda> getTiendas() {
        return new ArrayList<>(tiendas.values());
    }

    /** Devuelve la tienda con ese nombre; si no existe la crea (la usa la carga de datos). */
    public Tienda tiendaOCrear(String nombre) {
        String clave = clave(nombre);
        Tienda tienda = tiendas.get(clave);
        if (tienda == null) {
            tienda = new Tienda(nombre);
            tiendas.put(clave, tienda);
        }
        return tienda;
    }

    public Tienda buscarTienda(String nombre) {
        Tienda tienda = tiendas.get(clave(nombre));
        if (tienda == null) {
            throw new OperacionRechazadaException("La tienda \"" + nombre + "\" no existe.");
        }
        return tienda;
    }

    public void agregarProducto(String nombreTienda, Producto producto) {
        tiendaOCrear(nombreTienda).agregar(producto);
    }

    /** Todos los productos, tienda por tienda, en un orden estable. */
    public List<Producto> todosLosProductos() {
        List<Producto> todos = new ArrayList<>();
        for (Tienda t : tiendas.values()) {
            todos.addAll(t.getProductos());
        }
        return todos;
    }

    /**
     * Traslada el producto de la tienda de origen a la de destino: deja de
     * venderse en el origen y empieza a venderse en el destino, con sus existencias.
     * Si no se puede, lanza la excepción y ninguno de los dos inventarios cambia.
     */
    public void trasladar(String nombreProducto, String nombreOrigen, String nombreDestino) {
        Tienda origen = buscarTienda(nombreOrigen);
        Tienda destino = buscarTienda(nombreDestino);

        // CA-2: el producto tiene que estar en el origen
        if (!origen.tiene(nombreProducto)) {
            throw new OperacionRechazadaException("El producto \"" + nombreProducto + "\" no está en la tienda "
                    + origen.getNombre() + ", no se puede trasladar.");
        }
        // CA-3: no puede estar ya en el destino (esto cubre también origen = destino)
        if (destino.tiene(nombreProducto)) {
            throw new OperacionRechazadaException("El producto \"" + nombreProducto + "\" ya se encuentra en la tienda "
                    + destino.getNombre() + ", no se puede trasladar.");
        }

        // CA-1
        Producto producto = origen.quitar(nombreProducto);
        destino.agregar(producto);
    }

    private String clave(String nombre) {
        return nombre == null ? "" : nombre.trim().toLowerCase();
    }
}
