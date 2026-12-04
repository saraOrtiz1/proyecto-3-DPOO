package fachada;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import estadisticas.DatosGrafica;
import estadisticas.PuntoDato;

/**
 * Prueba el CONTRATO de FachadaEstadisticas: forma y etiquetas de cada gráfica.
 * Hoy corre contra EstadisticasDemo; cuando exista la implementación real, se cambia
 * la fábrica {@link #crear()} y las mismas pruebas la validan.
 */
public class FachadaEstadisticasContratoTest {

    private FachadaEstadisticas crear() {
        return new EstadisticasDemo();
    }

    private List<String> etiquetas(DatosGrafica g) {
        return g.getPuntos().stream().map(PuntoDato::getEtiqueta).toList();
    }

    @Test
    public void testPastelTieneVictoriasDerrotasYEmpatesEnOrden() {
        FachadaEstadisticas f = crear();
        DatosGrafica g = f.distribucionResultados(f.listarParticipantesConResultados().get(0), "TODAS");
        assertEquals(List.of("Victorias", "Derrotas", "Empates"), etiquetas(g));
        assertTrue(g.total() > 0);
    }

    @Test
    public void testBarrasDeIngresosTieneTiendaCafeteriaYMensualidades() {
        DatosGrafica g = crear().ingresosPorFuente(LocalDate.of(2026, 12, 1));
        assertEquals(List.of("Tienda", "Cafetería", "Mensualidades"), etiquetas(g));
        for (PuntoDato p : g.getPuntos()) {
            assertTrue(p.getValor() >= 0);
        }
    }

    @Test
    public void testLineasDeRankingTieneUnPuntoPorSemanaEnOrden() {
        FachadaEstadisticas f = crear();
        DatosGrafica g = f.evolucionRanking("socio1", "Tenis", 6);
        assertEquals(6, g.getPuntos().size());
        assertEquals("Semana 1", g.getPuntos().get(0).getEtiqueta());
        assertEquals("Semana 6", g.getPuntos().get(5).getEtiqueta());
    }

    @Test
    public void testOcupacionTieneUnaBarraPorFranja() {
        FachadaEstadisticas f = crear();
        DatosGrafica g = f.ocupacionPorFranja("Pádel", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7));
        assertEquals(deportivo.GestorInstalacion.FRANJAS, etiquetas(g));
    }

    @Test
    public void testLosFiltrosDevuelvenOpciones() {
        FachadaEstadisticas f = crear();
        assertFalse(f.listarParticipantesConResultados().isEmpty());
        assertFalse(f.listarDisciplinasConRanking().isEmpty());
        assertFalse(f.listarDisciplinasReservables().isEmpty());
        assertEquals(List.of("TODAS", "COMPETITIVO", "RECREATIVO"), f.listarTiposDeCompetencia());
    }

    @Test
    public void testMismosParametrosDanMismosDatos() {
        FachadaEstadisticas f = crear();
        assertEquals(f.distribucionResultados("socio1", "TODAS").total(), f.distribucionResultados("socio1", "TODAS").total(), 0.0001);
    }

    @Test
    public void testParametrosInvalidosSeRechazan() {
        FachadaEstadisticas f = crear();
        assertThrows(OperacionRechazadaException.class, () -> f.distribucionResultados("noexiste", "TODAS"));
        assertThrows(OperacionRechazadaException.class, () -> f.distribucionResultados("socio1", "OTRO"));
        assertThrows(OperacionRechazadaException.class, () -> f.ingresosPorFuente(null));
        assertThrows(OperacionRechazadaException.class, () -> f.evolucionRanking("socio1", "Tenis", 0));
        assertThrows(OperacionRechazadaException.class, () -> f.evolucionRanking("socio1", "Golf", 4));
        assertThrows(OperacionRechazadaException.class,
                () -> f.ocupacionPorFranja("Pádel", LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 1)));
    }

    @Test
    public void testSinDatosLaGraficaVieneVaciaNoNula() {
        DatosGrafica g = new DatosGrafica("t", "x", "y", List.of());
        assertTrue(g.estaVacia());
        assertEquals(0.0, g.total(), 0.0001);
    }
}
