package fachada;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Date;

import org.junit.jupiter.api.Test;

import autenticacion.Socio;
import comercio.CalculadorPuntos;
import comercio.GestorDescuentos;
import comercio.GeneradorReportes;
import comercio.Impuestos;
import comercio.PagoMensualidad;
import comercio.ParametroFinanciero;
import comercio.ReglaBebidaCaliente;
import comercio.RegistroTurnos;
import estadisticas.DatosGrafica;

/** Pago de mensualidades y su efecto en la gráfica de ingresos. */
public class MensualidadTest {

    private OperacionesComercio comercio() {
        ParametroFinanciero parametros = new ParametroFinanciero(0.19, 0.08, 0.02, 8.0);
        OperacionesComercio c = new OperacionesComercio(new GestorDescuentos(parametros), new Impuestos(parametros),
                new CalculadorPuntos(parametros), new ReglaBebidaCaliente(), new RegistroTurnos(), new GeneradorReportes());
        c.registrarSocio(new Socio("socio1", "1234", "Carlos", new Date()));
        return c;
    }

    @Test
    public void testElPagoCobraLaTarifaMasIva() {
        OperacionesComercio c = comercio();
        c.registrarPagoMensualidad("socio1");

        assertEquals(1, c.darPagosMensualidad().size());
        PagoMensualidad p = c.darPagosMensualidad().get(0);
        assertEquals("socio1", p.getLoginSocio());
        assertEquals(80000.0, p.getSubtotal(), 0.001);
        assertEquals(15200.0, p.getImpuesto(), 0.001);
        assertEquals(95200.0, p.getTotal(), 0.001);
    }

    @Test
    public void testSoloLosSociosPaganMensualidad() {
        OperacionesComercio c = comercio();
        assertThrows(OperacionRechazadaException.class, () -> c.registrarPagoMensualidad("noexiste"));
        assertThrows(OperacionRechazadaException.class, () -> c.registrarPagoMensualidad("entrenador1"));
        assertTrue(c.darPagosMensualidad().isEmpty());
    }

    @Test
    public void testLaTarifaSePuedeConfigurar() {
        ParametroFinanciero parametros = new ParametroFinanciero(0.19, 0.08, 0.02, 8.0);
        parametros.setTarifaMensualidad(100000);
        OperacionesComercio c = new OperacionesComercio(new GestorDescuentos(parametros), new Impuestos(parametros),
                new CalculadorPuntos(parametros), new ReglaBebidaCaliente(), new RegistroTurnos(), new GeneradorReportes());
        c.registrarSocio(new Socio("socio1", "1234", "Carlos", new Date()));
        c.registrarPagoMensualidad("socio1");
        assertEquals(100000.0, c.darPagosMensualidad().get(0).getSubtotal(), 0.001);
    }

    @Test
    public void testElServicioMuestraLaMensualidadSinImpuestoEnLaGrafica() {
        OperacionesComercio c = comercio();
        c.registrarPagoMensualidad("socio1"); // hoy
        EstadisticasServicio servicio = new EstadisticasServicio(c);

        DatosGrafica g = servicio.ingresosPorFuente(LocalDate.now());

        assertEquals(3, g.getPuntos().size());
        assertEquals("Mensualidades", g.getPuntos().get(2).getEtiqueta());
        assertEquals(80000.0, g.getPuntos().get(2).getValor(), 0.001);
    }

    @Test
    public void testElServicioRechazaUnaFechaNula() {
        assertThrows(OperacionRechazadaException.class, () -> new EstadisticasServicio(comercio()).ingresosPorFuente(null));
    }
}
