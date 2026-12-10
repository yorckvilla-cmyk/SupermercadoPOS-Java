package Datos;

import Logica.Cajero;
import Logica.Cliente;
import Logica.Comprobante;
import Logica.DescuentoMonto;
import Logica.DescuentoPorcentaje;
import Logica.DetalleVenta;
import Logica.IDescuento;
import Logica.IMetodoPago;
import Logica.PagoEfectivo;
import Logica.PagoQR;
import Logica.PagoTarjeta;
import Logica.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la tabla venta.
 * Ejecuta transacciones atómicas completas: inserta venta, descuenta stock,
 * inserta detalles congelados y emite/inserta el comprobante con rollback total ante error.
 */
public class daoVenta {

    private static final String SQL_VERIFICAR_APERTURA_ACTIVA =
            "SELECT a.id_apertura " +
            "FROM apertura_caja a " +
            "INNER JOIN caja c ON c.id_caja = a.id_caja " +
            "LEFT JOIN cierre_caja cc ON cc.id_apertura = a.id_apertura " +
            "WHERE a.id_apertura = ? AND c.estado_abierta = 1 AND cc.id_cierre IS NULL";

    private static final String SQL_INSERTAR_VENTA =
            "INSERT INTO venta (" +
            "  id_apertura, id_cliente, id_cajero, fecha_hora, " +
            "  subtotal, tipo_descuento, valor_descuento, total_descuento, total_final, " +
            "  metodo_pago, monto_recibido, cambio, " +
            "  ultimos4_digitos, tipo_tarjeta, numero_autorizacion, " +
            "  codigo_transaccion, banco_origen" +
            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_LISTAR_POR_APERTURA =
            "SELECT v.id_venta, v.id_apertura, v.id_cliente, v.id_cajero, v.fecha_hora, " +
            "       v.subtotal, v.tipo_descuento, v.valor_descuento, v.total_descuento, v.total_final, " +
            "       v.metodo_pago, v.monto_recibido, v.cambio, " +
            "       v.ultimos4_digitos, v.tipo_tarjeta, v.numero_autorizacion, " +
            "       v.codigo_transaccion, v.banco_origen, " +
            "       caj.ci AS caj_ci, caj.nombre AS caj_nombre, caj.codigo_empleado, caj.turno, caj.activo AS caj_activo, " +
            "       cli.ci AS cli_ci, cli.nombre AS cli_nombre, cli.nit AS cli_nit, cli.razon_social AS cli_razon, cli.activo AS cli_activo " +
            "FROM venta v " +
            "INNER JOIN cajero caj ON caj.id_cajero = v.id_cajero " +
            "LEFT JOIN cliente cli ON cli.id_cliente = v.id_cliente " +
            "WHERE v.id_apertura = ? " +
            "ORDER BY v.fecha_hora ASC, v.id_venta ASC";

    private final daoProducto productoDao;
    private final daoDetalleVenta detalleDao;
    private final daoComprobante comprobanteDao;

    public daoVenta() {
        this.productoDao = new daoProducto();
        this.detalleDao = new daoDetalleVenta();
        this.comprobanteDao = new daoComprobante();
    }

