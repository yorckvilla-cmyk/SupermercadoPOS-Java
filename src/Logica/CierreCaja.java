package Logica;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Representa un arqueo o cierre de caja definitivo, imprimible y respaldable en formato binario (.dat).
 */
public class CierreCaja implements IImprimible {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private int idCierre;
    private LocalDateTime fechaCierre;
    private double totalEfectivo;
    private double totalTarjeta;
    private double totalQR;
    private double totalGeneral;

    private int idApertura;
    private int numeroCaja = 1;
    private String nombreCajero = "Sin asignar";
    private LocalDateTime fechaApertura;
    private double montoInicial;
    private double efectivoEsperado;
    private int cantidadVentas;
    private boolean esArqueoEnVivo;
    private String nombreSupermercado = "SUPERMERCADO POS BOLIVIA";

    public CierreCaja() {
        this.fechaCierre = LocalDateTime.now();
    }

    public CierreCaja(int idCierre, LocalDateTime fechaCierre, double totalEfectivo, double totalTarjeta, double totalQR) {
        setIdCierre(idCierre);
        setFechaCierre(fechaCierre);
        setTotalEfectivo(totalEfectivo);
        setTotalTarjeta(totalTarjeta);
        setTotalQR(totalQR);
        calcularArqueo();
    }

    public int getIdCierre() {
        return idCierre;
    }

    public void setIdCierre(int idCierre) {
        if (idCierre < 0) {
            throw new IllegalArgumentException("El identificador del cierre no puede ser negativo.");
        }
        this.idCierre = idCierre;
    }

    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(LocalDateTime fechaCierre) {
        this.fechaCierre = fechaCierre != null ? fechaCierre : LocalDateTime.now();
    }

    public double getTotalEfectivo() {
        return totalEfectivo;
    }

    public void setTotalEfectivo(double totalEfectivo) {
        if (totalEfectivo < 0) {
            throw new IllegalArgumentException("El total en efectivo no puede ser negativo.");
        }
        this.totalEfectivo = redondear(totalEfectivo);
    }

    public double getTotalTarjeta() {
        return totalTarjeta;
    }

    public void setTotalTarjeta(double totalTarjeta) {
        if (totalTarjeta < 0) {
            throw new IllegalArgumentException("El total con tarjeta no puede ser negativo.");
        }
        this.totalTarjeta = redondear(totalTarjeta);
    }

    public double getTotalQR() {
        return totalQR;
    }

    public void setTotalQR(double totalQR) {
        if (totalQR < 0) {
            throw new IllegalArgumentException("El total con QR no puede ser negativo.");
        }
        this.totalQR = redondear(totalQR);
    }

    public double getTotalGeneral() {
        return totalGeneral;
    }

    public void setTotalGeneral(double totalGeneral) {
        this.totalGeneral = redondear(totalGeneral);
    }

    public int getIdApertura() {
        return idApertura;
    }

    public void setIdApertura(int idApertura) {
        this.idApertura = idApertura;
    }

    public int getNumeroCaja() {
        return numeroCaja;
    }

    public void setNumeroCaja(int numeroCaja) {
        this.numeroCaja = numeroCaja;
    }

    public String getNombreCajero() {
        return nombreCajero;
    }

    public void setNombreCajero(String nombreCajero) {
        if (nombreCajero != null && !nombreCajero.isBlank()) {
            this.nombreCajero = nombreCajero.trim();
        }
    }

    public LocalDateTime getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(LocalDateTime fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public double getMontoInicial() {
        return montoInicial;
    }

    public void setMontoInicial(double montoInicial) {
        if (montoInicial < 0) {
            throw new IllegalArgumentException("El monto inicial no puede ser negativo.");
        }
        this.montoInicial = redondear(montoInicial);
    }

    public double getEfectivoEsperado() {
        return efectivoEsperado;
    }

    public void setEfectivoEsperado(double efectivoEsperado) {
        this.efectivoEsperado = redondear(efectivoEsperado);
    }

    public int getCantidadVentas() {
        return cantidadVentas;
    }

    public void setCantidadVentas(int cantidadVentas) {
        if (cantidadVentas < 0) {
            throw new IllegalArgumentException("La cantidad de ventas no puede ser negativa.");
        }
        this.cantidadVentas = cantidadVentas;
    }

    public boolean isEsArqueoEnVivo() {
        return esArqueoEnVivo;
    }

    public void setEsArqueoEnVivo(boolean esArqueoEnVivo) {
        this.esArqueoEnVivo = esArqueoEnVivo;
    }

    public String getNombreSupermercado() {
        return nombreSupermercado;
    }

    public void setNombreSupermercado(String nombreSupermercado) {
        if (nombreSupermercado != null && !nombreSupermercado.isBlank()) {
            this.nombreSupermercado = nombreSupermercado.trim();
        }
    }

    public double getTotalTarjetaYQR() {
        return redondear(totalTarjeta + totalQR);
    }

    public double calcularArqueo() {
        this.totalGeneral = redondear(totalEfectivo + totalTarjeta + totalQR);
        this.efectivoEsperado = redondear(montoInicial + totalEfectivo);
        return this.efectivoEsperado;
    }

    @Override
    public String generarFormatoTexto() {
        calcularArqueo();
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================\n");
        sb.append("              ").append(nombreSupermercado).append("\n");
        sb.append(esArqueoEnVivo
                ? "             ARQUEO PARCIAL DE TURNO EN CURSO\n"
                : "                 ACTA DE CIERRE DE CAJA\n");
        sb.append("==========================================================\n");
        if (!esArqueoEnVivo && idCierre > 0) {
            sb.append("N° CIERRE         : #").append(idCierre).append("\n");
        }
        sb.append("CAJA              : Caja Nº ").append(numeroCaja).append("\n");
        sb.append("CAJERO RESPONSABLE: ").append(nombreCajero).append("\n");
        sb.append("FECHA APERTURA    : ").append(fechaApertura != null ? fechaApertura.format(FORMATO_FECHA_HORA) : "-").append("\n");
        sb.append(esArqueoEnVivo ? "CONSULTA EN VIVO  : " : "FECHA CIERRE      : ")
          .append(fechaCierre != null ? fechaCierre.format(FORMATO_FECHA_HORA) : "-").append("\n");
        sb.append("CANTIDAD VENTAS   : ").append(cantidadVentas).append("\n");
        sb.append("----------------------------------------------------------\n");
        sb.append(String.format("%-38s %18s%n", "Fondo inicial de apertura:", formatearBs(montoInicial)));
        sb.append(String.format("%-38s %18s%n", "Ventas en EFECTIVO:", formatearBs(totalEfectivo)));
        sb.append(String.format("%-38s %18s%n", "Ventas con TARJETA:", formatearBs(totalTarjeta)));
        sb.append(String.format("%-38s %18s%n", "Ventas con QR:", formatearBs(totalQR)));
        sb.append(String.format("%-38s %18s%n", "Subtotal Tarjeta + QR:", formatearBs(getTotalTarjetaYQR())));
        sb.append("----------------------------------------------------------\n");
        sb.append(String.format("%-38s %18s%n", "TOTAL GENERAL VENDIDO:", formatearBs(totalGeneral)));
        sb.append(String.format("%-38s %18s%n", "EFECTIVO ESPERADO EN CAJA:", formatearBs(efectivoEsperado)));
        sb.append("==========================================================\n");
        return sb.toString();
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    private static String formatearBs(double monto) {
        return String.format(Locale.US, "Bs %.2f", redondear(monto));
    }
}
