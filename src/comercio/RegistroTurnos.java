package comercio;

import java.util.ArrayList;
import java.util.List;

import deportivo.SolicitudCambioTurno;
import deportivo.Turno;
import fachada.OperacionRechazadaException;

/**
 * Turnos del personal y solicitudes de cambio de turno (HU-ADM-02).
 *
 * Un cambio de turno nace PENDIENTE y solo se registra cuando el administrador
 * lo aprueba. Al aprobarlo el reemplazo toma el turno con su propio rol, y el
 * cambio solo se acepta si en esa franja siguen disponibles por lo menos
 * 2 entrenadores y 1 fisioterapeuta.
 */
public class RegistroTurnos {

    public static final int MIN_ENTRENADORES = 2;
    public static final int MIN_FISIOTERAPEUTAS = 1;

    public static final String ENTRENADOR = "ENTRENADOR";
    public static final String FISIOTERAPEUTA = "FISIOTERAPEUTA";

    private List<Turno> turnos;
    private List<SolicitudCambioTurno> solicitudes;

    public RegistroTurnos() {
        this.turnos = new ArrayList<>();
        this.solicitudes = new ArrayList<>();
    }

    public RegistroTurnos(List<Turno> turnos) {
        this();
        if (turnos != null) {
            this.turnos.addAll(turnos);
        }
    }

    public List<Turno> getTurnos() {
        return turnos;
    }

    public void agregarTurno(Turno turno) {
        if (turno != null) {
            turnos.add(turno);
        }
    }

    public Turno buscarTurno(String idTurno) {
        for (Turno t : turnos) {
            if (t.getIdTurno().equalsIgnoreCase(idTurno == null ? "" : idTurno.trim())) {
                return t;
            }
        }
        return null;
    }

    public List<Turno> turnosDe(String loginEmpleado) {
        List<Turno> propios = new ArrayList<>();
        for (Turno t : turnos) {
            if (t.getEmpleadoId().equals(loginEmpleado)) {
                propios.add(t);
            }
        }
        return propios;
    }

    // ------------------------------------------------------------------
    // Solicitudes
    // ------------------------------------------------------------------

    public List<SolicitudCambioTurno> getSolicitudes() {
        return solicitudes;
    }

    /** La usa la persistencia para volver a cargar las solicitudes guardadas. */
    public void agregarSolicitud(SolicitudCambioTurno solicitud) {
        if (solicitud != null) {
            solicitudes.add(solicitud);
        }
    }

    public SolicitudCambioTurno buscarSolicitud(String idSolicitud) {
        for (SolicitudCambioTurno s : solicitudes) {
            if (s.getIdSolicitud().equalsIgnoreCase(idSolicitud == null ? "" : idSolicitud.trim())) {
                return s;
            }
        }
        return null;
    }

    public List<SolicitudCambioTurno> solicitudesPendientes() {
        List<SolicitudCambioTurno> pendientes = new ArrayList<>();
        for (SolicitudCambioTurno s : solicitudes) {
            if (s.estaPendiente()) {
                pendientes.add(s);
            }
        }
        return pendientes;
    }

    public List<SolicitudCambioTurno> solicitudesDe(String loginEmpleado) {
        List<SolicitudCambioTurno> propias = new ArrayList<>();
        for (SolicitudCambioTurno s : solicitudes) {
            if (s.getEmpleadoSolicitante().equals(loginEmpleado)) {
                propias.add(s);
            }
        }
        return propias;
    }

    /**
     * Crea una solicitud PENDIENTE. No cambia el turno: eso lo hace el
     * administrador al aprobarla.
     * @param rolReemplazo ENTRENADOR o FISIOTERAPEUTA, el rol real del reemplazo.
     */
    public SolicitudCambioTurno crearSolicitud(String idTurno, String loginSolicitante, String loginReemplazo,
            String nombreReemplazo, String rolReemplazo) {
        Turno turno = buscarTurno(idTurno);
        if (turno == null) {
            throw new OperacionRechazadaException("El turno " + idTurno + " no existe.");
        }
        if (!turno.getEmpleadoId().equals(loginSolicitante)) {
            throw new OperacionRechazadaException("Solo puede pedir el cambio de sus propios turnos.");
        }
        if (loginSolicitante.equals(loginReemplazo)) {
            throw new OperacionRechazadaException("El reemplazo debe ser otro empleado.");
        }
        validarRol(rolReemplazo);
        if (tieneTurnoEnLaFranja(loginReemplazo, turno)) {
            throw new OperacionRechazadaException(nombreReemplazo + " ya tiene un turno en esa franja y no puede reemplazar.");
        }
        for (SolicitudCambioTurno s : solicitudesPendientes()) {
            if (s.getTurnoOrigen() == turno) {
                throw new OperacionRechazadaException("Ese turno ya tiene una solicitud de cambio pendiente.");
            }
        }
        SolicitudCambioTurno solicitud = new SolicitudCambioTurno(siguienteId(), turno, loginSolicitante,
                loginReemplazo, nombreReemplazo, rolReemplazo);
        solicitudes.add(solicitud);
        return solicitud;
    }

