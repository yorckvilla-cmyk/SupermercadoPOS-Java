package Logica;

import java.time.LocalDateTime;

/**
 * Representa un cajero habilitado para operar la caja y emitir ventas.
 */
public class Cajero extends Persona {

    private static final String REGEX_CODIGO_EMPLEADO = "^[A-Za-z0-9-]{3,20}$";

    private String codigoEmpleado;
    private String turno;
    private boolean activo;

    public Cajero() {
        this.activo = true;
    }

    public Cajero(int idPersona, String ci, String nombre, String codigoEmpleado, String turno) {
        this(idPersona, ci, nombre, codigoEmpleado, turno, true);
    }

    public Cajero(int idPersona, String ci, String nombre, String codigoEmpleado, String turno, boolean activo) {
        super(idPersona, ci, nombre);
        setCodigoEmpleado(codigoEmpleado);
        setTurno(turno);
        this.activo = activo;
    }

    public String getCodigoEmpleado() {
        return codigoEmpleado;
    }

    public void setCodigoEmpleado(String codigoEmpleado) {
        if (codigoEmpleado == null || codigoEmpleado.isBlank()) {
            throw new IllegalArgumentException("El código de empleado es obligatorio.");
        }
        String limpio = codigoEmpleado.trim().toUpperCase();
        if (!limpio.matches(REGEX_CODIGO_EMPLEADO)) {
            throw new IllegalArgumentException(
                    "El código de empleado debe ser alfanumérico con guion sin espacios (entre 3 y 20 caracteres, ej. CAJ-001).");
        }
        this.codigoEmpleado = limpio;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        if (turno == null || turno.isBlank()) {
            throw new IllegalArgumentException("El turno del cajero es obligatorio.");
        }
        this.turno = turno.trim();
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void abrirCaja(Caja caja, double montoInicial) {
        if (caja == null) {
            throw new IllegalArgumentException("Debe especificar una caja válida para abrir.");
        }
        if (caja.isEstadoAbierta()) {
            throw new IllegalStateException("La Caja Nº " + caja.getNumeroCaja() + " ya se encuentra abierta.");
        }
        if (montoInicial < 0) {
            throw new IllegalArgumentException("El monto inicial de caja no puede ser negativo.");
        }
        caja.setMontoInicial(montoInicial);
        caja.setEstadoAbierta(true);
        caja.setCajeroApertura(this);
        caja.setFechaAperturaActual(LocalDateTime.now());
        caja.limpiarVentasTurno();
    }

    public CierreCaja cerrarCaja(Caja caja) {
        if (caja == null) {
            throw new IllegalArgumentException("Debe especificar una caja válida para cerrar.");
        }
        if (!caja.isEstadoAbierta()) {
            throw new IllegalStateException("La Caja Nº " + caja.getNumeroCaja() + " ya se encuentra cerrada.");
        }

        CierreCaja cierre = new CierreCaja(
                0,
                LocalDateTime.now(),
                caja.calcularTotalEfectivo(),
                caja.calcularTotalTarjeta(),
                caja.calcularTotalQR()
        );
        cierre.setIdApertura(caja.getIdAperturaActual());
        cierre.setNumeroCaja(caja.getNumeroCaja());
        cierre.setNombreCajero(this.nombre);
        cierre.setFechaApertura(caja.getFechaAperturaActual());
        cierre.setMontoInicial(caja.getMontoInicial());
        cierre.setCantidadVentas(caja.getCantidadVentasTurno());
        cierre.setEsArqueoEnVivo(false);
        cierre.calcularArqueo();

        caja.agregarCierre(cierre);
        caja.setEstadoAbierta(false);
        return cierre;
    }

    @Override
    public String obtenerDatos() {
        return super.obtenerDatos() + " | Emp: " + codigoEmpleado + " | Turno: " + turno;
    }

    @Override
    public String toString() {
        return nombre + " (" + codigoEmpleado + " - " + turno + ")";
    }
}
