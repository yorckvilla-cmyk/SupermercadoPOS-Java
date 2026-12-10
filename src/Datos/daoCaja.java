package Datos;

import Logica.Caja;
import Logica.Cajero;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * DAO para las tablas caja y apertura_caja.
 */
public class daoCaja {

    private static final String SQL_OBTENER_CAJA_PRINCIPAL =
            "SELECT id_caja, numero_caja, monto_inicial, estado_abierta " +
            "FROM caja ORDER BY numero_caja ASC LIMIT 1";

    private static final String SQL_ULTIMA_APERTURA_ABIERTA =
            "SELECT a.id_apertura, a.fecha_apertura, a.monto_inicial, " +
            "       c.id_cajero, c.ci, c.nombre, c.codigo_empleado, c.turno, c.activo " +
            "FROM apertura_caja a " +
            "INNER JOIN cajero c ON c.id_cajero = a.id_cajero " +
            "LEFT JOIN cierre_caja cc ON cc.id_apertura = a.id_apertura " +
            "WHERE a.id_caja = ? AND cc.id_cierre IS NULL " +
            "ORDER BY a.fecha_apertura DESC, a.id_apertura DESC LIMIT 1";

    private static final String SQL_ULTIMA_APERTURA_CUALQUIERA =
            "SELECT a.id_apertura, a.fecha_apertura, a.monto_inicial, " +
            "       c.id_cajero, c.ci, c.nombre, c.codigo_empleado, c.turno, c.activo " +
            "FROM apertura_caja a " +
            "INNER JOIN cajero c ON c.id_cajero = a.id_cajero " +
            "WHERE a.id_caja = ? " +
            "ORDER BY a.fecha_apertura DESC, a.id_apertura DESC LIMIT 1";

    private static final String SQL_BLOQUEAR_CAJA =
            "SELECT id_caja, estado_abierta FROM caja WHERE id_caja = ? FOR UPDATE";

    private static final String SQL_ABRIR_CAJA =
            "UPDATE caja SET monto_inicial = ?, estado_abierta = 1 WHERE id_caja = ?";

    private static final String SQL_INSERTAR_APERTURA =
            "INSERT INTO apertura_caja (id_caja, id_cajero, fecha_apertura, monto_inicial) VALUES (?, ?, ?, ?)";

    private static final String SQL_CERRAR_CAJA =
            "UPDATE caja SET estado_abierta = 0 WHERE id_caja = ?";

    private final daoVenta ventaDao;

    public daoCaja() {
        this.ventaDao = new daoVenta();
    }

    public Caja obtenerCajaPrincipal() {
        try (Connection conn = dConexion.obtenerConexion()) {
            Caja caja = null;
            try (PreparedStatement ps = dConsultas.preparar(conn, SQL_OBTENER_CAJA_PRINCIPAL);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    caja = new Caja(
                            rs.getInt("id_caja"),
                            rs.getInt("numero_caja"),
                            rs.getBigDecimal("monto_inicial").doubleValue(),
                            rs.getInt("estado_abierta") == 1
                    );
                }
            }
            if (caja == null) {
                throw new IllegalStateException("No existe ninguna caja configurada en la base de datos.");
            }

            if (caja.isEstadoAbierta()) {
                try (PreparedStatement ps = dConsultas.preparar(conn, SQL_ULTIMA_APERTURA_ABIERTA, caja.getIdCaja());
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        caja.setIdAperturaActual(rs.getInt("id_apertura"));
                        caja.setFechaAperturaActual(dConsultas.leerFechaHora(rs, "fecha_apertura"));
                        caja.setMontoInicial(rs.getBigDecimal("monto_inicial").doubleValue());
                        caja.setCajeroApertura(mapearCajero(rs));
                    }
                }
                if (caja.getIdAperturaActual() > 0) {
                    caja.setVentas(ventaDao.listarPorApertura(conn, caja.getIdAperturaActual()));
                }
            } else {
                try (PreparedStatement ps = dConsultas.preparar(conn, SQL_ULTIMA_APERTURA_CUALQUIERA, caja.getIdCaja());
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        caja.setIdAperturaActual(0);
                        caja.setFechaAperturaActual(dConsultas.leerFechaHora(rs, "fecha_apertura"));
                        caja.setCajeroApertura(mapearCajero(rs));
                    }
                }
            }

            return caja;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "caja"), e);
        }
    }

    public int registrarAperturaAtomica(Caja caja, Cajero cajero, double montoInicial, LocalDateTime fechaApertura) {
        Connection conn = null;
        try {
            conn = dConexion.obtenerConexion();
            dConexion.iniciarTransaccion(conn);

            try (PreparedStatement ps = dConsultas.preparar(conn, SQL_BLOQUEAR_CAJA, caja.getIdCaja());
                 ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("No se encontró la caja en la base de datos.");
                }
                if (rs.getInt("estado_abierta") == 1) {
                    throw new IllegalStateException("La Caja Nº " + caja.getNumeroCaja() + " ya se encuentra abierta.");
                }
            }

            dConsultas.ejecutarActualizacion(conn, SQL_ABRIR_CAJA, montoInicial, caja.getIdCaja());
            int idApertura = dConsultas.ejecutarInsertConId(
                    conn,
                    SQL_INSERTAR_APERTURA,
                    caja.getIdCaja(),
                    cajero.getIdPersona(),
                    fechaApertura,
                    montoInicial
            );

            dConexion.confirmarTransaccion(conn);
            caja.setIdAperturaActual(idApertura);
            caja.setFechaAperturaActual(fechaApertura);
            caja.setCajeroApertura(cajero);
            return idApertura;
        } catch (RuntimeException e) {
            dConexion.revertirTransaccion(conn);
            throw e;
        } catch (SQLException e) {
            dConexion.revertirTransaccion(conn);
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "apertura_caja"), e);
        } finally {
            dConexion.cerrarSilenciosamente(conn);
        }
    }

    public void marcarCajaCerrada(Connection conn, int idCaja) throws SQLException {
        dConsultas.ejecutarActualizacion(conn, SQL_CERRAR_CAJA, idCaja);
    }

    private Cajero mapearCajero(ResultSet rs) throws SQLException {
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
