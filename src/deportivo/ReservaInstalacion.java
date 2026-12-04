package deportivo;

import java.util.ArrayList;
import java.util.List;

import autenticacion.Socio;

/**
 * Reserva de una instalación para un bloque de horario (HU-SOC-01).
 * El bloque tiene la forma "2026-12-10 08:00-09:00" (fecha y franja).
 */
public class ReservaInstalacion {

    private Instalacion instalacion;
    private Socio socioResponsable;
    private String bloqueHorario;
    private List<Socio> jugadores;
    private boolean tieneBebidaCaliente;
    private Modalidad modalidad;
    private int numeroJugadores;

    public ReservaInstalacion(Instalacion instalacion, Socio socioResponsable, String bloqueHorario,
            List<Socio> jugadores, boolean tieneBebidaCaliente) {
        this.instalacion = instalacion;
        this.socioResponsable = socioResponsable;
        this.bloqueHorario = bloqueHorario;
        this.jugadores = jugadores;
        this.tieneBebidaCaliente = tieneBebidaCaliente;
        this.numeroJugadores = jugadores == null ? 0 : jugadores.size();
    }

    /** La reserva que hace un socio indicando la modalidad y cuántos van a jugar. */
    public ReservaInstalacion(Instalacion instalacion, Socio socioResponsable, String bloqueHorario,
            Modalidad modalidad, int numeroJugadores) {
        this(instalacion, socioResponsable, bloqueHorario, new ArrayList<>(List.of(socioResponsable)), false);
        this.modalidad = modalidad;
        this.numeroJugadores = numeroJugadores;
    }

    public Instalacion getInstalacion() { return instalacion; }
    public String getBloqueHorario() { return bloqueHorario; }
    public Socio getSocioResponsable() { return socioResponsable; }
    public List<Socio> getJugadores() { return jugadores; }
    public boolean tieneBebidaCaliente() { return tieneBebidaCaliente; }
    public Modalidad getModalidad() { return modalidad; }
    public int getNumeroJugadores() { return numeroJugadores; }
}