    public Venta registrarVentaAtomica(Venta venta, int idApertura, String tipoComprobante, String nombreSupermercado) {
        Connection conn = null;
        try {
            conn = dConexion.obtenerConexion();
            dConexion.iniciarTransaccion(conn);

            try (PreparedStatement ps = dConsultas.preparar(conn, SQL_VERIFICAR_APERTURA_ACTIVA, idApertura);
                 ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("La caja no se encuentra abierta o la apertura ya fue cerrada.");
                }
            }

            String tipoDescuento = "NINGUNO";
            double valorDescuento = 0.0;
            IDescuento desc = venta.getDescuento();
            if (desc instanceof DescuentoPorcentaje dp) {
                tipoDescuento = "PORCENTAJE";
                valorDescuento = dp.getPorcentaje();
            } else if (desc instanceof DescuentoMonto dm) {
                tipoDescuento = "MONTO";
                valorDescuento = dm.getMontoFijo();
            }

            IMetodoPago pago = venta.getMetodoPago();
            String metodoPago = pago.obtenerTipo();
            Double montoRecibido = null;
            Double cambio = null;
            String ultimos4 = null;
            String tipoTarjeta = null;
            String numAutorizacion = null;
            String codTransaccion = null;
            String bancoOrigen = null;

            if (pago instanceof PagoEfectivo pe) {
                montoRecibido = pe.getMontoRecibido();
                cambio = pe.getCambio();
            } else if (pago instanceof PagoTarjeta pt) {
                ultimos4 = pt.getUltimos4Digitos();
                tipoTarjeta = pt.getTipoTarjeta();
                numAutorizacion = pt.getNumeroAutorizacion();
            } else if (pago instanceof PagoQR pq) {
                codTransaccion = pq.getCodigoTransaccion();
                bancoOrigen = pq.getBancoOrigen();
            }

            Integer idCliente = venta.getCliente() != null ? venta.getCliente().getIdPersona() : null;

            int idVenta = dConsultas.ejecutarInsertConId(
                    conn,
                    SQL_INSERTAR_VENTA,
                    idApertura,
                    idCliente,
                    venta.getCajero().getIdPersona(),
                    venta.getFechaHora(),
                    venta.getSubtotal(),
                    tipoDescuento,
                    valorDescuento,
                    venta.getTotalDescuento(),
                    venta.getTotalFinal(),
                    metodoPago,
                    montoRecibido,
                    cambio,
                    ultimos4,
                    tipoTarjeta,
                    numAutorizacion,
                    codTransaccion,
                    bancoOrigen
            );
            venta.setIdVenta(idVenta);
            venta.setIdApertura(idApertura);

            for (DetalleVenta detalle : venta.getDetalles()) {
                productoDao.descontarStock(conn, detalle.getProducto().getIdProducto(), detalle.getCantidad());
                detalleDao.insertar(conn, idVenta, detalle);
            }

            String numeroComprobante = comprobanteDao.generarSiguienteNumero(conn, tipoComprobante);
            Comprobante comprobante = venta.emitirComprobante(tipoComprobante, numeroComprobante, nombreSupermercado);
            comprobanteDao.insertar(conn, idVenta, comprobante);

            dConexion.confirmarTransaccion(conn);
            return venta;
        } catch (RuntimeException e) {
            dConexion.revertirTransaccion(conn);
            throw e;
        } catch (SQLException e) {
            dConexion.revertirTransaccion(conn);
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "venta"), e);
        } finally {
            dConexion.cerrarSilenciosamente(conn);
        }
    }

    public List<Venta> listarPorApertura(int idApertura) {
        try (Connection conn = dConexion.obtenerConexion()) {
            return listarPorApertura(conn, idApertura);
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "venta"), e);
        }
    }

    public List<Venta> listarPorApertura(Connection conn, int idApertura) throws SQLException {
        List<Venta> lista = new ArrayList<>();
        try (PreparedStatement ps = dConsultas.preparar(conn, SQL_LISTAR_POR_APERTURA, idApertura);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Venta v = new Venta();
                int idVenta = rs.getInt("id_venta");
                v.setIdVenta(idVenta);
                v.setIdApertura(idApertura);
                v.setFechaHora(dConsultas.leerFechaHora(rs, "fecha_hora"));
                v.setSubtotal(rs.getBigDecimal("subtotal").doubleValue());
                v.setTotalDescuento(rs.getBigDecimal("total_descuento").doubleValue());
                v.setTotalFinal(rs.getBigDecimal("total_final").doubleValue());

                Cajero cajero = new Cajero(
                        rs.getInt("id_cajero"),
                        rs.getString("caj_ci"),
                        rs.getString("caj_nombre"),
                        rs.getString("codigo_empleado"),
                        rs.getString("turno"),
                        rs.getInt("caj_activo") == 1
                );
                v.setCajero(cajero);

                int idCliente = rs.getInt("id_cliente");
                if (!rs.wasNull()) {
                    v.setCliente(new Cliente(
                            idCliente,
                            rs.getString("cli_ci"),
                            rs.getString("cli_nombre"),
                            rs.getString("cli_nit"),
                            rs.getString("cli_razon"),
                            rs.getInt("cli_activo") == 1
                    ));
                }

                v.setDescuento(daoComprobante.reconstruirDescuento(
                        rs.getString("tipo_descuento"),
                        rs.getBigDecimal("valor_descuento").doubleValue()
                ));
                v.setMetodoPago(daoComprobante.reconstruirMetodoPago(rs));
                v.setDetalles(detalleDao.listarPorVenta(conn, idVenta));
                lista.add(v);
            }
        }
        return lista;
    }
}
