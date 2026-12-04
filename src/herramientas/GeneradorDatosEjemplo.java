package herramientas;

import java.io.File;
import java.nio.file.Files;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;

import autenticacion.Socio;
import comercio.AlimentoCafeteria;
import comercio.CalculadorPuntos;
import comercio.Compra;
import comercio.GeneradorReportes;
import comercio.GestorDescuentos;
import comercio.Impuestos;
import comercio.PagoMensualidad;
import comercio.ParametroFinanciero;
import comercio.Producto;
import comercio.ReglaBebidaCaliente;
import comercio.RegistroTurnos;
import comercio.VentaCafeteria;
import deportivo.Disciplina;
import deportivo.Encuentro;
import deportivo.Instalacion;
import deportivo.Modalidad;
import deportivo.ReservaInstalacion;
import deportivo.Torneo;
import deportivo.Turno;
import fachada.OperacionRechazadaException;
import fachada.ClubFachada;
import fachada.OperacionesComercio;
import persistencia.PersistenciaClub;

/**
 * Llena la carpeta de datos con información de ejemplo para que las gráficas tengan qué mostrar
 * en la demo y en la sustentación. NO escribe los archivos a mano: usa la misma fachada y las
 * mismas reglas del sistema (torneos, Elo, impuestos), y luego guarda con la persistencia normal.
 * Siempre genera lo mismo (semilla fija) y fechas relativas a hoy, así que las gráficas siempre
 * muestran las últimas semanas.
 *
 * Uso (desde la raíz del proyecto, donde está la carpeta datos):
 *   java herramientas.GeneradorDatosEjemplo               genera, si no hay datos de torneos ni ventas
 *   java herramientas.GeneradorDatosEjemplo --reiniciar   borra lo generado antes y vuelve a generar
 * En Eclipse: clic derecho en la clase → Run As → Java Application (para --reiniciar,
 * Run Configurations → Arguments).
 */
public class GeneradorDatosEjemplo {

    private static final long SEMILLA = 2026;
    private static final int SEMANAS = 6;
    private static final int DIAS_DE_VENTAS = 14;

    /** Archivos que cambian al usar el sistema; "--reiniciar" los deja solo con su encabezado. */
    private static final List<String> ARCHIVOS_GENERADOS = List.of("torneos.txt", "encuentros.txt",
            "inscripciones.txt", "premios.txt", "bonos.txt", "ventas.txt", "mensualidades.txt", "reservas.txt",
            "ranking.txt", "solicitudes_turno.txt", "sugerencias.txt");

