package estadisticas;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import comercio.Compra;
import comercio.PagoMensualidad;
import comercio.Venta;
import comercio.VentaCafeteria;

/**
 * Ingresos del club por fuente (tienda, cafetería, mensualidades) en un rango de 5 días,
 * ya descontados los impuestos. No lee archivos: recibe las ventas y los pagos que ya
 * están cargados, así se puede probar sin tocar el disco.
 */
public class CalculadorIngresos {

    public static final int DIAS = 5;

    /**
     * El rango va desde {@code desde} hasta cuatro días después, ambos incluidos.
     * Devuelve tres puntos ("Tienda", "Cafetería", "Mensualidades"), o una gráfica vacía
     * si en esos 5 días no hubo ningún ingreso.
     */
    public DatosGrafica ingresosPorFuente(List<Venta> ventas, List<PagoMensualidad> pagos, LocalDate desde) {
        LocalDate hasta = desde.plusDays(DIAS - 1);
        double tienda = 0;
        double cafeteria = 0;
        double mensualidades = 0;
        boolean hayIngresos = false;

        for (Venta v : ventas) {
            if (!dentro(v.getFecha(), desde, hasta)) {
                continue;
            }
            if (v instanceof Compra) {
                tienda += ingresoNeto(v);
                hayIngresos = true;
            } else if (v instanceof VentaCafeteria) {
                cafeteria += ingresoNeto(v);
                hayIngresos = true;
            }
        }
        for (PagoMensualidad p : pagos) {
            if (dentro(p.getFecha(), desde, hasta)) {
                mensualidades += p.getIngresoNeto();
                hayIngresos = true;
            }
        }

        String titulo = "Ingresos netos del " + desde + " al " + hasta;
        if (!hayIngresos) {
            return new DatosGrafica(titulo, "Fuente", "Pesos", List.of());
        }
        return new DatosGrafica(titulo, "Fuente", "Pesos", List.of(
                new PuntoDato("Tienda", redondear(tienda)),
                new PuntoDato("Cafetería", redondear(cafeteria)),
                new PuntoDato("Mensualidades", redondear(mensualidades))));
    }

    /**
     * Lo que le queda al club de una venta: el total que pagó el cliente menos el impuesto
     * (y menos la propina en la cafetería, que no es del club).
     */
    public static double ingresoNeto(Venta venta) {
        if (venta instanceof Compra) {
            return venta.getTotal() - ((Compra) venta).getIva();
        }
        if (venta instanceof VentaCafeteria) {
            VentaCafeteria c = (VentaCafeteria) venta;
            return venta.getTotal() - c.getImpuestoConsumo() - c.getPropina();
        }
        return venta.getTotal();
    }

    private boolean dentro(Date fecha, LocalDate desde, LocalDate hasta) {
        LocalDate dia = Instant.ofEpochMilli(fecha.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
        return !dia.isBefore(desde) && !dia.isAfter(hasta);
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
