package persistencia;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import autenticacion.Empleado;
import autenticacion.Socio;
import autenticacion.Usuario;
import comercio.AlimentoCafeteria;
import comercio.Bebida;
import comercio.CodigoDescuento;
import comercio.Compra;
import comercio.CuentaPuntos;
import comercio.Producto;
import comercio.PagoMensualidad;
import comercio.Snack;
import comercio.SugerenciaProducto;
import comercio.Alergeno;
import comercio.Venta;
import comercio.VentaCafeteria;
import deportivo.SolicitudCambioTurno;
import deportivo.Turno;
import fachada.OperacionesComercio;

/**
 * Carga y guarda la parte comercial (tienda, cafetería, puntos, códigos de
 * descuento, turnos y ventas) en los archivos de la carpeta datos/.
 * Los productos, las cuentas de puntos y las ventas usan los métodos de
 * AlmacenadorArchivos del Proyecto 1; aquí se agregan los archivos que antes
 * se creaban a mano en Principal.
 */
public class PersistenciaComercio {

    private final String carpeta;

    public PersistenciaComercio(String carpeta) {
        this.carpeta = carpeta;
    }

    private String ruta(String archivo) {
        return carpeta + File.separator + archivo;
    }

    // ------------------------------------------------------------------
    // Carga
    // ------------------------------------------------------------------

    /**
     * Llena OperacionesComercio con lo que hay en los archivos.
     * Los socios y empleados se toman de la lista de usuarios ya cargada.
     */
    public void cargar(OperacionesComercio comercio, List<Usuario> usuarios) throws Exception {
        Map<String, Socio> socios = new HashMap<>();
        Map<String, Empleado> empleados = new HashMap<>();
        for (Usuario u : usuarios) {
            if (u instanceof Socio) {
                socios.put(u.getLogin(), (Socio) u);
                comercio.registrarSocio((Socio) u);
            } else if (u instanceof Empleado) {
                empleados.put(u.getLogin(), (Empleado) u);
            }
        }

        for (Producto p : AlmacenadorArchivos.cargarProductos(ruta("productos.txt"))) {
            comercio.registrarProducto(p);
        }

        // Cuentas de puntos: si un socio no tiene cuenta en el archivo se le crea en 0
        Map<String, CuentaPuntos> cuentas = new HashMap<>();
        for (CuentaPuntos c : AlmacenadorArchivos.cargarCuentasPuntos(ruta("cuentas.txt"), socios)) {
            cuentas.put(c.getSocio().getLogin(), c);
        }
        for (Socio s : socios.values()) {
            CuentaPuntos cuenta = cuentas.get(s.getLogin());
            if (cuenta == null) {
                cuenta = new CuentaPuntos(0);
            }
            comercio.registrarCuentaPuntos(s, cuenta);
        }

        for (AlimentoCafeteria a : cargarAlimentos()) {
            comercio.registrarAlimento(a);
        }
        for (CodigoDescuento c : cargarCodigos(empleados)) {
            comercio.registrarCodigoDescuento(c);
        }
        for (Turno t : cargarTurnos()) {
            comercio.registrarTurno(t);
        }
        for (SolicitudCambioTurno s : cargarSolicitudes(comercio.darTurnos())) {
            comercio.registrarSolicitud(s);
        }
        for (SugerenciaProducto s : cargarSugerencias()) {
            comercio.registrarSugerencia(s);
        }
        for (Venta v : cargarVentas(socios)) {
            comercio.registrarVentaAnterior(v);
        }
        for (PagoMensualidad p : cargarMensualidades()) {
            comercio.registrarPagoAnterior(p);
        }
    }

    // Formato: BEBIDA;nombre;precio;caliente|fria  o  SNACK;nombre;precio;alergeno1|alergeno2
    private List<AlimentoCafeteria> cargarAlimentos() throws Exception {
        List<AlimentoCafeteria> alimentos = new ArrayList<>();
        for (String[] partes : leerLineas(ruta("alimentos.txt"))) {
            if (partes.length >= 4 && partes[0].equalsIgnoreCase("BEBIDA")) {
                alimentos.add(new Bebida(partes[1], Double.parseDouble(partes[2]), partes[3]));
            } else if (partes.length >= 3 && partes[0].equalsIgnoreCase("SNACK")) {
                Snack snack = new Snack(partes[1], Double.parseDouble(partes[2]));
                if (partes.length >= 4) {
                    for (String nombre : partes[3].split("\\|")) {
                        if (!nombre.trim().isEmpty()) {
                            snack.agregarAlergeno(new Alergeno(nombre.trim()));
                        }
                    }
                }
                alimentos.add(snack);
            }
        }
        return alimentos;
    }

