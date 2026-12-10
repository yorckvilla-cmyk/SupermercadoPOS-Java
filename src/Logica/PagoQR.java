package Logica;

/**
 * Método de pago electrónico mediante código QR bancario.
 */
public class PagoQR implements IMetodoPago {

    private static final String REGEX_CODIGO_TRANSACCION = "^[A-Za-z0-9-]{6,40}$";
    private static final String REGEX_BANCO = "^[\\p{L}.]+(\\s+[\\p{L}.]+)*$";

    private String codigoTransaccion;
    private String bancoOrigen;

    public PagoQR(String codigoTransaccion, String bancoOrigen) {
        setCodigoTransaccion(codigoTransaccion);
        setBancoOrigen(bancoOrigen);
    }

    public String getCodigoTransaccion() {
        return codigoTransaccion;
    }

    public void setCodigoTransaccion(String codigoTransaccion) {
        if (codigoTransaccion == null || codigoTransaccion.isBlank()) {
            throw new IllegalArgumentException("El código de transacción QR es obligatorio.");
        }
        String limpio = codigoTransaccion.trim().toUpperCase();
        if (!limpio.matches(REGEX_CODIGO_TRANSACCION)) {
            throw new IllegalArgumentException(
                    "El código de transacción QR debe ser alfanumérico con guiones sin espacios (entre 6 y 40 caracteres).");
        }
        this.codigoTransaccion = limpio;
    }

    public String getBancoOrigen() {
        return bancoOrigen;
    }

    public void setBancoOrigen(String bancoOrigen) {
        if (bancoOrigen == null || bancoOrigen.isBlank()) {
            throw new IllegalArgumentException("El banco de origen del pago QR es obligatorio.");
        }
        String limpio = bancoOrigen.trim().replaceAll("\\s+", " ");
        if (!limpio.matches(REGEX_BANCO)) {
            throw new IllegalArgumentException(
                    "El banco de origen solo puede contener letras, espacios y puntos (ej. Banco Unión o BCP S.A.).");
        }
        this.bancoOrigen = limpio;
    }

    @Override
    public boolean procesarPago() {
        return codigoTransaccion != null && codigoTransaccion.matches(REGEX_CODIGO_TRANSACCION)
                && bancoOrigen != null && bancoOrigen.matches(REGEX_BANCO);
    }

    @Override
    public String obtenerTipo() {
        return "QR";
    }

    @Override
    public String toString() {
        return "Transacción: " + codigoTransaccion + " | Banco: " + bancoOrigen;
    }
}
