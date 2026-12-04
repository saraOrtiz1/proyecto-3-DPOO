package fachada;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import autenticacion.Administrador;
import autenticacion.Entrenador;
import autenticacion.Fisioterapeuta;
import autenticacion.Socio;
import comercio.RegistroTurnos;
import deportivo.Turno;
import persistencia.PersistenciaClub;

/**
 * HU-ADM-02: el administrador revisa las solicitudes de cambio de turno.
 * Pruebas de integración por la fachada, como las usan las consolas.
 *
 * Franja de las pruebas: Sábado 08:00-12:00 con tres entrenadores (e1, e2, e3)
 * y un fisioterapeuta (f1). e4 (entrenador), f2 y f3 (fisioterapeutas) no tienen turno.
 */
public class CambioTurnoFachadaTest {

    private RegistroTurnos turnos;

    private ClubFachada crear() {
        turnos = new RegistroTurnos();
        turnos.agregarTurno(new Turno("T1", "e1", "Laura", "Sabado", "08:00-12:00", "Gimnasio", "ENTRENADOR"));
        turnos.agregarTurno(new Turno("T2", "e2", "Andres", "Sabado", "08:00-12:00", "Gimnasio", "ENTRENADOR"));
        turnos.agregarTurno(new Turno("T3", "e3", "Camilo", "Sabado", "08:00-12:00", "Gimnasio", "ENTRENADOR"));
        turnos.agregarTurno(new Turno("T4", "f1", "Paula", "Sabado", "08:00-12:00", "Fisioterapia", "FISIOTERAPEUTA"));

        ClubFachada f = new ClubFachada(null, turnos, new PersistenciaClub("datos-prueba"));
        f.getAutenticador().registrarUsuario(new Administrador("admin", "1234"));
        f.getAutenticador().registrarUsuario(new Entrenador("e1", "1234", "Laura"));
        f.getAutenticador().registrarUsuario(new Entrenador("e2", "1234", "Andres"));
        f.getAutenticador().registrarUsuario(new Entrenador("e3", "1234", "Camilo"));
        f.getAutenticador().registrarUsuario(new Entrenador("e4", "1234", "Daniela"));
        f.getAutenticador().registrarUsuario(new Fisioterapeuta("f1", "1234", "Paula"));
        f.getAutenticador().registrarUsuario(new Fisioterapeuta("f2", "1234", "Sofia"));
        f.getAutenticador().registrarUsuario(new Fisioterapeuta("f3", "1234", "Marta"));
        f.getAutenticador().registrarUsuario(new Socio("socio1", "1234", "Carlos", new Date()));
        return f;
    }

    private Turno turno(String id) {
        return turnos.buscarTurno(id);
    }

    // ---- CA-1: el cambio mantiene 2 entrenadores y 1 fisioterapeuta -> se registra

    @Test
    public void testCA1AprobarCuandoSeMantienenLosMinimos() {
        ClubFachada f = crear();
        // e1 sale y entra f2: quedan e2 y e3 (2 entrenadores) y f1 y f2 (2 fisioterapeutas)
        String id = f.solicitarCambioTurno("e1", "T1", "f2");
        f.aprobarCambioTurno("admin", id);

        assertEquals("f2", turno("T1").getEmpleadoId());
        assertEquals("Sofia", turno("T1").getNombreEmpleado());
        assertEquals("FISIOTERAPEUTA", turno("T1").getRol());
        assertEquals("Fisioterapia", turno("T1").getArea());
        assertTrue(f.listarSolicitudesPendientes("admin").isEmpty());
        assertTrue(f.listarMisSolicitudes("e1").get(0).endsWith("APROBADA"));
    }

    // ---- CA-2: el cambio dejaría menos de 2 entrenadores o 1 fisioterapeuta -> se rechaza

    @Test
    public void testCA2RechazarSiQuedaSinFisioterapeuta() {
        ClubFachada f = crear();
        // f1 es el único fisioterapeuta y lo reemplaza un entrenador
        String id = f.solicitarCambioTurno("f1", "T4", "e4");
        assertThrows(OperacionRechazadaException.class, () -> f.aprobarCambioTurno("admin", id));

        // El turno no cambió y la solicitud sigue pendiente
        assertEquals("f1", turno("T4").getEmpleadoId());
        assertEquals(1, f.listarSolicitudesPendientes("admin").size());
    }

    @Test
    public void testCA2RechazarSiQuedanMenosDeDosEntrenadores() {
        ClubFachada f = crear();
        f.aprobarCambioTurno("admin", f.solicitarCambioTurno("e1", "T1", "f2"));
        // Ahora solo quedan e2 y e3; si e2 sale por una fisioterapeuta, quedaría un entrenador
        String id = f.solicitarCambioTurno("e2", "T2", "f3");
        OperacionRechazadaException ex = assertThrows(OperacionRechazadaException.class,
                () -> f.aprobarCambioTurno("admin", id));
        assertTrue(ex.getMessage().contains("1 entrenador"));
        assertEquals("e2", turno("T2").getEmpleadoId());
    }