    // Formato: porcentajeEmpleado;porcentajeCompartido;loginPropietario
    private List<CodigoDescuento> cargarCodigos(Map<String, Empleado> empleados) throws Exception {
        List<CodigoDescuento> codigos = new ArrayList<>();
        for (String[] partes : leerLineas(ruta("codigos.txt"))) {
            if (partes.length >= 3) {
                CodigoDescuento codigo = new CodigoDescuento(Double.parseDouble(partes[0]),
                        Double.parseDouble(partes[1]));
                codigo.setPropietario(empleados.get(partes[2]));
                codigos.add(codigo);
            }
        }
        return codigos;
    }

    // Formato: idTurno;loginEmpleado;nombreEmpleado;dia;franja;area;rol
    private List<Turno> cargarTurnos() throws Exception {
        List<Turno> turnos = new ArrayList<>();
        for (String[] partes : leerLineas(ruta("turnos.txt"))) {
            if (partes.length >= 7) {
                turnos.add(new Turno(partes[0], partes[1], partes[2], partes[3],
                        partes[4], partes[5], partes[6]));
            }
        }
        return turnos;
    }

    // Formato: id;tipo;loginEmpleado;nombre;precio;categoria;alergenosDeclarados;alergenos(a|b);estado
    private List<SugerenciaProducto> cargarSugerencias() throws Exception {
        List<SugerenciaProducto> sugerencias = new ArrayList<>();
        for (String[] p : leerLineas(ruta("sugerencias.txt"))) {
            if (p.length < 9) {
                continue;
            }
            SugerenciaProducto s = new SugerenciaProducto(p[0], p[1], p[2], p[3], Double.parseDouble(p[4]), p[5]);
            List<String> nombres = new ArrayList<>();
            for (String n : p[7].split("\\|")) {
                if (!n.trim().isEmpty() && !n.trim().equals("-")) {
                    nombres.add(n.trim());
                }
            }
            if (Boolean.parseBoolean(p[6])) {
                s.declararAlergenos(nombres);
            }
            s.setEstado(p[8]);
            sugerencias.add(s);
        }
        return sugerencias;
    }

    // Formato: idSolicitud;idTurno;loginSolicitante;loginReemplazo;nombreReemplazo;rolReemplazo;estado
    private List<SolicitudCambioTurno> cargarSolicitudes(List<Turno> turnos) throws Exception {
        List<SolicitudCambioTurno> solicitudes = new ArrayList<>();
        for (String[] p : leerLineas(ruta("solicitudes_turno.txt"))) {
            if (p.length < 7) {
                continue;
            }
            Turno turno = null;
            for (Turno t : turnos) {
                if (t.getIdTurno().equals(p[1])) {
                    turno = t;
                }
            }
            if (turno == null) {
                continue;
            }
            SolicitudCambioTurno solicitud = new SolicitudCambioTurno(p[0], turno, p[2], p[3], p[4], p[5]);
            solicitud.setEstado(p[6]);
            solicitudes.add(solicitud);
        }
        return solicitudes;
    }

