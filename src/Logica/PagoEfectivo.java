package Logica;

import java.util.Locale;

/**
 * Método de pago en efectivo. Valida que el monto recibido cubra el total y calcula el cambio.
 */
public class PagoEfectivo implements IMetodoPago {

    private double montoRecibido;
    private double cambio;
    private double totalAPagar;

    public PagoEfectivo(double totalAPagar, double montoRecibido) {
        setTotalAPagar(totalAPagar);
        setMontoRecibido(montoRecibido);
        this.cambio = 0.0;
    }

    public double getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(double montoRecibido) {
        if (Double.isNaN(montoRecibido) || Double.isInfinite(montoRecibido) || montoRecibido < 0) {
            throw new IllegalArgumentException("El monto recibido en efectivo no puede ser negativo.");
        }
        this.montoRecibido = redondear(montoRecibido);
    }

    public double getCambio() {
        return cambio;
    }

    public void setCambio(double cambio) {
        if (Double.isNaN(cambio) || Double.isInfinite(cambio) || cambio < 0) {
            throw new IllegalArgumentException("El cambio no puede ser negativo.");
        }
        this.cambio = redondear(cambio);
    }

    public double getTotalAPagar() {
        return totalAPagar;
    }

    public void setTotalAPagar(double totalAPagar) {
        if (Double.isNaN(totalAPagar) || Double.isInfinite(totalAPagar) || totalAPagar < 0) {
            throw new IllegalArgumentException("El total a pagar no puede ser negativo.");
        }
        this.totalAPagar = redondear(totalAPagar);
    }

    public double calcularFaltante() {
        double diff = redondear(totalAPagar - montoRecibido);
        return Math.max(0.0, diff);
    }

    @Override
    public boolean procesarPago() {
        if (montoRecibido + 0.0001 < totalAPagar) {
            this.cambio = 0.0;
            return false;
        }
        this.cambio = redondear(Math.max(0.0, montoRecibido - totalAPagar));
        return true;
    }

    @Override
    public String obtenerTipo() {
        return "EFECTIVO";
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "Recibido: Bs %.2f | Cambio: Bs %.2f", montoRecibido, cambio);
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
