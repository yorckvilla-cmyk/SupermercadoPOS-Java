package Logica;

/**
 * Entidad de dominio Producto del supermercado.
 */
public class Producto {

    private static final String REGEX_CODIGO_BARRAS = "^[0-9]{8,13}$";
    private static final String REGEX_NOMBRE_PRODUCTO = "^[\\p{L}0-9.\\-%/() ]{2,150}$";
    private static final String REGEX_CONTIENE_LETRA = ".*[\\p{L}].*";

    private int idProducto;
    private String codigo;
    private String nombre;
    private double precioUnitario;
    private int stock;
    private boolean activo;

    public Producto() {
        this.activo = true;
    }

    public Producto(int idProducto, String codigo, String nombre, double precioUnitario, int stock) {
        this(idProducto, codigo, nombre, precioUnitario, stock, true);
    }

    public Producto(int idProducto, String codigo, String nombre, double precioUnitario, int stock, boolean activo) {
        setIdProducto(idProducto);
        setCodigo(codigo);
        setNombre(nombre);
        setPrecioUnitario(precioUnitario);
        setStock(stock);
        this.activo = activo;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        if (idProducto < 0) {
            throw new IllegalArgumentException("El identificador del producto no puede ser negativo.");
        }
        this.idProducto = idProducto;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de barras del producto es obligatorio.");
        }
        String limpio = codigo.trim();
        if (!limpio.matches(REGEX_CODIGO_BARRAS)) {
            throw new IllegalArgumentException(
                    "El código de barras debe contener estrictamente solo números (entre 8 y 13 dígitos, sin letras ni símbolos).");
        }
        this.codigo = limpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        String limpio = nombre.trim().replaceAll("\\s+", " ");
        if (limpio.length() < 2 || limpio.length() > 150) {
            throw new IllegalArgumentException("El nombre del producto debe tener entre 2 y 150 caracteres.");
        }
        if (!limpio.matches(REGEX_NOMBRE_PRODUCTO) || !limpio.matches(REGEX_CONTIENE_LETRA)) {
            throw new IllegalArgumentException(
                    "El nombre del producto debe contener al menos una letra y solo admite letras, números, espacios y signos de medida (. - % / ( )).");
        }
        this.nombre = limpio;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        if (Double.isNaN(precioUnitario) || Double.isInfinite(precioUnitario) || precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor a Bs 0.00.");
        }
        this.precioUnitario = Math.round(precioUnitario * 100.0) / 100.0;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        this.stock = stock;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean verificarStock(int cantidad) {
        return cantidad > 0 && this.stock >= cantidad;
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor a cero.");
        }
        if (!verificarStock(cantidad)) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para '" + nombre + "'. Disponible: " + stock + ", solicitado: " + cantidad + ".");
        }
        this.stock -= cantidad;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
