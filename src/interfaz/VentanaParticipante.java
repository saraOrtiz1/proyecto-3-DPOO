package interfaz;

import javax.swing.JPanel;

import fachada.FachadaTorneos;
import fachada.OperacionesComercio;

/** Ventana de socios, estudiantes y externos. */
public class VentanaParticipante extends VentanaPrincipal {

    public static final String INSCRIBIRME = "Inscribirme a un torneo";
    public static final String SALIRME = "Salirme de un torneo";
    public static final String MIS_TORNEOS = "Mis torneos";
    public static final String MIS_BONOS = "Mis bonos";
    public static final String CONSULTAR_TORNEOS = "Consultar torneos";
    public static final String TIENDA = "Comprar en la tienda";
    public static final String CAFETERIA = "Comprar en la cafetería";
    public static final String RESERVAR = "Reservar instalación";
    public static final String MIS_RESERVAS = "Mis reservas";

    public VentanaParticipante(FachadaTorneos fachada, OperacionesComercio comercio, String login) {
        super(fachada, comercio, login);
    }

    @Override
    protected String darTitulo() {
        return "Participante";
    }

    @Override
    protected String[] darOpciones() {
        String[] opciones = { MIS_TORNEOS, INSCRIBIRME, SALIRME, CONSULTAR_TORNEOS, MIS_BONOS,
                TIENDA, CAFETERIA, RESERVAR, MIS_RESERVAS };
        return opciones;
    }

    @Override
    protected JPanel crearPanel(String opcion) {
        // Las pantallas se van agregando aquí a medida que se construyen
        return new PanelPendiente(opcion);
    }
}
