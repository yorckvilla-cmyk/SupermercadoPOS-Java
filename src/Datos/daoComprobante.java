package Datos;

import Logica.Cajero;
import Logica.Cliente;
import Logica.Comprobante;
import Logica.DescuentoMonto;
import Logica.DescuentoPorcentaje;
import Logica.Factura;
import Logica.IDescuento;
import Logica.IMetodoPago;
import Logica.PagoEfectivo;
import Logica.PagoQR;
import Logica.PagoTarjeta;
import Logica.Ticket;
import Logica.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la tabla comprobante (Facturas y Tickets).
 */
public class daoComprobante {

    private static final String SQL_MAX_NUMERO =
            "SELECT COALESCE(MAX(CAST(SUBSTRING(numero, 3) AS UNSIGNED)), 0) AS ultimo FROM comprobante FOR UPDATE";

    private static final String SQL_INSERTAR =
            "INSERT INTO comprobante " +
            "(id_venta, tipo, numero, fecha_emision, monto_total, nit_cliente, razon_social, codigo_control, codigo_autorizacion, leyenda_pie) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_BASE_SELECT =
            "SELECT comp.id_comprobante, comp.id_venta, comp.tipo, comp.numero, comp.fecha_emision, comp.monto_total, " +
            "       comp.nit_cliente, comp.razon_social, comp.codigo_control, comp.codigo_autorizacion, comp.leyenda_pie, " +
            "       v.id_apertura, v.fecha_hora, v.subtotal, v.tipo_descuento, v.valor_descuento, v.total_descuento, v.total_final, " +
            "       v.metodo_pago, v.monto_recibido, v.cambio, v.ultimos4_digitos, v.tipo_tarjeta, v.numero_autorizacion, " +
            "       v.codigo_transaccion, v.banco_origen, " +
            "       caj.id_cajero, caj.ci AS caj_ci, caj.nombre AS caj_nombre, caj.codigo_empleado, caj.turno, caj.activo AS caj_activo, " +
            "       cli.id_cliente, cli.ci AS cli_ci, cli.nombre AS cli_nombre, cli.nit AS cli_nit, cli.razon_social AS cli_razon, cli.activo AS cli_activo " +
            "FROM comprobante comp " +
            "INNER JOIN venta v ON v.id_venta = comp.id_venta " +
            "INNER JOIN cajero caj ON caj.id_cajero = v.id_cajero " +
            "LEFT JOIN cliente cli ON cli.id_cliente = v.id_cliente ";

    private final daoDetalleVenta detalleDao;

    public daoComprobante() {
        this.detalleDao = new daoDetalleVenta();
    }

