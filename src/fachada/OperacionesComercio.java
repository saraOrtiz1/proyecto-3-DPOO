package fachada;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import autenticacion.Socio;
import comercio.AlimentoCafeteria;
import comercio.CalculadorPuntos;
import comercio.CodigoDescuento;
import comercio.Compra;
import comercio.CuentaPuntos;
import comercio.DetalleVentaCafeteria;
import comercio.GeneradorReportes;
import comercio.GestorDescuentos;
import comercio.GestorSugerencias;
import comercio.Impuestos;
import comercio.PagoMensualidad;
import comercio.ParametroFinanciero;
import comercio.Inventario;
import comercio.Producto;
import comercio.Snack;
import comercio.SugerenciaProducto;
import comercio.Tienda;
import comercio.Alergeno;
import comercio.RegistroTurnos;
import comercio.ReglaBebidaCaliente;
import comercio.Venta;
import comercio.VentaCafeteria;
import deportivo.SolicitudCambioTurno;
import deportivo.Turno;

/**
 * Lógica de tienda, cafetería, turnos y reportes del Proyecto 1.
 * Antes estaba mezclada con los menús en CoordinadorAplicacion; aquí no se lee
 * ni se imprime nada: las consolas piden los datos y muestran el resultado.
 * Si una regla no se cumple se lanza OperacionRechazadaException.
 */
public class OperacionesComercio {

    private final GestorDescuentos gestorDescuentos;
    private final Impuestos impuestos;
    private final CalculadorPuntos calculadorPuntos;
    private final ReglaBebidaCaliente reglaBebidaCaliente;
    private final RegistroTurnos registroTurnos;
    private final GeneradorReportes generadorReportes;

    private final Inventario inventario = new Inventario();
    private final GestorSugerencias gestorSugerencias = new GestorSugerencias();
    private final List<AlimentoCafeteria> alimentos = new ArrayList<>();
    private final List<CodigoDescuento> codigosDescuento = new ArrayList<>();
    private final Map<String, Socio> socios = new HashMap<>();
    private final Map<String, CuentaPuntos> cuentasPuntos = new HashMap<>();
    private final List<Venta> ventasNuevas = new ArrayList<>();
    private final List<PagoMensualidad> pagosMensualidad = new ArrayList<>();

    public OperacionesComercio(GestorDescuentos gestorDescuentos, Impuestos impuestos,
            CalculadorPuntos calculadorPuntos, ReglaBebidaCaliente reglaBebidaCaliente,
            RegistroTurnos registroTurnos, GeneradorReportes generadorReportes) {
        this.gestorDescuentos = gestorDescuentos;
        this.impuestos = impuestos;
        this.calculadorPuntos = calculadorPuntos;
        this.reglaBebidaCaliente = reglaBebidaCaliente;
        this.registroTurnos = registroTurnos;
        this.generadorReportes = generadorReportes;
    }

    // ------------------------------------------------------------------
    // Carga de datos (la usa la persistencia al iniciar)
    // ------------------------------------------------------------------

    /** El producto entra a la tienda que indica su ubicación; si no tiene, a la tienda principal. */
    public void registrarProducto(Producto producto) {
        String tienda = producto.getUbicacionInventario() == null
                ? "Tienda principal" : producto.getUbicacionInventario().getNombre();
        inventario.agregarProducto(tienda, producto);
    }

    public void registrarAlimento(AlimentoCafeteria alimento) {
        alimentos.add(alimento);
    }

    public void registrarCodigoDescuento(CodigoDescuento codigo) {
        codigosDescuento.add(codigo);
    }

    public void registrarSocio(Socio socio) {
        socios.put(socio.getLogin(), socio);
    }

    public void registrarCuentaPuntos(Socio socio, CuentaPuntos cuenta) {
        cuenta.setSocio(socio);
        cuentasPuntos.put(socio.getLogin(), cuenta);
    }

    public void registrarTurno(Turno turno) {
        registroTurnos.agregarTurno(turno);
    }

    public void registrarSolicitud(SolicitudCambioTurno solicitud) {
        registroTurnos.agregarSolicitud(solicitud);
    }

    public List<SolicitudCambioTurno> darSolicitudes() {
        return registroTurnos.getSolicitudes();
    }

    public void registrarVentaAnterior(Venta venta) {
        generadorReportes.getVentas().add(venta);
    }

    public Collection<Producto> darProductos() {
        return inventario.todosLosProductos();
    }

    public List<AlimentoCafeteria> darAlimentos() {
        return alimentos;
    }

