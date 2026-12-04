package consola;

import java.util.ArrayList;
import java.util.List;

import comercio.RegistroTurnos;
import fachada.FachadaTorneos;
import fachada.OperacionesComercio;

/**
 * Consola de entrenadores y fisioterapeutas. Pueden inscribirse a torneos
 * individuales o de dobles si no tienen turno ese día.
 */
public class ConsolaEmpleado extends ConsolaBase {

    public static void main(String[] args) {
        RegistroTurnos turnos = new RegistroTurnos();
        OperacionesComercio comercio = crearComercio(turnos);
        new ConsolaEmpleado(crearFachada(comercio, turnos), comercio, new LectorEntradas()).iniciar();
    }

    public ConsolaEmpleado(FachadaTorneos fachada, OperacionesComercio comercio, LectorEntradas lector) {
        super(fachada, comercio, lector);
    }

    @Override
    protected String titulo() {
        return "Club - Empleados";
    }

    @Override
    protected List<String> rolesPermitidos() {
        return List.of("ENTRENADOR", "FISIOTERAPEUTA");
    }

    @Override
    protected void mostrarMenu() {
        lector.mostrar("=== MENÚ EMPLEADO ===");
        lector.mostrar("  1. Inscribirme a un torneo");
        lector.mostrar("  2. Salirme de un torneo");
        lector.mostrar("  3. Ver mis torneos");
        lector.mostrar("  4. Consultar torneos");
        lector.mostrar("  5. Solicitar cambio de turno");
        lector.mostrar("  6. Ver mis solicitudes de cambio de turno");
        lector.mostrar("  7. Sugerir un producto nuevo (snack o artículo)");
        lector.mostrar("  8. Ver mis sugerencias");
        lector.mostrar("  9. Completar los alérgenos de una sugerencia");
    }

    @Override
    protected int cantidadOpciones() {
        return 9;
    }

    @Override
    protected boolean ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> ejecutar(this::inscribirse);
            case 2 -> ejecutar(this::desinscribirse);
            case 3 -> mostrarLista("Mis torneos", fachada.listarMisTorneos(loginActual));
            case 4 -> consultarTorneos();
            case 5 -> ejecutar(this::solicitarCambioTurno);
            case 6 -> mostrarLista("Mis solicitudes de cambio de turno", fachada.listarMisSolicitudes(loginActual));
            case 7 -> ejecutar(this::sugerirProducto);
            case 8 -> mostrarLista("Mis sugerencias", comercio.listarMisSugerencias(loginActual));
            case 9 -> ejecutar(this::completarAlergenos);
            default -> lector.mostrar("Opción no válida.");
        }
        return true;
    }

    private void inscribirse() {
        mostrarLista("Torneos", fachada.listarTorneos());
        String id = lector.leerTextoNoVacio("Id del torneo:");
        if (lector.leerSiNo("¿Es un torneo de dobles?")) {
            String companero = lector.leerTextoNoVacio("Usuario de su pareja:");
            String pago = null;
            if (lector.leerSiNo("¿Su pareja paga inscripción (torneo competitivo)?")) {
                pago = lector.leerTextoNoVacio("Código de confirmación del pago:");
            }
            fachada.inscribirPareja(loginActual, companero, id, pago);
        } else {
            // Los empleados no pagan inscripción
            fachada.inscribirIndividual(loginActual, id, null);
        }
        lector.mostrar("Inscripción registrada (sin costo para empleados).");
    }

    private void desinscribirse() {
        mostrarLista("Mis torneos", fachada.listarMisTorneos(loginActual));
        String id = lector.leerTextoNoVacio("Id del torneo:");
        if (lector.leerSiNo("¿Confirma que se quiere salir?")) {
            fachada.desinscribir(loginActual, id);
            lector.mostrar("Se liberó su cupo.");
        }
    }

    private void solicitarCambioTurno() {
        List<String> turnos = fachada.listarMisTurnos(loginActual);
        mostrarLista("Mis turnos (el id es lo primero de cada línea: id | día y franja | área | rol)", turnos);
        if (turnos.isEmpty()) {
            return;
        }
        String turno = lector.leerTextoNoVacio("Id del turno que quiere cambiar:");
        String reemplazo = lector.leerTextoNoVacio("Usuario del empleado que lo reemplaza:");
        String id = fachada.solicitarCambioTurno(loginActual, turno, reemplazo);
        lector.mostrar("Solicitud " + id + " creada. Queda pendiente: el turno no cambia hasta que la apruebe el administrador.");
    }

    private void sugerirProducto() {
        String tipo = lector.leerOpcion("¿Qué desea sugerir?", List.of("SNACK", "ARTICULO"));
        String nombre = lector.leerTextoNoVacio("Nombre del producto:");
        double precio = lector.leerDecimal("Precio:", 1);
        String categoria = "-";
        List<String> alergenos = null;
        if (tipo.equals("SNACK")) {
            if (lector.leerSiNo("¿Desea declarar los alérgenos ahora?")) {
                alergenos = pedirAlergenos();
            }
        } else {
            categoria = lector.leerTextoNoVacio("Categoría del artículo:");
        }
        String id = comercio.sugerirProducto(loginActual, tipo, nombre, precio, categoria, alergenos);
        lector.mostrar("Sugerencia " + id + " registrada. Queda pendiente de la revisión del administrador.");
        if (tipo.equals("SNACK") && alergenos == null) {
            lector.mostrar("Recuerde: un snack sin alérgenos declarados no se puede aprobar (opción 9).");
        }
    }

    private void completarAlergenos() {
        mostrarLista("Mis sugerencias", comercio.listarMisSugerencias(loginActual));
        String id = lector.leerTextoNoVacio("Id de la sugerencia (por ejemplo G1):");
        comercio.completarAlergenos(loginActual, id, pedirAlergenos());
        lector.mostrar("Alérgenos registrados en la sugerencia " + id + ".");
    }

    /** Lista vacía si el empleado declara que el snack no tiene alérgenos. */
    private List<String> pedirAlergenos() {
        String texto = lector.leerTextoNoVacio("Alérgenos separados por coma (escriba NINGUNO si no tiene):");
        List<String> alergenos = new ArrayList<>();
        if (!texto.trim().equalsIgnoreCase("ninguno")) {
            for (String a : texto.split(",")) {
                if (!a.trim().isEmpty()) {
                    alergenos.add(a.trim());
                }
            }
        }
        return alergenos;
    }
}