    public String generarSiguienteNumero(Connection conn, String tipo) throws SQLException {
        String prefijo = "FACTURA".equalsIgnoreCase(tipo) ? "F-" : "T-";
        int ultimo = 0;
        try (PreparedStatement ps = dConsultas.preparar(conn, SQL_MAX_NUMERO);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                ultimo = rs.getInt("ultimo");
            }
        }
        return String.format("%s%06d", prefijo, ultimo + 1);
    }

    public int insertar(Connection conn, int idVenta, Comprobante comprobante) throws SQLException {
        String tipo;
        String nitCliente = null;
        String razonSocial = null;
        String codigoControl = null;
        String codigoAutorizacion = null;
        String leyendaPie = null;

        if (comprobante instanceof Factura factura) {
            tipo = "FACTURA";
            nitCliente = factura.getNitCliente();
            razonSocial = factura.getRazonSocial();
            codigoControl = factura.getCodigoControl();
            codigoAutorizacion = factura.getCodigoAutorizacion();
        } else if (comprobante instanceof Ticket ticket) {
            tipo = "TICKET";
            leyendaPie = ticket.getLeyendaPie();
        } else {
            throw new IllegalArgumentException("Tipo de comprobante no soportado.");
        }

        int id = dConsultas.ejecutarInsertConId(
                conn,
                SQL_INSERTAR,
                idVenta,
                tipo,
                comprobante.getNumero(),
                comprobante.getFechaEmision(),
                comprobante.getMontoTotal(),
                nitCliente,
                razonSocial,
                codigoControl,
                codigoAutorizacion,
                leyendaPie
        );
        comprobante.setIdComprobante(id);
        comprobante.setIdVenta(idVenta);
        return id;
    }

    public List<Comprobante> listarTodos(String nombreSupermercado) {
        return buscar("", "TODOS", nombreSupermercado);
    }

    public List<Comprobante> buscar(String filtro, String tipoFiltro, String nombreSupermercado) {
        String texto = filtro == null ? "" : filtro.trim().toLowerCase();
        String tipo = tipoFiltro == null ? "TODOS" : tipoFiltro.trim().toUpperCase();

        StringBuilder sql = new StringBuilder(SQL_BASE_SELECT);
        List<Object> params = new ArrayList<>();
        sql.append(" WHERE 1=1 ");

        if (!"TODOS".equals(tipo) && ("FACTURA".equals(tipo) || "TICKET".equals(tipo))) {
            sql.append(" AND comp.tipo = ? ");
            params.add(tipo);
        }
        if (!texto.isEmpty()) {
            String patron = "%" + texto + "%";
            sql.append(" AND (LOWER(comp.numero) LIKE ? ")
               .append(" OR LOWER(COALESCE(comp.nit_cliente, '')) LIKE ? ")
               .append(" OR LOWER(COALESCE(comp.razon_social, '')) LIKE ? ")
               .append(" OR LOWER(COALESCE(cli.nombre, '')) LIKE ? ")
               .append(" OR LOWER(caj.nombre) LIKE ?) ");
            params.add(patron);
            params.add(patron);
            params.add(patron);
            params.add(patron);
            params.add(patron);
        }
        sql.append(" ORDER BY comp.fecha_emision DESC, comp.id_comprobante DESC");

        List<Comprobante> lista = new ArrayList<>();
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, sql.toString(), params.toArray());
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearConVenta(conn, rs, nombreSupermercado));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "comprobante"), e);
        }
    }

    private Comprobante mapearConVenta(Connection conn, ResultSet rs, String nombreSupermercado) throws SQLException {
        int idVenta = rs.getInt("id_venta");

        Cajero cajero = new Cajero(
                rs.getInt("id_cajero"),
                rs.getString("caj_ci"),
                rs.getString("caj_nombre"),
                rs.getString("codigo_empleado"),
                rs.getString("turno"),
                rs.getInt("caj_activo") == 1
        );

        Cliente cliente = null;
        int idCliente = rs.getInt("id_cliente");
        if (!rs.wasNull()) {
            cliente = new Cliente(
                    idCliente,
                    rs.getString("cli_ci"),
                    rs.getString("cli_nombre"),
                    rs.getString("cli_nit"),
                    rs.getString("cli_razon"),
                    rs.getInt("cli_activo") == 1
            );
        }

        Venta venta = new Venta();
        venta.setIdVenta(idVenta);
        venta.setIdApertura(rs.getInt("id_apertura"));
        venta.setFechaHora(dConsultas.leerFechaHora(rs, "fecha_hora"));
        venta.setSubtotal(rs.getBigDecimal("subtotal").doubleValue());
        venta.setTotalDescuento(rs.getBigDecimal("total_descuento").doubleValue());
        venta.setTotalFinal(rs.getBigDecimal("total_final").doubleValue());
        venta.setCajero(cajero);
        venta.setCliente(cliente);
        venta.setDescuento(reconstruirDescuento(
                rs.getString("tipo_descuento"),
                rs.getBigDecimal("valor_descuento").doubleValue()
        ));
        venta.setMetodoPago(reconstruirMetodoPago(rs));
        venta.setDetalles(detalleDao.listarPorVenta(conn, idVenta));

        String tipo = rs.getString("tipo");
        Comprobante comprobante;
        if ("FACTURA".equalsIgnoreCase(tipo)) {
            comprobante = new Factura(
                    rs.getInt("id_comprobante"),
                    rs.getString("numero"),
                    dConsultas.leerFechaHora(rs, "fecha_emision"),
                    rs.getBigDecimal("monto_total").doubleValue(),
                    rs.getString("nit_cliente"),
                    rs.getString("razon_social"),
                    rs.getString("codigo_control"),
                    rs.getString("codigo_autorizacion")
            );
        } else {
            comprobante = new Ticket(
                    rs.getInt("id_comprobante"),
                    rs.getString("numero"),
                    dConsultas.leerFechaHora(rs, "fecha_emision"),
                    rs.getBigDecimal("monto_total").doubleValue(),
                    rs.getString("leyenda_pie")
            );
        }

        comprobante.setIdVenta(idVenta);
        comprobante.setNombreSupermercado(nombreSupermercado);
        comprobante.setVenta(venta);
        venta.setComprobante(comprobante);
        return comprobante;
    }

    static IDescuento reconstruirDescuento(String tipoDescuento, double valorDescuento) {
        if (tipoDescuento == null || "NINGUNO".equalsIgnoreCase(tipoDescuento) || valorDescuento <= 0.0) {
            return null;
        }
        if ("PORCENTAJE".equalsIgnoreCase(tipoDescuento)) {
            return new DescuentoPorcentaje(valorDescuento, "Descuento " + valorDescuento + "%");
        }
        if ("MONTO".equalsIgnoreCase(tipoDescuento)) {
            return new DescuentoMonto(valorDescuento, "Descuento fijo Bs " + String.format(java.util.Locale.US, "%.2f", valorDescuento));
        }
        return null;
    }

    static IMetodoPago reconstruirMetodoPago(ResultSet rs) throws SQLException {
        String metodo = rs.getString("metodo_pago");
        double totalFinal = rs.getBigDecimal("total_final").doubleValue();
        if ("EFECTIVO".equalsIgnoreCase(metodo)) {
            Double recibido = dConsultas.leerDoubleNullable(rs, "monto_recibido");
            Double cambio = dConsultas.leerDoubleNullable(rs, "cambio");
            PagoEfectivo pago = new PagoEfectivo(totalFinal, recibido != null ? recibido : totalFinal);
            if (cambio != null) {
                pago.setCambio(cambio);
            }
            return pago;
        }
        if ("TARJETA".equalsIgnoreCase(metodo)) {
            return new PagoTarjeta(
                    rs.getString("ultimos4_digitos"),
                    rs.getString("tipo_tarjeta"),
                    rs.getString("numero_autorizacion")
            );
        }
        return new PagoQR(
                rs.getString("codigo_transaccion"),
                rs.getString("banco_origen")
        );
    }
}
