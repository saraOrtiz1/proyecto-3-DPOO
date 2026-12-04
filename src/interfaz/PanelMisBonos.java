package interfaz;

import java.util.List;

import fachada.FachadaTorneos;

/** Bonos de descuento ganados en torneos recreativos que todavía no se han usado. */
public class PanelMisBonos extends PanelLista {

    private FachadaTorneos fachada;
    private String login;

    public PanelMisBonos(FachadaTorneos fachada, String login) {
        super("Mis bonos de descuento", "No tiene bonos disponibles.");
        this.fachada = fachada;
        this.login = login;
    }

    @Override
    protected List<String> cargarLineas() {
        return fachada.consultarBonos(login);
    }
}
