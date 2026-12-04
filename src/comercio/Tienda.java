package comercio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Una tienda del club. Cada tienda tiene su propio inventario: un producto
 * "está" en una tienda si ella lo vende.
 */
public class Tienda {

    private final String nombre;
    private final UbicacionInventario ubicacion;
    private final Map<String, Producto> productos = new LinkedHashMap<>();

    public Tienda(String nombre) {
        this.nombre = nombre.trim();
        this.ubicacion = new UbicacionInventario(this.nombre);
    }

    public String getNombre() {
        return nombre;
    }

    public UbicacionInventario getUbicacion() {
        return ubicacion;
    }

    public boolean tiene(String nombreProducto) {
        return productos.containsKey(clave(nombreProducto));
    }

    public Producto buscar(String nombreProducto) {
        return productos.get(clave(nombreProducto));
    }

    /** Agrega el producto a esta tienda y lo ubica aquí. */
    public void agregar(Producto producto) {
        producto.setUbicacionInventario(ubicacion);
        productos.put(clave(producto.getNombre()), producto);
    }

    public Producto quitar(String nombreProducto) {
        return productos.remove(clave(nombreProducto));
    }

    public List<Producto> getProductos() {
        return new ArrayList<>(productos.values());
    }

    private String clave(String nombreProducto) {
        return nombreProducto == null ? "" : nombreProducto.trim().toLowerCase();
    }
}
