package Logica;

import java.util.Locale;

/**
 * Estrategia de descuento por monto fijo en Bolivianos (Bs).
 */
public class DescuentoMonto implements IDescuento {

    private double montoFijo;
    private String descripcion;

    public DescuentoMonto(double montoFijo) {
        this(montoFijo, String.format(Locale.US, "Descuento fijo Bs %.2f", montoFijo));
    }

    public DescuentoMonto(double montoFijo, String descripcion) {
        setMontoFijo(montoFijo);
        setDescripcion(descripcion);
    }

    public double getMontoFijo() {
        return montoFijo;
    }

    public void setMontoFijo(double montoFijo) {
        if (Double.isNaN(montoFijo) || Double.isInfinite(montoFijo) || montoFijo <= 0) {
            throw new IllegalArgumentException("El monto fijo de descuento debe ser mayor a Bs 0.00.");
        }
        this.montoFijo = Math.round(montoFijo * 100.0) / 100.0;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = (descripcion == null || descripcion.isBlank())
                ? String.format(Locale.US, "Descuento fijo Bs %.2f", montoFijo)
                : descripcion.trim();
    }

    @Override
    public double calcularDescuento(double subtotal) {
        if (subtotal <= 0) {
            return 0.0;
        }
        double calculado = Math.min(this.montoFijo, subtotal);
        return Math.round(calculado * 100.0) / 100.0;
    }

    @Override
    public String getDescripcion() {
        return descripcion;
    }
}
