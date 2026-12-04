package interfaz;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import fachada.FachadaTorneos;

/**
 * Tres opciones del administrador tienen la misma forma: escoger un torneo y aplicarle una acción.
 * Este panel sirve para las tres (iniciar, finalizar y liberar cupos); el tipo decide cuál es.
 * La lista solo muestra los torneos en el estado que permite la acción.
 */
public class PanelAccionTorneo extends PanelAdmin {

    public enum Tipo { INICIAR, FINALIZAR, LIBERAR_CUPOS }

    private FachadaTorneos fachada;
    private String login;
    private Tipo tipo;

    public PanelAccionTorneo(FachadaTorneos fachada, String login, Tipo tipo) {
        super(darTitulo(tipo), darAyuda(tipo), "No hay torneos en el estado necesario para esta acción.");
        this.fachada = fachada;
        this.login = login;
        this.tipo = tipo;
        agregarBoton(darTextoBoton(tipo), new Accion() {
            public void ejecutar() { aplicar(); }
        });
    }

    private static String darTitulo(Tipo tipo) {
        if (tipo == Tipo.INICIAR) return "Iniciar torneo";
        if (tipo == Tipo.FINALIZAR) return "Finalizar torneo";
        return "Liberar cupos preferenciales";
    }

    private static String darAyuda(Tipo tipo) {
        if (tipo == Tipo.INICIAR) return "Seleccione un torneo con inscripciones abiertas. Se genera el calendario de encuentros.";
        if (tipo == Tipo.FINALIZAR) return "Seleccione un torneo en curso. Al finalizar se reparten los premios.";
        return "Seleccione un torneo con inscripciones abiertas. Los cupos preferenciales libres pasan a regulares.";
    }

    private static String darTextoBoton(Tipo tipo) {
        if (tipo == Tipo.INICIAR) return "Iniciar torneo";
        if (tipo == Tipo.FINALIZAR) return "Finalizar torneo";
        return "Liberar cupos";
    }

    /** Solo los torneos cuyo estado (último campo de la línea) permite la acción. */
    @Override
    protected List<String> cargarLineas() {
        String estado = (tipo == Tipo.FINALIZAR) ? "En curso" : "Inscripciones abiertas";
        List<String> lineas = new ArrayList<String>();
        for (String linea : fachada.listarTorneos()) {
            if (linea.endsWith(estado)) {
                lineas.add(linea);
            }
        }
        return lineas;
    }

    private void aplicar() {
        String id = idSeleccionado();
        if (tipo == Tipo.INICIAR) {
            fachada.iniciarTorneo(login, id);
            mostrarTexto("Torneo iniciado", "Calendario generado:\n\n"
                    + String.join("\n", fachada.listarEncuentrosPendientes(id)));
        } else if (tipo == Tipo.FINALIZAR) {
            int respuesta = JOptionPane.showConfirmDialog(this,
                    "Al finalizar se reparten los premios y no se pueden registrar más resultados. ¿Continuar?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
            fachada.finalizarTorneo(login, id);
            mostrarTexto("Torneo finalizado", fachada.consultarDetalleTorneo(id));
        } else {
            fachada.liberarCuposPreferenciales(login, id);
            informar("Cupos liberados", "Los cupos preferenciales libres pasaron a ser regulares.");
        }
    }

    private void mostrarTexto(String titulo, String texto) {
        JTextArea area = new JTextArea(texto, 18, 60);
        area.setEditable(false);
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.INFORMATION_MESSAGE);
    }
}
