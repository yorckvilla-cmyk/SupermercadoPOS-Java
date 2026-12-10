package Datos;

import Logica.DetalleVenta;
import Logica.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la tabla detalle_venta (congela snapshot histórico del producto y precio).
 */
public class daoDetalleVenta {

    private static final String SQL_INSERTAR =
            "INSERT INTO detalle_venta " +
            "(id_venta, id_producto, codigo_producto, nombre_producto, cantidad, precio_unitario, subtotal_linea) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_LISTAR_POR_VENTA =
            "SELECT dv.id_detalle, dv.id_venta, dv.id_producto, dv.codigo_producto, dv.nombre_producto, " +
            "       dv.cantidad, dv.precio_unitario, dv.subtotal_linea, " +
            "       p.stock AS stock_actual, p.activo AS producto_activo " +
            "FROM detalle_venta dv " +
            "LEFT JOIN producto p ON p.id_producto = dv.id_producto " +
            "WHERE dv.id_venta = ? ORDER BY dv.id_detalle ASC";

    public int insertar(Connection conn, int idVenta, DetalleVenta detalle) throws SQLException {
        int id = dConsultas.ejecutarInsertConId(
                conn,
                SQL_INSERTAR,
                idVenta,
                detalle.getProducto().getIdProducto(),
                detalle.getCodigoProducto(),
                detalle.getNombreProducto(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotalLinea()
        );
        detalle.setIdDetalle(id);
        return id;
    }

    public List<DetalleVenta> listarPorVenta(int idVenta) {
        try (Connection conn = dConexion.obtenerConexion()) {
            return listarPorVenta(conn, idVenta);
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "detalle_venta"), e);
        }
    }

    public List<DetalleVenta> listarPorVenta(Connection conn, int idVenta) throws SQLException {
        List<DetalleVenta> lista = new ArrayList<>();
        try (PreparedStatement ps = dConsultas.preparar(conn, SQL_LISTAR_POR_VENTA, idVenta);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigoSnapshot = rs.getString("codigo_producto");
                String nombreSnapshot = rs.getString("nombre_producto");
                double precioSnapshot = rs.getBigDecimal("precio_unitario").doubleValue();
                int stockActual = rs.getInt("stock_actual");
                boolean activo = rs.getInt("producto_activo") == 1;

                Producto prod = new Producto(
                        rs.getInt("id_producto"),
                        codigoSnapshot,
                        nombreSnapshot,
                        precioSnapshot,
                        Math.max(0, stockActual),
                        activo
                );

                DetalleVenta detalle = new DetalleVenta(
                        rs.getInt("id_detalle"),
                        prod,
                        codigoSnapshot,
                        nombreSnapshot,
                        rs.getInt("cantidad"),
                        precioSnapshot,
                        rs.getBigDecimal("subtotal_linea").doubleValue()
                );
                lista.add(detalle);
            }
        }
        return lista;
    }
}
