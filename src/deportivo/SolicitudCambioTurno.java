package deportivo;

/**
 * Solicitud de un empleado para que otro lo reemplace en uno de sus turnos.
 * Nace PENDIENTE y solo el administrador la pasa a APROBADA o RECHAZADA
 * (HU-ADM-02).
 */
public class SolicitudCambioTurno {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String APROBADA = "APROBADA";
    public static final String RECHAZADA = "RECHAZADA";

    private String idSolicitud;
    private Turno turnoOrigen;
    private String empleadoSolicitante;
    private String empleadoReemplazo;
    private String nombreReemplazo;
    private String rolReemplazo;
    private String estado;

    public SolicitudCambioTurno(String idSolicitud, Turno turnoOrigen, String empleadoSolicitante,
            String empleadoReemplazo, String nombreReemplazo, String rolReemplazo) {
        this.idSolicitud = idSolicitud;
        this.turnoOrigen = turnoOrigen;
        this.empleadoSolicitante = empleadoSolicitante;
        this.empleadoReemplazo = empleadoReemplazo;
        this.nombreReemplazo = nombreReemplazo;
        this.rolReemplazo = rolReemplazo;
        this.estado = PENDIENTE;
    }

    public String getIdSolicitud() { return idSolicitud; }
    public Turno getTurnoOrigen() { return turnoOrigen; }
    public String getEmpleadoSolicitante() { return empleadoSolicitante; }
    public String getEmpleadoReemplazo() { return empleadoReemplazo; }
    public String getNombreReemplazo() { return nombreReemplazo; }
    public String getRolReemplazo() { return rolReemplazo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public boolean estaPendiente() {
        return PENDIENTE.equals(estado);
    }
}
