package estadisticas;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import autenticacion.Socio;
import comercio.RegistroTurnos;
import deportivo.CanchaPadel;
import deportivo.CanchaTenis;
import deportivo.Disciplina;
import deportivo.GestorInstalacion;
import deportivo.Modalidad;
import fachada.ClubFachada;
import fachada.EstadisticasServicio;
import fachada.OperacionRechazadaException;
import persistencia.PersistenciaClub;

/** Gráfica complementaria: reservas por franja horaria. */
public class CalculadorOcupacionTest {

    private static final LocalDate DIA = LocalDate.now().plusDays(2);

    private ClubFachada crear() {
        ClubFachada f = new ClubFachada(null, new RegistroTurnos(), new PersistenciaClub("datos-prueba"));
        Disciplina padel = new Disciplina("Pádel", 3);
        padel.setModalidadesPermitidas(List.of(Modalidad.DOBLES));
        f.getGestorInstalacion().registrarDisciplina(padel);
        f.getGestorInstalacion().registrarDisciplina(new Disciplina("Tenis", 2));
        for (int i = 1; i <= 3; i++) {
            f.getGestorInstalacion().registrarInstalacion(new CanchaPadel("Pádel " + i, "Pádel", false, false, 4));
        }
        f.getGestorInstalacion().registrarInstalacion(new CanchaTenis("Tenis 1", "Tenis", false, false, 4, "mixta"));
        for (int i = 1; i <= 4; i++) {
            f.getAutenticador().registrarUsuario(new Socio("socio" + i, "1234", "S" + i, new Date()));
        }
        return f;
    }

    private EstadisticasServicio servicio(ClubFachada f) {
        return new EstadisticasServicio(null, f.getHistorialRanking(), f.getGestorTorneos(), f.getGestorInstalacion());
    }

    private double valor(DatosGrafica g, String franja) {
        for (PuntoDato p : g.getPuntos()) {
            if (p.getEtiqueta().equals(franja)) return p.getValor();
        }
        fail("Falta " + franja);
        return -1;
    }

    @Test
    public void testCuentaLasReservasDeCadaFranja() {
        ClubFachada f = crear();
        f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA, "08:00-09:00");
        f.reservarInstalacion("socio2", "Pádel", "DOBLES", 4, DIA, "08:00-09:00");
        f.reservarInstalacion("socio3", "Pádel", "DOBLES", 4, DIA, "18:00-19:00");

        DatosGrafica g = servicio(f).ocupacionPorFranja("Pádel", DIA, DIA);

        assertEquals(GestorInstalacion.FRANJAS, g.getPuntos().stream().map(PuntoDato::getEtiqueta).toList());
        assertEquals(2.0, valor(g, "08:00-09:00"), 0.001);
        assertEquals(1.0, valor(g, "18:00-19:00"), 0.001);
        assertEquals(0.0, valor(g, "12:00-13:00"), 0.001);
    }

    @Test
    public void testSoloCuentaLaDisciplinaPedida() {
        ClubFachada f = crear();
        f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA, "08:00-09:00");
        f.reservarInstalacion("socio2", "Tenis", "INDIVIDUAL", 2, DIA, "08:00-09:00");
        assertEquals(1.0, servicio(f).ocupacionPorFranja("Tenis", DIA, DIA).total(), 0.001);
    }

    @Test
    public void testSoloCuentaDentroDelRangoDeFechas() {
        ClubFachada f = crear();
        f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA, "08:00-09:00");
        f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA.plusDays(1), "08:00-09:00");
        f.reservarInstalacion("socio1", "Pádel", "DOBLES", 4, DIA.plusDays(5), "08:00-09:00");

        assertEquals(2.0, servicio(f).ocupacionPorFranja("Pádel", DIA, DIA.plusDays(1)).total(), 0.001);
        assertEquals(3.0, servicio(f).ocupacionPorFranja("Pádel", DIA, DIA.plusDays(5)).total(), 0.001);
    }

    @Test
    public void testSinReservasLaGraficaVieneVacia() {
        assertTrue(servicio(crear()).ocupacionPorFranja("Pádel", DIA, DIA.plusDays(7)).estaVacia());
    }

    @Test
    public void testLasReservasRechazadasNoCuentan() {
        ClubFachada f = crear();
        assertThrows(OperacionRechazadaException.class,
                () -> f.reservarInstalacion("socio1", "Pádel", "DOBLES", 2, DIA, "08:00-09:00"));
        assertTrue(servicio(f).ocupacionPorFranja("Pádel", DIA, DIA).estaVacia());
    }

    @Test
    public void testFiltrosYParametrosInvalidos() {
        EstadisticasServicio s = servicio(crear());
        assertEquals(List.of("Pádel", "Tenis"), s.listarDisciplinasReservables());
        assertThrows(OperacionRechazadaException.class, () -> s.ocupacionPorFranja("Golf", DIA, DIA));
        assertThrows(OperacionRechazadaException.class, () -> s.ocupacionPorFranja("Pádel", DIA.plusDays(3), DIA));
        assertThrows(OperacionRechazadaException.class, () -> s.ocupacionPorFranja("Pádel", null, DIA));
    }
}