    public void registrarSugerencia(SugerenciaProducto sugerencia) {
        gestorSugerencias.agregar(sugerencia);
    }

    public List<SugerenciaProducto> darSugerencias() {
        return gestorSugerencias.getSugerencias();
    }

    public Collection<CuentaPuntos> darCuentasPuntos() {
        return cuentasPuntos.values();
    }

    /** Ventas hechas en esta ejecución, para que la persistencia las agregue al archivo. */
    /** Todas las ventas: las que ya estaban guardadas y las de esta ejecución. */
    public List<Venta> darVentas() {
        return generadorReportes.getVentas();
    }

    public List<PagoMensualidad> darPagosMensualidad() {
        return pagosMensualidad;
    }

    /** La usa la persistencia al cargar los pagos guardados. */
    public void registrarPagoAnterior(PagoMensualidad pago) {
        pagosMensualidad.add(pago);
    }

    /**
     * Registra el pago de la mensualidad de un socio: tarifa más IVA, igual que la tienda.
     * @return un texto con el valor cobrado.
     */
    public String registrarPagoMensualidad(String loginSocio) {
        if (!socios.containsKey(loginSocio)) {
            throw new OperacionRechazadaException("El usuario \"" + loginSocio + "\" no es un socio del club.");
        }
        ParametroFinanciero parametros = impuestos.getParametroFinanciero();
        double subtotal = parametros.getTarifaMensualidad();
        double iva = subtotal * parametros.getIva();
        pagosMensualidad.add(new PagoMensualidad(loginSocio, new Date(), subtotal, iva));
        return "Mensualidad registrada para " + loginSocio + ". Tarifa: " + subtotal + " | IVA: " + iva
                + " | Total: " + (subtotal + iva);
    }

    public List<Venta> darVentasNuevas() {
        return ventasNuevas;
    }

    public List<Turno> darTurnos() {
        return registroTurnos.getTurnos();
    }

    public boolean esSocio(String login) {
        return socios.containsKey(login);
    }

    // ------------------------------------------------------------------
    // Listados para los menús
    // ------------------------------------------------------------------

    public List<String> listarProductos() {
        List<String> lineas = new ArrayList<>();
        int i = 1;
        for (Producto p : inventario.todosLosProductos()) {
            lineas.add(i++ + ". " + p.getNombre() + " | " + p.getUbicacionInventario().getNombre()
                    + " | $" + p.getPrecio() + " | Existencias: " + p.getCantidadDisponible());
        }
        return lineas;
    }

    public List<String> listarAlimentos() {
        List<String> lineas = new ArrayList<>();
        for (int i = 0; i < alimentos.size(); i++) {
            lineas.add((i + 1) + ". " + alimentos.get(i).getNombre() + " | $" + alimentos.get(i).getPrecio());
        }
        return lineas;
    }

    public int cantidadCodigosDescuento() {
        return codigosDescuento.size();
    }

    // ------------------------------------------------------------------
    // Operaciones
    // ------------------------------------------------------------------

    /**
     * Subtotal antes de impuestos; lo usa la consola para calcular el bono.
     * Revisa las existencias antes, para no gastar un bono en una compra que no se puede hacer.
     */
    public double calcularSubtotalTienda(int numeroProducto, int cantidad) {
        Producto producto = buscarProducto(numeroProducto);
        if (cantidad <= 0 || !producto.hayExistencias(cantidad)) {
            throw new OperacionRechazadaException("No hay existencias suficientes de " + producto.getNombre() + ".");
        }
        return producto.getPrecio() * cantidad;
    }

    /**
     * Compra en la tienda.
     * @param numeroCodigo 0 si no usa código de descuento de empleado.
     * @param descuentoBono valor ya calculado del bono de torneo (0 si no usa).
     */
    public String comprarEnTienda(String loginSocio, int numeroProducto, int cantidad,
            int numeroCodigo, double descuentoBono) {
        Socio socio = buscarSocio(loginSocio);
        Producto producto = buscarProducto(numeroProducto);
        if (cantidad <= 0 || !producto.hayExistencias(cantidad)) {
            throw new OperacionRechazadaException("No hay existencias suficientes de " + producto.getNombre() + ".");
        }
        if (numeroCodigo > 0 && descuentoBono > 0) {
            throw new OperacionRechazadaException("El bono no se puede combinar con un código de descuento.");
        }

        Compra compra = new Compra(new Date(), 0.0, 0.0, 0, 0.0);
        compra.setComprador(socio);
        compra.agregarDetalle(producto, cantidad);

        double descuento = descuentoBono;
        if (numeroCodigo > 0) {
            if (numeroCodigo > codigosDescuento.size()) {
                throw new OperacionRechazadaException("El código de descuento no existe.");
            }
            descuento = gestorDescuentos.calcularDescuento(codigosDescuento.get(numeroCodigo - 1), compra);
        }
        double impuesto = impuestos.calcularMontos(compra);
        compra.setIva(impuesto);
        compra.calcularTotal(descuento, impuesto);
        int puntos = calculadorPuntos.calcularPuntos(compra);
        compra.setPuntosFidelidadGenerados(puntos);

        // El inventario solo cambia cuando la compra ya está validada
        producto.descontar(cantidad);
        sumarPuntos(loginSocio, puntos);
        registrarVenta(compra);

        return "Compra registrada: " + cantidad + " x " + producto.getNombre()
                + "\nSubtotal: " + compra.getSubtotal() + " | Descuento: " + descuento
                + " | IVA: " + impuesto + "\nTotal: " + compra.getTotal() + " | Puntos generados: " + puntos;
    }

