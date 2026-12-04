package interfaz;

import javax.swing.JPanel;

import fachada.FachadaTorneos;
import fachada.OperacionesComercio;

/** Ventana de entrenadores y fisioterapeutas. */
public class VentanaEmpleado extends VentanaPrincipal {

    public static final String MIS_TURNOS = "Mis turnos";
    public static final String CAMBIO_TURNO = "Solicitar cambio de turno";
    public static final String MIS_SOLICITUDES = "Mis solicitudes";
    public static final String INSCRIBIRME = "Inscribirme a un torneo";
    public static final String SALIRME = "Salirme de un torneo";
    public static final String MIS_TORNEOS = "Mis torneos";
    public static final String CONSULTAR_TORNEOS = "Consultar torneos";
    public static final String SUGERIR = "Sugerir un producto";
    public static final String MIS_SUGERENCIAS = "Mis sugerencias";
    public static final String ALERGENOS = "Completar alérgenos";

    public VentanaEmpleado(FachadaTorneos fachada, OperacionesComercio comercio, String login) {
        super(fachada, comercio, login);
    }

    @Override
    protected String darTitulo() {
        return "Empleado";
    }

    @Override
    protected String[] darOpciones() {
        String[] opciones = { MIS_TURNOS, CAMBIO_TURNO, MIS_SOLICITUDES, MIS_TORNEOS, INSCRIBIRME,
                SALIRME, CONSULTAR_TORNEOS, SUGERIR, MIS_SUGERENCIAS, ALERGENOS };
        return opciones;
    }

    @Override
    protected JPanel crearPanel(String opcion) {
        // Las pantallas de torneos son las mismas del participante
        if (opcion.equals(MIS_TORNEOS)) {
            return new PanelMisTorneos(fachada, loginActual);
        } else if (opcion.equals(INSCRIBIRME)) {
            return new PanelInscribirse(fachada, loginActual, true);
        } else if (opcion.equals(SALIRME)) {
            return new PanelSalirme(fachada, loginActual);
        } else if (opcion.equals(CONSULTAR_TORNEOS)) {
            return new PanelConsultarTorneos(fachada);
        } else if (opcion.equals(MIS_TURNOS)) {
            return new PanelMisTurnos(fachada, loginActual);
        } else if (opcion.equals(CAMBIO_TURNO)) {
            return new PanelCambioTurno(fachada, loginActual);
        } else if (opcion.equals(MIS_SOLICITUDES)) {
            return new PanelMisSolicitudes(fachada, loginActual);
        } else if (opcion.equals(SUGERIR)) {
            return new PanelSugerirProducto(comercio, loginActual);
        } else if (opcion.equals(MIS_SUGERENCIAS)) {
            return new PanelMisSugerencias(comercio, loginActual);
        } else if (opcion.equals(ALERGENOS)) {
            return new PanelAlergenos(comercio, loginActual);
        }
        return new PanelPendiente(opcion);
    }
}
