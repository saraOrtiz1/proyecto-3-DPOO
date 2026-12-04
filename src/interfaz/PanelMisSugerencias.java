package interfaz;

import java.util.List;

import fachada.OperacionesComercio;

/** Sugerencias de productos que ha hecho el empleado y su estado. */
public class PanelMisSugerencias extends PanelLista {

    private OperacionesComercio comercio;
    private String login;

    public PanelMisSugerencias(OperacionesComercio comercio, String login) {
        super("Mis sugerencias de productos", "No ha hecho sugerencias.");
        this.comercio = comercio;
        this.login = login;
    }

    @Override
    protected List<String> cargarLineas() {
        return comercio.listarMisSugerencias(login);
    }
}
