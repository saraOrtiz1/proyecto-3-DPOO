package fachada;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import comercio.RegistroTurnos;
import comercio.UbicacionInventario;
import comercio.Producto;

/**
 * HU-ADM-03: el administrador aprueba o rechaza las sugerencias de nuevos artículos y snacks.
 */
public class SugerenciasProductoTest {

    private OperacionesComercio comercio() {
        OperacionesComercio c = new OperacionesComercio(null, null, null, null, new RegistroTurnos(), null);
        Producto p = new Producto("Toalla", "Accesorios", 25000, 15);
        p.setUbicacionInventario(new UbicacionInventario("Norte"));
        c.registrarProducto(p);
        return c;
    }

    private boolean cafeteriaTiene(OperacionesComercio c, String nombre) {
        for (String linea : c.listarAlimentos()) {
            if (linea.contains(nombre)) {
                return true;
            }
        }
        return false;
    }

    // ---- CA-1: snack con alérgenos declarados -> al aprobarlo se crea y queda disponible para la venta

    @Test
    public void testCA1AprobarSnackConAlergenosCreaElProducto() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "SNACK", "Barra de granola", 4000, null,
                List.of("gluten", "maní"));
        assertFalse(cafeteriaTiene(c, "Barra de granola"));

        c.aprobarSugerencia(id, null, 0);

        assertTrue(cafeteriaTiene(c, "Barra de granola"));
        assertTrue(c.listarMisSugerencias("entrenador1").get(0).endsWith("APROBADA"));
        assertTrue(c.listarSugerenciasPendientes().isEmpty());
        // y el snack conserva sus alérgenos
        assertTrue(c.listarMisSugerencias("entrenador1").get(0).contains("gluten, maní"));
    }

    @Test
    public void testSnackQueDeclaraNoTenerAlergenosSePuedeAprobar() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "SNACK", "Manzana", 2000, null, List.of());
        c.aprobarSugerencia(id, null, 0);
        assertTrue(cafeteriaTiene(c, "Manzana"));
    }

    // ---- CA-2: snack sin alérgenos declarados -> no se puede aprobar hasta que la información esté completa

    @Test
    public void testCA2SnackSinAlergenosNoSePuedeAprobar() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "SNACK", "Barra de granola", 4000, null, null);

        OperacionRechazadaException ex = assertThrows(OperacionRechazadaException.class,
                () -> c.aprobarSugerencia(id, null, 0));
        assertTrue(ex.getMessage().contains("alérgenos"));
        assertFalse(cafeteriaTiene(c, "Barra de granola"));
        assertEquals(1, c.listarSugerenciasPendientes().size()); // sigue pendiente
    }

    @Test
    public void testCA2SePuedeAprobarCuandoSeCompletaLaInformacion() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "SNACK", "Barra de granola", 4000, null, null);
        assertThrows(OperacionRechazadaException.class, () -> c.aprobarSugerencia(id, null, 0));

        c.completarAlergenos("entrenador1", id, List.of("gluten"));
        c.aprobarSugerencia(id, null, 0);

        assertTrue(cafeteriaTiene(c, "Barra de granola"));
    }

    @Test
    public void testSoloQuienSugirioCompletaLosAlergenos() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "SNACK", "Barra", 4000, null, null);
        assertThrows(OperacionRechazadaException.class, () -> c.completarAlergenos("entrenador2", id, List.of("gluten")));
        assertThrows(OperacionRechazadaException.class, () -> c.completarAlergenos("entrenador1", id, null));
    }

    // ---- CA-3: sugerencia rechazada -> el empleado ve el rechazo y el producto no aparece

    @Test
    public void testCA3SugerenciaRechazadaSeMuestraYNoEntraAlCatalogo() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "SNACK", "Barra de granola", 4000, null, List.of("gluten"));

        c.rechazarSugerencia(id);

        List<String> mias = c.listarMisSugerencias("entrenador1");
        assertEquals(1, mias.size());
        assertTrue(mias.get(0).endsWith("RECHAZADA"));
        assertFalse(cafeteriaTiene(c, "Barra de granola"));
        assertTrue(c.listarSugerenciasPendientes().isEmpty());
    }

    @Test
    public void testSugerenciaDeArticuloRechazadaNoApareceEnLasTiendas() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "ARTICULO", "Banda elástica", 18000, "Accesorios", null);
        c.rechazarSugerencia(id);
        assertEquals(1, c.listarProductosDeTienda("Norte").size());
    }

    // ---- Artículos de tienda y otras reglas

    @Test
    public void testAprobarArticuloLoCreaEnLaTiendaElegida() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "ARTICULO", "Banda elástica", 18000, "Accesorios", null);
        c.aprobarSugerencia(id, "Norte", 10);
        assertEquals(2, c.listarProductosDeTienda("Norte").size());
    }

    @Test
    public void testAprobarArticuloExigeTiendaValidaYCantidad() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "ARTICULO", "Banda elástica", 18000, "Accesorios", null);
        assertThrows(OperacionRechazadaException.class, () -> c.aprobarSugerencia(id, "Oeste", 10));
        assertThrows(OperacionRechazadaException.class, () -> c.aprobarSugerencia(id, "Norte", 0));
        assertThrows(OperacionRechazadaException.class, () -> c.aprobarSugerencia(id, "Norte", -3));
        assertEquals(1, c.listarSugerenciasPendientes().size());
    }

    @Test
    public void testNoSePuedeAprobarUnProductoQueYaExiste() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "ARTICULO", "Toalla", 25000, "Accesorios", null);
        assertThrows(OperacionRechazadaException.class, () -> c.aprobarSugerencia(id, "Norte", 5));
    }

    @Test
    public void testUnaSugerenciaResueltaNoSeVuelveAResolver() {
        OperacionesComercio c = comercio();
        String id = c.sugerirProducto("entrenador1", "SNACK", "Barra", 4000, null, List.of("gluten"));
        c.aprobarSugerencia(id, null, 0);
        assertThrows(OperacionRechazadaException.class, () -> c.aprobarSugerencia(id, null, 0));
        assertThrows(OperacionRechazadaException.class, () -> c.rechazarSugerencia(id));
        assertThrows(OperacionRechazadaException.class, () -> c.rechazarSugerencia("G99"));
    }

    @Test
    public void testSugerenciaConDatosInvalidasSeRechaza() {
        OperacionesComercio c = comercio();
        assertThrows(OperacionRechazadaException.class, () -> c.sugerirProducto("entrenador1", "SNACK", "  ", 4000, null, null));
        assertThrows(OperacionRechazadaException.class, () -> c.sugerirProducto("entrenador1", "SNACK", "Barra", 0, null, null));
        assertThrows(OperacionRechazadaException.class, () -> c.sugerirProducto("entrenador1", "BEBIDA", "Jugo", 4000, null, null));
        assertThrows(OperacionRechazadaException.class, () -> c.sugerirProducto("entrenador1", "ARTICULO", "Banda", 4000, "  ", null));
    }
}
