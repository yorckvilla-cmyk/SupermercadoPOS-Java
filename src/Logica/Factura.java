package Logica;

import java.time.LocalDateTime;

/**
 * Comprobante fiscal tipo Factura con datos tributarios (NIT, razón social, código de control y autorización).
 */
public class Factura extends Comprobante {

    private String nitCliente;
    private String razonSocial;
    private String codigoControl;
    private String codigoAutorizacion;

    public Factura() {
    }

    public Factura(
            int idComprobante,
            String numero,
            LocalDateTime fechaEmision,
            double montoTotal,
            String nitCliente,
            String razonSocial,
            String codigoControl,
            String codigoAutorizacion) {
        super(idComprobante, numero, fechaEmision, montoTotal);
        setNitCliente(nitCliente);
        setRazonSocial(razonSocial);
        setCodigoControl(codigoControl);
        setCodigoAutorizacion(codigoAutorizacion);
    }

    public String getNitCliente() {
        return nitCliente;
    }

    public void setNitCliente(String nitCliente) {
        if (nitCliente == null || nitCliente.isBlank()) {
            throw new IllegalArgumentException("El NIT del cliente es obligatorio para emitir una factura.");
        }
        this.nitCliente = nitCliente.trim();
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razón social es obligatoria para emitir una factura.");
        }
        this.razonSocial = razonSocial.trim();
    }

    public String getCodigoControl() {
        return codigoControl;
    }

    public void setCodigoControl(String codigoControl) {
        if (codigoControl == null || codigoControl.isBlank()) {
            throw new IllegalArgumentException("El código de control de la factura es obligatorio.");
        }
        this.codigoControl = codigoControl.trim();
    }

    public String getCodigoAutorizacion() {
        return codigoAutorizacion;
    }

    public void setCodigoAutorizacion(String codigoAutorizacion) {
        if (codigoAutorizacion == null || codigoAutorizacion.isBlank()) {
            throw new IllegalArgumentException("El código de autorización de la factura es obligatorio.");
        }
        this.codigoAutorizacion = codigoAutorizacion.trim();
    }

    @Override
    public String getTipo() {
        return "FACTURA";
    }

    @Override
    public String obtenerResumenCliente() {
        return razonSocial + " (NIT: " + nitCliente + ")";
    }

    @Override
    public String generarFormatoTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================\n");
        sb.append("              ").append(nombreSupermercado).append("\n");
        sb.append("                 FACTURA CON DERECHO A CRÉDITO FISCAL\n");
        sb.append("==========================================================\n");
        sb.append("N° FACTURA      : ").append(numero).append("\n");
        sb.append("FECHA EMISIÓN   : ").append(formatearFechaEmision()).append("\n");
        sb.append("CÓD. AUTORIZ.   : ").append(codigoAutorizacion).append("\n");
        sb.append("NIT / CI CLIENTE: ").append(nitCliente).append("\n");
        sb.append("RAZÓN SOCIAL    : ").append(razonSocial).append("\n");
        if (venta != null && venta.getCajero() != null) {
            sb.append("CAJERO          : ").append(venta.getCajero().getNombre())
              .append(" (").append(venta.getCajero().getCodigoEmpleado()).append(")\n");
        }
        sb.append(construirBloqueDetalleYResumen());
        sb.append("CÓDIGO CONTROL  : ").append(codigoControl).append("\n");
        sb.append("==========================================================\n");
        sb.append("  \"ESTA FACTURA CONTRIBUYE AL DESARROLLO DEL PAÍS.\n");
        sb.append("   EL USO ILÍCITO SERÁ SANCIONADO PENALMENTE DE ACUERDO\n");
        sb.append("   A LEY.\" — MONEDA: BOLIVIANOS (Bs)\n");
        sb.append("==========================================================\n");
        return sb.toString();
    }
}
