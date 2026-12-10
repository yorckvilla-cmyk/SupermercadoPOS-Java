package Datos;

import java.net.ConnectException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestiona la conexión JDBC con MySQL (XAMPP) y el control de transacciones.
 * Permite sobreescribir la configuración mediante propiedades VM:
 * -Dpos.db.url, -Dpos.db.usuario y -Dpos.db.clave.
 */
public class dConexion {

    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3306/supermercado_pos?useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/La_Paz&connectTimeout=5000";
    private static final String USUARIO_POR_DEFECTO = "root";
    private static final String CLAVE_POR_DEFECTO = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "No se encontró el driver JDBC de MySQL (mysql-connector-j) en lib/: " + e.getMessage());
        }
    }

    private dConexion() {
    }

    public static String getUrl() {
        String prop = System.getProperty("pos.db.url");
        return (prop != null && !prop.isBlank()) ? prop.trim() : URL_POR_DEFECTO;
    }

    public static String getUsuario() {
        String prop = System.getProperty("pos.db.usuario");
        return (prop != null && !prop.isBlank()) ? prop.trim() : USUARIO_POR_DEFECTO;
    }

    public static String getClave() {
        String prop = System.getProperty("pos.db.clave");
        return (prop != null) ? prop : CLAVE_POR_DEFECTO;
    }

    public static Connection obtenerConexion() {
        try {
            return DriverManager.getConnection(getUrl(), getUsuario(), getClave());
        } catch (SQLException e) {
            throw new IllegalStateException(traducirErrorSQL(e, "conexión MySQL"), e);
        }
    }

    public static void iniciarTransaccion(Connection conn) throws SQLException {
        if (conn != null) {
            conn.setAutoCommit(false);
        }
    }

    public static void confirmarTransaccion(Connection conn) throws SQLException {
        if (conn != null) {
            conn.commit();
            conn.setAutoCommit(true);
        }
    }

    public static void revertirTransaccion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.getAutoCommit()) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ignored) {
                // Se ignora si la conexión ya se cerró o cayó durante la reversión.
            }
        }
    }

    public static void cerrarSilenciosamente(AutoCloseable recurso) {
        if (recurso != null) {
            try {
                recurso.close();
            } catch (Exception ignored) {
                // Cierre seguro.
            }
        }
    }

    public static boolean esErrorDeConexion(Throwable e) {
        Throwable actual = e;
        while (actual != null) {
            if (actual instanceof ConnectException) {
                return true;
            }
            if (actual instanceof SQLException sqlEx) {
                String state = sqlEx.getSQLState();
                int code = sqlEx.getErrorCode();
                if (code == 0 && state != null && state.startsWith("08")) {
                    return true;
                }
                if (state != null && (state.equals("08S01") || state.equals("08001") || state.equals("08004"))) {
                    return true;
                }
            }
            String msg = actual.getMessage();
            if (msg != null) {
                String lower = msg.toLowerCase();
                if (lower.contains("communications link failure")
                        || lower.contains("connection refused")
                        || lower.contains("cannot connect")
                        || lower.contains("connect timed out")) {
                    return true;
                }
            }
            actual = actual.getCause();
        }
        return false;
    }

    public static String traducirErrorSQL(SQLException e, String contexto) {
        if (esErrorDeConexion(e)) {
            return "No se pudo conectar con el servidor MySQL (XAMPP). Verifique que el servicio MySQL esté iniciado y que la base de datos 'supermercado_pos' exista.";
        }

        int codigo = e.getErrorCode();
        String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";

        if (codigo == 1049) {
            return "La base de datos 'supermercado_pos' no existe en MySQL. Ejecute primero el script sql/supermercado_pos.sql.";
        }
        if (codigo == 1045) {
            return "Acceso denegado a MySQL. Verifique las credenciales configuradas (-Dpos.db.usuario / -Dpos.db.clave).";
        }
        if (codigo == 1062) {
            if ("producto".equalsIgnoreCase(contexto) || msg.contains("codigo")) {
                if ("cajero".equalsIgnoreCase(contexto) && msg.contains("codigo_empleado")) {
                    return "Ya existe un cajero registrado con ese código de empleado.";
                }
                if ("producto".equalsIgnoreCase(contexto)) {
                    return "Ya existe un producto con ese código de barras.";
                }
            }
            if ("cliente".equalsIgnoreCase(contexto)) {
                return "Ya existe un cliente registrado con ese CI.";
            }
            if ("cajero".equalsIgnoreCase(contexto)) {
                if (msg.contains("codigo_empleado")) {
                    return "Ya existe un cajero registrado con ese código de empleado.";
                }
                return "Ya existe un cajero registrado con ese CI.";
            }
            if ("comprobante".equalsIgnoreCase(contexto)) {
                return "Ya existe un comprobante con ese número asignado.";
            }
            if ("cierre_caja".equalsIgnoreCase(contexto)) {
                return "Esta apertura de caja ya cuenta con un cierre registrado.";
            }
            return "Registro duplicado en " + contexto + ": ya existe un registro con ese dato único.";
        }
        if (codigo == 1451 || codigo == 1452) {
            return "Error de integridad referencial en " + contexto + ": verifique los registros relacionados.";
        }
        if (codigo == 3819 || codigo == 4025) {
            return "Los datos no cumplen las restricciones válidas en " + contexto + " (verifique precios, montos o stock).";
        }

        return "Error de base de datos en " + contexto + ": " + e.getMessage();
    }
}