    public String venderEnCafeteria(String loginSocio, int numeroAlimento, int cantidad) {
        Socio socio = buscarSocio(loginSocio);
        if (numeroAlimento < 1 || numeroAlimento > alimentos.size()) {
            throw new OperacionRechazadaException("El alimento seleccionado no existe.");
        }
        if (cantidad <= 0) {
            throw new OperacionRechazadaException("La cantidad debe ser mayor que cero.");
        }
        AlimentoCafeteria alimento = alimentos.get(numeroAlimento - 1);
        if (!reglaBebidaCaliente.evaluar(socio, List.of(alimento))) {
            throw new OperacionRechazadaException("Venta rechazada por la regla de bebidas calientes.");
        }

        double subtotal = alimento.getPrecio() * cantidad;
        double propina = subtotal * 0.10;
        VentaCafeteria venta = new VentaCafeteria(new Date(), subtotal, 0.0, 0, 0.0, propina);
        venta.setComprador(socio);
        DetalleVentaCafeteria detalle = new DetalleVentaCafeteria(cantidad, alimento.getPrecio());
        detalle.setAlimentoCafeteria(alimento);
        venta.agregarDetalleVentaCafeteria(detalle);

        double impuesto = impuestos.calcularMontos(venta);
        venta.setImpuestoConsumo(impuesto);
        venta.calcularTotal(0.0, impuesto + propina);
        int puntos = calculadorPuntos.calcularPuntos(venta);
        venta.setPuntosFidelidadGenerados(puntos);

        sumarPuntos(loginSocio, puntos);
        registrarVenta(venta);

        return "Venta registrada: " + cantidad + " x " + alimento.getNombre()
                + "\nSubtotal: " + subtotal + " | Impuesto: " + impuesto + " | Propina: " + propina
                + "\nTotal: " + venta.getTotal() + " | Puntos generados: " + puntos;
    }

    public String generarReporte(String tipo, Date desde, Date hasta) {
        if (desde.after(hasta)) {
            throw new OperacionRechazadaException("La fecha inicial no puede ser posterior a la final.");
        }
        return generadorReportes.generarReporte(tipo, desde, hasta);
    }

    // ------------------------------------------------------------------
    // Traslado de productos entre tiendas (HU-ADM-01)
    // ------------------------------------------------------------------

    public List<String> listarTiendas() {
        List<String> lineas = new ArrayList<>();
        for (Tienda t : inventario.getTiendas()) {
            lineas.add(t.getNombre() + " (" + t.getProductos().size() + " productos)");
        }
        return lineas;
    }

    public List<String> listarProductosDeTienda(String nombreTienda) {
        List<String> lineas = new ArrayList<>();
        for (Producto p : inventario.buscarTienda(nombreTienda).getProductos()) {
            lineas.add(p.getNombre() + " | $" + p.getPrecio() + " | Existencias: " + p.getCantidadDisponible());
        }
        return lineas;
    }

    /** El producto deja de venderse en el origen y empieza a venderse en el destino. */
    public void trasladarProducto(String nombreProducto, String tiendaOrigen, String tiendaDestino) {
        inventario.trasladar(nombreProducto, tiendaOrigen, tiendaDestino);
    }

    // ------------------------------------------------------------------
    // Sugerencias de nuevos artículos y snacks (HU-ADM-03)
    // ------------------------------------------------------------------