    /**
     * Aprueba la solicitud si en la franja siguen disponibles por lo menos
     * 2 entrenadores y 1 fisioterapeuta. Si no, lanza la excepción y la
     * solicitud queda PENDIENTE (el administrador todavía puede rechazarla).
     */
    public void aprobar(String idSolicitud) {
        SolicitudCambioTurno solicitud = pendiente(idSolicitud);
        Turno turno = solicitud.getTurnoOrigen();

        if (!turno.getEmpleadoId().equals(solicitud.getEmpleadoSolicitante())) {
            throw new OperacionRechazadaException("El turno ya no pertenece a quien pidió el cambio.");
        }
        if (tieneTurnoEnLaFranja(solicitud.getEmpleadoReemplazo(), turno)) {
            throw new OperacionRechazadaException(solicitud.getNombreReemplazo() + " ya tiene un turno en esa franja.");
        }

        int entrenadores = contarDisponibles(solicitud, ENTRENADOR);
        int fisioterapeutas = contarDisponibles(solicitud, FISIOTERAPEUTA);
        if (entrenadores < MIN_ENTRENADORES || fisioterapeutas < MIN_FISIOTERAPEUTAS) {
            throw new OperacionRechazadaException("No se puede aprobar: en esa franja quedarían " + entrenadores
                    + " entrenador(es) y " + fisioterapeutas + " fisioterapeuta(s), y se necesitan al menos "
                    + MIN_ENTRENADORES + " y " + MIN_FISIOTERAPEUTAS + ".");
        }

        turno.setEmpleadoId(solicitud.getEmpleadoReemplazo());
        turno.setNombreEmpleado(solicitud.getNombreReemplazo());
        turno.setRol(solicitud.getRolReemplazo());
        turno.setArea(areaDelRol(solicitud.getRolReemplazo()));
        solicitud.setEstado(SolicitudCambioTurno.APROBADA);
    }

    public void rechazar(String idSolicitud) {
        pendiente(idSolicitud).setEstado(SolicitudCambioTurno.RECHAZADA);
    }

    /** true si, con el cambio, la franja mantiene el personal mínimo. */
    public boolean verificarCobertura(SolicitudCambioTurno solicitud) {
        return contarDisponibles(solicitud, ENTRENADOR) >= MIN_ENTRENADORES
                && contarDisponibles(solicitud, FISIOTERAPEUTA) >= MIN_FISIOTERAPEUTAS;
    }

    // ------------------------------------------------------------------

    /**
     * Cuántos de ese rol quedarían en la franja del turno si el cambio se aprueba:
     * los demás turnos de la franja, más el reemplazo con su rol.
     */
    private int contarDisponibles(SolicitudCambioTurno solicitud, String rol) {
        Turno origen = solicitud.getTurnoOrigen();
        int cantidad = 0;
        for (Turno t : turnos) {
            if (t != origen && mismaFranja(t, origen) && rol.equalsIgnoreCase(t.getRol())) {
                cantidad++;
            }
        }
        if (rol.equalsIgnoreCase(solicitud.getRolReemplazo())) {
            cantidad++;
        }
        return cantidad;
    }

    private boolean tieneTurnoEnLaFranja(String login, Turno referencia) {
        for (Turno t : turnos) {
            if (t.getEmpleadoId().equals(login) && mismaFranja(t, referencia)) {
                return true;
            }
        }
        return false;
    }

    private boolean mismaFranja(Turno a, Turno b) {
        return a.getDiaSemana().equalsIgnoreCase(b.getDiaSemana())
                && a.getFranjaHoraria().equalsIgnoreCase(b.getFranjaHoraria());
    }

    private SolicitudCambioTurno pendiente(String idSolicitud) {
        SolicitudCambioTurno solicitud = buscarSolicitud(idSolicitud);
        if (solicitud == null) {
            throw new OperacionRechazadaException("La solicitud " + idSolicitud + " no existe.");
        }
        if (!solicitud.estaPendiente()) {
            throw new OperacionRechazadaException("La solicitud " + solicitud.getIdSolicitud()
                    + " ya fue resuelta (" + solicitud.getEstado() + ").");
        }
        return solicitud;
    }

    private void validarRol(String rol) {
        if (!ENTRENADOR.equalsIgnoreCase(rol) && !FISIOTERAPEUTA.equalsIgnoreCase(rol)) {
            throw new OperacionRechazadaException("El reemplazo debe ser un entrenador o un fisioterapeuta.");
        }
    }

    private String areaDelRol(String rol) {
        return ENTRENADOR.equalsIgnoreCase(rol) ? "Gimnasio" : "Fisioterapia";
    }

    private String siguienteId() {
        int n = solicitudes.size() + 1;
        while (buscarSolicitud("S" + n) != null) {
            n++;
        }
        return "S" + n;
    }
}
