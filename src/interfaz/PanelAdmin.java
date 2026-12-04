package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import fachada.OperacionRechazadaException;

/**
 * Base de los paneles del administrador que siguen el mismo esquema:
 * una lista de la que se escoge un elemento y uno o varios botones que actúan sobre él.
 *
 * La subclase solo dice QUÉ lista se muestra (cargarLineas) y QUÉ hace cada botón (agregarBoton).
 * Esta clase se encarga de lo repetido: título, lista, mensajes de error y refrescar después de actuar.
 */
public abstract class PanelAdmin extends JPanel implements PanelActualizable {

    /** Lo que hace un botón. Puede lanzar OperacionRechazadaException. */
    public interface Accion {
        void ejecutar();
    }

    protected JList<String> lista;
    protected JPanel zonaAcciones;
    private JLabel lblVacio;
    private String textoVacio;

    protected PanelAdmin(String titulo, String ayuda, String textoVacio) {
        this.textoVacio = textoVacio;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel encabezado = new JPanel(new GridLayout(2, 1));
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        encabezado.add(lblTitulo);
        encabezado.add(new JLabel(ayuda));
        add(encabezado, BorderLayout.NORTH);

        lista = new JList<String>();
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel sur = new JPanel(new BorderLayout());
        lblVacio = new JLabel(textoVacio);
        lblVacio.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        sur.add(lblVacio, BorderLayout.NORTH);
        zonaAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        sur.add(zonaAcciones, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
    }

    /** Las líneas que se muestran en la lista. */
    protected abstract List<String> cargarLineas();

    @Override
    public void actualizar() {
        List<String> lineas = new ArrayList<String>();
        try {
            lineas = cargarLineas();
        } catch (OperacionRechazadaException ex) {
            error(ex.getMessage());
        }
        UtilInterfaz.llenarLista(lista, lineas);
        lblVacio.setText(textoVacio);
        lblVacio.setVisible(lineas.isEmpty());
    }

    /** Agrega un botón. Si la acción termina bien se refresca la lista; si se rechaza, se muestra el motivo. */
    protected JButton agregarBoton(String texto, final Accion accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(e -> {
            try {
                accion.ejecutar();
                actualizar();
            } catch (OperacionRechazadaException ex) {
                error(ex.getMessage());
            }
        });
        zonaAcciones.add(boton);
        return boton;
    }

    /** El id (primer campo) de la línea seleccionada. */
    protected String idSeleccionado() {
        String linea = lista.getSelectedValue();
        if (linea == null) {
            throw new OperacionRechazadaException("Seleccione un elemento de la lista.");
        }
        return UtilInterfaz.darId(linea);
    }

    protected void informar(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    protected void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo completar", JOptionPane.ERROR_MESSAGE);
    }
}
