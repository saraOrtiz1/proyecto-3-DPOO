package herramientas;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import comercio.CalculadorPuntos;
import comercio.GeneradorReportes;
import comercio.GestorDescuentos;
import comercio.Impuestos;
import comercio.ParametroFinanciero;
import comercio.ReglaBebidaCaliente;
import comercio.RegistroTurnos;
import estadisticas.DatosGrafica;
import fachada.ClubFachada;
import fachada.EstadisticasServicio;
import fachada.OperacionesComercio;
import persistencia.PersistenciaClub;

/**
 * Los datos de ejemplo tienen que dejar las cuatro gráficas con información, y esa información
 * tiene que sobrevivir a guardar y volver a cargar (como cuando se cierra y se abre el programa).
 * Trabaja sobre una copia temporal de la carpeta datos, nunca sobre la real.
 */
public class GeneradorDatosEjemploTest {

    private String copiaDeLosDatos() throws Exception {
        File origen = new File("datos");
        assertTrue(origen.isDirectory(), "Las pruebas deben correr desde la raíz del proyecto (donde está datos)");
        Path destino = Files.createTempDirectory("datos-ejemplo");
        for (File f : origen.listFiles()) {
            if (f.isFile()) {
                Files.copy(f.toPath(), destino.resolve(f.getName()));
            }
        }
        return destino.toString();
    }

    /** Abre la carpeta como lo hace una consola: crea la fachada y carga los archivos. */
    private ClubFachada abrir(String carpeta, OperacionesComercio[] comercioSalida) {
        ParametroFinanciero p = new ParametroFinanciero(0.19, 0.08, 0.02, 8.0);
        RegistroTurnos turnos = new RegistroTurnos();
        OperacionesComercio comercio = new OperacionesComercio(new GestorDescuentos(p), new Impuestos(p),
                new CalculadorPuntos(p), new ReglaBebidaCaliente(), turnos, new GeneradorReportes());
        ClubFachada f = new ClubFachada(comercio, turnos, new PersistenciaClub(carpeta));
        f.cargarDatos();
        comercioSalida[0] = comercio;
        return f;
    }

    @Test
    public void testLasCuatroGraficasQuedanConDatosDespuesDeReiniciar() throws Exception {
        String carpeta = copiaDeLosDatos();
        GeneradorDatosEjemplo.generar(carpeta, true);

        OperacionesComercio[] c = new OperacionesComercio[1];
        ClubFachada f = abrir(carpeta, c); // se vuelve a cargar todo desde los archivos
        EstadisticasServicio s = new EstadisticasServicio(c[0], f.getHistorialRanking(), f.getGestorTorneos(),
                f.getGestorInstalacion());
        LocalDate hoy = LocalDate.now();

        // Pastel: con los tres filtros de tipo de competencia
        assertFalse(s.listarParticipantesConResultados().isEmpty());
        for (String tipo : s.listarTiposDeCompetencia()) {
            assertFalse(s.distribucionResultados("socio1", tipo).estaVacia(), "pastel vacío para " + tipo);
        }

        // Líneas: seis semanas de ranking en las dos disciplinas
        assertEquals(List.of("Tenis", "Tenis de mesa"), s.listarDisciplinasConRanking());
        assertEquals(6, s.evolucionRanking("socio1", "Tenis", 10).getPuntos().size());
        assertFalse(s.evolucionRanking("socio2", "Tenis de mesa", 10).estaVacia());

        // Barras de ingresos: tienda y cafetería con ventas en cualquier rango de 5 días de las últimas 2 semanas
        double mensualidades = 0;
        for (int atras : new int[] {13, 8, 4}) {
            DatosGrafica g = s.ingresosPorFuente(hoy.minusDays(atras));
            assertEquals(3, g.getPuntos().size());
            assertTrue(g.getPuntos().get(0).getValor() > 0, "tienda sin ingresos desde hace " + atras + " días");
            assertTrue(g.getPuntos().get(1).getValor() > 0, "cafetería sin ingresos desde hace " + atras + " días");
            mensualidades += g.getPuntos().get(2).getValor();
        }
        assertTrue(mensualidades > 0);

        // Ocupación: cada disciplina con reservas en el rango
        for (String d : s.listarDisciplinasReservables()) {
            assertFalse(s.ocupacionPorFranja(d, hoy.minusDays(14), hoy.plusDays(7)).estaVacia(), "ocupación vacía: " + d);
        }
    }

    @Test
    public void testElPastelTieneEmpatesYLosEquiposAparecen() throws Exception {
        String carpeta = copiaDeLosDatos();
        GeneradorDatosEjemplo.generar(carpeta, true);
        OperacionesComercio[] c = new OperacionesComercio[1];
        ClubFachada f = abrir(carpeta, c);
        EstadisticasServicio s = new EstadisticasServicio(c[0], f.getHistorialRanking(), f.getGestorTorneos(),
                f.getGestorInstalacion());
        // Los empates solo existen en los torneos de conjunto, o sea en los equipos
        for (String equipo : List.of("Equipo Halcones", "Equipo Tigres", "Equipo Lobos", "Equipo Aguilas")) {
            DatosGrafica g = s.distribucionResultados(equipo, "TODAS");
            assertEquals("Empates", g.getPuntos().get(2).getEtiqueta());
            assertTrue(g.getPuntos().get(2).getValor() > 0, "sin empates: " + equipo);
        }
        // En tenis individual no se puede empatar
        assertEquals(0, s.distribucionResultados("socio1", "TODAS").getPuntos().get(2).getValor(), 0.0001);
        // El ranking sigue siendo solo de disciplinas individuales
        assertEquals(List.of("Tenis", "Tenis de mesa"), s.listarDisciplinasConRanking());
    }

    @Test
    public void testNoGeneraSobreDatosExistentesSalvoQueSePidaReiniciar() throws Exception {
        String carpeta = copiaDeLosDatos();
        // La copia puede traer datos ya generados (si se corrió el generador sobre datos/),
        // así que se empieza siempre de una carpeta limpia
        GeneradorDatosEjemplo.generar(carpeta, true);
        assertThrows(IllegalStateException.class, () -> GeneradorDatosEjemplo.generar(carpeta, false));
        // Con --reiniciar vuelve a generar lo mismo, sin duplicar nada
        OperacionesComercio[] c = new OperacionesComercio[1];
        int ventasAntes = abrir(carpeta, c) == null ? 0 : c[0].darVentas().size();
        GeneradorDatosEjemplo.generar(carpeta, true);
        abrir(carpeta, c);
        assertEquals(ventasAntes, c[0].darVentas().size());
    }

    @Test
    public void testDejaPendientesParaElAdministrador() throws Exception {
        String carpeta = copiaDeLosDatos();
        GeneradorDatosEjemplo.generar(carpeta, true);
        OperacionesComercio[] c = new OperacionesComercio[1];
        ClubFachada f = abrir(carpeta, c);
        assertEquals(1, f.listarSolicitudesPendientes("admin").size());
        assertEquals(3, c[0].listarSugerenciasPendientes().size());
    }

    @Test
    public void testNoModificaLaCarpetaOriginal() throws Exception {
        long antes = new File("datos/ventas.txt").length();
        GeneradorDatosEjemplo.generar(copiaDeLosDatos(), true);
        assertEquals(antes, new File("datos/ventas.txt").length());
    }
}
