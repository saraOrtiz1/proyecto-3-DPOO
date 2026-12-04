package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import fachada.FachadaTorneos;
import fachada.OperacionRechazadaException;

/** Salirse de un torneo para liberar el cupo (HU-T13). */
public class PanelSalirme extends JPanel implements PanelActualizable, ActionListener {

    private FachadaTorneos fachada;
    private String login;
    private JList<String> lista;

    public PanelSalirme(FachadaTorneos fachada, String login) {
        this.fachada = fachada;
        this.login = login;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Salirme de un torneo");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        lista = new JList<String>();
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel abajo = new JPanel();
        JButton btnSalir = new JButton("Salirme del torneo seleccionado");
        btnSalir.addActionListener(this);
        abajo.add(btnSalir);
        add(abajo, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        UtilInterfaz.llenarLista(lista, fachada.listarMisTorneos(login));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String torneo = lista.getSelectedValue();
        if (torneo == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un torneo de la lista.");
            return;
        }
        String id = UtilInterfaz.darId(torneo);
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Confirma que se quiere salir del torneo " + id + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            fachada.desinscribir(login, id);
            JOptionPane.showMessageDialog(this, "Se liberó su cupo en el torneo " + id + ".");
            actualizar();
        } catch (OperacionRechazadaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo salir", JOptionPane.ERROR_MESSAGE);
        }
    }
}
