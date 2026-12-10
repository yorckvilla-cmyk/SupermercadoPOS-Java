package Datos;

import Logica.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la tabla producto (CRUD, búsqueda por código y descuento de stock transaccional).
 */
public class daoProducto {

    private static final String SQL_LISTAR_ACTIVOS =
            "SELECT id_producto, codigo, nombre, precio_unitario, stock, activo " +
            "FROM producto WHERE activo = 1 ORDER BY nombre ASC";

    private static final String SQL_BUSCAR =
            "SELECT id_producto, codigo, nombre, precio_unitario, stock, activo " +
            "FROM producto WHERE activo = 1 AND (LOWER(codigo) LIKE ? OR LOWER(nombre) LIKE ?) " +
            "ORDER BY nombre ASC";

    private static final String SQL_BUSCAR_POR_CODIGO =
            "SELECT id_producto, codigo, nombre, precio_unitario, stock, activo " +
            "FROM producto WHERE activo = 1 AND codigo = ?";

    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id_producto, codigo, nombre, precio_unitario, stock, activo " +
            "FROM producto WHERE id_producto = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO producto (codigo, nombre, precio_unitario, stock, activo) VALUES (?, ?, ?, ?, 1)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE producto SET codigo = ?, nombre = ?, precio_unitario = ?, stock = ? WHERE id_producto = ?";

    private static final String SQL_BAJA_LOGICA =
            "UPDATE producto SET activo = 0 WHERE id_producto = ?";

    private static final String SQL_DESCONTAR_STOCK =
            "UPDATE producto SET stock = stock - ? WHERE id_producto = ? AND activo = 1 AND stock >= ?";

    public List<Producto> listarActivos() {
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, SQL_LISTAR_ACTIVOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "producto"), e);
        }
    }

    public List<Producto> buscar(String filtro) {
        String patron = "%" + (filtro == null ? "" : filtro.trim().toLowerCase()) + "%";
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, SQL_BUSCAR, patron, patron);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "producto"), e);
        }
    }

    public Producto buscarPorCodigo(String codigo) {
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, SQL_BUSCAR_POR_CODIGO, codigo);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapear(rs) : null;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "producto"), e);
        }
    }

    public Producto buscarPorId(int idProducto) {
        try (Connection conn = dConexion.obtenerConexion()) {
            return buscarPorId(conn, idProducto);
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "producto"), e);
        }
    }

    public Producto buscarPorId(Connection conn, int idProducto) throws SQLException {
        try (PreparedStatement ps = dConsultas.preparar(conn, SQL_BUSCAR_POR_ID, idProducto);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapear(rs) : null;
        }
    }

    public int insertar(Producto producto) {
        try (Connection conn = dConexion.obtenerConexion()) {
            int id = dConsultas.ejecutarInsertConId(
                    conn,
                    SQL_INSERTAR,
                    producto.getCodigo(),
                    producto.getNombre(),
                    producto.getPrecioUnitario(),
                    producto.getStock()
            );
            producto.setIdProducto(id);
            return id;
        } catch (SQLException e) {
            String mensaje = dConexion.traducirErrorSQL(e, "producto");
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(mensaje, e);
            }
            throw new IllegalStateException(mensaje, e);
        }
    }

    public void actualizar(Producto producto) {
        try (Connection conn = dConexion.obtenerConexion()) {
            int filas = dConsultas.ejecutarActualizacion(
                    conn,
                    SQL_ACTUALIZAR,
                    producto.getCodigo(),
                    producto.getNombre(),
                    producto.getPrecioUnitario(),
                    producto.getStock(),
                    producto.getIdProducto()
            );
            if (filas == 0) {
                throw new IllegalArgumentException("No se encontró el producto a actualizar.");
            }
        } catch (SQLException e) {
            String mensaje = dConexion.traducirErrorSQL(e, "producto");
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(mensaje, e);
            }
            throw new IllegalStateException(mensaje, e);
        }
    }

    public void darDeBaja(int idProducto) {
        try (Connection conn = dConexion.obtenerConexion()) {
            int filas = dConsultas.ejecutarActualizacion(conn, SQL_BAJA_LOGICA, idProducto);
            if (filas == 0) {
                throw new IllegalArgumentException("No se encontró el producto seleccionado.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "producto"), e);
        }
    }

    public void descontarStock(Connection conn, int idProducto, int cantidad) throws SQLException {
        int filas = dConsultas.ejecutarActualizacion(conn, SQL_DESCONTAR_STOCK, cantidad, idProducto, cantidad);
        if (filas != 1) {
            Producto actual = buscarPorId(conn, idProducto);
            String nombre = actual != null ? actual.getNombre() : ("ID " + idProducto);
            int disponible = actual != null ? actual.getStock() : 0;
            throw new IllegalArgumentException(
                    "Stock insuficiente para '" + nombre + "'. Disponible: " + disponible + ", solicitado: " + cantidad + ".");
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id_producto"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getBigDecimal("precio_unitario").doubleValue(),
                rs.getInt("stock"),
                rs.getInt("activo") == 1
        );
    }
}
