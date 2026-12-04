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
        if (opcion.equals(MIS_TORNEOS)) {
            return new PanelMisTorneos(fachada, loginActual);
        } else if (opcion.equals(INSCRIBIRME)) {
            return new PanelInscribirse(fachada, loginActual, false);
        } else if (opcion.equals(SALIRME)) {
            return new PanelSalirme(fachada, loginActual);
        } else if (opcion.equals(CONSULTAR_TORNEOS)) {
            return new PanelConsultarTorneos(fachada);
        } else if (opcion.equals(MIS_BONOS)) {
            return new PanelMisBonos(fachada, loginActual);
        } else if (opcion.equals(TIENDA)) {
            return new PanelTienda(fachada, comercio, loginActual);
        } else if (opcion.equals(CAFETERIA)) {
            return new PanelCafeteria(comercio, loginActual);
        } else if (opcion.equals(RESERVAR)) {
            return new PanelReservar(fachada, loginActual);
        } else if (opcion.equals(MIS_RESERVAS)) {
            return new PanelMisReservas(fachada, loginActual);
        }
        return new PanelPendiente(opcion);
    }
}
