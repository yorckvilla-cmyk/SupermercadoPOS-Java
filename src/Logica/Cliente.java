package Logica;

/**
 * Representa un cliente registrado del supermercado con datos fiscales (NIT y razón social).
 */
public class Cliente extends Persona {

    private static final String REGEX_NIT = "^[0-9]{5,15}$";
    private static final String REGEX_RAZON_SOCIAL = "^[\\p{L}0-9.,\\-&/ ]{2,150}$";
    private static final String REGEX_CONTIENE_ALFANUM = ".*[\\p{L}0-9].*";

    private String nit;
    private String razonSocial;
    private boolean activo;

    public Cliente() {
        this.activo = true;
    }

    public Cliente(int idPersona, String ci, String nombre, String nit, String razonSocial) {
        this(idPersona, ci, nombre, nit, razonSocial, true);
    }

    public Cliente(int idPersona, String ci, String nombre, String nit, String razonSocial, boolean activo) {
        super(idPersona, ci, nombre);
        setNit(nit);
        setRazonSocial(razonSocial);
        this.activo = activo;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        if (nit == null || nit.isBlank()) {
            throw new IllegalArgumentException("El NIT del cliente es obligatorio.");
        }
        String limpio = nit.trim();
        if (!limpio.matches(REGEX_NIT)) {
            throw new IllegalArgumentException("El NIT debe contener estrictamente solo dígitos (entre 5 y 15 cifras).");
        }
        this.nit = limpio;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razón social es obligatoria.");
        }
        String limpio = razonSocial.trim().replaceAll("\\s+", " ");
        if (limpio.length() < 2 || limpio.length() > 150) {
            throw new IllegalArgumentException("La razón social debe tener entre 2 y 150 caracteres.");
        }
        if (!limpio.matches(REGEX_RAZON_SOCIAL) || !limpio.matches(REGEX_CONTIENE_ALFANUM)) {
            throw new IllegalArgumentException(
                    "La razón social solo admite letras, números, espacios y puntuación comercial (.,-&/) y no puede contener solo símbolos.");
        }
        this.razonSocial = limpio;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String obtenerDatosFacturacion() {
        return "NIT: " + nit + " | Razón Social: " + razonSocial;
    }

    @Override
    public String obtenerDatos() {
        return super.obtenerDatos() + " | " + obtenerDatosFacturacion();
    }

    @Override
    public String toString() {
        return nombre + " (NIT: " + nit + ")";
    }
}
