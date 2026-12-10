package Logica;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Reporte consolidado de ventas por cajero en un rango de fechas, imprimible en texto plano.
 */
public class ReporteVentasCajero implements IImprimible {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private int cantidadVentas;
    private double montoTotalVendido;

    private Cajero cajero;
    private List<Venta> ventas;
    private String nombreSupermercado = "SUPERMERCADO POS BOLIVIA";

    public ReporteVentasCajero() {
        this.ventas = new ArrayList<>();
    }

    public ReporteVentasCajero(
            Cajero cajero,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            List<Venta> ventas,
            String nombreSupermercado) {
        setCajero(cajero);
        setFechaInicio(fechaInicio);
        setFechaFin(fechaFin);
        this.ventas = ventas != null ? new ArrayList<>(ventas) : new ArrayList<>();
        if (nombreSupermercado != null && !nombreSupermercado.isBlank()) {
            this.nombreSupermercado = nombreSupermercado.trim();
        }
        calcularTotalPorCajero();
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio del reporte es obligatoria.");
        }
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        if (fechaFin == null) {
            throw new IllegalArgumentException("La fecha de fin del reporte es obligatoria.");
        }
        if (this.fechaInicio != null && fechaFin.isBefore(this.fechaInicio)) {
            throw new IllegalArgumentException("La fecha 'Hasta' no puede ser anterior a la fecha 'Desde'.");
        }
        this.fechaFin = fechaFin;
    }

    public int getCantidadVentas() {
        return cantidadVentas;
    }

    public double getMontoTotalVendido() {
        return montoTotalVendido;
    }

    public Cajero getCajero() {
        return cajero;
    }

    public void setCajero(Cajero cajero) {
        if (cajero == null) {
            throw new IllegalArgumentException("Debe seleccionar un cajero para generar el reporte.");
        }
        this.cajero = cajero;
    }

    public List<Venta> getVentas() {
        return Collections.unmodifiableList(ventas);
    }

    public double calcularTotalPorCajero() {
        this.cantidadVentas = ventas.size();
        double suma = 0.0;
        for (Venta v : ventas) {
            suma += v.getTotalFinal();
        }
        this.montoTotalVendido = redondear(suma);
        return this.montoTotalVendido;
    }

    @Override
    public String generarFormatoTexto() {
        calcularTotalPorCajero();
        double totalEfectivo = 0.0;
        double totalTarjeta = 0.0;
        double totalQR = 0.0;
        for (Venta v : ventas) {
            if (v.getMetodoPago() != null) {
                String tipo = v.getMetodoPago().obtenerTipo();
                if ("EFECTIVO".equalsIgnoreCase(tipo)) {
                    totalEfectivo += v.getTotalFinal();
                } else if ("TARJETA".equalsIgnoreCase(tipo)) {
                    totalTarjeta += v.getTotalFinal();
                } else if ("QR".equalsIgnoreCase(tipo)) {
                    totalQR += v.getTotalFinal();
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================\n");
        sb.append("                   ").append(nombreSupermercado).append("\n");
        sb.append("                   REPORTE DE VENTAS POR CAJERO\n");
        sb.append("========================================================================\n");
        sb.append("CAJERO         : ").append(cajero.obtenerDatos()).append("\n");
        sb.append("PERÍODO        : ")
          .append(fechaInicio.format(FORMATO_FECHA))
          .append(" al ")
          .append(fechaFin.format(FORMATO_FECHA)).append("\n");
        sb.append("CANTIDAD VENTAS: ").append(cantidadVentas).append("\n");
        sb.append("MONTO TOTAL    : ").append(formatearBs(montoTotalVendido)).append("\n");
        sb.append("  - Efectivo   : ").append(formatearBs(totalEfectivo)).append("\n");
        sb.append("  - Tarjeta    : ").append(formatearBs(totalTarjeta)).append("\n");
        sb.append("  - QR         : ").append(formatearBs(totalQR)).append("\n");
        sb.append("------------------------------------------------------------------------\n");
        sb.append(String.format("%-16s %-10s %-19s %-9s %14s%n",
                "FECHA/HORA", "COMPROB.", "CLIENTE", "PAGO", "TOTAL (Bs)"));
        sb.append("------------------------------------------------------------------------\n");

        if (ventas.isEmpty()) {
            sb.append("(No se registraron ventas para el cajero en el rango consultado)\n");
        } else {
            for (Venta v : ventas) {
                String fecha = v.getFechaHora() != null ? v.getFechaHora().format(FORMATO_FECHA_HORA) : "-";
                String numComp = v.getComprobante() != null ? v.getComprobante().getNumero() : ("V-" + v.getIdVenta());
                String cliente = v.getCliente() != null ? v.getCliente().getNombre() : "Consumidor final";
                if (cliente.length() > 19) {
                    cliente = cliente.substring(0, 16) + "...";
                }
                String metodo = v.getMetodoPago() != null ? v.getMetodoPago().obtenerTipo() : "-";
                sb.append(String.format(
                        Locale.US,
                        "%-16s %-10s %-19s %-9s %14.2f%n",
                        fecha,
                        numComp,
                        cliente,
                        metodo,
                        v.getTotalFinal()
                ));
            }
        }
        sb.append("========================================================================\n");
        return sb.toString();
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    private static String formatearBs(double monto) {
        return String.format(Locale.US, "Bs %.2f", redondear(monto));
    }
}