    /**
     * Un empleado sugiere un snack o un artículo. Queda PENDIENTE hasta que el administrador lo resuelva.
     * @param alergenos solo para snacks: null si no los declara, lista vacía si declara que no tiene.
     * @return el id de la sugerencia.
     */
    public String sugerirProducto(String loginEmpleado, String tipo, String nombre, double precio,
            String categoria, List<String> alergenos) {
        return gestorSugerencias.crear(loginEmpleado, tipo, nombre, precio, categoria, alergenos).getId();
    }

    public void completarAlergenos(String loginEmpleado, String idSugerencia, List<String> alergenos) {
        gestorSugerencias.completarAlergenos(loginEmpleado, idSugerencia, alergenos);
    }

    public String tipoDeSugerencia(String idSugerencia) {
        return gestorSugerencias.pendiente(idSugerencia).getTipo();
    }

    public List<String> listarSugerenciasPendientes() {
        List<String> lineas = new ArrayList<>();
        for (SugerenciaProducto s : gestorSugerencias.pendientes()) {
            lineas.add(describirSugerencia(s));
        }
        return lineas;
    }

    public List<String> listarMisSugerencias(String loginEmpleado) {
        List<String> lineas = new ArrayList<>();
        for (SugerenciaProducto s : gestorSugerencias.de(loginEmpleado)) {
            lineas.add(describirSugerencia(s));
        }
        return lineas;
    }

    /**
     * Aprueba la sugerencia y crea el producto. Un snack solo se aprueba con sus alérgenos declarados.
     * Un artículo necesita la tienda donde se venderá y su cantidad inicial (en un snack se ignoran).
     * Si no se puede, nada cambia y la sugerencia sigue pendiente.
     */
    public void aprobarSugerencia(String idSugerencia, String nombreTienda, int cantidadInicial) {
        SugerenciaProducto s = gestorSugerencias.pendiente(idSugerencia);
        if (s.esSnack()) {
            if (!s.alergenosDeclarados()) {
                throw new OperacionRechazadaException("No se puede aprobar el snack \"" + s.getNombre()
                        + "\": no tiene alérgenos declarados. Debe completar esa información primero.");
            }
            for (AlimentoCafeteria a : alimentos) {
                if (a.getNombre().equalsIgnoreCase(s.getNombre())) {
                    throw new OperacionRechazadaException("Ya existe un alimento llamado \"" + s.getNombre() + "\" en la cafetería.");
                }
            }
            Snack snack = new Snack(s.getNombre(), s.getPrecio());
            for (Alergeno a : s.getAlergenos()) {
                snack.agregarAlergeno(a);
            }
            alimentos.add(snack);
        } else {
            Tienda tienda = inventario.buscarTienda(nombreTienda);
            if (cantidadInicial <= 0) {
                throw new OperacionRechazadaException("La cantidad inicial debe ser mayor que cero.");
            }
            if (tienda.tiene(s.getNombre())) {
                throw new OperacionRechazadaException("La tienda " + tienda.getNombre() + " ya vende \"" + s.getNombre() + "\".");
            }
            tienda.agregar(new Producto(s.getNombre(), s.getCategoria(), s.getPrecio(), cantidadInicial));
        }
        s.setEstado(SugerenciaProducto.APROBADA);
    }

    public void rechazarSugerencia(String idSugerencia) {
        gestorSugerencias.pendiente(idSugerencia).setEstado(SugerenciaProducto.RECHAZADA);
    }

    private String describirSugerencia(SugerenciaProducto s) {
        String detalle = s.esSnack() ? "alérgenos: " + s.textoAlergenos() : "categoría: " + s.getCategoria();
        return s.getId() + " | " + s.getTipo() + " | " + s.getNombre() + " | $" + s.getPrecio() + " | "
                + detalle + " | por " + s.getLoginEmpleado() + " | " + s.getEstado();
    }

    // ------------------------------------------------------------------

    private Socio buscarSocio(String login) {
        Socio socio = socios.get(login);
        if (socio == null) {
            throw new OperacionRechazadaException("Solo los socios del club pueden comprar en la tienda y la cafetería.");
        }
        return socio;
    }

    private Producto buscarProducto(int numero) {
        List<Producto> productos = inventario.todosLosProductos();
        if (numero < 1 || numero > productos.size()) {
            throw new OperacionRechazadaException("El producto seleccionado no existe.");
        }
        return productos.get(numero - 1);
    }

    private void sumarPuntos(String login, int puntos) {
        CuentaPuntos cuenta = cuentasPuntos.get(login);
        if (cuenta != null) {
            cuenta.sumarPuntos(puntos);
        }
    }

    private void registrarVenta(Venta venta) {
        generadorReportes.getVentas().add(venta);
        ventasNuevas.add(venta);
    }
}
