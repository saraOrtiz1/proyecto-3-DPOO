package interfaz;

import java.awt.BorderLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Panel temporal para las opciones que todavía no tienen su pantalla.
 * Se va reemplazando a medida que se construye cada panel.
 */
public class PanelPendiente extends JPanel {

    public PanelPendiente(String opcion) {
        setLayout(new BorderLayout());
        add(new JLabel(opcion + " (en construcción)", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
