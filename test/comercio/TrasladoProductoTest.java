package comercio;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import fachada.OperacionRechazadaException;
import fachada.OperacionesComercio;

/**
 * HU-ADM-01: trasladar un producto entre tiendas del club.
 * Prueban el inventario directamente y por OperacionesComercio, que es lo que usa la consola.
 */
public class TrasladoProductoTest {

    private Inventario inventario() {
        Inventario inv = new Inventario();
        inv.agregarProducto("Norte", new Producto("Raqueta", "Raquetas", 200000, 5));
        inv.agregarProducto("Norte", new Producto("Pelotas", "Pelotas", 5000, 20));
        inv.agregarProducto("Sur", new Producto("Pelotas", "Pelotas", 5000, 12));
        inv.agregarProducto("Sur", new Producto("Toalla", "Accesorios", 25000, 15));
        return inv;
    }

    // ---- CA-1: está en el origen y no en el destino -> deja de venderse en el origen y se vende en el destino

    @Test
    public void testCA1TrasladoExitoso() {
        Inventario inv = inventario();
        inv.trasladar("Raqueta", "Norte", "Sur");

        assertFalse(inv.buscarTienda("Norte").tiene("Raqueta"));
        assertTrue(inv.buscarTienda("Sur").tiene("Raqueta"));
        // Se lleva sus existencias y su ubicación
        Producto movido = inv.buscarTienda("Sur").buscar("Raqueta");
        assertEquals(5, movido.getCantidadDisponible());
        assertEquals("Sur", movido.getUbicacionInventario().getNombre());
    }

    @Test
    public void testCA1NoDifiereEntreMayusculasYEspacios() {
        Inventario inv = inventario();
        inv.trasladar("  raqueta ", "NORTE", "sur");
        assertTrue(inv.buscarTienda("Sur").tiene("Raqueta"));
    }

    // ---- CA-2: el producto no está en el origen -> se rechaza y todo queda igual

    @Test
    public void testCA2ProductoQueNoEstaEnElOrigen() {
        Inventario inv = inventario();
        OperacionRechazadaException ex = assertThrows(OperacionRechazadaException.class,
                () -> inv.trasladar("Toalla", "Norte", "Sur"));
        assertTrue(ex.getMessage().contains("no está en la tienda Norte"));
        assertEquals(2, inv.buscarTienda("Norte").getProductos().size());
        assertEquals(2, inv.buscarTienda("Sur").getProductos().size());
    }

    @Test
    public void testCA2ProductoQueNoExisteEnNingunaTienda() {
        Inventario inv = inventario();
        assertThrows(OperacionRechazadaException.class, () -> inv.trasladar("Balón", "Norte", "Sur"));
        assertEquals(2, inv.buscarTienda("Norte").getProductos().size());
        assertEquals(2, inv.buscarTienda("Sur").getProductos().size());
    }

    // ---- CA-3: el producto ya está en el destino -> se rechaza y todo queda igual

    @Test
    public void testCA3ProductoYaEstaEnElDestino() {
        Inventario inv = inventario();
        OperacionRechazadaException ex = assertThrows(OperacionRechazadaException.class,
                () -> inv.trasladar("Pelotas", "Norte", "Sur"));
        assertTrue(ex.getMessage().contains("ya se encuentra en la tienda Sur"));
        // Cada tienda conserva sus propias existencias
        assertEquals(20, inv.buscarTienda("Norte").buscar("Pelotas").getCantidadDisponible());
        assertEquals(12, inv.buscarTienda("Sur").buscar("Pelotas").getCantidadDisponible());
    }

    @Test
    public void testNoSePuedeTrasladarALaMismaTienda() {
        Inventario inv = inventario();
        assertThrows(OperacionRechazadaException.class, () -> inv.trasladar("Raqueta", "Norte", "Norte"));
        assertTrue(inv.buscarTienda("Norte").tiene("Raqueta"));
    }

    @Test
    public void testTiendaInexistenteSeRechaza() {
        Inventario inv = inventario();
        assertThrows(OperacionRechazadaException.class, () -> inv.trasladar("Raqueta", "Norte", "Oeste"));
        assertThrows(OperacionRechazadaException.class, () -> inv.trasladar("Raqueta", "Oeste", "Sur"));
        assertTrue(inv.buscarTienda("Norte").tiene("Raqueta"));
    }

    // ---- Lo que ve el cliente: el producto se vende donde está

    private OperacionesComercio comercio() {
        OperacionesComercio c = new OperacionesComercio(null, null, null, null, new RegistroTurnos(), null);
        Producto raqueta = new Producto("Raqueta", "Raquetas", 200000, 5);
        raqueta.setUbicacionInventario(new UbicacionInventario("Norte"));
        c.registrarProducto(raqueta);
        c.registrarProducto(new Producto("Toalla", "Accesorios", 25000, 15)); // sin tienda: va a la principal
        return c;
    }

    @Test
    public void testElProductoApareceEnLaTiendaDeDestinoDespuesDelTraslado() {
        OperacionesComercio c = comercio();
        assertEquals(1, c.listarProductosDeTienda("Norte").size());

        c.trasladarProducto("Raqueta", "Norte", "Tienda principal");

        assertTrue(c.listarProductosDeTienda("Norte").isEmpty());
        assertEquals(2, c.listarProductosDeTienda("Tienda principal").size());
        // El listado de compra muestra la tienda de cada producto
        boolean raquetaEnPrincipal = false;
        for (String linea : c.listarProductos()) {
            if (linea.contains("Raqueta") && linea.contains("Tienda principal")) {
                raquetaEnPrincipal = true;
            }
        }
        assertTrue(raquetaEnPrincipal);
    }

    @Test
    public void testTrasladoRechazadoPorOperacionesNoCambiaNada() {
        OperacionesComercio c = comercio();
        assertThrows(OperacionRechazadaException.class, () -> c.trasladarProducto("Toalla", "Norte", "Tienda principal"));
        assertEquals(1, c.listarProductosDeTienda("Norte").size());
        assertEquals(1, c.listarProductosDeTienda("Tienda principal").size());
    }
}
