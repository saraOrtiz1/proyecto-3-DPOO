package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import fachada.OperacionRechazadaException;
import fachada.OperacionesComercio;

/** Registro del pago de la mensualidad de un socio. La tarifa más el IVA la calcula la lógica. */
public class PanelMensualidad extends JPanel {

    private OperacionesComercio comercio;
    private JTextField txtSocio;

    public PanelMensualidad(OperacionesComercio comercio) {
        this.comercio = comercio;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel encabezado = new JPanel(new GridLayout(2, 1));
        JLabel lblTitulo = new JLabel("Registrar mensualidad");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        encabezado.add(lblTitulo);
        encabezado.add(new JLabel("Escriba el usuario del socio que pagó. El valor es la tarifa más el IVA."));
        add(encabezado, BorderLayout.NORTH);

        txtSocio = new JTextField(15);
        JButton btnRegistrar = new JButton("Registrar pago");
        btnRegistrar.addActionListener(e -> registrar());
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        formulario.add(new JLabel("Usuario del socio:"));
        formulario.add(txtSocio);
        formulario.add(btnRegistrar);
        add(formulario, BorderLayout.CENTER);
    }

    private void registrar() {
        String socio = txtSocio.getText().trim();
        if (socio.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escriba el usuario del socio.", "Falta información",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String recibo = comercio.registrarPagoMensualidad(socio);
            JOptionPane.showMessageDialog(this, recibo, "Pago registrado", JOptionPane.INFORMATION_MESSAGE);
            txtSocio.setText("");
        } catch (OperacionRechazadaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
