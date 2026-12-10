package Logica;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Entidad central Venta del dominio POS.
 * Aplica polimorfismo real mediante IDescuento, IMetodoPago y Comprobante sin cadenas if/else.
 */
public class Venta {

    private int idVenta;
    private LocalDateTime fechaHora;
    private double subtotal;
    private double totalDescuento;
    private double totalFinal;
    private List<DetalleVenta> detalles;
    private Comprobante comprobante;
    private Cliente cliente;
    private Cajero cajero;
    private IMetodoPago metodoPago;
    private IDescuento descuento;

    private int idApertura;

    public Venta() {
        this.fechaHora = LocalDateTime.now();
        this.detalles = new ArrayList<>();
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        if (idVenta < 0) {
            throw new IllegalArgumentException("El identificador de venta no puede ser negativo.");
        }
        this.idVenta = idVenta;
    }

    public int getIdApertura() {
        return idApertura;
    }

    public void setIdApertura(int idApertura) {
        this.idApertura = idApertura;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora != null ? fechaHora : LocalDateTime.now();
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = redondear(subtotal);
    }

    public double getTotalDescuento() {
        return totalDescuento;
    }

    public void setTotalDescuento(double totalDescuento) {
        this.totalDescuento = redondear(totalDescuento);
    }

    public double getTotalFinal() {
        return totalFinal;
    }

    public void setTotalFinal(double totalFinal) {
        this.totalFinal = redondear(totalFinal);
    }

    public List<DetalleVenta> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public void setDetalles(List<DetalleVenta> detalles) {
        this.detalles = detalles != null ? new ArrayList<>(detalles) : new ArrayList<>();
    }

    public Comprobante getComprobante() {
        return comprobante;
    }

    public void setComprobante(Comprobante comprobante) {
        this.comprobante = comprobante;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Cajero getCajero() {
        return cajero;
    }

    public void setCajero(Cajero cajero) {
        if (cajero == null) {
            throw new IllegalArgumentException("Debe asignar un cajero válido a la venta.");
        }
        this.cajero = cajero;
    }

    public IMetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(IMetodoPago metodoPago) {
        if (metodoPago == null) {
            throw new IllegalArgumentException("Debe seleccionar un método de pago.");
        }
        this.metodoPago = metodoPago;
    }

    public IDescuento getDescuento() {
        return descuento;
    }

    public void setDescuento(IDescuento descuento) {
        this.descuento = descuento;
    }

    public void agregarDetalle(DetalleVenta detalle) {
        if (detalle == null) {
            throw new IllegalArgumentException("El detalle de venta no puede ser nulo.");
        }
        this.detalles.add(detalle);
        calcularTotal();
    }

    /**
     * Calcula subtotal, aplica polimórficamente IDescuento y determina el total final.
     */
    public double calcularTotal() {
        double suma = 0.0;
        for (DetalleVenta detalle : detalles) {
            suma += detalle.calcularSubtotal();
        }
        this.subtotal = redondear(suma);
        double montoDesc = descuento != null ? descuento.calcularDescuento(this.subtotal) : 0.0;
        this.totalDescuento = redondear(Math.max(0.0, Math.min(montoDesc, this.subtotal)));
        this.totalFinal = redondear(this.subtotal - this.totalDescuento);
        return this.totalFinal;
    }

    /**
     * Ejecuta el procesamiento polimórfico del método de pago configurado.
     */
    public boolean procesarPago() {
        if (metodoPago == null) {
            throw new IllegalStateException("No se configuró un método de pago para la venta.");
        }
        return metodoPago.procesarPago();
    }

    /**
     * Emite una Factura o Ticket asociado a la venta según el tipo solicitado.
     */
    public Comprobante emitirComprobante(String tipoComprobante, String numero, String nombreSupermercado) {
        if (tipoComprobante == null || tipoComprobante.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el tipo de comprobante (TICKET o FACTURA).");
        }
        LocalDateTime emision = this.fechaHora != null ? this.fechaHora : LocalDateTime.now();

        Comprobante generado;
        if ("FACTURA".equalsIgnoreCase(tipoComprobante.trim())) {
            if (this.cliente == null) {
                throw new IllegalArgumentException("Para emitir una FACTURA es obligatorio seleccionar un cliente con NIT y Razón Social.");
            }
            String codigoControl = generarCodigoControl();
            String codigoAutorizacion = String.format("4184010%06d", Math.max(1, this.idVenta));
            generado = new Factura(
                    0,
                    numero,
                    emision,
                    this.totalFinal,
                    this.cliente.getNit(),
                    this.cliente.getRazonSocial(),
                    codigoControl,
                    codigoAutorizacion
            );
        } else if ("TICKET".equalsIgnoreCase(tipoComprobante.trim())) {
            generado = new Ticket(
                    0,
                    numero,
                    emision,
                    this.totalFinal,
                    "Gracias por su compra. ¡Vuelva pronto!"
            );
        } else {
            throw new IllegalArgumentException("Tipo de comprobante inválido: " + tipoComprobante);
        }

        generado.setIdVenta(this.idVenta);
        generado.setNombreSupermercado(nombreSupermercado);
        generado.setVenta(this);
        this.comprobante = generado;
        return generado;
    }

    private String generarCodigoControl() {
        String raw = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        return raw.substring(0, 2) + "-" + raw.substring(2, 4) + "-" + raw.substring(4, 6)
                + "-" + raw.substring(6, 8) + "-" + raw.substring(8, 10);
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
