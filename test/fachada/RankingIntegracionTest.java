package fachada;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Date;

import org.junit.jupiter.api.Test;

import autenticacion.Administrador;
import autenticacion.Socio;
import comercio.RegistroTurnos;
import deportivo.Nivel;
import estadisticas.DatosGrafica;
import estadisticas.HistorialRanking;
import persistencia.PersistenciaClub;

/** De un resultado de torneo hasta la gráfica de ranking, incluido guardar y volver a cargar. */
public class RankingIntegracionTest {

    private ClubFachada crear(String carpeta) {
        ClubFachada f = new ClubFachada(null, new RegistroTurnos(), new PersistenciaClub(carpeta));
        f.getAutenticador().registrarUsuario(new Administrador("admin", "1234"));
        Socio s1 = new Socio("socio1", "1234", "Carlos", new Date());
        s1.setNivel(Nivel.INTERMEDIO);
        Socio s2 = new Socio("socio2", "1234", "Ana", new Date());
        s2.setNivel(Nivel.INTERMEDIO);
        f.getAutenticador().registrarUsuario(s1);
        f.getAutenticador().registrarUsuario(s2);
        return f;
    }

    /** Juega un partido de tenis: el local (el primero del calendario) gana 3 a 1. */
    private String jugarPartido(ClubFachada f) {
        String id = f.crearTorneo("admin", "Copa", "RECREATIVO", "INDIVIDUAL", "Tenis",
                LocalDate.now(), null, null, 4, 0);
        f.inscribirIndividual("socio1", id, null);
        f.inscribirIndividual("socio2", id, null);
        f.iniciarTorneo("admin", id);
        String linea = f.listarEncuentrosPendientes(id).get(0);
        f.registrarResultado("admin", id, linea.substring(0, linea.indexOf(" ")), 3, 1);
        return linea;
    }

    @Test
    public void testUnResultadoDejaElPuntajeDeLosDosJugadoresEnElHistorial() {
        ClubFachada f = crear("datos-prueba");
        jugarPartido(f);

        assertEquals(2, f.getHistorialRanking().getRegistros().size());
        EstadisticasServicio servicio = new EstadisticasServicio(null, f.getHistorialRanking());
        assertEquals(java.util.List.of("Tenis"), servicio.listarDisciplinasConRanking());

        double puntajeSocio1 = servicio.evolucionRanking("socio1", "Tenis", 4).getPuntos().get(0).getValor();
        double puntajeSocio2 = servicio.evolucionRanking("socio2", "Tenis", 4).getPuntos().get(0).getValor();
        // Elo: el que gana sube y el que pierde baja lo mismo (parten de 1000)
        assertEquals(2000.0, puntajeSocio1 + puntajeSocio2, 0.001);
        assertNotEquals(1000.0, puntajeSocio1, 0.001);
    }

    @Test
    public void testElHistorialSobreviveAlReinicio() throws Exception {
        Path carpeta = Files.createTempDirectory("datos-ranking");
        ClubFachada uno = crear(carpeta.toString());
        jugarPartido(uno);
        new PersistenciaClub(carpeta.toString()).guardarHistorialRanking(uno.getHistorialRanking());

        HistorialRanking cargado = new HistorialRanking();
        new PersistenciaClub(carpeta.toString()).cargarHistorialRanking(cargado);

        assertEquals(2, cargado.getRegistros().size());
        DatosGrafica antes = new EstadisticasServicio(null, uno.getHistorialRanking()).evolucionRanking("socio1", "Tenis", 4);
        DatosGrafica despues = new EstadisticasServicio(null, cargado).evolucionRanking("socio1", "Tenis", 4);
        assertEquals(antes.total(), despues.total(), 0.001);
    }

    @Test
    public void testUnResultadoRechazadoNoDejaHistorial() {
        ClubFachada f = crear("datos-prueba");
        String id = f.crearTorneo("admin", "Copa", "RECREATIVO", "INDIVIDUAL", "Tenis", LocalDate.now(), null, null, 4, 0);
        f.inscribirIndividual("socio1", id, null);
        f.inscribirIndividual("socio2", id, null);
        f.iniciarTorneo("admin", id);
        assertThrows(OperacionRechazadaException.class, () -> f.registrarResultado("admin", id, "E99", 3, 1));
        assertThrows(OperacionRechazadaException.class, () -> f.registrarResultado("socio1", id, "E1", 3, 1));
        assertTrue(f.getHistorialRanking().getRegistros().isEmpty());
    }

    @Test
    public void testParametrosInvalidosDelServicioSeRechazan() {
        EstadisticasServicio s = new EstadisticasServicio(null, new HistorialRanking());
        assertThrows(OperacionRechazadaException.class, () -> s.evolucionRanking(null, "Tenis", 4));
        assertThrows(OperacionRechazadaException.class, () -> s.evolucionRanking("socio1", " ", 4));
        assertThrows(OperacionRechazadaException.class, () -> s.evolucionRanking("socio1", "Tenis", 0));
        assertTrue(s.evolucionRanking("socio1", "Tenis", 4).estaVacia());
    }
}
