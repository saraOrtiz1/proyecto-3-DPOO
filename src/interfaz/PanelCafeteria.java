package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;

import fachada.OperacionRechazadaException;
import fachada.OperacionesComercio;

/** Compra en la cafetería del club. */
public class PanelCafeteria extends JPanel implements PanelActualizable, ActionListener {

    private OperacionesComercio comercio;
    private String login;

    private JList<String> lista;
    private JSpinner spCantidad;
    private JTextArea txtResultado;

    public PanelCafeteria(OperacionesComercio comercio, String login) {
        this.comercio = comercio;
        this.login = login;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Comprar en la cafetería");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        lista = new JList<String>();
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel abajo = new JPanel(new BorderLayout(10, 10));
        JPanel formulario = new JPanel(new GridLayout(1, 3, 8, 8));
        formulario.add(new JLabel("Cantidad:"));
        spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        formulario.add(spCantidad);
        JButton btnComprar = new JButton("Comprar");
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
        UtilInterfaz.llenarLista(lista, comercio.listarAlimentos());
        txtResultado.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int alimento = lista.getSelectedIndex() + 1;
        if (alimento == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un alimento del menú.");
            return;
        }
        int cantidad = (Integer) spCantidad.getValue();
        try {
            txtResultado.setText(comercio.venderEnCafeteria(login, alimento, cantidad));
        } catch (OperacionRechazadaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo comprar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
