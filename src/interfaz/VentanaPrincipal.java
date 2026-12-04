package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import fachada.FachadaTorneos;
import fachada.OperacionesComercio;

/**
 * Estructura común de las tres ventanas (administrador, participante y empleado):
 * arriba un encabezado con el nombre del usuario y el botón de cerrar sesión,
 * a la izquierda el menú de opciones y a la derecha el panel de la opción elegida.
 *
 * Los paneles se cambian con un CardLayout. Cada subclase dice cuáles son sus
 * opciones y qué panel corresponde a cada una.
 */
public abstract class VentanaPrincipal extends JFrame implements ActionListener {

    private static final String CERRAR_SESION = "CERRAR_SESION";

    protected FachadaTorneos fachada;
    protected OperacionesComercio comercio;
    protected String loginActual;

    private CardLayout tarjetas;
    private Map<String, JPanel> paneles;
    private JPanel panelContenido;
    private JLabel lblOpcionActual;

    public VentanaPrincipal(FachadaTorneos fachada, OperacionesComercio comercio, String loginActual) {
        this.fachada = fachada;
        this.comercio = comercio;
        this.loginActual = loginActual;

        setTitle("Club Deportivo - " + darTitulo());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new CierreVentana());
        setLayout(new BorderLayout());

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearMenu(), BorderLayout.WEST);

        tarjetas = new CardLayout();
        panelContenido = new JPanel(tarjetas);
        paneles = new HashMap<String, JPanel>();
        String[] opciones = darOpciones();
        for (int i = 0; i < opciones.length; i++) {
            JPanel panel = crearPanel(opciones[i]);
            paneles.put(opciones[i], panel);
            panelContenido.add(panel, opciones[i]);
        }
        add(panelContenido, BorderLayout.CENTER);

        if (opciones.length > 0) {
            mostrarOpcion(opciones[0]);
        }

        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    /** Ej: "Administrador". */
    protected abstract String darTitulo();

    /** Textos de los botones del menú, en el orden en que se muestran. */
    protected abstract String[] darOpciones();

    /** Panel que se muestra cuando el usuario elige esa opción del menú. */
    protected abstract JPanel crearPanel(String opcion);

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        encabezado.setBackground(new Color(33, 74, 120));

        JLabel lblSaludo = new JLabel(darTitulo() + "  |  " + fachada.darNombreUsuario(loginActual));
        lblSaludo.setForeground(Color.WHITE);
        lblSaludo.setFont(new Font("SansSerif", Font.BOLD, 16));
        encabezado.add(lblSaludo, BorderLayout.WEST);

        lblOpcionActual = new JLabel();
        lblOpcionActual.setForeground(Color.WHITE);
        encabezado.add(lblOpcionActual, BorderLayout.CENTER);
        lblOpcionActual.setHorizontalAlignment(JLabel.CENTER);

        JButton btnCerrar = new JButton("Cerrar sesión");
        btnCerrar.setActionCommand(CERRAR_SESION);
        btnCerrar.addActionListener(this);
        encabezado.add(btnCerrar, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel crearMenu() {
        String[] opciones = darOpciones();
        // Se deja una fila de más para que los botones no queden tan altos si son pocos
        JPanel menu = new JPanel(new GridLayout(Math.max(opciones.length, 12), 1, 0, 4));
        menu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        for (int i = 0; i < opciones.length; i++) {
            JButton boton = new JButton(opciones[i]);
            boton.setActionCommand(opciones[i]);
            boton.addActionListener(this);
            boton.setHorizontalAlignment(JButton.LEFT);
            menu.add(boton);
        }
        return menu;
    }

    /** Muestra el panel de la opción y, si muestra datos que cambian, los vuelve a cargar. */
    protected void mostrarOpcion(String opcion) {
        JPanel panel = paneles.get(opcion);
        if (panel instanceof PanelActualizable) {
            ((PanelActualizable) panel).actualizar();
        }
        tarjetas.show(panelContenido, opcion);
        lblOpcionActual.setText(opcion);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String comando = e.getActionCommand();
        if (CERRAR_SESION.equals(comando)) {
            fachada.guardarDatos();
            dispose();
            VentanaLogin.volverAlLogin(fachada, comercio);
        } else {
            mostrarOpcion(comando);
        }
    }

    /** Al cerrar con la X se guardan los datos y se termina el programa. */
    private class CierreVentana extends WindowAdapter {
        @Override
        public void windowClosing(WindowEvent e) {
            fachada.guardarDatos();
            dispose();
            System.exit(0);
        }
    }
}
