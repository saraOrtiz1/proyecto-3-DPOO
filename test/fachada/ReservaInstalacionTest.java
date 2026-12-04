package fachada;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import autenticacion.Administrador;
import autenticacion.Entrenador;
import autenticacion.Socio;
import comercio.RegistroTurnos;
import deportivo.CanchaPadel;
import deportivo.CanchaTenis;
import deportivo.Disciplina;
import deportivo.Modalidad;
import persistencia.PersistenciaClub;

/**
 * HU-SOC-01: un socio reserva una instalación de su disciplina en un bloque horario.
 * Pruebas de integración por la fachada, como las usan las consolas.
 *
 * Pádel: solo dobles, 3 canchas, máximo 2 simultáneas.
 * Tenis: individual o dobles, 2 canchas, máximo 2 simultáneas.
 * Squash: una sola cancha (para probar "todas las instalaciones ocupadas").
 */
public class ReservaInstalacionTest {

    private static final LocalDate DIA = LocalDate.now().plusDays(3);
    private static final String BLOQUE = "08:00-09:00";
    private static final String OTRO_BLOQUE = "09:00-10:00";

    private ClubFachada crear() {
        ClubFachada f = new ClubFachada(null, new RegistroTurnos(), new PersistenciaClub("datos-prueba"));

        Disciplina padel = new Disciplina("Pádel", 2);
        padel.setModalidadesPermitidas(List.of(Modalidad.DOBLES));
        f.getGestorInstalacion().registrarDisciplina(padel);
        f.getGestorInstalacion().registrarDisciplina(new Disciplina("Tenis", 2));
        f.getGestorInstalacion().registrarDisciplina(new Disciplina("Squash", 3));
        for (int i = 1; i <= 3; i++) {
            f.getGestorInstalacion().registrarInstalacion(new CanchaPadel("Cancha Pádel " + i, "Pádel", false, false, 4));
        }
        for (int i = 1; i <= 2; i++) {
            f.getGestorInstalacion().registrarInstalacion(new CanchaTenis("Cancha Tenis " + i, "Tenis", false, false, 4, "mixta"));
        }
        f.getGestorInstalacion().registrarInstalacion(new CanchaTenis("Cancha Squash 1", "Squash", false, false, 2, "mixta"));

        f.getAutenticador().registrarUsuario(new Socio("socio1", "1234", "Carlos", new Date()));
        f.getAutenticador().registrarUsuario(new Socio("socio2", "1234", "Ana", new Date()));
        f.getAutenticador().registrarUsuario(new Socio("socio3", "1234", "Luis", new Date()));
        f.getAutenticador().registrarUsuario(new Entrenador("entrenador1", "1234", "Laura"));
        f.getAutenticador().registrarUsuario(new Administrador("admin", "1234"));
        return f;
    }

    // ---- CA-1: el club no llega al máximo -> se registra y se asocia a la instalación

    @Test
    public void testCA1ReservaSeRegistraYSeAsociaALaInstalacion() {
        ClubFachada f = crear();
        String respuesta = f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA, BLOQUE);

