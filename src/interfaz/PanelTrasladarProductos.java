package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import fachada.OperacionRechazadaException;
import fachada.OperacionesComercio;

/**
 * Traslado de un producto de una tienda a otra (HU-ADM-01). Al terminar, el producto
 * deja de venderse en la tienda de origen y empieza a venderse en la de destino.
 */
public class PanelTrasladarProductos extends JPanel implements PanelActualizable {

    private OperacionesComercio comercio;
    private JComboBox<String> cmbOrigen;
    private JComboBox<String> cmbDestino;
    private JList<String> lista;
    private boolean cargando;

    public PanelTrasladarProductos(OperacionesComercio comercio) {
        this.comercio = comercio;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel encabezado = new JPanel(new GridLayout(2, 1));
        JLabel lblTitulo = new JLabel("Trasladar productos entre tiendas");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        encabezado.add(lblTitulo);
        encabezado.add(new JLabel("Escoja la tienda de origen, seleccione el producto y escoja la tienda de destino."));
        add(encabezado, BorderLayout.NORTH);

        lista = new JList<String>();
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        cmbOrigen = new JComboBox<String>();
        cmbOrigen.addActionListener(e -> {
            if (!cargando) {
                cargarProductos();
            }
        });
        cmbDestino = new JComboBox<String>();
        JButton btnTrasladar = new JButton("Trasladar");
        btnTrasladar.addActionListener(e -> trasladar());

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        sur.add(new JLabel("Origen:"));
        sur.add(cmbOrigen);
        sur.add(new JLabel("Destino:"));
        sur.add(cmbDestino);
        sur.add(btnTrasladar);
        add(sur, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        cargando = true;
        cmbOrigen.removeAllItems();
        cmbDestino.removeAllItems();
        for (String linea : comercio.listarTiendas()) {
            String nombre = UtilInterfaz.nombreTienda(linea);
            cmbOrigen.addItem(nombre);
            cmbDestino.addItem(nombre);
        }
        if (cmbDestino.getItemCount() > 1) {
            cmbDestino.setSelectedIndex(1);
        }
        cargando = false;
        cargarProductos();
    }

    private void cargarProductos() {
        String origen = (String) cmbOrigen.getSelectedItem();
        List<String> lineas = new ArrayList<String>();
        if (origen != null) {
            lineas = comercio.listarProductosDeTienda(origen);
        }
        UtilInterfaz.llenarLista(lista, lineas);
    }

    private void trasladar() {
        String producto = UtilInterfaz.darId(lista.getSelectedValue());
        String origen = (String) cmbOrigen.getSelectedItem();
        String destino = (String) cmbDestino.getSelectedItem();
        if (producto == null) {
            JOptionPane.showMessageDialog(this, "Seleccione el producto que quiere trasladar.",
                    "Falta información", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            comercio.trasladarProducto(producto, origen, destino);
            JOptionPane.showMessageDialog(this, producto + " ya no se vende en " + origen + " y ahora se vende en "
                    + destino + ".", "Traslado hecho", JOptionPane.INFORMATION_MESSAGE);
            cargarProductos();
        } catch (OperacionRechazadaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo trasladar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
