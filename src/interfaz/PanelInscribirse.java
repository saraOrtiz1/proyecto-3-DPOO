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
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import fachada.FachadaTorneos;
import fachada.OperacionRechazadaException;

/**
 * Inscripción a un torneo (HU-T02, T05, T06). Solo se muestran los torneos con
 * inscripciones abiertas. Según la modalidad del torneo se activan los campos
 * de pareja o de equipo, y el código de pago solo se pide si el torneo es competitivo.
 * Los empleados no pagan inscripción: en su caso el código solo aplica para lo que
 * paga su pareja en un torneo competitivo de dobles, y es opcional.
 */
public class PanelInscribirse extends JPanel implements PanelActualizable, ActionListener, ListSelectionListener {

    private FachadaTorneos fachada;
    private String login;
    private boolean esEmpleado;

    private JList<String> lista;
    private JLabel lblSeleccion;
    private JTextField txtPareja;
    private JTextField txtEquipo;
    private JTextField txtIntegrantes;
    private JTextField txtPago;

    public PanelInscribirse(FachadaTorneos fachada, String login, boolean esEmpleado) {
        this.fachada = fachada;
        this.login = login;
        this.esEmpleado = esEmpleado;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Inscribirme a un torneo");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        lista = new JList<String>();
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.addListSelectionListener(this);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel formulario = new JPanel(new GridLayout(6, 2, 8, 8));
        formulario.setBorder(BorderFactory.createTitledBorder("Datos de la inscripción"));
        formulario.add(new JLabel("Torneo seleccionado:"));
        lblSeleccion = new JLabel("(ninguno)");
        formulario.add(lblSeleccion);
        formulario.add(new JLabel("Usuario de su pareja (dobles):"));
        txtPareja = new JTextField();
        formulario.add(txtPareja);
        formulario.add(new JLabel("Nombre del equipo (conjunto):"));
        txtEquipo = new JTextField();
        formulario.add(txtEquipo);
        formulario.add(new JLabel("Usuarios de los integrantes, separados por coma:"));
        txtIntegrantes = new JTextField();
        formulario.add(txtIntegrantes);
        formulario.add(new JLabel("Código de confirmación del pago (competitivo):"));
        txtPago = new JTextField();
        formulario.add(txtPago);
        formulario.add(new JLabel(""));
        JButton btnInscribir = new JButton("Inscribirme");
        btnInscribir.addActionListener(this);
        formulario.add(btnInscribir);
        add(formulario, BorderLayout.SOUTH);

        activarCampos(null);
    }

    @Override
    public void actualizar() {
        List<String> abiertos = new ArrayList<String>();
        List<String> todos = fachada.listarTorneos();
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).endsWith("Inscripciones abiertas")) {
                abiertos.add(todos.get(i));
            }
        }
        UtilInterfaz.llenarLista(lista, abiertos);
        activarCampos(null);
    }

    /** Cuando cambia la selección de la lista se activan los campos que aplican. */
    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            activarCampos(lista.getSelectedValue());
        }
    }

    private void activarCampos(String torneo) {
        boolean dobles = torneo != null && torneo.contains("| DOBLES |");
        boolean conjunto = torneo != null && torneo.contains("| CONJUNTO |");
        boolean competitivo = torneo != null && torneo.contains("| Competitivo |");
        if (esEmpleado) {
            // El empleado no paga; solo puede aplicar el pago de su pareja
            competitivo = competitivo && dobles;
        }
        lblSeleccion.setText(torneo == null ? "(ninguno)" : UtilInterfaz.darId(torneo));
        txtPareja.setEnabled(dobles);
        txtEquipo.setEnabled(conjunto);
        txtIntegrantes.setEnabled(conjunto);
        txtPago.setEnabled(competitivo);
        if (!dobles) {
            txtPareja.setText("");
        }
        if (!conjunto) {
            txtEquipo.setText("");
            txtIntegrantes.setText("");
        }
        if (!competitivo) {
            txtPago.setText("");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String torneo = lista.getSelectedValue();
        if (torneo == null) {
            mostrarError("Seleccione un torneo de la lista.");
            return;
        }
        String id = UtilInterfaz.darId(torneo);
        String pago = null;
        if (txtPago.isEnabled()) {
            pago = txtPago.getText().trim();
            if (pago.isEmpty() && esEmpleado) {
                pago = null;
            } else if (pago.isEmpty()) {
                mostrarError("Este torneo es competitivo: escriba el código de confirmación del pago.");
                return;
            }
        }
        try {
            if (txtPareja.isEnabled()) {
                String pareja = txtPareja.getText().trim();
                if (pareja.isEmpty()) {
                    mostrarError("Escriba el usuario de su pareja.");
                    return;
                }
                fachada.inscribirPareja(login, pareja, id, pago);
            } else if (txtEquipo.isEnabled()) {
                String equipo = txtEquipo.getText().trim();
                List<String> integrantes = leerIntegrantes();
                if (equipo.isEmpty() || integrantes.isEmpty()) {
                    mostrarError("Escriba el nombre del equipo y los usuarios de los integrantes.");
                    return;
                }
                fachada.inscribirEquipo(login, id, equipo, integrantes, pago);
            } else {
                fachada.inscribirIndividual(login, id, pago);
            }
            JOptionPane.showMessageDialog(this, "Inscripción registrada en el torneo " + id + ".",
                    "Inscripción", JOptionPane.INFORMATION_MESSAGE);
            actualizar();
        } catch (OperacionRechazadaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private List<String> leerIntegrantes() {
        List<String> integrantes = new ArrayList<String>();
        String[] partes = txtIntegrantes.getText().split(",");
        for (int i = 0; i < partes.length; i++) {
            String usuario = partes[i].trim();
            if (!usuario.isEmpty()) {
                integrantes.add(usuario);
            }
        }
        return integrantes;
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo inscribir", JOptionPane.ERROR_MESSAGE);
    }
}
