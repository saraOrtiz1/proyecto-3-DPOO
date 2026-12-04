package interfaz;

import java.util.List;

import fachada.FachadaTorneos;

/** Turnos asignados al empleado. */
public class PanelMisTurnos extends PanelLista {

    private FachadaTorneos fachada;
    private String login;

    public PanelMisTurnos(FachadaTorneos fachada, String login) {
        super("Mis turnos (id | día y franja | área | rol)", "No tiene turnos asignados.");
        this.fachada = fachada;
        this.login = login;
    }

    @Override
    protected List<String> cargarLineas() {
        return fachada.listarMisTurnos(login);
    }
}
