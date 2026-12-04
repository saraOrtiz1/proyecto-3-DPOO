package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import fachada.OperacionRechazadaException;
import fachada.OperacionesComercio;

/** Completar los alérgenos de un snack sugerido, para que el administrador lo pueda aprobar. */
public class PanelAlergenos extends JPanel implements PanelActualizable, ActionListener {

    private OperacionesComercio comercio;
    private String login;

    private JList<String> lista;
    private JTextField txtAlergenos;

    public PanelAlergenos(OperacionesComercio comercio, String login) {
        this.comercio = comercio;
        this.login = login;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Completar alérgenos de una sugerencia");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        lista = new JList<String>();
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel formulario = new JPanel(new GridLayout(2, 2, 8, 8));
        formulario.add(new JLabel("Alérgenos separados por coma (vacío = no tiene):"));
        txtAlergenos = new JTextField();
        formulario.add(txtAlergenos);
        formulario.add(new JLabel(""));
        JButton btnGuardar = new JButton("Guardar alérgenos");
        btnGuardar.addActionListener(this);
        formulario.add(btnGuardar);
        add(formulario, BorderLayout.SOUTH);
    }

    /** Convierte "maní, leche" en una lista. Si el texto está vacío, el snack no tiene alérgenos. */
    public static List<String> leerAlergenos(String texto) {
        List<String> alergenos = new ArrayList<String>();
        String[] partes = texto.split(",");
        for (int i = 0; i < partes.length; i++) {
            String alergeno = partes[i].trim();
            if (!alergeno.isEmpty()) {
                alergenos.add(alergeno);
            }
        }
        return alergenos;
    }

    @Override
    public void actualizar() {
        UtilInterfaz.llenarLista(lista, comercio.listarMisSugerencias(login));
        txtAlergenos.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String sugerencia = lista.getSelectedValue();
        if (sugerencia == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una sugerencia de la lista.");
            return;
        }
        String id = UtilInterfaz.darId(sugerencia);
        try {
            comercio.completarAlergenos(login, id, leerAlergenos(txtAlergenos.getText()));
            JOptionPane.showMessageDialog(this, "Alérgenos registrados en la sugerencia " + id + ".");
            actualizar();
        } catch (OperacionRechazadaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo guardar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
