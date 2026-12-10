package Datos;

import Logica.Cajero;
import Logica.Cliente;
import Logica.Comprobante;
import Logica.Factura;
import Logica.ReporteVentasCajero;
import Logica.Ticket;
import Logica.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para consultas de reportes de ventas por cajero en rango de fechas.
 */
public class daoReporte {

    private static final String SQL_VENTAS_POR_CAJERO =
            "SELECT v.id_venta, v.id_apertura, v.id_cliente, v.fecha_hora, " +
            "       v.subtotal, v.tipo_descuento, v.valor_descuento, v.total_descuento, v.total_final, " +
            "       v.metodo_pago, v.monto_recibido, v.cambio, " +
            "       v.ultimos4_digitos, v.tipo_tarjeta, v.numero_autorizacion, " +
            "       v.codigo_transaccion, v.banco_origen, " +
            "       cli.ci AS cli_ci, cli.nombre AS cli_nombre, cli.nit AS cli_nit, cli.razon_social AS cli_razon, cli.activo AS cli_activo, " +
            "       comp.id_comprobante, comp.tipo AS comp_tipo, comp.numero AS comp_numero, comp.fecha_emision, comp.monto_total, " +
            "       comp.nit_cliente, comp.razon_social AS comp_razon, comp.codigo_control, comp.codigo_autorizacion, comp.leyenda_pie " +
            "FROM venta v " +
            "LEFT JOIN cliente cli ON cli.id_cliente = v.id_cliente " +
            "LEFT JOIN comprobante comp ON comp.id_venta = v.id_venta " +
            "WHERE v.id_cajero = ? AND DATE(v.fecha_hora) BETWEEN ? AND ? " +
            "ORDER BY v.fecha_hora DESC, v.id_venta DESC";

    public ReporteVentasCajero consultarVentasPorCajero(
            Cajero cajero,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            String nombreSupermercado) {

        List<Venta> ventas = new ArrayList<>();
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(
                     conn,
                     SQL_VENTAS_POR_CAJERO,
                     cajero.getIdPersona(),
                     fechaInicio,
                     fechaFin);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Venta v = new Venta();
                v.setIdVenta(rs.getInt("id_venta"));
                v.setIdApertura(rs.getInt("id_apertura"));
                v.setFechaHora(dConsultas.leerFechaHora(rs, "fecha_hora"));
                v.setSubtotal(rs.getBigDecimal("subtotal").doubleValue());
                v.setTotalDescuento(rs.getBigDecimal("total_descuento").doubleValue());
                v.setTotalFinal(rs.getBigDecimal("total_final").doubleValue());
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

                int idComp = rs.getInt("id_comprobante");
                if (!rs.wasNull()) {
                    String tipo = rs.getString("comp_tipo");
                    Comprobante comp;
                    if ("FACTURA".equalsIgnoreCase(tipo)) {
                        comp = new Factura(
                                idComp,
                                rs.getString("comp_numero"),
                                dConsultas.leerFechaHora(rs, "fecha_emision"),
                                rs.getBigDecimal("monto_total").doubleValue(),
                                rs.getString("nit_cliente"),
                                rs.getString("comp_razon"),
                                rs.getString("codigo_control"),
                                rs.getString("codigo_autorizacion")
                        );
                    } else {
                        comp = new Ticket(
                                idComp,
                                rs.getString("comp_numero"),
                                dConsultas.leerFechaHora(rs, "fecha_emision"),
                                rs.getBigDecimal("monto_total").doubleValue(),
                                rs.getString("leyenda_pie")
                        );
                    }
                    comp.setIdVenta(v.getIdVenta());
                    comp.setNombreSupermercado(nombreSupermercado);
                    v.setComprobante(comp);
                }

                ventas.add(v);
            }

            ReporteVentasCajero reporte = new ReporteVentasCajero(
                    cajero,
                    fechaInicio,
                    fechaFin,
                    ventas,
                    nombreSupermercado
            );
            reporte.calcularTotalPorCajero();
            return reporte;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "reporte"), e);
        }
    }
}
