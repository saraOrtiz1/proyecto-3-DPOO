package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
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
import javax.swing.JSpinner;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;

import fachada.FachadaTorneos;
import fachada.OperacionRechazadaException;

/**
 * Registro del marcador de un encuentro (HU-T08). A la izquierda los torneos en curso;
 * al escoger uno, a la derecha aparecen sus encuentros sin resultado.
 */
public class PanelRegistrarResultado extends JPanel implements PanelActualizable {

    private FachadaTorneos fachada;
    private String login;

    private JList<String> listaTorneos;
    private JList<String> listaEncuentros;
    private JSpinner spnLocal;
    private JSpinner spnVisitante;

    public PanelRegistrarResultado(FachadaTorneos fachada, String login) {
        this.fachada = fachada;
        this.login = login;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel encabezado = new JPanel(new GridLayout(2, 1));
        JLabel lblTitulo = new JLabel("Registrar resultados");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        encabezado.add(lblTitulo);
        encabezado.add(new JLabel("Escoja un torneo en curso, luego un encuentro y escriba el marcador."));
        add(encabezado, BorderLayout.NORTH);

        listaTorneos = new JList<String>();
        listaTorneos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaTorneos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarEncuentros();
            }
        });
        listaEncuentros = new JList<String>();
        listaEncuentros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel izquierda = new JPanel(new BorderLayout());
        izquierda.setBorder(BorderFactory.createTitledBorder("Torneos en curso"));
        izquierda.add(new JScrollPane(listaTorneos), BorderLayout.CENTER);
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setBorder(BorderFactory.createTitledBorder("Encuentros sin resultado"));
        derecha.add(new JScrollPane(listaEncuentros), BorderLayout.CENTER);

        JPanel centro = new JPanel(new GridLayout(1, 2, 10, 10));
        centro.add(izquierda);
        centro.add(derecha);
        add(centro, BorderLayout.CENTER);

        spnLocal = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
        spnVisitante = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
        JButton btnRegistrar = new JButton("Registrar resultado");
        btnRegistrar.addActionListener(e -> registrar());
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        sur.add(new JLabel("Marcador del local:"));
        sur.add(spnLocal);
        sur.add(new JLabel("del visitante:"));
        sur.add(spnVisitante);
        sur.add(btnRegistrar);
        add(sur, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        List<String> enCurso = new ArrayList<String>();
        for (String linea : fachada.listarTorneos()) {
            if (linea.endsWith("En curso")) {
                enCurso.add(linea);
            }
        }
        UtilInterfaz.llenarLista(listaTorneos, enCurso);
        UtilInterfaz.llenarLista(listaEncuentros, new ArrayList<String>());
    }

    private void cargarEncuentros() {
        String torneo = listaTorneos.getSelectedValue();
        List<String> encuentros = new ArrayList<String>();
        if (torneo != null) {
            encuentros = fachada.listarEncuentrosPendientes(UtilInterfaz.darId(torneo));
        }
        UtilInterfaz.llenarLista(listaEncuentros, encuentros);
    }

    private void registrar() {
        String torneo = listaTorneos.getSelectedValue();
        String encuentro = listaEncuentros.getSelectedValue();
        if (torneo == null || encuentro == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un torneo y un encuentro.", "Falta información",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int local = ((Number) spnLocal.getValue()).intValue();
        int visitante = ((Number) spnVisitante.getValue()).intValue();
        try {
            fachada.registrarResultado(login, UtilInterfaz.darId(torneo), UtilInterfaz.darId(encuentro),
                    local, visitante);
            cargarEncuentros();
            spnLocal.setValue(0);
            spnVisitante.setValue(0);
            String mensaje = "Resultado registrado y tabla actualizada.";
            if (listaEncuentros.getModel().getSize() == 0) {
                mensaje += "\nYa no quedan encuentros pendientes: puede finalizar el torneo.";
            }
            JOptionPane.showMessageDialog(this, mensaje, "Resultado registrado", JOptionPane.INFORMATION_MESSAGE);
        } catch (OperacionRechazadaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
