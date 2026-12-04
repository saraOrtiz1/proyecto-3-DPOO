package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;

import fachada.FachadaTorneos;
import fachada.OperacionRechazadaException;
import fachada.OperacionesComercio;

/**
 * Compra en la tienda del club (solo socios). Se puede usar un bono de torneo
 * o un código de descuento de empleado, pero no los dos a la vez.
 */
public class PanelTienda extends JPanel implements PanelActualizable, ActionListener {

    private static final String SIN_BONO = "No usar bono";
    private static final String SIN_CODIGO = "No usar código";

    private FachadaTorneos fachada;
    private OperacionesComercio comercio;
    private String login;

    private JList<String> lista;
    private JSpinner spCantidad;
    private JComboBox<String> cbBono;
    private JComboBox<String> cbCodigo;
    private JTextArea txtResultado;
    private JButton btnComprar;

    public PanelTienda(FachadaTorneos fachada, OperacionesComercio comercio, String login) {
        this.fachada = fachada;
        this.comercio = comercio;
        this.login = login;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Comprar en la tienda");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        lista = new JList<String>();
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel abajo = new JPanel(new BorderLayout(10, 10));
        JPanel formulario = new JPanel(new GridLayout(4, 2, 8, 8));
        formulario.add(new JLabel("Cantidad:"));
        spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        formulario.add(spCantidad);
        formulario.add(new JLabel("Bono de torneo:"));
        cbBono = new JComboBox<String>();
        formulario.add(cbBono);
        formulario.add(new JLabel("Código de descuento de empleado:"));
        cbCodigo = new JComboBox<String>();
        formulario.add(cbCodigo);
        formulario.add(new JLabel(""));
        btnComprar = new JButton("Comprar");
        btnComprar.addActionListener(this);
        formulario.add(btnComprar);
        abajo.add(formulario, BorderLayout.NORTH);

        txtResultado = new JTextArea(4, 30);
        txtResultado.setEditable(false);
        abajo.add(new JScrollPane(txtResultado), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        if (!comercio.esSocio(login)) {
            UtilInterfaz.llenarLista(lista, new java.util.ArrayList<String>());
            txtResultado.setText("La tienda es solo para socios del club.");
            btnComprar.setEnabled(false);
            return;
        }
        btnComprar.setEnabled(true);
        UtilInterfaz.llenarLista(lista, comercio.listarProductos());

        cbBono.removeAllItems();
        cbBono.addItem(SIN_BONO);
        List<String> bonos = fachada.consultarBonos(login);
        for (int i = 0; i < bonos.size(); i++) {
            cbBono.addItem(bonos.get(i));
        }

        cbCodigo.removeAllItems();
        cbCodigo.addItem(SIN_CODIGO);
        for (int i = 1; i <= comercio.cantidadCodigosDescuento(); i++) {
            cbCodigo.addItem("Código " + i);
        }
        txtResultado.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int producto = lista.getSelectedIndex() + 1;
        if (producto == 0) {
            mostrarError("Seleccione un producto de la lista.");
            return;
        }
        int cantidad = (Integer) spCantidad.getValue();
        boolean usaBono = cbBono.getSelectedIndex() > 0;
        int codigo = cbCodigo.getSelectedIndex(); // 0 = no usa código
        if (usaBono && codigo > 0) {
            mostrarError("El bono no se puede combinar con un código de descuento.");
            return;
        }
        try {
            // Primero se revisan las existencias, para no gastar el bono si no se puede comprar
            double subtotal = comercio.calcularSubtotalTienda(producto, cantidad);
            double descuentoBono = 0;
            if (usaBono) {
                String idBono = UtilInterfaz.darId((String) cbBono.getSelectedItem());
                descuentoBono = fachada.canjearBono(login, idBono, subtotal, false);
            }
            String recibo = comercio.comprarEnTienda(login, producto, cantidad, codigo, descuentoBono);
            actualizar();
            txtResultado.setText(recibo);
        } catch (OperacionRechazadaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo comprar", JOptionPane.ERROR_MESSAGE);
    }
}
