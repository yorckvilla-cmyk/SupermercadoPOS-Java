package Logica;

import Datos.dArchivoBinario;
import Datos.dArchivoTexto;
import Datos.daoCaja;
import Datos.daoCajero;
import Datos.daoCierreCaja;
import Datos.daoCliente;
import Datos.daoComprobante;
import Datos.daoProducto;
import Datos.daoReporte;
import Datos.daoVenta;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Fachada única de negocio del sistema SupermercadoPOS.
 * Coordina todas las reglas de dominio, validaciones, parseos, cálculos y persistencia (Datos),
 * aislando completamente a la capa Presentacion.
 */
public class SistemaPOS {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter FORMATO_FECHA_ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private String nombreSupermercado;
    private final daoProducto productoDao;
    private final daoCliente clienteDao;
    private final daoCajero cajeroDao;
    private final daoCaja cajaDao;
    private final daoVenta ventaDao;
    private final daoComprobante comprobanteDao;
    private final daoCierreCaja cierreCajaDao;
    private final daoReporte reporteDao;
    private final dArchivoBinario archivoBinario;
    private final dArchivoTexto archivoTexto;

    private final List<DetalleVenta> carritoActual;

    public record EstadoCajaInfo(
            boolean abierta,
            int numeroCaja,
            String badgeTexto,
            String estadoTexto,
            String ultimaAperturaTexto,
            String montoInicialTexto,
            String efectivoEsperadoTexto,
            double montoInicial,
            double efectivoEsperado,
            Cajero cajeroApertura,
            LocalDateTime fechaApertura,
            Caja caja) {
    }

    public record TotalesPreview(
            double subtotal,
            double totalDescuento,
            double totalFinal,
            double cambio,
            String subtotalTexto,
            String descuentoTexto,
            String totalFinalTexto,
            String cambioTexto,
            boolean efectivoSuficiente,
            String mensajeEstado) {
    }

    public SistemaPOS() {
        this("SUPERMERCADO POS BOLIVIA");
    }

    public SistemaPOS(String nombreSupermercado) {
        setNombreSupermercado(nombreSupermercado);
        this.productoDao = new daoProducto();
        this.clienteDao = new daoCliente();
        this.cajeroDao = new daoCajero();
        this.cajaDao = new daoCaja();
        this.ventaDao = new daoVenta();
        this.comprobanteDao = new daoComprobante();
        this.cierreCajaDao = new daoCierreCaja();
        this.reporteDao = new daoReporte();
        this.archivoBinario = new dArchivoBinario();
        this.archivoTexto = new dArchivoTexto();
        this.carritoActual = new ArrayList<>();
    }

    public String getNombreSupermercado() {
        return nombreSupermercado;
    }

    public void setNombreSupermercado(String nombreSupermercado) {
        if (nombreSupermercado == null || nombreSupermercado.isBlank()) {
            throw new IllegalArgumentException("El nombre del supermercado es obligatorio.");
        }
        this.nombreSupermercado = nombreSupermercado.trim();
    }

    // =========================================================================
    // FORMATO, FECHAS Y PARSEO CENTRALIZADO
    // =========================================================================

    public String formatearMoneda(double monto) {
        return String.format(Locale.US, "Bs %.2f", redondear(monto));
    }

    public String formatearFechaHora(LocalDateTime fechaHora) {
        return fechaHora != null ? fechaHora.format(FORMATO_FECHA_HORA) : "-";
    }

    public String obtenerFechaHoyIso() {
        return LocalDate.now().format(FORMATO_FECHA_ISO);
    }

    public String obtenerFechaHaceDiasIso(int dias) {
        return LocalDate.now().minusDays(Math.max(0, dias)).format(FORMATO_FECHA_ISO);
    }

