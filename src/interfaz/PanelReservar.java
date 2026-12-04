package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import fachada.FachadaTorneos;
import fachada.OperacionRechazadaException;

/**
 * Reserva de una cancha o mesa. La fachada asigna la instalación libre
 * y revisa que la modalidad y el número de jugadores tengan sentido.
 */
public class PanelReservar extends JPanel implements PanelActualizable, ActionListener {

    private static final String[] MODALIDADES = { "INDIVIDUAL", "DOBLES" };

    private FachadaTorneos fachada;
    private String login;

    private JComboBox<String> cbDisciplina;
    private JComboBox<String> cbModalidad;
    private JSpinner spJugadores;
    private JTextField txtFecha;
    private JComboBox<String> cbFranja;
    private JTextArea txtResultado;

    public PanelReservar(FachadaTorneos fachada, String login) {
        this.fachada = fachada;
        this.login = login;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Reservar instalación");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridLayout(6, 2, 8, 8));
        formulario.add(new JLabel("Disciplina:"));
        cbDisciplina = new JComboBox<String>();
        formulario.add(cbDisciplina);
        formulario.add(new JLabel("Modalidad:"));
        cbModalidad = new JComboBox<String>(MODALIDADES);
        formulario.add(cbModalidad);
        formulario.add(new JLabel("Número de jugadores:"));
        spJugadores = new JSpinner(new SpinnerNumberModel(2, 1, 10, 1));
        formulario.add(spJugadores);
        formulario.add(new JLabel("Fecha (DD/MM/AAAA):"));
        txtFecha = new JTextField();
        formulario.add(txtFecha);
        formulario.add(new JLabel("Bloque horario:"));
        cbFranja = new JComboBox<String>();
        formulario.add(cbFranja);
        formulario.add(new JLabel(""));
        JButton btnReservar = new JButton("Reservar");
        btnReservar.addActionListener(this);
        formulario.add(btnReservar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(formulario, BorderLayout.NORTH);
        add(norte, BorderLayout.CENTER);

        txtResultado = new JTextArea(5, 30);
        txtResultado.setEditable(false);
        txtResultado.setLineWrap(true);
        txtResultado.setWrapStyleWord(true);
        add(new JScrollPane(txtResultado), BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        cbDisciplina.removeAllItems();
        List<String> disciplinas = fachada.listarDisciplinas();
        for (int i = 0; i < disciplinas.size(); i++) {
            cbDisciplina.addItem(disciplinas.get(i));
        }
        cbFranja.removeAllItems();
        List<String> franjas = fachada.listarFranjasHorarias();
        for (int i = 0; i < franjas.size(); i++) {
            cbFranja.addItem(franjas.get(i));
        }
        txtFecha.setText(LocalDate.now().plusDays(1).format(UtilInterfaz.FORMATO_FECHA));
        txtResultado.setText("Las reservas son solo para socios. El pádel siempre es de dobles.");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (cbDisciplina.getSelectedItem() == null || cbFranja.getSelectedItem() == null) {
            mostrarError("No hay instalaciones para reservar.");
            return;
        }
        LocalDate fecha = UtilInterfaz.leerFecha(txtFecha.getText());
        if (fecha == null) {
            mostrarError("La fecha debe tener el formato DD/MM/AAAA.");
            return;
        }
        String disciplina = (String) cbDisciplina.getSelectedItem();
        String modalidad = (String) cbModalidad.getSelectedItem();
        int jugadores = (Integer) spJugadores.getValue();
        String franja = (String) cbFranja.getSelectedItem();
        try {
            txtResultado.setText(fachada.reservarInstalacion(login, disciplina, modalidad, jugadores, fecha, franja));
        } catch (OperacionRechazadaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo reservar", JOptionPane.ERROR_MESSAGE);
    }
}
