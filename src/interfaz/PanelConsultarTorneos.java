package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;

import fachada.FachadaTorneos;
import fachada.OperacionRechazadaException;

/**
 * Lista de todos los torneos y, al seleccionar uno, su detalle (HU-T12).
 * Lo usan las tres ventanas.
 */
public class PanelConsultarTorneos extends JPanel implements PanelActualizable, ActionListener {

    private static final String VER_DETALLE = "VER_DETALLE";
    private static final String ACTUALIZAR = "ACTUALIZAR";

    private FachadaTorneos fachada;
    private JList<String> lista;
    private JTextArea txtDetalle;

    public PanelConsultarTorneos(FachadaTorneos fachada) {
        this.fachada = fachada;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Torneos del club");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        lista = new JList<String>();
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        txtDetalle = new JTextArea();
        txtDetalle.setEditable(false);
        txtDetalle.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel centro = new JPanel(new GridLayout(2, 1, 10, 10));
        centro.add(new JScrollPane(lista));
        centro.add(new JScrollPane(txtDetalle));
        add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel();
        JButton btnDetalle = new JButton("Ver detalle");
        btnDetalle.setActionCommand(VER_DETALLE);
        btnDetalle.addActionListener(this);
        botones.add(btnDetalle);
        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.setActionCommand(ACTUALIZAR);
        btnActualizar.addActionListener(this);
        botones.add(btnActualizar);
        add(botones, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        List<String> torneos = fachada.listarTorneos();
        UtilInterfaz.llenarLista(lista, torneos);
        if (torneos.isEmpty()) {
            txtDetalle.setText("No hay torneos registrados.");
        } else {
            txtDetalle.setText("Seleccione un torneo y oprima \"Ver detalle\".");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (ACTUALIZAR.equals(e.getActionCommand())) {
            actualizar();
            return;
        }
        String seleccionado = lista.getSelectedValue();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un torneo de la lista.");
            return;
        }
        try {
            txtDetalle.setText(fachada.consultarDetalleTorneo(UtilInterfaz.darId(seleccionado)));
            txtDetalle.setCaretPosition(0);
        } catch (OperacionRechazadaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
