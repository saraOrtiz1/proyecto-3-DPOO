package comercio;

import java.util.Date;

/**
 * Pago de la mensualidad de un socio. Funciona como una venta: el subtotal es la tarifa
 * y se le suma el IVA. El ingreso real del club es el subtotal (sin el impuesto).
 */
public class PagoMensualidad {

    private final String loginSocio;
    private final Date fecha;
    private final double subtotal;
    private final double impuesto;

    public PagoMensualidad(String loginSocio, Date fecha, double subtotal, double impuesto) {
        this.loginSocio = loginSocio;
        this.fecha = fecha;
        this.subtotal = subtotal;
        this.impuesto = impuesto;
    }

    public String getLoginSocio() { return loginSocio; }
    public Date getFecha() { return fecha; }
    public double getSubtotal() { return subtotal; }
    public double getImpuesto() { return impuesto; }

    /** Lo que paga el socio: tarifa más impuesto. */
    public double getTotal() { return subtotal + impuesto; }

    /** Lo que se queda el club, sin el impuesto. */
    public double getIngresoNeto() { return subtotal; }
}