    // Formato (el mismo de AlmacenadorArchivos.guardarVenta):
    // tipo;fecha(yyyy-MM-dd HH:mm);comprador;subtotal;total;puntos
    // Formato: loginSocio;fecha(yyyy-MM-dd HH:mm);subtotal;impuesto
    private List<PagoMensualidad> cargarMensualidades() throws Exception {
        List<PagoMensualidad> pagos = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (String[] p : leerLineas(ruta("mensualidades.txt"))) {
            if (p.length < 4) {
                continue;
            }
            pagos.add(new PagoMensualidad(p[0], sdf.parse(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3])));
        }
        return pagos;
    }

    private List<Venta> cargarVentas(Map<String, Socio> socios) throws Exception {
        List<Venta> ventas = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (String[] partes : leerLineas(ruta("ventas.txt"))) {
            if (partes.length < 6) {
                continue;
            }
            Date fecha = sdf.parse(partes[1]);
            double subtotal = Double.parseDouble(partes[3]);
            double total = Double.parseDouble(partes[4]);
            int puntos = Integer.parseInt(partes[5]);
            Venta venta;
            // Las ventas guardadas antes de existir estas columnas no traen impuesto ni propina
            double impuesto = partes.length >= 7 ? Double.parseDouble(partes[6]) : 0;
            double propina = partes.length >= 8 ? Double.parseDouble(partes[7]) : 0;
            if (partes[0].equals("TIENDA")) {
                venta = new Compra(fecha, subtotal, total, puntos, impuesto);
            } else if (partes[0].equals("CAFETERIA")) {
                venta = new VentaCafeteria(fecha, subtotal, total, puntos, impuesto, propina);
            } else {
                venta = new Venta(fecha, subtotal, total, puntos);
            }
            venta.setComprador(socios.get(partes[2]));
            ventas.add(venta);
        }
        return ventas;
    }

    // ------------------------------------------------------------------
    // Guardado
    // ------------------------------------------------------------------

    /** Guarda lo que pudo cambiar durante la ejecución. */
    public void guardar(OperacionesComercio comercio) throws Exception {
        AlmacenadorArchivos.guardarProductos(ruta("productos.txt"), comercio.darProductos());
        AlmacenadorArchivos.guardarCuentaPuntos(ruta("cuentas.txt"), comercio.darCuentasPuntos());

        // Las ventas se agregan al final del archivo, solo las de esta ejecución
        for (Venta v : comercio.darVentasNuevas()) {
            AlmacenadorArchivos.guardarVenta(ruta("ventas.txt"), v);
        }
        comercio.darVentasNuevas().clear();

        // Las mensualidades se reescriben completas
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta("mensualidades.txt")))) {
            pw.println("# loginSocio;fecha(yyyy-MM-dd HH:mm);subtotal;impuesto");
            for (PagoMensualidad p : comercio.darPagosMensualidad()) {
                pw.println(p.getLoginSocio() + ";" + formato.format(p.getFecha()) + ";" + p.getSubtotal() + ";" + p.getImpuesto());
            }
        }

        // Los turnos cambian cuando se aprueba un cambio de turno
        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta("turnos.txt")))) {
            for (Turno t : comercio.darTurnos()) {
                pw.println(t.getIdTurno() + ";" + t.getEmpleadoId() + ";" + t.getNombreEmpleado() + ";"
                        + t.getDiaSemana() + ";" + t.getFranjaHoraria() + ";" + t.getArea() + ";"
                        + t.getRol());
            }
        }

        // La cafetería cambia cuando se aprueba un snack sugerido
        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta("alimentos.txt")))) {
            pw.println("# BEBIDA;nombre;precio;caliente|fria  o  SNACK;nombre;precio;alergeno1|alergeno2");
            for (AlimentoCafeteria a : comercio.darAlimentos()) {
                if (a instanceof Bebida) {
                    pw.println("BEBIDA;" + a.getNombre() + ";" + a.getPrecio() + ";" + ((Bebida) a).getTipo());
                } else if (a instanceof Snack) {
                    StringBuilder alergenos = new StringBuilder();
                    for (Alergeno al : ((Snack) a).getAlergenos()) {
                        alergenos.append(alergenos.length() == 0 ? "" : "|").append(al.getNombre());
                    }
                    pw.println("SNACK;" + a.getNombre() + ";" + a.getPrecio() + ";" + alergenos);
                }
            }
        }

        // Las sugerencias las hacen los empleados y las revisa el administrador, en consolas distintas
        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta("sugerencias.txt")))) {
            pw.println("# id;tipo;loginEmpleado;nombre;precio;categoria;alergenosDeclarados;alergenos(a|b);estado");
            for (SugerenciaProducto s : comercio.darSugerencias()) {
                StringBuilder alergenos = new StringBuilder();
                for (Alergeno al : s.getAlergenos()) {
                    alergenos.append(alergenos.length() == 0 ? "" : "|").append(al.getNombre());
                }
                pw.println(s.getId() + ";" + s.getTipo() + ";" + s.getLoginEmpleado() + ";" + s.getNombre() + ";"
                        + s.getPrecio() + ";" + s.getCategoria() + ";" + s.alergenosDeclarados() + ";"
                        + (alergenos.length() == 0 ? "-" : alergenos) + ";" + s.getEstado());
            }
        }

        // Las solicitudes pendientes las crea el empleado y las revisa el administrador,
        // que entran por consolas distintas: por eso se guardan en su propio archivo.
        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta("solicitudes_turno.txt")))) {
            pw.println("# idSolicitud;idTurno;loginSolicitante;loginReemplazo;nombreReemplazo;rolReemplazo;estado");
            for (SolicitudCambioTurno s : comercio.darSolicitudes()) {
                pw.println(s.getIdSolicitud() + ";" + s.getTurnoOrigen().getIdTurno() + ";"
                        + s.getEmpleadoSolicitante() + ";" + s.getEmpleadoReemplazo() + ";"
                        + s.getNombreReemplazo() + ";" + s.getRolReemplazo() + ";" + s.getEstado());
            }
        }
    }

    // ------------------------------------------------------------------

    /** Lee un archivo separado por ';' saltando las líneas vacías y los comentarios (#). */
    static List<String[]> leerLineas(String ruta) throws Exception {
        List<String[]> lineas = new ArrayList<>();
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            return lineas;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(";", -1);
                for (int i = 0; i < partes.length; i++) {
                    partes[i] = partes[i].trim();
                }
                lineas.add(partes);
            }
        }
        return lineas;
    }
}
