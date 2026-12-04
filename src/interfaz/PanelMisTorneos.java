package interfaz;

import java.util.List;

import fachada.FachadaTorneos;

/** Torneos en los que está inscrito el usuario (participante o empleado). */
public class PanelMisTorneos extends PanelLista {

    private FachadaTorneos fachada;
    private String login;

    public PanelMisTorneos(FachadaTorneos fachada, String login) {
        super("Mis torneos", "Todavía no está inscrito en ningún torneo.");
        this.fachada = fachada;
        this.login = login;
    }

    @Override
    protected List<String> cargarLineas() {
        return fachada.listarMisTorneos(login);
    }
}
