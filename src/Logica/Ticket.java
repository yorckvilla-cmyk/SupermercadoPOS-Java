package Logica;

import java.time.LocalDateTime;

/**
 * Comprobante simplificado tipo Ticket de venta.
 */
public class Ticket extends Comprobante {

    private String leyendaPie;

    public Ticket() {
        this.leyendaPie = "Gracias por su compra. ¡Vuelva pronto!";
    }

    public Ticket(int idComprobante, String numero, LocalDateTime fechaEmision, double montoTotal, String leyendaPie) {
        super(idComprobante, numero, fechaEmision, montoTotal);
        setLeyendaPie(leyendaPie);
    }

    public String getLeyendaPie() {
        return leyendaPie;
    }

    public void setLeyendaPie(String leyendaPie) {
        this.leyendaPie = (leyendaPie == null || leyendaPie.isBlank())
                ? "Gracias por su compra. ¡Vuelva pronto!"
                : leyendaPie.trim();
    }

    @Override
    public String getTipo() {
        return "TICKET";
    }

    @Override
    public String generarFormatoTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================\n");
        sb.append("              ").append(nombreSupermercado).append("\n");
        sb.append("                     TICKET DE VENTA\n");
        sb.append("==========================================================\n");
        sb.append("N° TICKET       : ").append(numero).append("\n");
        sb.append("FECHA EMISIÓN   : ").append(formatearFechaEmision()).append("\n");
        if (venta != null && venta.getCliente() != null) {
            sb.append("CLIENTE         : ").append(venta.getCliente().getNombre()).append("\n");
        } else {
            sb.append("CLIENTE         : Consumidor final\n");
        }
        if (venta != null && venta.getCajero() != null) {
            sb.append("CAJERO          : ").append(venta.getCajero().getNombre())
              .append(" (").append(venta.getCajero().getCodigoEmpleado()).append(")\n");
        }
        sb.append(construirBloqueDetalleYResumen());
        sb.append("==========================================================\n");
        sb.append("  ").append(leyendaPie).append("\n");
        sb.append("  DOCUMENTO NO VÁLIDO COMO FACTURA — MONEDA: Bs\n");
        sb.append("==========================================================\n");
        return sb.toString();
    }
}
