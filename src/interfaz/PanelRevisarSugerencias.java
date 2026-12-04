package interfaz;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import fachada.OperacionesComercio;

/**
 * Revisión de sugerencias de productos (HU-ADM-03). Un snack se aprueba solo si tiene
 * alérgenos declarados; un artículo necesita la tienda donde se venderá y su cantidad inicial
 * (esos dos campos se ignoran en un snack).
 */
public class PanelRevisarSugerencias extends PanelAdmin {

    private OperacionesComercio comercio;
    private JComboBox<String> cmbTienda;
    private JSpinner spnCantidad;

    public PanelRevisarSugerencias(OperacionesComercio comercio) {
        super("Revisar sugerencias de productos",
                "Seleccione una sugerencia. Para un ARTICULO indique la tienda y la cantidad inicial.",
                "No hay sugerencias pendientes.");
        this.comercio = comercio;

        zonaAcciones.add(new JLabel("Tienda:"));
        cmbTienda = new JComboBox<String>();
        zonaAcciones.add(cmbTienda);
        zonaAcciones.add(new JLabel("Cantidad inicial:"));
        spnCantidad = new JSpinner(new SpinnerNumberModel(10, 1, 100000, 1));
        zonaAcciones.add(spnCantidad);

        agregarBoton("Aprobar", new Accion() {
            public void ejecutar() { aprobar(); }
        });
        agregarBoton("Rechazar", new Accion() {
            public void ejecutar() {
                PanelRevisarSugerencias.this.comercio.rechazarSugerencia(idSeleccionado());
                informar("Sugerencia rechazada", "El producto no entra al catálogo.");
            }
        });
    }

    private void aprobar() {
        String id = idSeleccionado();
        String tienda = null;
        int cantidad = 0;
        if (comercio.tipoDeSugerencia(id).equals("ARTICULO")) {
            tienda = (String) cmbTienda.getSelectedItem();
            cantidad = ((Number) spnCantidad.getValue()).intValue();
        }
        comercio.aprobarSugerencia(id, tienda, cantidad);
        informar("Sugerencia aprobada", "El producto ya está disponible para la venta.");
    }

    @Override
    protected List<String> cargarLineas() {
        cmbTienda.removeAllItems();
        for (String tienda : comercio.listarTiendas()) {
            cmbTienda.addItem(UtilInterfaz.nombreTienda(tienda));
        }
        return new ArrayList<String>(comercio.listarSugerenciasPendientes());
    }
}
