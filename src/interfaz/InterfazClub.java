package interfaz;

import javax.swing.UIManager;

import comercio.CalculadorPuntos;
import comercio.GeneradorReportes;
import comercio.GestorDescuentos;
import comercio.Impuestos;
import comercio.ParametroFinanciero;
import comercio.RegistroTurnos;
import comercio.ReglaBebidaCaliente;
import fachada.ClubFachada;
import fachada.FachadaTorneos;
import fachada.OperacionesComercio;
import persistencia.PersistenciaClub;

/**
 * Punto de entrada de la interfaz gráfica. Arma la fachada igual que lo hacían
 * las consolas del Proyecto 2, carga los datos y abre la ventana de inicio de sesión.
 * Según el rol del usuario, el login abre la ventana del administrador,
 * del participante o del empleado.
 */
public class InterfazClub {

    public static final String CARPETA_DATOS = "datos";

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Si no se puede, se queda el aspecto por defecto de Swing
        }

        RegistroTurnos turnos = new RegistroTurnos();
        ParametroFinanciero parametros = new ParametroFinanciero(0.19, 0.08, 0.02, 8.0);
        OperacionesComercio comercio = new OperacionesComercio(new GestorDescuentos(parametros),
                new Impuestos(parametros), new CalculadorPuntos(parametros), new ReglaBebidaCaliente(),
                turnos, new GeneradorReportes());
        FachadaTorneos fachada = new ClubFachada(comercio, turnos, new PersistenciaClub(CARPETA_DATOS));
        fachada.cargarDatos();

        VentanaLogin login = new VentanaLogin(fachada, comercio);
        login.setVisible(true);
    }
}
