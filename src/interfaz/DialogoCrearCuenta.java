package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import fachada.FachadaTorneos;
import fachada.OperacionRechazadaException;

/**
 * Formulario para que un estudiante o una persona externa cree su cuenta (HU-T07).
 * Aquí solo se revisa el formato de los datos; las reglas (usuario repetido,
 * matrícula válida, fecha válida) las revisa la fachada.
 */
public class DialogoCrearCuenta extends JDialog implements ActionListener {

    private static final String CAMBIO_TIPO = "CAMBIO_TIPO";
    private static final String GUARDAR = "GUARDAR";
    private static final String CANCELAR = "CANCELAR";

    private static final String[] TIPOS = { "Estudiante", "Externo" };
    private static final String[] NIVELES = { "PRINCIPIANTE", "INTERMEDIO", "AVANZADO" };
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private FachadaTorneos fachada;

    private JComboBox<String> cbTipo;
    private JTextField txtNombre;
    private JTextField txtDocumento;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JTextField txtFecha;
    private JComboBox<String> cbNivel;
    private JLabel lblCodigo;
    private JTextField txtCodigo;

    public DialogoCrearCuenta(JFrame padre, FachadaTorneos fachada) {
        super(padre, "Crear cuenta (participante)", true);
        this.fachada = fachada;
        setLayout(new BorderLayout());

        JPanel panelCampos = new JPanel(new GridLayout(8, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        panelCampos.add(new JLabel("Tipo"));
        cbTipo = new JComboBox<String>(TIPOS);
        cbTipo.setActionCommand(CAMBIO_TIPO);
        cbTipo.addActionListener(this);
        panelCampos.add(cbTipo);

        panelCampos.add(new JLabel("Nombre"));
        txtNombre = new JTextField();
        panelCampos.add(txtNombre);

        panelCampos.add(new JLabel("Documento"));
        txtDocumento = new JTextField();
        panelCampos.add(txtDocumento);

        panelCampos.add(new JLabel("Usuario"));
        txtUsuario = new JTextField();
        panelCampos.add(txtUsuario);

        panelCampos.add(new JLabel("Contraseña"));
        txtPassword = new JPasswordField();
        panelCampos.add(txtPassword);

        panelCampos.add(new JLabel("Fecha de nacimiento (DD/MM/AAAA)"));
        txtFecha = new JTextField();
        panelCampos.add(txtFecha);

        panelCampos.add(new JLabel("Nivel"));
        cbNivel = new JComboBox<String>(NIVELES);
        panelCampos.add(cbNivel);

        lblCodigo = new JLabel("Código estudiantil (matrícula)");
        panelCampos.add(lblCodigo);
        txtCodigo = new JTextField();
        panelCampos.add(txtCodigo);

        add(panelCampos, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        JButton btnGuardar = new JButton("Guardar datos");
        btnGuardar.setActionCommand(GUARDAR);
        btnGuardar.addActionListener(this);
        panelBotones.add(btnGuardar);
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setActionCommand(CANCELAR);
        btnCancelar.addActionListener(this);
        panelBotones.add(btnCancelar);
        add(panelBotones, BorderLayout.SOUTH);

        setSize(520, 380);
        setLocationRelativeTo(padre);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String comando = e.getActionCommand();
        if (CAMBIO_TIPO.equals(comando)) {
            // El código solo aplica para estudiantes
            boolean esEstudiante = cbTipo.getSelectedIndex() == 0;
            lblCodigo.setEnabled(esEstudiante);
            txtCodigo.setEnabled(esEstudiante);
            if (!esEstudiante) {
                txtCodigo.setText("");
            }
        } else if (GUARDAR.equals(comando)) {
            guardar();
        } else if (CANCELAR.equals(comando)) {
            dispose();
        }
    }

    private void guardar() {
        String nombre = txtNombre.getText().trim();
        String documento = txtDocumento.getText().trim();
        String login = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());
        String textoFecha = txtFecha.getText().trim();
        boolean esEstudiante = cbTipo.getSelectedIndex() == 0;
        String codigo = txtCodigo.getText().trim();

        if (nombre.isEmpty() || documento.isEmpty() || login.isEmpty() || password.isEmpty()
                || textoFecha.isEmpty()) {
            mostrarError("Todos los campos son obligatorios.");
            return;
        }
        if (esEstudiante && !codigo.matches("\\d{9}")) {
            mostrarError("El código estudiantil debe tener exactamente 9 dígitos.");
            return;
        }
        if (password.length() < 8 || !password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")) {
            mostrarError("La contraseña debe tener mínimo 8 caracteres, con letras y números.");
            return;
        }

        LocalDate fecha;
        try {
            fecha = LocalDate.parse(textoFecha, FORMATO_FECHA);
        } catch (DateTimeParseException ex) {
            mostrarError("La fecha debe tener el formato DD/MM/AAAA, por ejemplo 05/03/2004.");
            return;
        }

        String tipo;
        if (esEstudiante) {
            tipo = "ESTUDIANTE";
        } else {
            tipo = "EXTERNO";
            codigo = null;
        }
        String nivel = (String) cbNivel.getSelectedItem();

        try {
            fachada.registrarCuenta(nombre, documento, fecha, nivel, login, password, tipo, codigo);
            // Se guarda de una vez para no perder la cuenta si se cierra el programa
            fachada.guardarDatos();
            JOptionPane.showMessageDialog(this, "Cuenta creada. Ya puede iniciar sesión con " + login + ".",
                    "Cuenta creada", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (OperacionRechazadaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo crear la cuenta", JOptionPane.ERROR_MESSAGE);
    }
}
