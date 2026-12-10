package Logica;

/**
 * Contrato polimórfico para estrategias de descuento aplicables a una venta.
 */
public interface IDescuento {

    double calcularDescuento(double subtotal);

    String getDescripcion();
}