    public static void main(String[] args) {
        boolean reiniciar = args.length > 0 && args[0].equals("--reiniciar");
        try {
            System.out.println(generar("datos", reiniciar));
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @return un resumen de lo que se generó.
     * @throws IllegalStateException si ya hay datos y no se pidió reiniciar.
     */
    public static String generar(String carpeta, boolean reiniciar) throws Exception {
        if (reiniciar) {
            limpiar(carpeta);
        }
        ParametroFinanciero parametros = new ParametroFinanciero(0.19, 0.08, 0.02, 8.0);
        RegistroTurnos turnos = new RegistroTurnos();
        OperacionesComercio comercio = new OperacionesComercio(new GestorDescuentos(parametros),
                new Impuestos(parametros), new CalculadorPuntos(parametros), new ReglaBebidaCaliente(), turnos,
                new GeneradorReportes());
        ClubFachada fachada = new ClubFachada(comercio, turnos, new PersistenciaClub(carpeta));
        fachada.cargarDatos();

        if (!fachada.listarTorneos().isEmpty() || !comercio.darVentas().isEmpty()) {
            throw new IllegalStateException("La carpeta \"" + carpeta + "\" ya tiene torneos o ventas. "
                    + "Para borrarlos y generar de nuevo use el argumento --reiniciar.");
        }

        Random azar = new Random(SEMILLA);
        LocalDate hoy = LocalDate.now();
        int encuentros = generarTorneos(fachada, azar, hoy);
        int ventas = generarVentas(fachada, comercio, azar, hoy, parametros);
        int pagos = generarMensualidades(fachada, comercio, azar, hoy, parametros);
        int reservas = generarReservas(fachada, azar, hoy);
        boolean hayCambioDeTurno = generarPendientesParaElAdministrador(fachada, comercio);

        fachada.guardarDatos();
        return "Datos de ejemplo generados en \"" + carpeta + "\":\n"
                + " - " + fachada.listarTorneos().size() + " torneos y " + encuentros + " encuentros jugados\n"
                + " - " + fachada.getHistorialRanking().getRegistros().size() + " puntajes de ranking en "
                + SEMANAS + " semanas\n"
                + " - " + ventas + " ventas de tienda y cafetería en los últimos " + DIAS_DE_VENTAS + " días\n"
                + " - " + pagos + " pagos de mensualidad\n"
                + " - " + reservas + " reservas de instalaciones\n"
                + " - " + (hayCambioDeTurno ? "1 solicitud de cambio de turno y " : "") + "3 sugerencias de productos pendientes";
    }

    // ------------------------------------------------------------------
    // Torneos: de aquí salen el pastel (resultados) y las líneas (ranking)
    // ------------------------------------------------------------------

    private static int generarTorneos(ClubFachada f, Random azar, LocalDate hoy) {
        LocalDate lunesActual = hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<String> jugadores = List.of("socio1", "socio2", "socio3", "socio4");
        // Qué tan buen jugador es cada uno: socio1 sube en el ranking y socio4 baja
        double[] fuerzaTenis = {1.7, 1.2, 1.0, 0.6};
        double[] fuerzaMesa = {0.8, 1.0, 1.3, 1.1};
        int jugados = 0;
        int contador = 1;
        for (int semana = SEMANAS - 1; semana >= 0; semana--) {
            LocalDate lunes = lunesActual.minusWeeks(semana);
            boolean competitivoEstaSemana = semana == 3 || semana == 1;
            jugados += jugarTorneo(f, azar, "Copa Tenis " + contador++, "Tenis", jugadores, fuerzaTenis,
                    competitivoEstaSemana, dia(lunes, 1, hoy));
            if (semana == 4 || semana == 2 || semana == 0) {
                jugados += jugarTorneo(f, azar, "Copa Mesa " + contador++, "Tenis de mesa", jugadores, fuerzaMesa,
                        false, dia(lunes, 3, hoy));
            }
        }
        jugados += generarTorneosDeConjunto(f, new Random(SEMILLA + 1), lunesActual, hoy);
        // Un torneo que todavía tiene inscripciones abiertas, para la consulta de torneos
        f.setReloj(() -> hoy);
        String abierto = f.crearTorneo("admin", "Copa de Verano", "RECREATIVO", "INDIVIDUAL", "Tenis",
                hoy.plusDays(10), null, null, 8, 0);
        f.inscribirIndividual("socio1", abierto, null);
        f.inscribirIndividual("socio2", abierto, null);
        return jugados;
    }

    /**
     * Torneos de conjunto (fútbol sala): son los únicos donde el reglamento permite empates, así que
     * de aquí salen los empates del pastel. Cada socio es capitán de un equipo, porque en los datos
     * de ejemplo solo hay cuatro socios.
     */
    private static int generarTorneosDeConjunto(ClubFachada f, Random azar, LocalDate lunesActual, LocalDate hoy) {
        String[] capitanes = {"socio1", "socio2", "socio3", "socio4"};
        String[] equipos = {"Halcones", "Tigres", "Lobos", "Aguilas"};
        int jugados = 0;
        for (int semana : new int[] {5, 3, 1}) {
            boolean competitivo = semana == 3;
            LocalDate fecha = dia(lunesActual.minusWeeks(semana), 2, hoy);
            String nombre = "Liga Futbol Sala " + (semana == 5 ? 1 : semana == 3 ? 2 : 3);
            f.setReloj(() -> fecha);
            String id = f.crearTorneo("admin", nombre, competitivo ? "COMPETITIVO" : "RECREATIVO", "CONJUNTO",
                    "Futbol sala", LocalDate.now(), null, null, 8, competitivo ? 30000 : 0);
            for (int i = 0; i < capitanes.length; i++) {
                f.inscribirEquipo(capitanes[i], id, equipos[i], new ArrayList<String>(),
                        competitivo ? "PAGO-" + nombre + "-" + equipos[i] : null);
            }
            f.iniciarTorneo("admin", id);
            Torneo torneo = f.getGestorTorneos().buscar(id);
            for (Encuentro e : new ArrayList<>(torneo.darEncuentrosPendientes())) {
                int local = azar.nextInt(4);
                int visitante = local; // empate, salvo que el azar diga otra cosa
                if (azar.nextDouble() >= 0.4) {
                    do {
                        visitante = azar.nextInt(4);
                    } while (visitante == local);
                }
                f.registrarResultado("admin", id, e.getId(), local, visitante);
                jugados++;
            }
            f.finalizarTorneo("admin", id);
        }
        return jugados;
    }

    /** Crea el torneo, inscribe a los cuatro jugadores, juega toda la liga y lo finaliza. */
    private static int jugarTorneo(ClubFachada f, Random azar, String nombre, String disciplina,
            List<String> jugadores, double[] fuerza, boolean competitivo, LocalDate fecha) {
        f.setReloj(() -> fecha); // el puntaje de ranking queda anotado con esta fecha
        String id = f.crearTorneo("admin", nombre, competitivo ? "COMPETITIVO" : "RECREATIVO", "INDIVIDUAL",
                disciplina, LocalDate.now(), null, null, 8, competitivo ? 30000 : 0);
        for (String login : jugadores) {
            f.inscribirIndividual(login, id, competitivo ? "PAGO-" + nombre + "-" + login : null);
        }
        f.iniciarTorneo("admin", id);

        Torneo torneo = f.getGestorTorneos().buscar(id);
        int jugados = 0;
        for (Encuentro e : new ArrayList<>(torneo.darEncuentrosPendientes())) {
            double fl = fuerza[jugadores.indexOf(e.getLocal().darIntegrantes().get(0).getLogin())];
            double fv = fuerza[jugadores.indexOf(e.getVisitante().darIntegrantes().get(0).getLogin())];
            int perdedor = azar.nextInt(3); // el que pierde hace 0, 1 o 2
            boolean ganaLocal = azar.nextDouble() < fl / (fl + fv);
            f.registrarResultado("admin", id, e.getId(), ganaLocal ? 3 : perdedor, ganaLocal ? perdedor : 3);
            jugados++;
        }
        f.finalizarTorneo("admin", id);
        return jugados;
    }

    /** Un día de la semana que empieza en {@code lunes}, sin pasarse de hoy. */
    private static LocalDate dia(LocalDate lunes, int desplazamiento, LocalDate hoy) {
        LocalDate d = lunes.plusDays(desplazamiento);
        return d.isAfter(hoy) ? hoy : d;
    }

    // ------------------------------------------------------------------
    // Ventas y mensualidades: de aquí salen las barras de ingresos
    // ------------------------------------------------------------------

    private static int generarVentas(ClubFachada f, OperacionesComercio comercio, Random azar, LocalDate hoy,
            ParametroFinanciero p) {
        List<Producto> productos = new ArrayList<>(comercio.darProductos());
        List<AlimentoCafeteria> alimentos = comercio.darAlimentos();
        int total = 0;
        for (int atras = DIAS_DE_VENTAS - 1; atras >= 0; atras--) {
            LocalDate dia = hoy.minusDays(atras);
            int deTienda = 2 + azar.nextInt(3);
            for (int i = 0; i < deTienda; i++) {
                Producto prod = productos.get(azar.nextInt(productos.size()));
                double subtotal = prod.getPrecio() * (1 + azar.nextInt(3));
                double iva = redondear(subtotal * p.getIva());
                Compra c = new Compra(fecha(dia, 9 + azar.nextInt(11)), subtotal, subtotal + iva, 0, iva);
                c.setComprador(socio(f, azar));
                comercio.registrarVentaAnterior(c);
                comercio.darVentasNuevas().add(c);
                total++;
            }
            int deCafeteria = 3 + azar.nextInt(3);
            for (int i = 0; i < deCafeteria; i++) {
                AlimentoCafeteria a = alimentos.get(azar.nextInt(alimentos.size()));
                double subtotal = a.getPrecio() * (1 + azar.nextInt(3));
                double impuesto = redondear(subtotal * p.getImpuestoConsumo());
                double propina = redondear(subtotal * 0.10);
                VentaCafeteria v = new VentaCafeteria(fecha(dia, 8 + azar.nextInt(12)), subtotal,
                        subtotal + impuesto + propina, 0, impuesto, propina);
                v.setComprador(socio(f, azar));
                comercio.registrarVentaAnterior(v);
                comercio.darVentasNuevas().add(v);
                total++;
            }
        }
        return total;
    }

    private static int generarMensualidades(ClubFachada f, OperacionesComercio comercio, Random azar,
            LocalDate hoy, ParametroFinanciero p) {
        double subtotal = p.getTarifaMensualidad();
        double iva = redondear(subtotal * p.getIva());
        int pagos = 0;
        for (String login : List.of("socio1", "socio2", "socio3", "socio4")) {
            int veces = 2 + azar.nextInt(2);
            for (int i = 0; i < veces; i++) {
                LocalDate dia = hoy.minusDays(azar.nextInt(DIAS_DE_VENTAS));
                comercio.registrarPagoAnterior(new PagoMensualidad(login, fecha(dia, 10), subtotal, iva));
                pagos++;
            }
        }
        return pagos;
    }

    // ------------------------------------------------------------------
    // Reservas: de aquí sale la ocupación por franja horaria
    // ------------------------------------------------------------------

    private static int generarReservas(ClubFachada f, Random azar, LocalDate hoy) {
        // Qué tan concurrida es cada franja de 06:00-07:00 a 20:00-21:00: picos a las 8, 12 y 17-19
        double[] popularidad = {0.2, 0.3, 0.8, 0.5, 0.4, 0.5, 0.8, 0.4, 0.3, 0.4, 0.5, 0.9, 1.0, 0.9, 0.3};
        List<String> franjas = f.listarFranjasHorarias();
        List<String> socios = List.of("socio1", "socio2", "socio3", "socio4");
        int total = 0;
        for (int d = -14; d <= 7; d++) {
            LocalDate dia = hoy.plusDays(d);
            for (int i = 0; i < franjas.size(); i++) {
                List<String> libres = new ArrayList<>(socios);
                Collections.shuffle(libres, azar);
                for (Disciplina disc : f.getGestorInstalacion().getDisciplinas()) {
                    List<Instalacion> propias = new ArrayList<>();
                    for (Instalacion ins : f.getGestorInstalacion().getInstalaciones()) {
                        if (ins.getDisciplina().equalsIgnoreCase(disc.getNombre())) {
                            propias.add(ins);
                        }
                    }
                    for (int k = 0; k < disc.getMaxInstalacionesSimultaneas() && k < propias.size(); k++) {
                        if (libres.isEmpty() || azar.nextDouble() > popularidad[i] * 0.2) {
                            continue;
                        }
                        Socio socio = (Socio) f.getAutenticador().buscar(libres.remove(0));
                        boolean dobles = disc.soloDobles()
                                || (disc.permite(Modalidad.DOBLES) && !disc.getNombre().equalsIgnoreCase("Tenis de mesa")
                                        && azar.nextBoolean());
                        f.getGestorInstalacion().registrarReserva(new ReservaInstalacion(propias.get(k), socio,
                                dia + " " + franjas.get(i), dobles ? Modalidad.DOBLES : Modalidad.INDIVIDUAL,
                                dobles ? 4 : 2));
                        total++;
                    }
                }
            }
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Pendientes para que el administrador tenga algo que revisar en la demo
    // ------------------------------------------------------------------

    /** @return true si pudo dejar una solicitud de cambio de turno pendiente. */
    private static boolean generarPendientesParaElAdministrador(ClubFachada f, OperacionesComercio comercio) {
        comercio.sugerirProducto("entrenador1", "SNACK", "Barra de granola", 4000, null, List.of("gluten", "maní"));
        comercio.sugerirProducto("entrenador2", "SNACK", "Yogur griego", 5000, null, null); // sin alérgenos: no aprobable
        comercio.sugerirProducto("entrenador2", "ARTICULO", "Banda elástica", 18000, "Accesorios", null);

        // Un entrenador pide que otro entrenador lo reemplace. Como el reemplazo tiene el mismo rol,
        // el administrador puede aprobarlo. Se busca entre los turnos que haya, porque turnos.txt
        // cambia cuando se aprueban cambios.
        LinkedHashSet<String> entrenadores = new LinkedHashSet<>();
        for (Turno t : comercio.darTurnos()) {
            if (t.getRol().equalsIgnoreCase(RegistroTurnos.ENTRENADOR)) {
                entrenadores.add(t.getEmpleadoId());
            }
        }
        for (Turno t : new ArrayList<>(comercio.darTurnos())) {
            if (!t.getRol().equalsIgnoreCase(RegistroTurnos.ENTRENADOR)) {
                continue;
            }
            for (String reemplazo : entrenadores) {
                try {
                    f.solicitarCambioTurno(t.getEmpleadoId(), t.getIdTurno(), reemplazo);
                    return true;
                } catch (OperacionRechazadaException e) {
                    // ese reemplazo no sirve para este turno; se prueba el siguiente
                }
            }
        }
        return false;
    }

    // ------------------------------------------------------------------

    private static Socio socio(ClubFachada f, Random azar) {
        List<String> logins = List.of("socio1", "socio2", "socio3", "socio4");
        return (Socio) f.getAutenticador().buscar(logins.get(azar.nextInt(logins.size())));
    }

    private static Date fecha(LocalDate dia, int hora) {
        return Date.from(dia.atTime(hora, 0).atZone(ZoneId.systemDefault()).toInstant());
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /** Deja cada archivo generado solo con sus líneas de encabezado (las que empiezan con #). */
    private static void limpiar(String carpeta) throws Exception {
        for (String nombre : ARCHIVOS_GENERADOS) {
            File archivo = new File(carpeta, nombre);
            if (!archivo.exists()) {
                continue;
            }
            StringBuilder encabezado = new StringBuilder();
            for (String linea : Files.readAllLines(archivo.toPath())) {
                if (linea.startsWith("#")) {
                    encabezado.append(linea).append(System.lineSeparator());
                }
            }
            Files.writeString(archivo.toPath(), encabezado.toString());
        }
    }
}
