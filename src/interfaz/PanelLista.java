package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import fachada.OperacionRechazadaException;

/**
 * Panel que solo muestra una lista de consulta (mis torneos, mis bonos, mis reservas...).
 * Cada subclase dice de dónde salen las líneas.
 */
public abstract class PanelLista extends JPanel implements PanelActualizable, ActionListener {

    protected JList<String> lista;
    private JLabel lblVacio;
    private String textoVacio;

    public PanelLista(String titulo, String textoVacio) {
        this.textoVacio = textoVacio;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        lista = new JList<String>();
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel abajo = new JPanel(new BorderLayout());
        lblVacio = new JLabel(textoVacio);
        abajo.add(lblVacio, BorderLayout.WEST);
        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(this);
        abajo.add(btnActualizar, BorderLayout.EAST);
        add(abajo, BorderLayout.SOUTH);
    }

    /** Líneas que se muestran en la lista. */
    protected abstract List<String> cargarLineas();

    @Override
    public void actualizar() {
        try {
            List<String> lineas = cargarLineas();
            UtilInterfaz.llenarLista(lista, lineas);
            lblVacio.setText(textoVacio);
            lblVacio.setVisible(lineas.isEmpty());
        } catch (OperacionRechazadaException ex) {
            // Por ejemplo, un estudiante no tiene reservas porque solo los socios reservan
            UtilInterfaz.llenarLista(lista, new ArrayList<String>());
            lblVacio.setText(ex.getMessage());
            lblVacio.setVisible(true);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        actualizar();
    }
}
