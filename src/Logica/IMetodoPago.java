package Logica;

/**
 * Contrato polimórfico para métodos de pago aceptados en el punto de venta.
 */
public interface IMetodoPago {

    boolean procesarPago();

    String obtenerTipo();
}
