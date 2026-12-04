package estadisticas;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import autenticacion.Administrador;
import autenticacion.Socio;
import comercio.RegistroTurnos;
import deportivo.Nivel;
import fachada.ClubFachada;
import fachada.EstadisticasServicio;
import persistencia.PersistenciaClub;

/** Gráfica de pastel: victorias, derrotas y empates, con los torneos jugados por la fachada. */
public class CalculadorResultadosTest {

    private ClubFachada crear() {
        ClubFachada f = new ClubFachada(null, new RegistroTurnos(), new PersistenciaClub("datos-prueba"));
        f.getAutenticador().registrarUsuario(new Administrador("admin", "1234"));
        for (String login : List.of("socio1", "socio2", "socio3")) {
            Socio s = new Socio(login, "1234", login, new Date());
            s.setNivel(Nivel.INTERMEDIO);
            f.getAutenticador().registrarUsuario(s);
        }
        return f;
    }

    /** Torneo individual en el que juegan socio1 y socio2 un solo encuentro con ese marcador. */
    private void jugar(ClubFachada f, String tipo, String login1, String login2, int local, int visitante) {
        String id = f.crearTorneo("admin", "Copa", tipo, "INDIVIDUAL", "Tenis", LocalDate.now(), null, null, 4,
                tipo.equals("COMPETITIVO") ? 30000 : 0);
        f.inscribirIndividual(login1, id, tipo.equals("COMPETITIVO") ? "PAGO" : null);
        f.inscribirIndividual(login2, id, tipo.equals("COMPETITIVO") ? "PAGO" : null);
        f.iniciarTorneo("admin", id);
        String linea = f.listarEncuentrosPendientes(id).get(0);
        f.registrarResultado("admin", id, linea.substring(0, linea.indexOf(" ")), local, visitante);
    }

    private double valor(DatosGrafica g, String etiqueta) {
        for (PuntoDato p : g.getPuntos()) {
            if (p.getEtiqueta().equals(etiqueta)) return p.getValor();
        }
        fail("Falta " + etiqueta);
        return -1;
    }

    private EstadisticasServicio servicio(ClubFachada f) {
        return new EstadisticasServicio(null, f.getHistorialRanking(), f.getGestorTorneos());
    }

    @Test
    public void testGanadorYPerdedorDeUnMismoEncuentro() {
        ClubFachada f = crear();
        jugar(f, "RECREATIVO", "socio1", "socio2", 3, 1);
        EstadisticasServicio s = servicio(f);

        DatosGrafica a = s.distribucionResultados("socio1", "TODAS");
        DatosGrafica b = s.distribucionResultados("socio2", "TODAS");

        assertEquals(List.of("Victorias", "Derrotas", "Empates"), a.getPuntos().stream().map(PuntoDato::getEtiqueta).toList());
        // El local gana 3-1: quien fue local tiene 1 victoria y el otro 1 derrota
        assertEquals(1.0, valor(a, "Victorias") + valor(b, "Victorias"), 0.001);
        assertEquals(1.0, valor(a, "Derrotas") + valor(b, "Derrotas"), 0.001);
        assertEquals(0.0, valor(a, "Empates"), 0.001);
    }

    @Test
    public void testSumaResultadosDeVariosTorneos() {
        ClubFachada f = crear();
        jugar(f, "RECREATIVO", "socio1", "socio2", 3, 1);
        jugar(f, "RECREATIVO", "socio1", "socio3", 3, 1);
        jugar(f, "RECREATIVO", "socio1", "socio2", 3, 1);
        DatosGrafica g = servicio(f).distribucionResultados("socio1", "TODAS");
        assertEquals(3.0, g.total(), 0.001); // 3 encuentros jugados por socio1
    }

    @Test
    public void testFiltroPorTipoDeCompetencia() {
        ClubFachada f = crear();
        jugar(f, "RECREATIVO", "socio1", "socio2", 3, 1);
        jugar(f, "COMPETITIVO", "socio1", "socio3", 2, 0);
        EstadisticasServicio s = servicio(f);

        assertEquals(2.0, s.distribucionResultados("socio1", "TODAS").total(), 0.001);
        assertEquals(1.0, s.distribucionResultados("socio1", "COMPETITIVO").total(), 0.001);
        assertEquals(1.0, s.distribucionResultados("socio1", "RECREATIVO").total(), 0.001);
        assertTrue(s.distribucionResultados("socio3", "RECREATIVO").estaVacia());
    }

    @Test
    public void testSinPartidosJugadosLaGraficaVieneVacia() {
        ClubFachada f = crear();
        assertTrue(servicio(f).distribucionResultados("socio1", "TODAS").estaVacia());
    }

    @Test
    public void testLosEncuentrosSinJugarNoCuentan() {
        ClubFachada f = crear();
        String id = f.crearTorneo("admin", "Copa", "RECREATIVO", "INDIVIDUAL", "Tenis", LocalDate.now(), null, null, 4, 0);
        f.inscribirIndividual("socio1", id, null);
        f.inscribirIndividual("socio2", id, null);
        f.iniciarTorneo("admin", id); // calendario generado, nada jugado
        assertTrue(servicio(f).distribucionResultados("socio1", "TODAS").estaVacia());
    }

    @Test
    public void testElFiltroDeParticipantesListaSoloQuienesJugaron() {
        ClubFachada f = crear();
        jugar(f, "RECREATIVO", "socio1", "socio2", 3, 1);
        assertEquals(List.of("socio1", "socio2"), servicio(f).listarParticipantesConResultados());
    }

    @Test
    public void testParametrosInvalidosSeRechazan() {
        EstadisticasServicio s = servicio(crear());
        assertThrows(fachada.OperacionRechazadaException.class, () -> s.distribucionResultados(" ", "TODAS"));
        assertThrows(fachada.OperacionRechazadaException.class, () -> s.distribucionResultados("socio1", "OTRO"));
        assertThrows(fachada.OperacionRechazadaException.class, () -> s.distribucionResultados("socio1", null));
    }
}
