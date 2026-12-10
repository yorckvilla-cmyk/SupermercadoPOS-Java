package Datos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Utilidades centralizadas para ejecutar sentencias SQL parametrizadas con PreparedStatement,
 * previniendo inyección SQL en todos los DAOs.
 */
public class dConsultas {

    private dConsultas() {
    }

    public static PreparedStatement preparar(Connection conn, String sql, Object... parametros) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        asignarParametros(ps, parametros);
        return ps;
    }

    public static PreparedStatement prepararConClaves(Connection conn, String sql, Object... parametros) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        asignarParametros(ps, parametros);
        return ps;
    }

    public static void asignarParametros(PreparedStatement ps, Object... parametros) throws SQLException {
        if (parametros == null) {
            return;
        }
        for (int i = 0; i < parametros.length; i++) {
            Object valor = parametros[i];
            int idx = i + 1;
            if (valor == null) {
                ps.setNull(idx, Types.NULL);
            } else if (valor instanceof String s) {
                ps.setString(idx, s);
            } else if (valor instanceof Integer n) {
                ps.setInt(idx, n);
            } else if (valor instanceof Long l) {
                ps.setLong(idx, l);
            } else if (valor instanceof Double d) {
                ps.setBigDecimal(idx, BigDecimal.valueOf(d));
            } else if (valor instanceof BigDecimal bd) {
                ps.setBigDecimal(idx, bd);
            } else if (valor instanceof Boolean b) {
                ps.setInt(idx, b ? 1 : 0);
            } else if (valor instanceof LocalDateTime ldt) {
                ps.setTimestamp(idx, Timestamp.valueOf(ldt));
            } else if (valor instanceof LocalDate ld) {
                ps.setDate(idx, Date.valueOf(ld));
            } else if (valor instanceof Timestamp ts) {
                ps.setTimestamp(idx, ts);
            } else {
                ps.setObject(idx, valor);
            }
        }
    }

    public static int ejecutarInsertConId(Connection conn, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = prepararConClaves(conn, sql, parametros)) {
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se generó una clave primaria para la inserción.");
    }

    public static int ejecutarActualizacion(Connection conn, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = preparar(conn, sql, parametros)) {
            return ps.executeUpdate();
        }
    }

    public static LocalDateTime leerFechaHora(ResultSet rs, String columna) throws SQLException {
        Timestamp ts = rs.getTimestamp(columna);
        return ts != null ? ts.toLocalDateTime() : null;
    }

    public static Double leerDoubleNullable(ResultSet rs, String columna) throws SQLException {
        BigDecimal bd = rs.getBigDecimal(columna);
        return bd != null ? bd.doubleValue() : null;
    }
}
