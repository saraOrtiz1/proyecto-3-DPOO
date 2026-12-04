package estadisticas;

import java.time.LocalDate;

/** El puntaje de ranking de un jugador en una disciplina, tal como quedó en una fecha. */
public class RegistroRanking {

    private final String login;
    private final String disciplina;
    private final LocalDate fecha;
    private final int puntaje;

    public RegistroRanking(String login, String disciplina, LocalDate fecha, int puntaje) {
        this.login = login;
        this.disciplina = disciplina;
        this.fecha = fecha;
        this.puntaje = puntaje;
    }

    public String getLogin() { return login; }
    public String getDisciplina() { return disciplina; }
    public LocalDate getFecha() { return fecha; }
    public int getPuntaje() { return puntaje; }
}
