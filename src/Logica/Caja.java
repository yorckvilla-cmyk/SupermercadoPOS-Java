package Logica;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa una caja registradora del supermercado, su turno activo, ventas y cierres.
 */
public class Caja {

    private int idCaja;
    private int numeroCaja;
    private double montoInicial;
    private boolean estadoAbierta;
    private List<Venta> ventas;
    private List<CierreCaja> cierres;

    private int idAperturaActual;
    private LocalDateTime fechaAperturaActual;
    private Cajero cajeroApertura;

    public Caja() {
        this.ventas = new ArrayList<>();
        this.cierres = new ArrayList<>();
    }

    public Caja(int idCaja, int numeroCaja, double montoInicial, boolean estadoAbierta) {
        this();
        setIdCaja(idCaja);
        setNumeroCaja(numeroCaja);
        setMontoInicial(montoInicial);
        this.estadoAbierta = estadoAbierta;
    }

    public int getIdCaja() {
        return idCaja;
    }

    public void setIdCaja(int idCaja) {
        if (idCaja < 0) {
            throw new IllegalArgumentException("El identificador de caja no puede ser negativo.");
        }
        this.idCaja = idCaja;
    }

    public int getNumeroCaja() {
        return numeroCaja;
    }

    public void setNumeroCaja(int numeroCaja) {
        if (numeroCaja <= 0) {
            throw new IllegalArgumentException("El número de caja debe ser mayor a cero.");
        }
        this.numeroCaja = numeroCaja;
    }

    public double getMontoInicial() {
        return montoInicial;
    }

    public void setMontoInicial(double montoInicial) {
        if (Double.isNaN(montoInicial) || Double.isInfinite(montoInicial) || montoInicial < 0) {
            throw new IllegalArgumentException("El monto inicial de caja no puede ser negativo.");
        }
        this.montoInicial = redondear(montoInicial);
    }

    public boolean isEstadoAbierta() {
        return estadoAbierta;
    }

    public void setEstadoAbierta(boolean estadoAbierta) {
        this.estadoAbierta = estadoAbierta;
    }

    public List<Venta> getVentas() {
        return Collections.unmodifiableList(ventas);
    }

    public void setVentas(List<Venta> ventas) {
        this.ventas = ventas != null ? new ArrayList<>(ventas) : new ArrayList<>();
    }

    public List<CierreCaja> getCierres() {
        return Collections.unmodifiableList(cierres);
    }

    public void setCierres(List<CierreCaja> cierres) {
        this.cierres = cierres != null ? new ArrayList<>(cierres) : new ArrayList<>();
    }

    public int getIdAperturaActual() {
        return idAperturaActual;
    }

    public void setIdAperturaActual(int idAperturaActual) {
        this.idAperturaActual = idAperturaActual;
    }

    public LocalDateTime getFechaAperturaActual() {
        return fechaAperturaActual;
    }

    public void setFechaAperturaActual(LocalDateTime fechaAperturaActual) {
        this.fechaAperturaActual = fechaAperturaActual;
    }

    public Cajero getCajeroApertura() {
        return cajeroApertura;
    }

    public void setCajeroApertura(Cajero cajeroApertura) {
        this.cajeroApertura = cajeroApertura;
    }

    public void limpiarVentasTurno() {
        this.ventas.clear();
    }

    public void agregarVenta(Venta venta) {
        if (!estadoAbierta) {
            throw new IllegalStateException("No se pueden registrar ventas porque la Caja Nº " + numeroCaja + " está cerrada.");
        }
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula.");
        }
        this.ventas.add(venta);
    }

    public void agregarCierre(CierreCaja cierre) {
        if (cierre != null) {
            this.cierres.add(cierre);
        }
    }

    public double calcularTotalCaja() {
        double total = 0.0;
        for (Venta v : ventas) {
            total += v.getTotalFinal();
        }
        return redondear(total);
    }

    public double calcularTotalEfectivo() {
        return calcularTotalPorMetodo("EFECTIVO");
    }

    public double calcularTotalTarjeta() {
        return calcularTotalPorMetodo("TARJETA");
    }

    public double calcularTotalQR() {
        return calcularTotalPorMetodo("QR");
    }

    public double calcularEfectivoEsperado() {
        return redondear(montoInicial + calcularTotalEfectivo());
    }

    public int getCantidadVentasTurno() {
        return ventas.size();
    }

    private double calcularTotalPorMetodo(String tipo) {
        double total = 0.0;
        for (Venta v : ventas) {
            if (v.getMetodoPago() != null && tipo.equalsIgnoreCase(v.getMetodoPago().obtenerTipo())) {
                total += v.getTotalFinal();
            }
        }
        return redondear(total);
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
