package Logica;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Clase base abstracta para comprobantes emitidos por una venta (Factura y Ticket).
 */
public abstract class Comprobante implements IImprimible {

    protected static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    protected int idComprobante;
    protected String numero;
    protected LocalDateTime fechaEmision;
    protected double montoTotal;

    protected int idVenta;
    protected String nombreSupermercado = "SUPERMERCADO POS BOLIVIA";
    protected Venta venta;

    protected Comprobante() {
    }

    protected Comprobante(int idComprobante, String numero, LocalDateTime fechaEmision, double montoTotal) {
        setIdComprobante(idComprobante);
        setNumero(numero);
        setFechaEmision(fechaEmision);
        setMontoTotal(montoTotal);
    }

    public int getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(int idComprobante) {
        if (idComprobante < 0) {
            throw new IllegalArgumentException("El identificador del comprobante no puede ser negativo.");
        }
        this.idComprobante = idComprobante;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("El número de comprobante es obligatorio.");
        }
        this.numero = numero.trim();
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision != null ? fechaEmision : LocalDateTime.now();
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        if (montoTotal < 0) {
            throw new IllegalArgumentException("El monto total del comprobante no puede ser negativo.");
        }
        this.montoTotal = redondear(montoTotal);
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public String getNombreSupermercado() {
        return nombreSupermercado;
    }

    public void setNombreSupermercado(String nombreSupermercado) {
        if (nombreSupermercado != null && !nombreSupermercado.isBlank()) {
            this.nombreSupermercado = nombreSupermercado.trim();
        }
    }

    public Venta getVenta() {
        return venta;
    }

    public void setVenta(Venta venta) {
        this.venta = venta;
    }

    public abstract String getTipo();

    public String obtenerResumenCliente() {
        if (venta != null && venta.getCliente() != null) {
            return venta.getCliente().getNombre();
        }
        return "Consumidor final";
    }

    @Override
    public abstract String generarFormatoTexto();

    protected static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    protected static String formatearBs(double monto) {
        return String.format(Locale.US, "Bs %.2f", redondear(monto));
    }

    protected String formatearFechaEmision() {
        return fechaEmision != null ? fechaEmision.format(FORMATO_FECHA_HORA) : "-";
    }

    protected String construirBloqueDetalleYResumen() {
        StringBuilder sb = new StringBuilder();
        sb.append("----------------------------------------------------------\n");
        sb.append(String.format("%-28s %4s %10s %13s%n", "PRODUCTO", "CANT", "P.UNIT", "SUBTOTAL"));
        sb.append("----------------------------------------------------------\n");

        if (venta != null && venta.getDetalles() != null && !venta.getDetalles().isEmpty()) {
            List<DetalleVenta> detalles = venta.getDetalles();
            for (DetalleVenta d : detalles) {
                String nombreProd = d.getNombreProducto();
                if (nombreProd.length() > 28) {
                    nombreProd = nombreProd.substring(0, 25) + "...";
                }
                sb.append(String.format(
                        Locale.US,
                        "%-28s %4d %10.2f %13.2f%n",
                        nombreProd,
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotalLinea()
                ));
            }
        } else {
            sb.append("(Sin líneas de detalle registradas)\n");
        }

        sb.append("----------------------------------------------------------\n");
        if (venta != null) {
            sb.append(String.format("%-43s %14s%n", "SUBTOTAL:", formatearBs(venta.getSubtotal())));
            if (venta.getTotalDescuento() > 0.0) {
                String descEtiqueta = venta.getDescuento() != null
                        ? "DESCUENTO (" + venta.getDescuento().getDescripcion() + "):"
                        : "DESCUENTO:";
                if (descEtiqueta.length() > 43) {
                    descEtiqueta = descEtiqueta.substring(0, 40) + "...";
                }
                sb.append(String.format("%-43s -%13s%n", descEtiqueta, formatearBs(venta.getTotalDescuento())));
            } else {
                sb.append(String.format("%-43s %14s%n", "DESCUENTO:", formatearBs(0.0)));
            }
            sb.append(String.format("%-43s %14s%n", "TOTAL A PAGAR:", formatearBs(montoTotal)));
            sb.append("----------------------------------------------------------\n");
            if (venta.getMetodoPago() != null) {
                sb.append("MÉTODO DE PAGO : ").append(venta.getMetodoPago().obtenerTipo()).append("\n");
                sb.append("DETALLE PAGO   : ").append(venta.getMetodoPago().toString()).append("\n");
            }
        } else {
            sb.append(String.format("%-43s %14s%n", "TOTAL A PAGAR:", formatearBs(montoTotal)));
            sb.append("----------------------------------------------------------\n");
        }
        return sb.toString();
    }
}
