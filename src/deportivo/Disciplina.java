package deportivo;

import java.util.ArrayList;
import java.util.List;

public class Disciplina {

    private String nombre;
    private int maxInstalacionesSimultaneas;
    private List<InscripcionesDisciplina> inscripciones;
    private List<Modalidad> modalidadesPermitidas;

    public Disciplina(String nombre, int maxInstalacionesSimultaneas) {
        this.nombre = nombre;
        this.maxInstalacionesSimultaneas = maxInstalacionesSimultaneas;
        this.inscripciones = new ArrayList<>();
        this.modalidadesPermitidas = new ArrayList<>(List.of(Modalidad.INDIVIDUAL, Modalidad.DOBLES));
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getMaxInstalacionesSimultaneas() { return maxInstalacionesSimultaneas; }
    public void setMaxInstalacionesSimultaneas(int maxInstalacionesSimultaneas) { this.maxInstalacionesSimultaneas = maxInstalacionesSimultaneas; }
    public List<InscripcionesDisciplina> getInscripciones() { return inscripciones; }
    public void agregarInscripcionesDisciplina(InscripcionesDisciplina x) { this.inscripciones.add(x); }

    /** Modalidades en las que se puede reservar una instalación de esta disciplina (el pádel, solo dobles). */
    public List<Modalidad> getModalidadesPermitidas() { return modalidadesPermitidas; }

    public void setModalidadesPermitidas(List<Modalidad> modalidades) {
        this.modalidadesPermitidas = new ArrayList<>(modalidades);
    }

    public boolean permite(Modalidad modalidad) {
        return modalidadesPermitidas.contains(modalidad);
    }

    public boolean soloDobles() {
        return modalidadesPermitidas.size() == 1 && modalidadesPermitidas.contains(Modalidad.DOBLES);
    }
}
