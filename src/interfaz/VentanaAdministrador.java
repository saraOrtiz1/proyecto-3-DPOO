package interfaz;

import javax.swing.JPanel;

import fachada.ClubFachada;
import fachada.EstadisticasDemo;
import fachada.EstadisticasServicio;
import fachada.FachadaEstadisticas;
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
        if (opcion.equals(CREAR_TORNEO)) {
            return new PanelCrearTorneo(fachada, loginActual);
        } else if (opcion.equals(INICIAR_TORNEO)) {
            return new PanelAccionTorneo(fachada, loginActual, PanelAccionTorneo.Tipo.INICIAR);
        } else if (opcion.equals(REGISTRAR_RESULTADO)) {
            return new PanelRegistrarResultado(fachada, loginActual);
        } else if (opcion.equals(FINALIZAR_TORNEO)) {
            return new PanelAccionTorneo(fachada, loginActual, PanelAccionTorneo.Tipo.FINALIZAR);
        } else if (opcion.equals(CONSULTAR_TORNEOS)) {
            return new PanelConsultarTorneos(fachada);
        } else if (opcion.equals(LIBERAR_CUPOS)) {
            return new PanelAccionTorneo(fachada, loginActual, PanelAccionTorneo.Tipo.LIBERAR_CUPOS);
        } else if (opcion.equals(REPORTE_VENTAS)) {
            return new PanelReporteVentas(comercio);
        } else if (opcion.equals(CAMBIOS_TURNO)) {
            return new PanelCambiosTurno(fachada, loginActual);
        } else if (opcion.equals(TRASLADAR)) {
            return new PanelTrasladarProductos(comercio);
        } else if (opcion.equals(SUGERENCIAS)) {
            return new PanelRevisarSugerencias(comercio);
        } else if (opcion.equals(MENSUALIDAD)) {
            return new PanelMensualidad(comercio);
        } else if (opcion.equals(GRAFICAS)) {
            return new PanelGraficas(crearEstadisticas());
        }
        return new PanelPendiente(opcion);
    }

    /**
     * Arma la fachada de estadísticas con los mismos gestores que usa el club.
     * Si por alguna razón la fachada no es un ClubFachada, usa datos de demostración.
     */
    private FachadaEstadisticas crearEstadisticas() {
        if (fachada instanceof ClubFachada) {
            ClubFachada club = (ClubFachada) fachada;
            return new EstadisticasServicio(comercio, club.getHistorialRanking(),
                    club.getGestorTorneos(), club.getGestorInstalacion());
        }
        return new EstadisticasDemo();
    }
}
