package interfaz;

import java.util.List;

import fachada.FachadaTorneos;

/** Revisión de las solicitudes de cambio de turno (HU-ADM-02): el administrador aprueba o rechaza. */
public class PanelCambiosTurno extends PanelAdmin {

    private FachadaTorneos fachada;
    private String login;

    public PanelCambiosTurno(FachadaTorneos fachada, String login) {
        super("Revisar cambios de turno",
                "Seleccione una solicitud pendiente. Al aprobar, cada franja debe quedar con 2 entrenadores y 1 fisioterapeuta.",
                "No hay solicitudes pendientes.");
        this.fachada = fachada;
        this.login = login;
        agregarBoton("Aprobar", new Accion() {
            public void ejecutar() {
                fachada.aprobarCambioTurno(PanelCambiosTurno.this.login, idSeleccionado());
                informar("Solicitud aprobada", "El cambio de turno quedó registrado.");
            }
        });
        agregarBoton("Rechazar", new Accion() {
            public void ejecutar() {
                fachada.rechazarCambioTurno(PanelCambiosTurno.this.login, idSeleccionado());
                informar("Solicitud rechazada", "El turno no cambia.");
            }
        });
    }

    @Override
    protected List<String> cargarLineas() {
        return fachada.listarSolicitudesPendientes(login);
    }
}
