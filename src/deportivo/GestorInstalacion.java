package deportivo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import autenticacion.Socio;
import fachada.OperacionRechazadaException;

/**
 * Disciplinas, instalaciones y reservas del club (HU-SOC-01).
 * Una reserva se acepta si la modalidad y el número de jugadores son válidos para la
 * disciplina y si en ese bloque todavía hay una instalación libre sin pasar el máximo
 * de instalaciones simultáneas de la disciplina. Si no, lanza OperacionRechazadaException
 * con el motivo y no se registra nada.
 */
public class GestorInstalacion {

    public static final List<String> FRANJAS = List.of(
            "06:00-07:00", "07:00-08:00", "08:00-09:00", "09:00-10:00", "10:00-11:00",
            "11:00-12:00", "12:00-13:00", "13:00-14:00", "14:00-15:00", "15:00-16:00",
            "16:00-17:00", "17:00-18:00", "18:00-19:00", "19:00-20:00", "20:00-21:00");

    public static final int JUGADORES_DOBLES = 4;
    public static final int MAX_JUGADORES_INDIVIDUAL = 2;

    private final Map<String, Disciplina> disciplinas = new LinkedHashMap<>();
    private final List<Instalacion> instalaciones = new ArrayList<>();
    private final List<ReservaInstalacion> reservasActivas = new ArrayList<>();

    public GestorInstalacion() {
    }

    // ------------------------------------------------------------------
    // Datos (los carga la persistencia)
    // ------------------------------------------------------------------

    public void registrarDisciplina(Disciplina disciplina) {
        disciplinas.put(clave(disciplina.getNombre()), disciplina);
    }

    public void registrarInstalacion(Instalacion instalacion) {
        instalaciones.add(instalacion);
    }

    public void registrarReserva(ReservaInstalacion reserva) {
        reservasActivas.add(reserva);
    }

    public List<Disciplina> getDisciplinas() {
        return new ArrayList<>(disciplinas.values());
    }

    public List<Instalacion> getInstalaciones() {
        return instalaciones;
    }

    public List<ReservaInstalacion> getReservasActivas() {
        return reservasActivas;
    }

    public Instalacion buscarInstalacion(String nombre) {
        for (Instalacion i : instalaciones) {
            if (i.getNombre().equalsIgnoreCase(nombre == null ? "" : nombre.trim())) {
                return i;
            }
        }
        return null;
    }

    public Disciplina buscarDisciplina(String nombre) {
        Disciplina d = disciplinas.get(clave(nombre));
        if (d == null) {
            throw new OperacionRechazadaException("La disciplina \"" + nombre + "\" no existe.");
        }
        return d;
    }

    public List<ReservaInstalacion> reservasDe(String loginSocio) {
        List<ReservaInstalacion> propias = new ArrayList<>();
        for (ReservaInstalacion r : reservasActivas) {
            if (r.getSocioResponsable().getLogin().equals(loginSocio)) {
                propias.add(r);
            }
        }
        return propias;
    }

    // ------------------------------------------------------------------
    // Reservar
    // ------------------------------------------------------------------

    public ReservaInstalacion reservar(Socio socio, String nombreDisciplina, Modalidad modalidad,
            int jugadores, LocalDate fecha, String franja) {
        Disciplina disciplina = buscarDisciplina(nombreDisciplina);

        if (fecha == null || fecha.isBefore(LocalDate.now())) {
            throw new OperacionRechazadaException("La fecha de la reserva no puede ser anterior a hoy.");
        }
        if (franja == null || !FRANJAS.contains(franja.trim())) {
            throw new OperacionRechazadaException("El bloque horario \"" + franja + "\" no existe.");
        }
        String bloque = fecha + " " + franja.trim();

        validarModalidadYJugadores(disciplina, modalidad, jugadores);

        for (ReservaInstalacion r : reservasActivas) {
            if (r.getBloqueHorario().equals(bloque)
                    && r.getSocioResponsable().getLogin().equals(socio.getLogin())) {
                throw new OperacionRechazadaException("Ya tiene una reserva en ese bloque horario.");
            }
        }

        // Instalaciones de la disciplina que ya están ocupadas en ese bloque
        List<String> ocupadas = new ArrayList<>();
        for (ReservaInstalacion r : reservasActivas) {
            if (r.getBloqueHorario().equals(bloque)
                    && r.getInstalacion().getDisciplina().equalsIgnoreCase(disciplina.getNombre())) {
                ocupadas.add(r.getInstalacion().getNombre());
            }
        }
        if (ocupadas.size() >= disciplina.getMaxInstalacionesSimultaneas()) {
            throw sinDisponibilidad(disciplina);
        }

        Instalacion libre = null;
        for (Instalacion i : instalaciones) {
            if (i.getDisciplina().equalsIgnoreCase(disciplina.getNombre())
                    && !ocupadas.contains(i.getNombre())
                    && i.getCapacidadRequeridaModalidad() >= jugadores) {
                libre = i;
                break;
            }
        }
        if (libre == null) {
            throw sinDisponibilidad(disciplina);
        }

        ReservaInstalacion reserva = new ReservaInstalacion(libre, socio, bloque, modalidad, jugadores);
        reservasActivas.add(reserva);
        return reserva;
    }

    private void validarModalidadYJugadores(Disciplina disciplina, Modalidad modalidad, int jugadores) {
        if (modalidad != Modalidad.INDIVIDUAL && modalidad != Modalidad.DOBLES) {
            throw new OperacionRechazadaException("La modalidad de la reserva debe ser INDIVIDUAL o DOBLES.");
        }
        if (!disciplina.permite(modalidad)) {
            if (disciplina.soloDobles()) {
                throw new OperacionRechazadaException("El " + disciplina.getNombre()
                        + " siempre se juega en modalidad de dobles; no se puede reservar en " + modalidad + ".");
            }
            throw new OperacionRechazadaException(disciplina.getNombre() + " no admite la modalidad " + modalidad + ".");
        }
        if (modalidad == Modalidad.DOBLES && jugadores != JUGADORES_DOBLES) {
            throw new OperacionRechazadaException("La modalidad DOBLES necesita exactamente " + JUGADORES_DOBLES
                    + " jugadores" + (disciplina.soloDobles()
                            ? " (el " + disciplina.getNombre() + " siempre se juega en dobles)." : "."));
        }
        if (modalidad == Modalidad.INDIVIDUAL && (jugadores < 1 || jugadores > MAX_JUGADORES_INDIVIDUAL)) {
            throw new OperacionRechazadaException("La modalidad INDIVIDUAL admite 1 o " + MAX_JUGADORES_INDIVIDUAL
                    + " jugadores.");
        }
    }

    private OperacionRechazadaException sinDisponibilidad(Disciplina disciplina) {
        return new OperacionRechazadaException("No hay disponibilidad de " + disciplina.getNombre()
                + " en ese bloque horario.");
    }

    private String clave(String nombre) {
        return nombre == null ? "" : nombre.trim().toLowerCase();
    }
}
