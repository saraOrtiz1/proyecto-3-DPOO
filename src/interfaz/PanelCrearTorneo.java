package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import fachada.FachadaTorneos;
import fachada.OperacionRechazadaException;

/**
 * Formulario para crear un torneo (HU-T01). La interfaz solo revisa el FORMATO de lo escrito
 * (que la fecha y la tarifa sean válidas); las reglas del negocio las valida la fachada.
 */
public class PanelCrearTorneo extends JPanel implements PanelActualizable {

    private FachadaTorneos fachada;
    private String login;

    private JTextField txtNombre;
    private JComboBox<String> cmbTipo;
    private JComboBox<String> cmbModalidad;
    private JComboBox<String> cmbDisciplina;
    private JTextField txtFecha;
    private JComboBox<String> cmbCategoria;
    private JComboBox<String> cmbNivel;
    private JSpinner spnEdad;
    private JSpinner spnCupos;
    private JTextField txtTarifa;

    public PanelCrearTorneo(FachadaTorneos fachada, String login) {
        this.fachada = fachada;
        this.login = login;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Crear torneo");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        txtNombre = new JTextField();
        cmbTipo = new JComboBox<String>(new String[] { "RECREATIVO", "COMPETITIVO" });
        cmbModalidad = new JComboBox<String>(new String[] { "INDIVIDUAL", "DOBLES", "CONJUNTO" });
        cmbDisciplina = new JComboBox<String>();
        cmbDisciplina.setEditable(true); // los deportes de conjunto pueden no estar en la lista de instalaciones
        txtFecha = new JTextField(LocalDate.now().plusDays(7).format(UtilInterfaz.FORMATO_FECHA));
        cmbCategoria = new JComboBox<String>(new String[] { "Por nivel", "Por edad máxima" });
        cmbNivel = new JComboBox<String>(new String[] { "PRINCIPIANTE", "INTERMEDIO", "AVANZADO" });
        spnEdad = new JSpinner(new SpinnerNumberModel(18, 1, 100, 1));
        spnCupos = new JSpinner(new SpinnerNumberModel(8, 1, 1000, 1));
        txtTarifa = new JTextField("0");

        cmbTipo.addActionListener(e -> actualizarCampos());
        cmbCategoria.addActionListener(e -> actualizarCampos());

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Nombre del torneo:"));
        formulario.add(txtNombre);
        formulario.add(new JLabel("Tipo:"));
        formulario.add(cmbTipo);
        formulario.add(new JLabel("Modalidad:"));
        formulario.add(cmbModalidad);
        formulario.add(new JLabel("Deporte o disciplina:"));
        formulario.add(cmbDisciplina);
        formulario.add(new JLabel("Fecha (DD/MM/AAAA):"));
        formulario.add(txtFecha);
        formulario.add(new JLabel("La categoría se define:"));
        formulario.add(cmbCategoria);
        formulario.add(new JLabel("Nivel requerido:"));
        formulario.add(cmbNivel);
        formulario.add(new JLabel("Edad máxima permitida:"));
        formulario.add(spnEdad);
        formulario.add(new JLabel("Cupos totales:"));
        formulario.add(spnCupos);
        formulario.add(new JLabel("Tarifa de inscripción (solo competitivos):"));
        formulario.add(txtTarifa);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(formulario, BorderLayout.NORTH);
        add(contenedor, BorderLayout.CENTER);

        JButton btnCrear = new JButton("Crear torneo");
        btnCrear.addActionListener(e -> crear());
        JPanel sur = new JPanel();
        sur.add(btnCrear);
        add(sur, BorderLayout.SOUTH);

        actualizarCampos();
    }

    /** Solo se habilita lo que aplica: nivel o edad según la categoría, y la tarifa si es competitivo. */
    private void actualizarCampos() {
        boolean porNivel = cmbCategoria.getSelectedItem().equals("Por nivel");
        cmbNivel.setEnabled(porNivel);
        spnEdad.setEnabled(!porNivel);
        boolean competitivo = cmbTipo.getSelectedItem().equals("COMPETITIVO");
        txtTarifa.setEnabled(competitivo);
        if (!competitivo) {
            txtTarifa.setText("0");
        }
    }

    @Override
    public void actualizar() {
        Object anterior = cmbDisciplina.getSelectedItem();
        cmbDisciplina.removeAllItems();
        for (String d : fachada.listarDisciplinas()) {
            cmbDisciplina.addItem(d);
        }
        if (anterior != null) {
            cmbDisciplina.setSelectedItem(anterior);
        }
    }

    private void crear() {
        String nombre = txtNombre.getText().trim();
        Object disciplinaEscogida = cmbDisciplina.getSelectedItem();
        String disciplina = (disciplinaEscogida == null) ? "" : disciplinaEscogida.toString().trim();
        if (nombre.isEmpty() || disciplina.isEmpty()) {
            mostrarError("Escriba el nombre del torneo y la disciplina.");
            return;
        }
        LocalDate fecha = UtilInterfaz.leerFecha(txtFecha.getText());
        if (fecha == null) {
            mostrarError("La fecha debe tener el formato DD/MM/AAAA.");
            return;
        }
        double tarifa = 0;
        if (txtTarifa.isEnabled()) {
            try {
                tarifa = Double.parseDouble(txtTarifa.getText().trim());
            } catch (NumberFormatException ex) {
                mostrarError("La tarifa debe ser un número.");
                return;
            }
        }
        boolean porNivel = cmbCategoria.getSelectedItem().equals("Por nivel");
        Integer edadMaxima = porNivel ? null : Integer.valueOf(((Number) spnEdad.getValue()).intValue());
        String nivel = porNivel ? (String) cmbNivel.getSelectedItem() : null;
        int cupos = ((Number) spnCupos.getValue()).intValue();
        try {
            String id = fachada.crearTorneo(login, nombre, (String) cmbTipo.getSelectedItem(),
                    (String) cmbModalidad.getSelectedItem(), disciplina, fecha, edadMaxima, nivel, cupos, tarifa);
            JOptionPane.showMessageDialog(this, "Torneo creado con id " + id + ". Estado: Inscripciones abiertas.",
                    "Torneo creado", JOptionPane.INFORMATION_MESSAGE);
            txtNombre.setText("");
        } catch (OperacionRechazadaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo crear el torneo", JOptionPane.ERROR_MESSAGE);
    }
}
