package Datos;

import Logica.Cajero;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la tabla cajero (CRUD y baja lógica).
 */
public class daoCajero {

    private static final String SQL_LISTAR_ACTIVOS =
            "SELECT id_cajero, ci, nombre, codigo_empleado, turno, activo " +
            "FROM cajero WHERE activo = 1 ORDER BY nombre ASC";

    private static final String SQL_BUSCAR =
            "SELECT id_cajero, ci, nombre, codigo_empleado, turno, activo " +
            "FROM cajero WHERE activo = 1 " +
            "AND (LOWER(ci) LIKE ? OR LOWER(nombre) LIKE ? OR LOWER(codigo_empleado) LIKE ? OR LOWER(turno) LIKE ?) " +
            "ORDER BY nombre ASC";

    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id_cajero, ci, nombre, codigo_empleado, turno, activo FROM cajero WHERE id_cajero = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO cajero (ci, nombre, codigo_empleado, turno, activo) VALUES (?, ?, ?, ?, 1)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE cajero SET ci = ?, nombre = ?, codigo_empleado = ?, turno = ? WHERE id_cajero = ?";

    private static final String SQL_BAJA_LOGICA =
            "UPDATE cajero SET activo = 0 WHERE id_cajero = ?";

    public List<Cajero> listarActivos() {
        List<Cajero> lista = new ArrayList<>();
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, SQL_LISTAR_ACTIVOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cajero"), e);
        }
    }

    public List<Cajero> buscar(String filtro) {
        String patron = "%" + (filtro == null ? "" : filtro.trim().toLowerCase()) + "%";
        List<Cajero> lista = new ArrayList<>();
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, SQL_BUSCAR, patron, patron, patron, patron);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cajero"), e);
        }
    }

    public Cajero buscarPorId(int idCajero) {
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, SQL_BUSCAR_POR_ID, idCajero);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapear(rs) : null;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cajero"), e);
        }
    }

    public int insertar(Cajero cajero) {
        try (Connection conn = dConexion.obtenerConexion()) {
            int id = dConsultas.ejecutarInsertConId(
                    conn,
                    SQL_INSERTAR,
                    cajero.getCi(),
                    cajero.getNombre(),
                    cajero.getCodigoEmpleado(),
                    cajero.getTurno()
            );
            cajero.setIdPersona(id);
            return id;
        } catch (SQLException e) {
            String mensaje = dConexion.traducirErrorSQL(e, "cajero");
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(mensaje, e);
            }
            throw new IllegalStateException(mensaje, e);
        }
    }

    public void actualizar(Cajero cajero) {
        try (Connection conn = dConexion.obtenerConexion()) {
            int filas = dConsultas.ejecutarActualizacion(
                    conn,
                    SQL_ACTUALIZAR,
                    cajero.getCi(),
                    cajero.getNombre(),
                    cajero.getCodigoEmpleado(),
                    cajero.getTurno(),
                    cajero.getIdPersona()
            );
            if (filas == 0) {
                throw new IllegalArgumentException("No se encontró el cajero a actualizar.");
            }
        } catch (SQLException e) {
            String mensaje = dConexion.traducirErrorSQL(e, "cajero");
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(mensaje, e);
            }
            throw new IllegalStateException(mensaje, e);
        }
    }

    public void darDeBaja(int idCajero) {
        try (Connection conn = dConexion.obtenerConexion()) {
            int filas = dConsultas.ejecutarActualizacion(conn, SQL_BAJA_LOGICA, idCajero);
            if (filas == 0) {
                throw new IllegalArgumentException("No se encontró el cajero seleccionado.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cajero"), e);
        }
    }

    private Cajero mapear(ResultSet rs) throws SQLException {
        return new Cajero(
                rs.getInt("id_cajero"),
                rs.getString("ci"),
                rs.getString("nombre"),
                rs.getString("codigo_empleado"),
                rs.getString("turno"),
                rs.getInt("activo") == 1
        );
    }
}
