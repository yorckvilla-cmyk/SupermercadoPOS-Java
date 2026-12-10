package Logica;

/**
 * Método de pago con tarjeta de débito o crédito.
 */
public class PagoTarjeta implements IMetodoPago {

    private static final String REGEX_ULTIMOS_4 = "^[0-9]{4}$";

    private String ultimos4Digitos;
    private String tipoTarjeta;
    private String numeroAutorizacion;

    public PagoTarjeta(String ultimos4Digitos, String tipoTarjeta, String numeroAutorizacion) {
        setUltimos4Digitos(ultimos4Digitos);
        setTipoTarjeta(tipoTarjeta);
        setNumeroAutorizacion(numeroAutorizacion);
    }

    public String getUltimos4Digitos() {
        return ultimos4Digitos;
    }

    public void setUltimos4Digitos(String ultimos4Digitos) {
        if (ultimos4Digitos == null || !ultimos4Digitos.trim().matches(REGEX_ULTIMOS_4)) {
            throw new IllegalArgumentException("Los últimos 4 dígitos de la tarjeta deben ser exactamente 4 dígitos numéricos.");
        }
        this.ultimos4Digitos = ultimos4Digitos.trim();
    }

    public String getTipoTarjeta() {
        return tipoTarjeta;
    }

    public void setTipoTarjeta(String tipoTarjeta) {
        if (tipoTarjeta == null || tipoTarjeta.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el tipo de tarjeta (ej. VISA, MASTERCARD, DÉBITO).");
        }
        this.tipoTarjeta = tipoTarjeta.trim().toUpperCase();
    }

    public String getNumeroAutorizacion() {
        return numeroAutorizacion;
    }

    public void setNumeroAutorizacion(String numeroAutorizacion) {
        if (numeroAutorizacion == null || numeroAutorizacion.isBlank()) {
            throw new IllegalArgumentException("El número de autorización del pago con tarjeta es obligatorio.");
        }
        this.numeroAutorizacion = numeroAutorizacion.trim().toUpperCase();
    }

    @Override
    public boolean procesarPago() {
        return ultimos4Digitos != null && ultimos4Digitos.matches(REGEX_ULTIMOS_4)
                && tipoTarjeta != null && !tipoTarjeta.isBlank()
                && numeroAutorizacion != null && !numeroAutorizacion.isBlank();
    }

    @Override
    public String obtenerTipo() {
        return "TARJETA";
    }

    @Override
    public String toString() {
        return tipoTarjeta + " ****" + ultimos4Digitos + " | Aut: " + numeroAutorizacion;
    }
}