    @Test
    public void testElAdministradorPuedeRechazarUnaSolicitudPendiente() {
        ClubFachada f = crear();
        String id = f.solicitarCambioTurno("f1", "T4", "e4");
        assertThrows(OperacionRechazadaException.class, () -> f.aprobarCambioTurno("admin", id));
        f.rechazarCambioTurno("admin", id);
        assertTrue(f.listarSolicitudesPendientes("admin").isEmpty());
        assertTrue(f.listarMisSolicitudes("f1").get(0).endsWith("RECHAZADA"));
        assertEquals("f1", turno("T4").getEmpleadoId());
    }

    // ---- Lo que encontró el monitor: ya no se aprueba solo ni acepta reemplazos que no existen

    @Test
    public void testSolicitarNoCambiaElTurno() {
        ClubFachada f = crear();
        f.solicitarCambioTurno("e1", "T1", "f2");
        assertEquals("e1", turno("T1").getEmpleadoId());
        assertEquals(1, f.listarSolicitudesPendientes("admin").size());
    }

    @Test
    public void testReemplazoQueNoExisteSeRechaza() {
        ClubFachada f = crear();
        assertThrows(OperacionRechazadaException.class, () -> f.solicitarCambioTurno("e1", "T1", "noexiste"));
        assertEquals("e1", turno("T1").getEmpleadoId());
        assertTrue(f.listarSolicitudesPendientes("admin").isEmpty());
    }

    @Test
    public void testReemplazoQueNoEsEmpleadoSeRechaza() {
        ClubFachada f = crear();
        assertThrows(OperacionRechazadaException.class, () -> f.solicitarCambioTurno("e1", "T1", "socio1"));
        assertThrows(OperacionRechazadaException.class, () -> f.solicitarCambioTurno("e1", "T1", "admin"));
    }

    @Test
    public void testSoloSePuedePedirElCambioDeUnTurnoPropio() {
        ClubFachada f = crear();
        assertThrows(OperacionRechazadaException.class, () -> f.solicitarCambioTurno("e2", "T1", "f2"));
        assertThrows(OperacionRechazadaException.class, () -> f.solicitarCambioTurno("e1", "T99", "f2"));
    }

    @Test
    public void testElReemplazoNoPuedeTenerTurnoEnLaMismaFranja() {
        ClubFachada f = crear();
        assertThrows(OperacionRechazadaException.class, () -> f.solicitarCambioTurno("e1", "T1", "e2"));
        assertThrows(OperacionRechazadaException.class, () -> f.solicitarCambioTurno("e1", "T1", "e1"));
    }

    @Test
    public void testNoSePuedeDuplicarUnaSolicitudPendiente() {
        ClubFachada f = crear();
        f.solicitarCambioTurno("e1", "T1", "f2");
        assertThrows(OperacionRechazadaException.class, () -> f.solicitarCambioTurno("e1", "T1", "e4"));
    }

    @Test
    public void testSoloElAdministradorRevisaSolicitudes() {
        ClubFachada f = crear();
        String id = f.solicitarCambioTurno("e1", "T1", "f2");
        assertThrows(OperacionRechazadaException.class, () -> f.aprobarCambioTurno("e1", id));
        assertThrows(OperacionRechazadaException.class, () -> f.rechazarCambioTurno("e2", id));
        assertThrows(OperacionRechazadaException.class, () -> f.listarSolicitudesPendientes("e1"));
        assertEquals("e1", turno("T1").getEmpleadoId());
    }

    @Test
    public void testUnaSolicitudResueltaNoSeVuelveAResolver() {
        ClubFachada f = crear();
        String id = f.solicitarCambioTurno("e1", "T1", "f2");
        f.aprobarCambioTurno("admin", id);
        assertThrows(OperacionRechazadaException.class, () -> f.aprobarCambioTurno("admin", id));
        assertThrows(OperacionRechazadaException.class, () -> f.rechazarCambioTurno("admin", id));
        assertThrows(OperacionRechazadaException.class, () -> f.aprobarCambioTurno("admin", "S99"));
    }

    @Test
    public void testSoloLosEmpleadosTienenTurnos() {
        ClubFachada f = crear();
        assertThrows(OperacionRechazadaException.class, () -> f.listarMisTurnos("socio1"));
        List<String> mios = f.listarMisTurnos("e1");
        assertEquals(1, mios.size());
        assertTrue(mios.get(0).startsWith("T1"));
    }
}