    public int parsearEnteroPositivo(String texto, String nombreCampo) {
        int valor = parsearEnteroNoNegativo(texto, nombreCampo);
        if (valor <= 0) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un número entero mayor a 0.");
        }
        return valor;
    }

    public int parsearEnteroNoNegativo(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor < 0) {
                throw new IllegalArgumentException("El campo '" + nombreCampo + "' no puede ser negativo.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un número entero válido (no se permiten letras ni símbolos).");
        }
    }

    public double parsearDecimalPositivo(String texto, String nombreCampo) {
        double valor = parsearDecimalNoNegativo(texto, nombreCampo);
        if (valor <= 0.0) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un número mayor a 0.");
        }
        return valor;
    }

    public double parsearDecimalNoNegativo(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        String normalizado = texto.trim().replace(",", ".");
        try {
            double valor = Double.parseDouble(normalizado);
            if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0.0) {
                throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un monto válido mayor o igual a 0.");
            }
            return redondear(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un valor numérico válido (ejemplo: 12.50).");
        }
    }

    public LocalDate parsearFecha(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("La fecha '" + nombreCampo + "' es obligatoria (formato AAAA-MM-DD).");
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO_FECHA_ISO);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha '" + nombreCampo + "' no tiene un formato válido. Use AAAA-MM-DD (ejemplo: " + obtenerFechaHoyIso() + ").");
        }
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // =========================================================================
    // CATÁLOGO: PRODUCTOS
    // =========================================================================

    public List<Producto> listarProductos() {
        return productoDao.listarActivos();
    }

    public List<Producto> buscarProductos(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listarProductos();
        }
        return productoDao.buscar(filtro.trim());
    }

    public String validarCodigoBarras(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Ingrese o escanee el código de barras del producto.");
        }
        String limpio = codigo.trim();
        if (!limpio.matches("^[0-9]{8,13}$")) {
            throw new IllegalArgumentException(
                    "El código de barras debe contener estrictamente solo números (entre 8 y 13 dígitos, sin letras ni símbolos).");
        }
        return limpio;
    }

    public Producto buscarProductoPorCodigo(String codigo) {
        String limpio = validarCodigoBarras(codigo);
        return productoDao.buscarPorCodigo(limpio);
    }

    public Producto guardarProducto(Integer idExistente, String codigo, String nombre, String precioTexto, String stockTexto) {
        double precio = parsearDecimalPositivo(precioTexto, "Precio unitario");
        int stock = parsearEnteroNoNegativo(stockTexto, "Stock");
        int id = idExistente != null ? idExistente : 0;
        Producto producto = new Producto(id, codigo, nombre, precio, stock, true);
        if (id == 0) {
            productoDao.insertar(producto);
        } else {
            productoDao.actualizar(producto);
        }
        return producto;
    }

    public void eliminarProducto(int idProducto) {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un producto válido para eliminar.");
        }
        productoDao.darDeBaja(idProducto);
    }

    // =========================================================================
    // CATÁLOGO: CLIENTES
    // =========================================================================

    public List<Cliente> listarClientes() {
        return clienteDao.listarActivos();
    }

    public List<Cliente> buscarClientes(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listarClientes();
        }
        return clienteDao.buscar(filtro.trim());
    }

    public Cliente guardarCliente(Integer idExistente, String ci, String nombre, String nit, String razonSocial) {
        int id = idExistente != null ? idExistente : 0;
        Cliente cliente = new Cliente(id, ci, nombre, nit, razonSocial, true);
        if (id == 0) {
            clienteDao.insertar(cliente);
        } else {
            clienteDao.actualizar(cliente);
        }
        return cliente;
    }

    public void eliminarCliente(int idCliente) {
        if (idCliente <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un cliente válido para eliminar.");
        }
        clienteDao.darDeBaja(idCliente);
    }

    // =========================================================================
    // CATÁLOGO: CAJEROS
    // =========================================================================

    public List<Cajero> listarCajeros() {
        return cajeroDao.listarActivos();
    }

    public List<Cajero> buscarCajeros(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listarCajeros();
        }
        return cajeroDao.buscar(filtro.trim());
    }

    public Cajero guardarCajero(Integer idExistente, String ci, String nombre, String codigoEmpleado, String turno) {
        int id = idExistente != null ? idExistente : 0;
        Cajero cajero = new Cajero(id, ci, nombre, codigoEmpleado, turno, true);
        if (id == 0) {
            cajeroDao.insertar(cajero);
        } else {
            cajeroDao.actualizar(cajero);
        }
        return cajero;
    }

    public void eliminarCajero(int idCajero) {
        if (idCajero <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un cajero válido para eliminar.");
        }
        cajeroDao.darDeBaja(idCajero);
    }

    // =========================================================================
    // TURNOS DE CAJA, ARQUEO Y CIERRES
    // =========================================================================

    public EstadoCajaInfo obtenerEstadoCaja() {
        Caja caja = cajaDao.obtenerCajaPrincipal();

        boolean abierta = caja.isEstadoAbierta();
        double efectivoEsperado = abierta ? caja.calcularEfectivoEsperado() : 0.0;
        double montoInicial = abierta ? caja.getMontoInicial() : 0.0;

        String badgeTexto = abierta
                ? "• Caja Nº " + caja.getNumeroCaja() + " ABIERTA · Efectivo: " + formatearMoneda(efectivoEsperado)
                : "• Caja Nº " + caja.getNumeroCaja() + " CERRADA";

        String estadoTexto = abierta ? "ABIERTA (Turno activo)" : "CERRADA";

        String ultimaAperturaTexto;
        if (caja.getFechaAperturaActual() != null && caja.getCajeroApertura() != null) {
            ultimaAperturaTexto = formatearFechaHora(caja.getFechaAperturaActual())
                    + " · " + caja.getCajeroApertura().getNombre();
        } else if (caja.getFechaAperturaActual() != null) {
            ultimaAperturaTexto = formatearFechaHora(caja.getFechaAperturaActual());
        } else {
            ultimaAperturaTexto = "Sin aperturas previas";
        }

        return new EstadoCajaInfo(
                abierta,
                caja.getNumeroCaja(),
                badgeTexto,
                estadoTexto,
                ultimaAperturaTexto,
                formatearMoneda(montoInicial),
                formatearMoneda(efectivoEsperado),
                montoInicial,
                efectivoEsperado,
                caja.getCajeroApertura(),
                caja.getFechaAperturaActual(),
                caja
        );
    }

    public EstadoCajaInfo abrirCaja(Cajero cajero, String montoInicialTexto) {
        if (cajero == null) {
            throw new IllegalArgumentException("Debe seleccionar un cajero responsable para abrir la caja.");
        }
        double montoInicial = parsearDecimalNoNegativo(montoInicialTexto, "Monto inicial");
        Caja caja = cajaDao.obtenerCajaPrincipal();

        // Delegación POO directa a Cajero.abrirCaja(Caja, double)
        cajero.abrirCaja(caja, montoInicial);

        cajaDao.registrarAperturaAtomica(caja, cajero, montoInicial, caja.getFechaAperturaActual());
        archivoBinario.guardarConfiguracionCaja(
                caja.getNumeroCaja(),
                true,
                montoInicial,
                cajero.getNombre(),
                caja.getFechaAperturaActual()
        );
        return obtenerEstadoCaja();
    }

    public CierreCaja obtenerArqueoActual() {
        Caja caja = cajaDao.obtenerCajaPrincipal();
        if (!caja.isEstadoAbierta()) {
            return null;
        }
        CierreCaja arqueo = new CierreCaja(
                0,
                LocalDateTime.now(),
                caja.calcularTotalEfectivo(),
                caja.calcularTotalTarjeta(),
                caja.calcularTotalQR()
        );
        arqueo.setIdApertura(caja.getIdAperturaActual());
        arqueo.setNumeroCaja(caja.getNumeroCaja());
        arqueo.setNombreCajero(caja.getCajeroApertura() != null ? caja.getCajeroApertura().getNombre() : "Sin cajero");
        arqueo.setFechaApertura(caja.getFechaAperturaActual());
        arqueo.setMontoInicial(caja.getMontoInicial());
        arqueo.setCantidadVentas(caja.getCantidadVentasTurno());
        arqueo.setEsArqueoEnVivo(true);
        arqueo.setNombreSupermercado(this.nombreSupermercado);
        arqueo.calcularArqueo();
        return arqueo;
    }

    public String obtenerTextoArqueoActual(CierreCaja arqueo) {
        if (arqueo == null) {
            return "La Caja Nº 1 se encuentra actualmente CERRADA.\n"
                    + "Abra un turno en el módulo 'Caja y apertura' para visualizar el arqueo en vivo.";
        }
        return arqueo.generarFormatoTexto();
    }

    public CierreCaja cerrarCaja() {
        Caja caja = cajaDao.obtenerCajaPrincipal();
        if (!caja.isEstadoAbierta()) {
            throw new IllegalStateException("La Caja Nº " + caja.getNumeroCaja() + " ya se encuentra cerrada.");
        }

        Cajero responsable = caja.getCajeroApertura();
        if (responsable == null) {
            List<Cajero> activos = cajeroDao.listarActivos();
            if (activos.isEmpty()) {
                throw new IllegalStateException("No existe un cajero responsable para registrar el cierre.");
            }
            responsable = activos.get(0);
        }

        // Delegación POO directa a Cajero.cerrarCaja(Caja)
        CierreCaja cierre = responsable.cerrarCaja(caja);
        cierre.setNombreSupermercado(this.nombreSupermercado);

        cierreCajaDao.registrarCierreAtomico(caja, cierre);
        archivoBinario.guardarCierre(cierre);
        archivoBinario.guardarConfiguracionCaja(
                caja.getNumeroCaja(),
                false,
                0.0,
                responsable.getNombre(),
                cierre.getFechaCierre()
        );
        return cierre;
    }

    public List<CierreCaja> listarCierres() {
        return cierreCajaDao.listarTodos(this.nombreSupermercado);
    }

    public List<CierreCaja> filtrarCierresPorFecha(String fechaTexto) {
        LocalDate fecha = parsearFecha(fechaTexto, "Fecha de cierre");
        return cierreCajaDao.filtrarPorFecha(fecha, this.nombreSupermercado);
    }

    public IImprimible generarResumenDia(String fechaTexto) {
        LocalDate fecha = (fechaTexto == null || fechaTexto.isBlank())
                ? LocalDate.now()
                : parsearFecha(fechaTexto, "Fecha del resumen");

        List<CierreCaja> cierresDia = cierreCajaDao.filtrarPorFecha(fecha, this.nombreSupermercado);
        double sumaEfectivo = 0.0;
        double sumaTarjeta = 0.0;
        double sumaQR = 0.0;
        double sumaGeneral = 0.0;
        int sumaVentas = 0;

        for (CierreCaja c : cierresDia) {
            sumaEfectivo += c.getTotalEfectivo();
            sumaTarjeta += c.getTotalTarjeta();
            sumaQR += c.getTotalQR();
            sumaGeneral += c.getTotalGeneral();
            sumaVentas += c.getCantidadVentas();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================\n");
        sb.append("              ").append(nombreSupermercado).append("\n");
        sb.append("                 RESUMEN DIARIO DE CIERRES\n");
        sb.append("==========================================================\n");
        sb.append("FECHA CONSULTADA  : ").append(fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
        sb.append("CIERRES DEL DÍA   : ").append(cierresDia.size()).append("\n");
        sb.append("VENTAS TOTALES    : ").append(sumaVentas).append("\n");
        sb.append("----------------------------------------------------------\n");
        sb.append(String.format("%-38s %18s%n", "Total Efectivo:", formatearMoneda(sumaEfectivo)));
        sb.append(String.format("%-38s %18s%n", "Total Tarjeta:", formatearMoneda(sumaTarjeta)));
        sb.append(String.format("%-38s %18s%n", "Total QR:", formatearMoneda(sumaQR)));
        sb.append("----------------------------------------------------------\n");
        sb.append(String.format("%-38s %18s%n", "TOTAL GENERAL DEL DÍA:", formatearMoneda(sumaGeneral)));
        sb.append("==========================================================\n");

        if (cierresDia.isEmpty()) {
            sb.append("(No existen cierres registrados para la fecha seleccionada)\n");
        } else {
            sb.append("DETALLE DE CIERRES:\n");
            for (CierreCaja c : cierresDia) {
                sb.append(String.format("  • Cierre #%d | %s | Cajero: %s | Total: %s%n",
                        c.getIdCierre(),
                        formatearFechaHora(c.getFechaCierre()),
                        c.getNombreCajero(),
                        formatearMoneda(c.getTotalGeneral())));
            }
        }
        String textoFinal = sb.toString();
        return () -> textoFinal;
    }

    public String leerRespaldoCierreDat(int idCierre) {
        if (idCierre <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un cierre válido para leer su respaldo .dat.");
        }
        CierreCaja cierre = archivoBinario.leerCierre(idCierre, this.nombreSupermercado);
        Path ruta = archivoBinario.obtenerRutaCierre(idCierre);
        return "RESPALDO BINARIO VERIFICADO (.dat)\n"
                + "Archivo: " + ruta.toAbsolutePath() + "\n\n"
                + cierre.generarFormatoTexto();
    }

    public String leerConfiguracionCajaDat() {
        Path ruta = archivoBinario.obtenerRutaConfiguracionCaja();
        try {
            String[] datos = archivoBinario.leerConfiguracionCaja();
            if (datos == null) {
                return "Archivo configuracion-caja.dat aún no generado (ruta: "
                        + ruta.toAbsolutePath() + ").";
            }
            int numeroCaja = Integer.parseInt(datos[1]);
            boolean abierta = Boolean.parseBoolean(datos[2]);
            double montoInicial = Double.parseDouble(datos[3]);
            String nombreCajero = datos[4];
            LocalDateTime fecha = LocalDateTime.parse(datos[5]);
            String rutaArchivo = datos[6];

            return String.format(
                    "configuracion-caja.dat | Caja Nº %d | Estado: %s | Fondo: %s | Cajero: %s | Actualizado: %s | Ruta: %s",
                    numeroCaja,
                    abierta ? "ABIERTA" : "CERRADA",
                    formatearMoneda(montoInicial),
                    nombreCajero,
                    formatearFechaHora(fecha),
                    rutaArchivo
            );
        } catch (RuntimeException ex) {
            return "configuracion-caja.dat con formato antiguo o ilegible (se regenerará al abrir o cerrar caja) · Ruta: "
                    + ruta.toAbsolutePath();
        }
    }

    public Path obtenerRutaArchivoCierreDat(int idCierre) {
        return archivoBinario.obtenerRutaCierre(idCierre);
    }

    // =========================================================================
    // CARRITO Y FLUJO DE VENTA
    // =========================================================================

    public List<DetalleVenta> getCarritoActual() {
        return Collections.unmodifiableList(carritoActual);
    }

    public DetalleVenta validarYAgregarAlCarrito(String codigoBarras, String cantidadTexto) {
        String codigoLimpio = validarCodigoBarras(codigoBarras);
        int cantidad = parsearEnteroPositivo(cantidadTexto, "Cantidad");
        Producto producto = productoDao.buscarPorCodigo(codigoLimpio);
        if (producto == null) {
            throw new IllegalArgumentException("No se encontró ningún producto activo con el código '" + codigoLimpio + "'.");
        }
        return agregarProductoAlCarritoInterno(producto, cantidad);
    }

    public DetalleVenta validarYAgregarProductoAlCarrito(Producto producto, String cantidadTexto) {
        if (producto == null) {
            throw new IllegalArgumentException("Debe seleccionar un producto del catálogo.");
        }
        int cantidad = parsearEnteroPositivo(cantidadTexto, "Cantidad");
        Producto actualizado = productoDao.buscarPorId(producto.getIdProducto());
        if (actualizado == null || !actualizado.isActivo()) {
            throw new IllegalArgumentException("El producto seleccionado ya no se encuentra disponible.");
        }
        return agregarProductoAlCarritoInterno(actualizado, cantidad);
    }

    private DetalleVenta agregarProductoAlCarritoInterno(Producto producto, int cantidadNueva) {
        DetalleVenta existente = null;
        int cantidadEnCarrito = 0;
        for (DetalleVenta d : carritoActual) {
            if (d.getProducto() != null && d.getProducto().getIdProducto() == producto.getIdProducto()) {
                existente = d;
                cantidadEnCarrito = d.getCantidad();
                break;
            }
        }

        int cantidadAcumulada = cantidadEnCarrito + cantidadNueva;
        if (!producto.verificarStock(cantidadAcumulada)) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para '" + producto.getNombre() + "'. "
                            + "Stock disponible: " + producto.getStock()
                            + " | En carrito: " + cantidadEnCarrito
                            + " | Solicitado ahora: " + cantidadNueva
                            + " (total requerido: " + cantidadAcumulada + ").");
        }

        if (existente != null) {
            existente.setProducto(producto);
            existente.setPrecioUnitario(producto.getPrecioUnitario());
            existente.setCantidad(cantidadAcumulada);
            return existente;
        }

        DetalleVenta nuevo = new DetalleVenta(0, producto, cantidadNueva, producto.getPrecioUnitario());
        carritoActual.add(nuevo);
        return nuevo;
    }

    public void quitarDelCarrito(int indiceFila) {
        if (indiceFila < 0 || indiceFila >= carritoActual.size()) {
            throw new IllegalArgumentException("Seleccione un ítem válido del carrito para quitar.");
        }
        carritoActual.remove(indiceFila);
    }

    public void vaciarCarrito() {
        carritoActual.clear();
    }

    public TotalesPreview calcularTotalesPreview(
            String tipoDescuento,
            String valorDescuentoTexto,
            String metodoPago,
            String montoRecibidoTexto) {

        Venta temporal = new Venta();
        String estado = "";

        if (tipoDescuento != null && !"NINGUNO".equalsIgnoreCase(tipoDescuento) && !"Sin descuento".equalsIgnoreCase(tipoDescuento)) {
            if (valorDescuentoTexto != null && !valorDescuentoTexto.isBlank()) {
                try {
                    IDescuento desc = construirDescuento(tipoDescuento, valorDescuentoTexto);
                    temporal.setDescuento(desc);
                } catch (IllegalArgumentException ex) {
                    estado = ex.getMessage();
                }
            }
        }

        for (DetalleVenta d : carritoActual) {
            temporal.agregarDetalle(d);
        }
        double totalFinal = temporal.calcularTotal();
        double subtotal = temporal.getSubtotal();
        double totalDescuento = temporal.getTotalDescuento();

        double cambio = 0.0;
        String cambioTexto = formatearMoneda(0.0);
        boolean efectivoSuficiente = true;

        if ("EFECTIVO".equalsIgnoreCase(metodoPago)) {
            if (montoRecibidoTexto == null || montoRecibidoTexto.isBlank()) {
                cambioTexto = "Bs 0.00";
                efectivoSuficiente = totalFinal == 0.0;
            } else {
                try {
                    double recibido = parsearDecimalNoNegativo(montoRecibidoTexto, "Monto recibido");
                    PagoEfectivo pagoPreview = new PagoEfectivo(totalFinal, recibido);
                    if (pagoPreview.procesarPago()) {
                        cambio = pagoPreview.getCambio();
                        cambioTexto = formatearMoneda(cambio);
                        efectivoSuficiente = true;
                    } else {
                        cambio = 0.0;
                        cambioTexto = "Falta " + formatearMoneda(pagoPreview.calcularFaltante());
                        efectivoSuficiente = false;
                    }
                } catch (IllegalArgumentException ex) {
                    cambioTexto = "Monto inválido";
                    efectivoSuficiente = false;
                    if (estado.isEmpty()) {
                        estado = ex.getMessage();
                    }
                }
            }
        }

        return new TotalesPreview(
                subtotal,
                totalDescuento,
                totalFinal,
                cambio,
                formatearMoneda(subtotal),
                formatearMoneda(totalDescuento),
                formatearMoneda(totalFinal),
                cambioTexto,
                efectivoSuficiente,
                estado
        );
    }

    public Comprobante registrarVenta(
            Cajero cajero,
            Cliente cliente,
            String tipoComprobante,
            String tipoDescuento,
            String valorDescuentoTexto,
            String metodoPago,
            String montoRecibidoTexto,
            String ultimos4,
            String tipoTarjeta,
            String numeroAutorizacion,
            String codigoTransaccion,
            String bancoOrigen) {

        Caja caja = cajaDao.obtenerCajaPrincipal();
        if (!caja.isEstadoAbierta() || caja.getIdAperturaActual() <= 0) {
            throw new IllegalStateException("La Caja Nº " + caja.getNumeroCaja() + " está CERRADA. Debe abrir un turno antes de cobrar ventas.");
        }
        if (cajero == null) {
            throw new IllegalArgumentException("Debe seleccionar un cajero para registrar la venta.");
        }
        if (carritoActual.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío. Agregue al menos un producto antes de cobrar.");
        }

        String tipoCompNormalizado = normalizarTipoComprobante(tipoComprobante);
        if ("FACTURA".equals(tipoCompNormalizado) && cliente == null) {
            throw new IllegalArgumentException("Para emitir una FACTURA es obligatorio seleccionar un cliente con NIT y Razón Social.");
        }

        // Verificar stock actualizado en BD antes de ejecutar la venta
        for (DetalleVenta detalle : carritoActual) {
            Producto fresco = productoDao.buscarPorId(detalle.getProducto().getIdProducto());
            if (fresco == null || !fresco.isActivo()) {
                throw new IllegalArgumentException("El producto '" + detalle.getNombreProducto() + "' ya no está activo.");
            }
            if (!fresco.verificarStock(detalle.getCantidad())) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para '" + fresco.getNombre() + "'. Disponible: "
                                + fresco.getStock() + ", en carrito: " + detalle.getCantidad() + ".");
            }
        }

        Venta venta = new Venta();
        venta.setFechaHora(LocalDateTime.now());
        venta.setCajero(cajero);
        venta.setCliente(cliente);

        IDescuento descuentoObj = construirDescuento(tipoDescuento, valorDescuentoTexto);
        venta.setDescuento(descuentoObj);

        for (DetalleVenta d : carritoActual) {
            venta.agregarDetalle(new DetalleVenta(0, d.getProducto(), d.getCantidad(), d.getPrecioUnitario()));
        }
        venta.calcularTotal();

        if (descuentoObj instanceof DescuentoMonto dm && dm.getMontoFijo() > venta.getSubtotal()) {
            throw new IllegalArgumentException(
                    "El monto fijo de descuento (" + formatearMoneda(dm.getMontoFijo())
                            + ") no puede superar el subtotal de la venta (" + formatearMoneda(venta.getSubtotal()) + ").");
        }

        IMetodoPago pagoObj = construirMetodoPago(
                metodoPago,
                venta.getTotalFinal(),
                montoRecibidoTexto,
                ultimos4,
                tipoTarjeta,
                numeroAutorizacion,
                codigoTransaccion,
                bancoOrigen
        );
        venta.setMetodoPago(pagoObj);

        if (!venta.procesarPago()) {
            if (pagoObj instanceof PagoEfectivo pe) {
                throw new IllegalArgumentException(
                        "Efectivo insuficiente: monto recibido " + formatearMoneda(pe.getMontoRecibido())
                                + " es menor al total a pagar " + formatearMoneda(pe.getTotalAPagar()) + ".");
            }
            throw new IllegalArgumentException("No se pudo validar el pago seleccionado. Verifique los datos ingresados.");
        }

        ventaDao.registrarVentaAtomica(venta, caja.getIdAperturaActual(), tipoCompNormalizado, this.nombreSupermercado);
        caja.agregarVenta(venta);
        carritoActual.clear();
        return venta.getComprobante();
    }

    private String normalizarTipoComprobante(String tipoComprobante) {
        if (tipoComprobante == null || tipoComprobante.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de comprobante (Ticket o Factura).");
        }
        String t = tipoComprobante.trim().toUpperCase();
        if (t.contains("FACTURA")) {
            return "FACTURA";
        }
        if (t.contains("TICKET")) {
            return "TICKET";
        }
        throw new IllegalArgumentException("Tipo de comprobante no reconocido: " + tipoComprobante);
    }

    private IDescuento construirDescuento(String tipoDescuento, String valorDescuentoTexto) {
        if (tipoDescuento == null || tipoDescuento.isBlank()) {
            return null;
        }
        String t = tipoDescuento.trim().toUpperCase();
        if (t.contains("SIN") || t.equals("NINGUNO")) {
            return null;
        }
        if (t.contains("PORCENTAJE") || t.contains("%")) {
            double porcentaje = parsearDecimalPositivo(valorDescuentoTexto, "Porcentaje de descuento");
            return new DescuentoPorcentaje(porcentaje);
        }
        if (t.contains("MONTO") || t.contains("FIJO")) {
            double monto = parsearDecimalPositivo(valorDescuentoTexto, "Monto fijo de descuento");
            return new DescuentoMonto(monto);
        }
        throw new IllegalArgumentException("Tipo de descuento no válido: " + tipoDescuento);
    }

    private IMetodoPago construirMetodoPago(
            String metodoPago,
            double totalAPagar,
            String montoRecibidoTexto,
            String ultimos4,
            String tipoTarjeta,
            String numeroAutorizacion,
            String codigoTransaccion,
            String bancoOrigen) {

        if (metodoPago == null || metodoPago.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un método de pago.");
        }
        String m = metodoPago.trim().toUpperCase();
        if (m.equals("EFECTIVO")) {
            double recibido = parsearDecimalNoNegativo(montoRecibidoTexto, "Monto recibido");
            return new PagoEfectivo(totalAPagar, recibido);
        }
        if (m.equals("TARJETA")) {
            return new PagoTarjeta(ultimos4, tipoTarjeta, numeroAutorizacion);
        }
        if (m.equals("QR")) {
            return new PagoQR(codigoTransaccion, bancoOrigen);
        }
        throw new IllegalArgumentException("Método de pago no soportado: " + metodoPago);
    }

    // =========================================================================
    // COMPROBANTES, REPORTES Y EXPORTACIÓN .TXT
    // =========================================================================

    public List<Comprobante> listarComprobantes() {
        return comprobanteDao.listarTodos(this.nombreSupermercado);
    }

    public List<Comprobante> buscarComprobantes(String filtro, String tipoFiltro) {
        return comprobanteDao.buscar(filtro, tipoFiltro, this.nombreSupermercado);
    }

    public String obtenerTextoImprimible(IImprimible imprimible) {
        if (imprimible == null) {
            return "";
        }
        return imprimible.generarFormatoTexto();
    }

    public ReporteVentasCajero generarReporteCajero(Cajero cajero, String fechaDesdeTexto, String fechaHastaTexto) {
        if (cajero == null) {
            throw new IllegalArgumentException("Debe seleccionar un cajero para generar el reporte.");
        }
        LocalDate desde = parsearFecha(fechaDesdeTexto, "Desde");
        LocalDate hasta = parsearFecha(fechaHastaTexto, "Hasta");
        if (hasta.isBefore(desde)) {
            throw new IllegalArgumentException("La fecha 'Hasta' no puede ser anterior a la fecha 'Desde'.");
        }
        return reporteDao.consultarVentasPorCajero(cajero, desde, hasta, this.nombreSupermercado);
    }

    public Path exportarImprimibleTxt(IImprimible imprimible, Path destino) {
        if (imprimible == null) {
            throw new IllegalArgumentException("No existe contenido seleccionado para exportar a .txt.");
        }
        if (destino == null) {
            throw new IllegalArgumentException("Debe elegir una ubicación válida para el archivo .txt.");
        }
        return archivoTexto.exportar(imprimible, destino);
    }
}
