package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import fachada.OperacionRechazadaException;
import fachada.OperacionesComercio;

/** Reporte de ventas de la tienda y la cafetería entre dos fechas. */
public class PanelReporteVentas extends JPanel {

    private OperacionesComercio comercio;
    private JComboBox<String> cmbTipo;
    private JTextField txtDesde;
    private JTextField txtHasta;
    private JTextArea txtReporte;

    public PanelReporteVentas(OperacionesComercio comercio) {
        this.comercio = comercio;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("Reporte de ventas");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        LocalDate hoy = LocalDate.now();
        cmbTipo = new JComboBox<String>(new String[] { "tienda", "cafeteria", "ventas", "todos" });
        txtDesde = new JTextField(hoy.minusDays(14).format(UtilInterfaz.FORMATO_FECHA), 9);
        txtHasta = new JTextField(hoy.format(UtilInterfaz.FORMATO_FECHA), 9);
        JButton btnGenerar = new JButton("Generar reporte");
        btnGenerar.addActionListener(e -> generar());

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtros.add(new JLabel("Tipo:"));
        filtros.add(cmbTipo);
        filtros.add(new JLabel("Desde (DD/MM/AAAA):"));
        filtros.add(txtDesde);
        filtros.add(new JLabel("Hasta:"));
        filtros.add(txtHasta);
        filtros.add(btnGenerar);

        txtReporte = new JTextArea();
        txtReporte.setEditable(false);
        txtReporte.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.add(filtros, BorderLayout.NORTH);
        centro.add(new JScrollPane(txtReporte), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    private void generar() {
        LocalDate desde = UtilInterfaz.leerFecha(txtDesde.getText());
        LocalDate hasta = UtilInterfaz.leerFecha(txtHasta.getText());
        if (desde == null || hasta == null) {
            JOptionPane.showMessageDialog(this, "Las fechas deben tener el formato DD/MM/AAAA.",
                    "Fecha inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // El generador de reportes trabaja con Date; se toma el día final completo
        Date inicio = Date.from(desde.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date fin = Date.from(hasta.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
        try {
            txtReporte.setText(comercio.generarReporte((String) cmbTipo.getSelectedItem(), inicio, fin));
            txtReporte.setCaretPosition(0);
        } catch (OperacionRechazadaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo generar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
