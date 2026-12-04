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
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import fachada.FachadaTorneos;
import fachada.OperacionRechazadaException;

/**
 * Solicitud de cambio de turno. La solicitud queda pendiente: el turno
 * no cambia hasta que el administrador la apruebe.
 */
public class PanelCambioTurno extends JPanel implements PanelActualizable, ActionListener {

    private FachadaTorneos fachada;
    private String login;

    private JList<String> lista;
    private JTextField txtReemplazo;

    public PanelCambioTurno(FachadaTorneos fachada, String login) {
        this.fachada = fachada;
        this.login = login;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Solicitar cambio de turno");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        lista = new JList<String>();
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel formulario = new JPanel(new GridLayout(3, 2, 8, 8));
        formulario.setBorder(BorderFactory.createTitledBorder("Seleccione arriba el turno que quiere cambiar"));
        formulario.add(new JLabel("Usuario del empleado que lo reemplaza:"));
        txtReemplazo = new JTextField();
        formulario.add(txtReemplazo);
        formulario.add(new JLabel(""));
        JButton btnEnviar = new JButton("Enviar solicitud");
        btnEnviar.addActionListener(this);
        formulario.add(btnEnviar);
        formulario.add(new JLabel("El administrador debe aprobar el cambio."));
        add(formulario, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        UtilInterfaz.llenarLista(lista, fachada.listarMisTurnos(login));
        txtReemplazo.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String turno = lista.getSelectedValue();
        String reemplazo = txtReemplazo.getText().trim();
        if (turno == null) {
            mostrarError("Seleccione el turno que quiere cambiar.");
            return;
        }
        if (reemplazo.isEmpty()) {
            mostrarError("Escriba el usuario del empleado que lo reemplaza.");
            return;
        }
        try {
            String id = fachada.solicitarCambioTurno(login, UtilInterfaz.darId(turno), reemplazo);
            JOptionPane.showMessageDialog(this, "Solicitud " + id + " creada. Queda pendiente hasta que "
                    + "la apruebe el administrador.", "Solicitud enviada", JOptionPane.INFORMATION_MESSAGE);
            txtReemplazo.setText("");
        } catch (OperacionRechazadaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo enviar", JOptionPane.ERROR_MESSAGE);
    }
}