        assertTrue(respuesta.contains("Cancha Pádel 1"));
        List<String> mias = f.listarMisReservas("socio1");
        assertEquals(1, mias.size());
        assertTrue(mias.get(0).contains("Cancha Pádel 1"));
        assertTrue(mias.get(0).contains(DIA + " " + BLOQUE));
        assertTrue(mias.get(0).contains("DOBLES"));
        assertTrue(mias.get(0).contains("4 jugadores"));
    }

    @Test
    public void testCA1CadaReservaRecibeUnaInstalacionDistinta() {
        ClubFachada f = crear();
        f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA, BLOQUE);
        String segunda = f.reservarInstalacion("socio2", "Pádel", "DOBLES", 4, DIA, BLOQUE);
        assertTrue(segunda.contains("Cancha Pádel 2"));
    }

    @Test
    public void testCA1TenisIndividualConDosJugadores() {
        ClubFachada f = crear();
        f.reservarInstalacion("socio1", "Tenis", "INDIVIDUAL", 2, DIA, BLOQUE);
        assertEquals(1, f.listarMisReservas("socio1").size());
    }

    // ---- CA-2: no hay disponibilidad en el bloque -> se rechaza e informa

    @Test
    public void testCA2SeAlcanzaElMaximoDeInstalacionesSimultaneas() {
        ClubFachada f = crear();
        f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA, BLOQUE);
        f.reservarInstalacion("socio2", "Pádel", "DOBLES", 4, DIA, BLOQUE);
        // Hay una tercera cancha libre, pero el máximo simultáneo del pádel es 2
        OperacionRechazadaException ex = assertThrows(OperacionRechazadaException.class,
                () -> f.reservarInstalacion("socio3", "Pádel", "DOBLES", 4, DIA, BLOQUE));
        assertTrue(ex.getMessage().contains("No hay disponibilidad"));
        assertTrue(f.listarMisReservas("socio3").isEmpty());
        // En otro bloque sí hay lugar
        f.reservarInstalacion("socio3", "Pádel", "DOBLES", 4, DIA, OTRO_BLOQUE);
    }

    @Test
    public void testCA2TodasLasInstalacionesOcupadas() {
        ClubFachada f = crear();
        f.reservarInstalacion("socio1", "Squash", "INDIVIDUAL", 2, DIA, BLOQUE); // única cancha de squash
        OperacionRechazadaException ex = assertThrows(OperacionRechazadaException.class,
                () -> f.reservarInstalacion("socio2", "Squash", "INDIVIDUAL", 2, DIA, BLOQUE));
        assertTrue(ex.getMessage().contains("No hay disponibilidad"));
    }

    @Test
    public void testOtraDisciplinaNoAfectaLaDisponibilidad() {
        ClubFachada f = crear();
        f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA, BLOQUE);
        f.reservarInstalacion("socio2", "Pádel", "DOBLES", 4, DIA, BLOQUE);
        f.reservarInstalacion("socio3", "Tenis", "DOBLES", 4, DIA, BLOQUE); // el tenis tiene su propio cupo
    }

    // ---- CA-3: pádel para 2 jugadores -> se rechaza porque el pádel siempre es de dobles

    @Test
    public void testCA3PadelParaDosJugadoresSeRechaza() {
        ClubFachada f = crear();
        OperacionRechazadaException ex = assertThrows(OperacionRechazadaException.class,
                () -> f.reservarInstalacion("socio1", "Pádel", "DOBLES", 2, DIA, BLOQUE));
        assertTrue(ex.getMessage().contains("dobles"));
        assertTrue(f.listarMisReservas("socio1").isEmpty());
    }

    @Test
    public void testCA3PadelEnModalidadIndividualSeRechaza() {
        ClubFachada f = crear();
        OperacionRechazadaException ex = assertThrows(OperacionRechazadaException.class,
                () -> f.reservarInstalacion("socio1", "Pádel", "INDIVIDUAL", 2, DIA, BLOQUE));
        assertTrue(ex.getMessage().contains("dobles"));
        assertTrue(f.listarMisReservas("socio1").isEmpty());
    }

    // ---- Otras reglas

    @Test
    public void testElNumeroDeJugadoresDebeCoincidirConLaModalidad() {
        ClubFachada f = crear();
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Tenis", "DOBLES", 2, DIA, BLOQUE));
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Tenis", "INDIVIDUAL", 3, DIA, BLOQUE));
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Tenis", "INDIVIDUAL", 0, DIA, BLOQUE));
        assertTrue(f.listarMisReservas("socio1").isEmpty());
    }

    @Test
    public void testSoloLosSociosReservan() {
        ClubFachada f = crear();
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("entrenador1", "Tenis", "INDIVIDUAL", 2, DIA, BLOQUE));
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("admin", "Tenis", "INDIVIDUAL", 2, DIA, BLOQUE));
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("noexiste", "Tenis", "INDIVIDUAL", 2, DIA, BLOQUE));
    }

    @Test
    public void testDatosInvalidosSeRechazan() {
        ClubFachada f = crear();
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Golf", "INDIVIDUAL", 2, DIA, BLOQUE));
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Tenis", "CONJUNTO", 2, DIA, BLOQUE));
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Tenis", "otra", 2, DIA, BLOQUE));
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Tenis", "INDIVIDUAL", 2, DIA, "03:00-04:00"));
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Tenis", "INDIVIDUAL", 2, LocalDate.now().minusDays(1), BLOQUE));
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Tenis", "INDIVIDUAL", 2, null, BLOQUE));
    }

    @Test
    public void testUnSocioNoReservaDosVecesElMismoBloque() {
        ClubFachada f = crear();
        f.reservarInstalacion("socio1", "Tenis", "INDIVIDUAL", 2, DIA, BLOQUE);
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA, BLOQUE));
        assertEquals(1, f.listarMisReservas("socio1").size());
    }

    @Test
    public void testUnaReservaRechazadaNoOcupaLaInstalacion() {
        ClubFachada f = crear();
        assertThrows(OperacionRechazadaException.class, () -> f.reservarInstalacion("socio1", "Pádel", "DOBLES", 2, DIA, BLOQUE));
        // Como la anterior no se registró, todavía caben las dos reservas del máximo simultáneo
        f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA, BLOQUE);
        f.reservarInstalacion("socio2", "Pádel", "DOBLES", 4, DIA, BLOQUE);
    }

    @Test
    public void testListarDisciplinasYFranjas() {
        ClubFachada f = crear();
        assertEquals(List.of("Pádel", "Tenis", "Squash"), f.listarDisciplinas());
        assertTrue(f.listarFranjasHorarias().contains(BLOQUE));
    }
}
