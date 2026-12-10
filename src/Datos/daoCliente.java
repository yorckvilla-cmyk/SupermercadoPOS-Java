package Datos;

import Logica.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la tabla cliente (CRUD y baja lógica).
 */
public class daoCliente {

    private static final String SQL_LISTAR_ACTIVOS =
            "SELECT id_cliente, ci, nombre, nit, razon_social, activo " +
            "FROM cliente WHERE activo = 1 ORDER BY nombre ASC";

    private static final String SQL_BUSCAR =
            "SELECT id_cliente, ci, nombre, nit, razon_social, activo " +
            "FROM cliente WHERE activo = 1 " +
            "AND (LOWER(ci) LIKE ? OR LOWER(nombre) LIKE ? OR LOWER(nit) LIKE ? OR LOWER(razon_social) LIKE ?) " +
            "ORDER BY nombre ASC";

    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id_cliente, ci, nombre, nit, razon_social, activo FROM cliente WHERE id_cliente = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (ci, nombre, nit, razon_social, activo) VALUES (?, ?, ?, ?, 1)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE cliente SET ci = ?, nombre = ?, nit = ?, razon_social = ? WHERE id_cliente = ?";

    private static final String SQL_BAJA_LOGICA =
            "UPDATE cliente SET activo = 0 WHERE id_cliente = ?";

    public List<Cliente> listarActivos() {
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, SQL_LISTAR_ACTIVOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cliente"), e);
        }
    }

    public List<Cliente> buscar(String filtro) {
        String patron = "%" + (filtro == null ? "" : filtro.trim().toLowerCase()) + "%";
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, SQL_BUSCAR, patron, patron, patron, patron);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cliente"), e);
        }
    }

    public Cliente buscarPorId(int idCliente) {
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, SQL_BUSCAR_POR_ID, idCliente);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapear(rs) : null;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cliente"), e);
        }
    }

    public int insertar(Cliente cliente) {
        try (Connection conn = dConexion.obtenerConexion()) {
            int id = dConsultas.ejecutarInsertConId(
                    conn,
                    SQL_INSERTAR,
                    cliente.getCi(),
                    cliente.getNombre(),
                    cliente.getNit(),
                    cliente.getRazonSocial()
            );
            cliente.setIdPersona(id);
            return id;
        } catch (SQLException e) {
            String mensaje = dConexion.traducirErrorSQL(e, "cliente");
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(mensaje, e);
            }
            throw new IllegalStateException(mensaje, e);
        }
    }

    public void actualizar(Cliente cliente) {
        try (Connection conn = dConexion.obtenerConexion()) {
            int filas = dConsultas.ejecutarActualizacion(
                    conn,
                    SQL_ACTUALIZAR,
                    cliente.getCi(),
                    cliente.getNombre(),
                    cliente.getNit(),
                    cliente.getRazonSocial(),
                    cliente.getIdPersona()
            );
            if (filas == 0) {
                throw new IllegalArgumentException("No se encontró el cliente a actualizar.");
            }
        } catch (SQLException e) {
            String mensaje = dConexion.traducirErrorSQL(e, "cliente");
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(mensaje, e);
            }
            throw new IllegalStateException(mensaje, e);
        }
    }

    public void darDeBaja(int idCliente) {
        try (Connection conn = dConexion.obtenerConexion()) {
            int filas = dConsultas.ejecutarActualizacion(conn, SQL_BAJA_LOGICA, idCliente);
            if (filas == 0) {
                throw new IllegalArgumentException("No se encontró el cliente seleccionado.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cliente"), e);
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("ci"),
                rs.getString("nombre"),
                rs.getString("nit"),
                rs.getString("razon_social"),
                rs.getInt("activo") == 1
        );
    }
}
