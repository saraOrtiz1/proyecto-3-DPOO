package interfaz;

import java.util.List;

import fachada.FachadaTorneos;

/** Reservas de instalaciones que ha hecho el socio. */
public class PanelMisReservas extends PanelLista {

    private FachadaTorneos fachada;
    private String login;

    public PanelMisReservas(FachadaTorneos fachada, String login) {
        super("Mis reservas", "No tiene reservas.");
        this.fachada = fachada;
        this.login = login;
    }

    @Override
    protected List<String> cargarLineas() {
        return fachada.listarMisReservas(login);
    }
}
