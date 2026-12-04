package estadisticas;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import comercio.Compra;
import comercio.PagoMensualidad;
import comercio.Venta;
import comercio.VentaCafeteria;

/** Ingresos por fuente en un rango de 5 días, descontando impuestos (gráfica de barras). */
public class CalculadorIngresosTest {

    private static final LocalDate DESDE = LocalDate.of(2026, 12, 1); // rango: 1 al 5 de diciembre

    private Date a(LocalDate dia) {
        return Date.from(dia.atTime(10, 0).atZone(ZoneId.systemDefault()).toInstant());
    }

    /** Compra de tienda: total = subtotal - descuento + IVA. */
    private Compra compra(LocalDate dia, double subtotal, double descuento, double iva) {
        return new Compra(a(dia), subtotal, subtotal - descuento + iva, 0, iva);
    }

    /** Venta de cafetería: total = subtotal + impuesto de consumo + propina. */
    private VentaCafeteria cafeteria(LocalDate dia, double subtotal, double impuesto, double propina) {
        return new VentaCafeteria(a(dia), subtotal, subtotal + impuesto + propina, 0, impuesto, propina);
    }

    private double valor(DatosGrafica g, String etiqueta) {
        for (PuntoDato p : g.getPuntos()) {
            if (p.getEtiqueta().equals(etiqueta)) {
                return p.getValor();
            }
        }
        fail("No está la etiqueta " + etiqueta);
        return 0;
    }

    @Test
    public void testElIngresoDeUnaCompraNoIncluyeElIva() {
        Compra c = compra(DESDE, 100000, 0, 19000);
        assertEquals(100000.0, CalculadorIngresos.ingresoNeto(c), 0.001);
    }

    @Test
    public void testElIngresoDeUnaCompraConDescuentoEsElSubtotalMenosElDescuento() {
        Compra c = compra(DESDE, 100000, 10000, 19000);
        assertEquals(109000.0, c.getTotal(), 0.001);
        assertEquals(90000.0, CalculadorIngresos.ingresoNeto(c), 0.001);
    }

    @Test
    public void testElIngresoDeCafeteriaNoIncluyeImpuestoNiPropina() {
        VentaCafeteria v = cafeteria(DESDE, 10000, 800, 1000);
        assertEquals(11800.0, v.getTotal(), 0.001);
        assertEquals(10000.0, CalculadorIngresos.ingresoNeto(v), 0.001);
    }

    @Test
    public void testSumaCadaFuenteEnSuPropiaBarra() {
        List<Venta> ventas = new ArrayList<>();
        ventas.add(compra(DESDE, 100000, 0, 19000));
        ventas.add(compra(DESDE.plusDays(2), 50000, 5000, 9500));
        ventas.add(cafeteria(DESDE.plusDays(1), 10000, 800, 1000));
        ventas.add(cafeteria(DESDE.plusDays(3), 20000, 1600, 2000));
        List<PagoMensualidad> pagos = List.of(
                new PagoMensualidad("socio1", a(DESDE), 80000, 15200),
                new PagoMensualidad("socio2", a(DESDE.plusDays(4)), 80000, 15200));

        DatosGrafica g = new CalculadorIngresos().ingresosPorFuente(ventas, pagos, DESDE);

        assertEquals(3, g.getPuntos().size());
        assertEquals(145000.0, valor(g, "Tienda"), 0.001);      // 100000 + (50000 - 5000)
        assertEquals(30000.0, valor(g, "Cafetería"), 0.001);    // 10000 + 20000
        assertEquals(160000.0, valor(g, "Mensualidades"), 0.001);
    }

    @Test
    public void testElRangoEsDeCincoDiasConLosDosExtremosIncluidos() {
        List<Venta> ventas = new ArrayList<>();
        ventas.add(compra(DESDE.minusDays(1), 1000, 0, 0));   // el día anterior: fuera
        ventas.add(compra(DESDE, 2000, 0, 0));                // primer día: dentro
        ventas.add(compra(DESDE.plusDays(4), 4000, 0, 0));    // quinto día: dentro
        ventas.add(compra(DESDE.plusDays(5), 8000, 0, 0));    // sexto día: fuera

        DatosGrafica g = new CalculadorIngresos().ingresosPorFuente(ventas, List.of(), DESDE);

        assertEquals(6000.0, valor(g, "Tienda"), 0.001);
    }

    @Test
    public void testSinIngresosEnElRangoLaGraficaVieneVacia() {
        List<Venta> ventas = List.of(compra(DESDE.plusDays(10), 5000, 0, 950));
        DatosGrafica g = new CalculadorIngresos().ingresosPorFuente(ventas, List.of(), DESDE);
        assertTrue(g.estaVacia());
    }

    @Test
    public void testUnaFuenteSinVentasApareceEnCero() {
        DatosGrafica g = new CalculadorIngresos().ingresosPorFuente(
                List.of(compra(DESDE, 5000, 0, 950)), List.of(), DESDE);
        assertEquals(3, g.getPuntos().size());
        assertEquals(0.0, valor(g, "Cafetería"), 0.001);
        assertEquals(0.0, valor(g, "Mensualidades"), 0.001);
    }

    @Test
    public void testElImpuestoDeLaMensualidadNoCuentaComoIngreso() {
        PagoMensualidad p = new PagoMensualidad("socio1", a(DESDE), 80000, 15200);
        assertEquals(95200.0, p.getTotal(), 0.001);
        assertEquals(80000.0, p.getIngresoNeto(), 0.001);
    }
}
