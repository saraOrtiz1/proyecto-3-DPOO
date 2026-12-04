package estadisticas;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Gráfica de líneas: puntaje de ranking por semana. */
public class HistorialRankingTest {

    // Lunes 30 de noviembre de 2026
    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);

    private List<Double> valores(DatosGrafica g) {
        return g.getPuntos().stream().map(PuntoDato::getValor).toList();
    }

    @Test
    public void testUnPuntoPorSemanaConElUltimoPuntajeDeEsaSemana() {
        HistorialRanking h = new HistorialRanking();
        h.registrar("socio1", "Tenis", LUNES, 1016);              // semana 1
        h.registrar("socio1", "Tenis", LUNES.plusDays(3), 1030);  // semana 1 (el último vale)
        h.registrar("socio1", "Tenis", LUNES.plusDays(8), 1012);  // semana 2

        DatosGrafica g = h.evolucion("socio1", "Tenis", 10);

        assertEquals(List.of("Semana 1", "Semana 2"), g.getPuntos().stream().map(PuntoDato::getEtiqueta).toList());
        assertEquals(List.of(1030.0, 1012.0), valores(g));
    }

    @Test
    public void testUnaSemanaSinPartidosConservaElPuntajeAnterior() {
        HistorialRanking h = new HistorialRanking();
        h.registrar("socio1", "Tenis", LUNES, 1016);
        h.registrar("socio1", "Tenis", LUNES.plusDays(15), 1040); // semana 3; la 2 no tuvo partidos

        assertEquals(List.of(1016.0, 1016.0, 1040.0), valores(h.evolucion("socio1", "Tenis", 10)));
    }

    @Test
    public void testSoloDevuelveLasUltimasSemanasPedidasYRenumera() {
        HistorialRanking h = new HistorialRanking();
        for (int i = 0; i < 6; i++) {
            h.registrar("socio1", "Tenis", LUNES.plusDays(7 * i), 1000 + i * 10);
        }
        DatosGrafica g = h.evolucion("socio1", "Tenis", 3);

        assertEquals(List.of(1030.0, 1040.0, 1050.0), valores(g));
        assertEquals("Semana 1", g.getPuntos().get(0).getEtiqueta());
        assertEquals("Semana 3", g.getPuntos().get(2).getEtiqueta());
    }

    @Test
    public void testNoMezclaJugadoresNiDisciplinas() {
        HistorialRanking h = new HistorialRanking();
        h.registrar("socio1", "Tenis", LUNES, 1016);
        h.registrar("socio2", "Tenis", LUNES, 984);
        h.registrar("socio1", "Padel", LUNES, 1200);

        assertEquals(List.of(1016.0), valores(h.evolucion("socio1", "tenis", 5)));
        assertEquals(List.of(984.0), valores(h.evolucion("socio2", "Tenis", 5)));
    }

    @Test
    public void testSinRegistrosLaGraficaVieneVacia() {
        assertTrue(new HistorialRanking().evolucion("socio1", "Tenis", 5).estaVacia());
    }

    @Test
    public void testLasDisciplinasConRankingSinRepetir() {
        HistorialRanking h = new HistorialRanking();
        h.registrar("socio1", "Tenis", LUNES, 1016);
        h.registrar("socio2", "Tenis", LUNES, 984);
        h.registrar("socio1", "Padel", LUNES, 1010);
        assertEquals(List.of("Padel", "Tenis"), h.disciplinas());
    }

    @Test
    public void testElLunesYElDomingoSonLaMismaSemana() {
        HistorialRanking h = new HistorialRanking();
        h.registrar("socio1", "Tenis", LUNES, 1010);
        h.registrar("socio1", "Tenis", LUNES.plusDays(6), 1020); // domingo
        assertEquals(1, h.evolucion("socio1", "Tenis", 5).getPuntos().size());
    }
}
