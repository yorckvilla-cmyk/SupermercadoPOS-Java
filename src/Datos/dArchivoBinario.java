package Datos;

import Logica.CierreCaja;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Persistencia binaria (.dat) con DataOutputStream y DataInputStream
 * para configuracion-caja.dat y cierres/cierre-<id>.dat.
 * Directorio base: %USERPROFILE%\SupermercadoPOS (sobreescribible con -Dpos.dir).
 */
public class dArchivoBinario {

    private static final int VERSION_FORMATO = 1;

    public Path obtenerDirectorioBase() {
        String custom = System.getProperty("pos.dir");
        if (custom != null && !custom.isBlank()) {
            return Path.of(custom.trim());
        }
        return Path.of(System.getProperty("user.home"), "SupermercadoPOS");
    }

    public Path obtenerRutaConfiguracionCaja() {
        return obtenerDirectorioBase().resolve("configuracion-caja.dat");
    }

    public Path obtenerRutaCierre(int idCierre) {
        return obtenerDirectorioBase().resolve("cierres").resolve("cierre-" + idCierre + ".dat");
    }

    public Path guardarConfiguracionCaja(
            int numeroCaja,
            boolean abierta,
            double montoInicial,
            String nombreCajero,
            LocalDateTime fechaActualizacion) {

        Path ruta = obtenerRutaConfiguracionCaja();
        try {
            Files.createDirectories(ruta.getParent());
            try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(ruta.toFile()))) {
                dos.writeInt(VERSION_FORMATO);
                dos.writeInt(numeroCaja);
                dos.writeBoolean(abierta);
                dos.writeDouble(montoInicial);
                dos.writeUTF(nombreCajero != null ? nombreCajero : "Sin asignar");
                dos.writeUTF(fechaActualizacion != null ? fechaActualizacion.toString() : LocalDateTime.now().toString());
            }
            return ruta;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el archivo binario configuracion-caja.dat: " + e.getMessage(), e);
        }
    }

    public String[] leerConfiguracionCaja() {
        Path ruta = obtenerRutaConfiguracionCaja();
        if (!Files.exists(ruta)) {
            return null;
        }
        try (DataInputStream dis = new DataInputStream(new FileInputStream(ruta.toFile()))) {
            int version = dis.readInt();
            if (version != VERSION_FORMATO) {
                throw new IllegalStateException(
                        "Formato incompatible en configuracion-caja.dat (versión detectada: " + version + ").");
            }
            int numeroCaja = dis.readInt();
            boolean abierta = dis.readBoolean();
            double montoInicial = dis.readDouble();
            String nombreCajero = dis.readUTF();
            String fechaIso = dis.readUTF();
            if (numeroCaja <= 0 || Double.isNaN(montoInicial) || Double.isInfinite(montoInicial)) {
                throw new IllegalStateException("Datos corruptos en configuracion-caja.dat.");
            }
            LocalDateTime.parse(fechaIso);
            return new String[]{
                    String.valueOf(version),
                    String.valueOf(numeroCaja),
                    String.valueOf(abierta),
                    String.valueOf(montoInicial),
                    nombreCajero,
                    fechaIso,
                    ruta.toAbsolutePath().toString()
            };
        } catch (IOException | DateTimeParseException | IllegalArgumentException e) {
            throw new IllegalStateException("No se pudo leer el archivo binario configuracion-caja.dat: " + e.getMessage(), e);
        }
    }

    public Path guardarCierre(CierreCaja cierre) {
        if (cierre == null || cierre.getIdCierre() <= 0) {
            throw new IllegalArgumentException("El cierre de caja debe tener un identificador válido para respaldarse.");
        }
        Path ruta = obtenerRutaCierre(cierre.getIdCierre());
        try {
            Files.createDirectories(ruta.getParent());
            try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(ruta.toFile()))) {
                dos.writeInt(VERSION_FORMATO);
                dos.writeInt(cierre.getIdCierre());
                dos.writeInt(cierre.getIdApertura());
                dos.writeInt(cierre.getNumeroCaja());
                dos.writeUTF(cierre.getNombreCajero() != null ? cierre.getNombreCajero() : "Sin cajero");
                dos.writeUTF(cierre.getFechaApertura() != null ? cierre.getFechaApertura().toString() : "");
                dos.writeUTF(cierre.getFechaCierre() != null ? cierre.getFechaCierre().toString() : LocalDateTime.now().toString());
                dos.writeDouble(cierre.getMontoInicial());
                dos.writeDouble(cierre.getTotalEfectivo());
                dos.writeDouble(cierre.getTotalTarjeta());
                dos.writeDouble(cierre.getTotalQR());
                dos.writeDouble(cierre.getTotalGeneral());
                dos.writeDouble(cierre.getEfectivoEsperado());
                dos.writeInt(cierre.getCantidadVentas());
            }
            return ruta;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el respaldo binario del cierre: " + e.getMessage(), e);
        }
    }

    public CierreCaja leerCierre(int idCierre, String nombreSupermercado) {
        Path ruta = obtenerRutaCierre(idCierre);
        if (!Files.exists(ruta)) {
            throw new IllegalArgumentException(
                    "No existe el archivo de respaldo binario para el cierre #" + idCierre
                            + " en: " + ruta.toAbsolutePath());
        }
        try (DataInputStream dis = new DataInputStream(new FileInputStream(ruta.toFile()))) {
            int version = dis.readInt();
            if (version != VERSION_FORMATO) {
                throw new IllegalStateException(
                        "El archivo de cierre #" + idCierre + " tiene un formato incompatible (versión " + version + ").");
            }
            int idLeido = dis.readInt();
            int idApertura = dis.readInt();
            int numeroCaja = dis.readInt();
            String nombreCajero = dis.readUTF();
            String fechaAperturaStr = dis.readUTF();
            String fechaCierreStr = dis.readUTF();
            double montoInicial = dis.readDouble();
            double totalEfectivo = dis.readDouble();
            double totalTarjeta = dis.readDouble();
            double totalQR = dis.readDouble();
            double totalGeneral = dis.readDouble();
            double efectivoEsperado = dis.readDouble();
            int cantidadVentas = dis.readInt();

            LocalDateTime fechaApertura = fechaAperturaStr.isBlank() ? null : LocalDateTime.parse(fechaAperturaStr);
            LocalDateTime fechaCierre = fechaCierreStr.isBlank() ? LocalDateTime.now() : LocalDateTime.parse(fechaCierreStr);

            CierreCaja cierre = new CierreCaja(idLeido, fechaCierre, totalEfectivo, totalTarjeta, totalQR);
            cierre.setIdApertura(idApertura);
            cierre.setNumeroCaja(numeroCaja);
            cierre.setNombreCajero(nombreCajero);
            cierre.setFechaApertura(fechaApertura);
            cierre.setMontoInicial(montoInicial);
            cierre.setTotalGeneral(totalGeneral);
            cierre.setEfectivoEsperado(efectivoEsperado);
            cierre.setCantidadVentas(cantidadVentas);
            cierre.setEsArqueoEnVivo(false);
            cierre.setNombreSupermercado(nombreSupermercado);
            return cierre;
        } catch (IOException | DateTimeParseException | IllegalArgumentException e) {
            throw new IllegalStateException("Error al leer el respaldo binario del cierre #" + idCierre + ": " + e.getMessage(), e);
        }
    }
}
