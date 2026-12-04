package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import fachada.FachadaTorneos;
import fachada.OperacionRechazadaException;
import fachada.OperacionesComercio;

/**
 * Ventana de inicio de sesión. Pide usuario y contraseña, valida con la fachada
 * y abre la ventana que le corresponde al rol. Desde aquí también se llega
 * al formulario de crear cuenta.
 */
public class VentanaLogin extends JFrame implements ActionListener {

    private static final String ENTRAR = "ENTRAR";
    private static final String CREAR_CUENTA = "CREAR_CUENTA";

    private FachadaTorneos fachada;
    private OperacionesComercio comercio;

    private JTextField txtUsuario;
    private JPasswordField txtPassword;

    public VentanaLogin(FachadaTorneos fachada, OperacionesComercio comercio) {
        this.fachada = fachada;
        this.comercio = comercio;

        setTitle("Club Deportivo - Iniciar sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("INICIAR SESIÓN", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelCampos = new JPanel(new GridLayout(4, 1, 5, 5));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        panelCampos.add(new JLabel("Usuario"));
        txtUsuario = new JTextField(15);
        panelCampos.add(txtUsuario);
        panelCampos.add(new JLabel("Contraseña"));
        txtPassword = new JPasswordField(15);
        panelCampos.add(txtPassword);
        add(panelCampos, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new GridLayout(2, 1, 5, 5));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));
        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.setActionCommand(ENTRAR);
        btnEntrar.addActionListener(this);
        panelBotones.add(btnEntrar);
        JButton btnCrear = new JButton("Crear cuenta");
        btnCrear.setActionCommand(CREAR_CUENTA);
        btnCrear.addActionListener(this);
        panelBotones.add(btnCrear);
        add(panelBotones, BorderLayout.SOUTH);

        // Enter en la contraseña también intenta entrar
        txtPassword.setActionCommand(ENTRAR);
        txtPassword.addActionListener(this);
        getRootPane().setDefaultButton(btnEntrar);

        setSize(360, 340);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String comando = e.getActionCommand();
        if (ENTRAR.equals(comando)) {
            entrar();
        } else if (CREAR_CUENTA.equals(comando)) {
            DialogoCrearCuenta dialogo = new DialogoCrearCuenta(this, fachada);
            dialogo.setVisible(true);
        }
    }

    private void entrar() {
        String login = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (login.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escriba el usuario y la contraseña.",
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String rol = fachada.autenticar(login, password);
            VentanaPrincipal ventana = crearVentana(rol, login);
            ventana.setVisible(true);
            dispose();
        } catch (OperacionRechazadaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo entrar",
                    JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
        }
    }

    /** Escoge la ventana según el rol que devuelve la fachada. */
    private VentanaPrincipal crearVentana(String rol, String login) {
        if (rol.equals("ADMINISTRADOR")) {
            return new VentanaAdministrador(fachada, comercio, login);
        } else if (rol.equals("ENTRENADOR") || rol.equals("FISIOTERAPEUTA")) {
            return new VentanaEmpleado(fachada, comercio, login);
        } else {
            // SOCIO, ESTUDIANTE o EXTERNO
            return new VentanaParticipante(fachada, comercio, login);
        }
    }

    /** Lo usa la ventana principal al cerrar sesión para volver al login. */
    public static void volverAlLogin(FachadaTorneos fachada, OperacionesComercio comercio) {
        VentanaLogin login = new VentanaLogin(fachada, comercio);
        login.setVisible(true);
    }
}
