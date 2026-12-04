package interfaz;

import javax.swing.JPanel;

import fachada.FachadaTorneos;
import fachada.OperacionesComercio;

/** Ventana del administrador. Sus pantallas y el panel de gráficas los arma Sara. */
public class VentanaAdministrador extends VentanaPrincipal {

    public static final String CREAR_TORNEO = "Crear torneo";
    public static final String INICIAR_TORNEO = "Iniciar torneo";
    public static final String REGISTRAR_RESULTADO = "Registrar resultados";
    public static final String FINALIZAR_TORNEO = "Finalizar torneo";
    public static final String CONSULTAR_TORNEOS = "Consultar torneos";
    public static final String REPORTE_VENTAS = "Reporte de ventas";
    public static final String LIBERAR_CUPOS = "Liberar cupos";
    public static final String CAMBIOS_TURNO = "Revisar cambios de turno";
    public static final String TRASLADAR = "Trasladar productos";
    public static final String SUGERENCIAS = "Revisar sugerencias";
    public static final String MENSUALIDAD = "Registrar mensualidad";
    public static final String GRAFICAS = "Gráficas";

    public VentanaAdministrador(FachadaTorneos fachada, OperacionesComercio comercio, String login) {
        super(fachada, comercio, login);
    }

    @Override
    protected String darTitulo() {
        return "Administrador";
    }

    @Override
    protected String[] darOpciones() {
        String[] opciones = { CREAR_TORNEO, INICIAR_TORNEO, REGISTRAR_RESULTADO, FINALIZAR_TORNEO,
                CONSULTAR_TORNEOS, LIBERAR_CUPOS, REPORTE_VENTAS, CAMBIOS_TURNO, TRASLADAR,
                SUGERENCIAS, MENSUALIDAD, GRAFICAS };
        return opciones;
    }

    @Override
    protected JPanel crearPanel(String opcion) {
        return new PanelPendiente(opcion);
    }
}
