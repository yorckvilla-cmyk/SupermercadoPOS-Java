package Datos;

import Logica.Caja;
import Logica.CierreCaja;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la tabla cierre_caja.
 * Registra el cierre de caja de forma atómica junto con el cambio de estado de la caja.
 */
public class daoCierreCaja {

    private static final String SQL_INSERTAR_CIERRE =
            "INSERT INTO cierre_caja (" +
            "  id_apertura, fecha_cierre, monto_inicial, " +
            "  total_efectivo, total_tarjeta, total_qr, " +
            "  total_general, efectivo_esperado, cantidad_ventas" +
            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_BASE_SELECT =
            "SELECT cc.id_cierre, cc.id_apertura, cc.fecha_cierre, cc.monto_inicial, " +
            "       cc.total_efectivo, cc.total_tarjeta, cc.total_qr, " +
            "       cc.total_general, cc.efectivo_esperado, cc.cantidad_ventas, " +
            "       a.fecha_apertura, cj.numero_caja, caj.nombre AS nombre_cajero " +
            "FROM cierre_caja cc " +
            "INNER JOIN apertura_caja a ON a.id_apertura = cc.id_apertura " +
            "INNER JOIN caja cj ON cj.id_caja = a.id_caja " +
            "INNER JOIN cajero caj ON caj.id_cajero = a.id_cajero ";

    private final daoCaja cajaDao;

    public daoCierreCaja() {
        this.cajaDao = new daoCaja();
    }

    public CierreCaja registrarCierreAtomico(Caja caja, CierreCaja cierre) {
        Connection conn = null;
        try {
            conn = dConexion.obtenerConexion();
            dConexion.iniciarTransaccion(conn);

            int idCierre = dConsultas.ejecutarInsertConId(
                    conn,
                    SQL_INSERTAR_CIERRE,
                    cierre.getIdApertura(),
                    cierre.getFechaCierre(),
                    cierre.getMontoInicial(),
                    cierre.getTotalEfectivo(),
                    cierre.getTotalTarjeta(),
                    cierre.getTotalQR(),
                    cierre.getTotalGeneral(),
                    cierre.getEfectivoEsperado(),
                    cierre.getCantidadVentas()
            );
            cierre.setIdCierre(idCierre);
            cajaDao.marcarCajaCerrada(conn, caja.getIdCaja());

            dConexion.confirmarTransaccion(conn);
            return cierre;
        } catch (RuntimeException e) {
            dConexion.revertirTransaccion(conn);
            throw e;
        } catch (SQLException e) {
            dConexion.revertirTransaccion(conn);
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cierre_caja"), e);
        } finally {
            dConexion.cerrarSilenciosamente(conn);
        }
    }

    public List<CierreCaja> listarTodos(String nombreSupermercado) {
        String sql = SQL_BASE_SELECT + " ORDER BY cc.fecha_cierre DESC, cc.id_cierre DESC";
        List<CierreCaja> lista = new ArrayList<>();
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs, nombreSupermercado));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cierre_caja"), e);
        }
    }

    public List<CierreCaja> filtrarPorFecha(LocalDate fecha, String nombreSupermercado) {
        String sql = SQL_BASE_SELECT + " WHERE DATE(cc.fecha_cierre) = ? ORDER BY cc.fecha_cierre DESC, cc.id_cierre DESC";
        List<CierreCaja> lista = new ArrayList<>();
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = dConsultas.preparar(conn, sql, fecha);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs, nombreSupermercado));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException(dConexion.traducirErrorSQL(e, "cierre_caja"), e);
        }
    }

    private CierreCaja mapear(ResultSet rs, String nombreSupermercado) throws SQLException {
        CierreCaja cierre = new CierreCaja(
                rs.getInt("id_cierre"),
                dConsultas.leerFechaHora(rs, "fecha_cierre"),
                rs.getBigDecimal("total_efectivo").doubleValue(),
                rs.getBigDecimal("total_tarjeta").doubleValue(),
                rs.getBigDecimal("total_qr").doubleValue()
        );
        cierre.setIdApertura(rs.getInt("id_apertura"));
        cierre.setNumeroCaja(rs.getInt("numero_caja"));
        cierre.setNombreCajero(rs.getString("nombre_cajero"));
        cierre.setFechaApertura(dConsultas.leerFechaHora(rs, "fecha_apertura"));
        cierre.setMontoInicial(rs.getBigDecimal("monto_inicial").doubleValue());
        cierre.setTotalGeneral(rs.getBigDecimal("total_general").doubleValue());
        cierre.setEfectivoEsperado(rs.getBigDecimal("efectivo_esperado").doubleValue());
        cierre.setCantidadVentas(rs.getInt("cantidad_ventas"));
        cierre.setEsArqueoEnVivo(false);
        cierre.setNombreSupermercado(nombreSupermercado);
        return cierre;
    }
}
