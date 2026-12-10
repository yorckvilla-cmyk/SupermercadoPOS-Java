package Logica;

import java.util.Locale;

/**
 * Estrategia de descuento porcentual (0% < porcentaje <= 100%).
 */
public class DescuentoPorcentaje implements IDescuento {

    private double porcentaje;
    private String descripcion;

    public DescuentoPorcentaje(double porcentaje) {
        this(porcentaje, String.format(Locale.US, "Descuento %.2f%%", porcentaje));
    }

    public DescuentoPorcentaje(double porcentaje, String descripcion) {
        setPorcentaje(porcentaje);
        setDescripcion(descripcion);
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(double porcentaje) {
        if (Double.isNaN(porcentaje) || Double.isInfinite(porcentaje) || porcentaje <= 0 || porcentaje > 100) {
            throw new IllegalArgumentException("El porcentaje de descuento debe ser mayor a 0 y menor o igual a 100.");
        }
        this.porcentaje = Math.round(porcentaje * 100.0) / 100.0;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = (descripcion == null || descripcion.isBlank())
                ? String.format(Locale.US, "Descuento %.2f%%", porcentaje)
                : descripcion.trim();
    }

    @Override
    public double calcularDescuento(double subtotal) {
        if (subtotal <= 0) {
            return 0.0;
        }
        return Math.round((subtotal * (this.porcentaje / 100.0)) * 100.0) / 100.0;
    }

    @Override
    public String getDescripcion() {
        return descripcion;
    }
}
