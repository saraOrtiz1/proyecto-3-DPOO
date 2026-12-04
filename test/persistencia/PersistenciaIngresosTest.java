package persistencia;

import static org.junit.jupiter.api.Assertions.*;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import autenticacion.Socio;
import comercio.CalculadorPuntos;
import comercio.Compra;
import comercio.GeneradorReportes;
import comercio.GestorDescuentos;
import comercio.Impuestos;
import comercio.ParametroFinanciero;
import comercio.ReglaBebidaCaliente;
import comercio.RegistroTurnos;
import comercio.Venta;
import comercio.VentaCafeteria;
import estadisticas.CalculadorIngresos;
import fachada.OperacionesComercio;

/**
 * Lo que se guarda en archivo y se vuelve a cargar: el impuesto y la propina de cada venta y las
 * mensualidades. Si no se guardaran, al reiniciar el programa los ingresos netos saldrían mal.
 */
public class PersistenciaIngresosTest {

    private OperacionesComercio nuevoComercio() {
        ParametroFinanciero parametros = new ParametroFinanciero(0.19, 0.08, 0.02, 8.0);
        return new OperacionesComercio(new GestorDescuentos(parametros), new Impuestos(parametros),
                new CalculadorPuntos(parametros), new ReglaBebidaCaliente(), new RegistroTurnos(), new GeneradorReportes());
    }

    @Test
    public void testElImpuestoYLasMensualidadesSobrevivenAlReinicio() throws Exception {
        Path carpeta = Files.createTempDirectory("datos-ingresos");
        Socio socio = new Socio("socio1", "1234", "Carlos", new Date());
        Date hoy = new Date();

        // Primera ejecución: una compra, una venta de cafetería y una mensualidad
        OperacionesComercio uno = nuevoComercio();
        uno.registrarSocio(socio);
        Compra compra = new Compra(hoy, 100000, 109000, 0, 19000);   // con 10000 de descuento
        compra.setComprador(socio);
        VentaCafeteria cafe = new VentaCafeteria(hoy, 10000, 11800, 0, 800, 1000);
        cafe.setComprador(socio);
        // Lo mismo que hace registrarVenta: la venta queda en la lista general y en la de "nuevas"
        for (Venta v : List.of(compra, cafe)) {
            uno.registrarVentaAnterior(v);
            uno.darVentasNuevas().add(v);
        }
        uno.registrarPagoMensualidad("socio1");
        new PersistenciaComercio(carpeta.toString()).guardar(uno);

        // Segunda ejecución: se carga todo desde los archivos
        OperacionesComercio dos = nuevoComercio();
        new PersistenciaComercio(carpeta.toString()).cargar(dos, List.of(socio));

        assertEquals(2, dos.darVentas().size());
        assertEquals(1, dos.darPagosMensualidad().size());
        double neto = 0;
        for (Venta v : dos.darVentas()) {
            neto += CalculadorIngresos.ingresoNeto(v);
        }
        assertEquals(90000.0 + 10000.0, neto, 0.001);
        assertEquals(80000.0, dos.darPagosMensualidad().get(0).getIngresoNeto(), 0.001);

        // Y la gráfica da lo mismo antes y después de reiniciar
        var antes = new CalculadorIngresos().ingresosPorFuente(uno.darVentas(), uno.darPagosMensualidad(), LocalDate.now());
        var despues = new CalculadorIngresos().ingresosPorFuente(dos.darVentas(), dos.darPagosMensualidad(), LocalDate.now());
        assertEquals(antes.total(), despues.total(), 0.001);
    }

    @Test
    public void testLasVentasGuardadasConElFormatoViejoSiguenCargando() throws Exception {
        Path carpeta = Files.createTempDirectory("datos-viejos");
        try (PrintWriter pw = new PrintWriter(carpeta.resolve("ventas.txt").toFile())) {
            pw.println("TIENDA;2026-12-01 10:00;socio1;100000.0;119000.0;5"); // sin las columnas nuevas
        }
        Socio socio = new Socio("socio1", "1234", "Carlos", new Date());
        OperacionesComercio c = nuevoComercio();
        new PersistenciaComercio(carpeta.toString()).cargar(c, List.of(socio));

        assertEquals(1, c.darVentas().size());
        assertEquals(119000.0, c.darVentas().get(0).getTotal(), 0.001);
    }
}
