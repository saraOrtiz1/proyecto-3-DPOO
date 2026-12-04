package interfaz;

import java.util.List;

import fachada.FachadaTorneos;

/** Solicitudes de cambio de turno del empleado y su estado. */
public class PanelMisSolicitudes extends PanelLista {

    private FachadaTorneos fachada;
    private String login;

    public PanelMisSolicitudes(FachadaTorneos fachada, String login) {
        super("Mis solicitudes de cambio de turno", "No ha hecho solicitudes.");
        this.fachada = fachada;
        this.login = login;
    }

    @Override
    protected List<String> cargarLineas() {
        return fachada.listarMisSolicitudes(login);
    }
}
