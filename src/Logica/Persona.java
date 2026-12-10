package Logica;

/**
 * Clase base abstracta para personas del dominio (Cliente y Cajero).
 */
public abstract class Persona {

    private static final String REGEX_CI = "^[0-9]{5,10}(-[0-9][A-Z])?$";
    private static final String REGEX_NOMBRE = "^[\\p{L}]+(\\s+[\\p{L}]+)*$";

    protected int idPersona;
    protected String ci;
    protected String nombre;

    protected Persona() {
    }

    protected Persona(int idPersona, String ci, String nombre) {
        this.idPersona = idPersona;
        setCi(ci);
        setNombre(nombre);
    }

    public int getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(int idPersona) {
        if (idPersona < 0) {
            throw new IllegalArgumentException("El identificador de persona no puede ser negativo.");
        }
        this.idPersona = idPersona;
    }

    public String getCi() {
        return ci;
    }

    public void setCi(String ci) {
        if (ci == null || ci.isBlank()) {
            throw new IllegalArgumentException("El CI es obligatorio.");
        }
        String limpio = ci.trim();
        if (!limpio.matches(REGEX_CI)) {
            throw new IllegalArgumentException(
                    "El CI debe tener entre 5 y 10 dígitos, opcionalmente con complemento boliviano (ej. 10925362 o 10925362-1A).");
        }
        this.ci = limpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        String limpio = nombre.trim().replaceAll("\\s+", " ");
        if (limpio.length() < 2 || limpio.length() > 120) {
            throw new IllegalArgumentException("El nombre debe tener entre 2 y 120 caracteres.");
        }
        if (!limpio.matches(REGEX_NOMBRE)) {
            throw new IllegalArgumentException(
                    "El nombre solo puede contener letras (incluyendo acentos y ñ) y espacios; no se permiten números ni símbolos.");
        }
        this.nombre = limpio;
    }

    public String obtenerDatos() {
        return "CI: " + ci + " | " + nombre;
    }
}
