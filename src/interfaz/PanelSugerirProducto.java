package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import fachada.OperacionRechazadaException;
import fachada.OperacionesComercio;

/**
 * Sugerencia de un producto nuevo para la tienda (artículo) o la cafetería (snack).
 * Un snack se puede sugerir sin alérgenos, pero no se aprueba hasta que se declaren.
 */
public class PanelSugerirProducto extends JPanel implements ActionListener {

    private static final String[] TIPOS = { "SNACK", "ARTICULO" };
    private static final String CAMBIO = "CAMBIO";
    private static final String ENVIAR = "ENVIAR";

    private OperacionesComercio comercio;
    private String login;

    private JComboBox<String> cbTipo;
    private JTextField txtNombre;
    private JTextField txtPrecio;
    private JTextField txtCategoria;
    private JCheckBox chkAlergenos;
    private JTextField txtAlergenos;

    public PanelSugerirProducto(OperacionesComercio comercio, String login) {
        this.comercio = comercio;
        this.login = login;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Sugerir un producto nuevo");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridLayout(7, 2, 8, 8));
        formulario.add(new JLabel("Tipo:"));
        cbTipo = new JComboBox<String>(TIPOS);
        cbTipo.setActionCommand(CAMBIO);
        cbTipo.addActionListener(this);
        formulario.add(cbTipo);
        formulario.add(new JLabel("Nombre del producto:"));
        txtNombre = new JTextField();
        formulario.add(txtNombre);
        formulario.add(new JLabel("Precio:"));
        txtPrecio = new JTextField();
        formulario.add(txtPrecio);
        formulario.add(new JLabel("Categoría (solo artículos):"));
        txtCategoria = new JTextField();
        formulario.add(txtCategoria);
        chkAlergenos = new JCheckBox("Declarar los alérgenos ahora (snacks)");
        chkAlergenos.setActionCommand(CAMBIO);
        chkAlergenos.addActionListener(this);
        formulario.add(chkAlergenos);
        formulario.add(new JLabel(""));
        formulario.add(new JLabel("Alérgenos separados por coma (vacío = no tiene):"));
        txtAlergenos = new JTextField();
        formulario.add(txtAlergenos);
        formulario.add(new JLabel(""));
        JButton btnEnviar = new JButton("Enviar sugerencia");
        btnEnviar.setActionCommand(ENVIAR);
        btnEnviar.addActionListener(this);
        formulario.add(btnEnviar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(formulario, BorderLayout.NORTH);
        add(norte, BorderLayout.CENTER);
        activarCampos();
    }

    private void activarCampos() {
        boolean snack = cbTipo.getSelectedIndex() == 0;
        txtCategoria.setEnabled(!snack);
        chkAlergenos.setEnabled(snack);
        txtAlergenos.setEnabled(snack && chkAlergenos.isSelected());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (CAMBIO.equals(e.getActionCommand())) {
            activarCampos();
            return;
        }
        String tipo = (String) cbTipo.getSelectedItem();
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            mostrarError("Escriba el nombre del producto.");
            return;
        }
        double precio;
        try {
            precio = Double.parseDouble(txtPrecio.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarError("El precio debe ser un número, por ejemplo 3500.");
            return;
        }
        if (precio <= 0) {
            mostrarError("El precio debe ser mayor que cero.");
            return;
        }
        String categoria = "-";
        List<String> alergenos = null;
        if (tipo.equals("ARTICULO")) {
            categoria = txtCategoria.getText().trim();
            if (categoria.isEmpty()) {
                mostrarError("Escriba la categoría del artículo.");
                return;
            }
        } else if (chkAlergenos.isSelected()) {
            alergenos = PanelAlergenos.leerAlergenos(txtAlergenos.getText());
        }
        try {
            String id = comercio.sugerirProducto(login, tipo, nombre, precio, categoria, alergenos);
            String mensaje = "Sugerencia " + id + " registrada. Queda pendiente de la revisión del administrador.";
            if (tipo.equals("SNACK") && alergenos == null) {
                mensaje += "\nRecuerde completar los alérgenos: sin ellos el snack no se puede aprobar.";
            }
            JOptionPane.showMessageDialog(this, mensaje, "Sugerencia enviada", JOptionPane.INFORMATION_MESSAGE);
            txtNombre.setText("");
            txtPrecio.setText("");
            txtCategoria.setText("");
            txtAlergenos.setText("");
        } catch (OperacionRechazadaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo sugerir", JOptionPane.ERROR_MESSAGE);
    }
}
