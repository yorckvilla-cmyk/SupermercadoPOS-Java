package Logica;

/**
 * Línea de detalle perteneciente a una Venta, preservando snapshot histórico del producto y precio.
 */
public class DetalleVenta {

    private int idDetalle;
    private Producto producto;
    private int cantidad;
    private double precioUnitario;
    private double subtotalLinea;

    private String codigoProducto;
    private String nombreProducto;

    public DetalleVenta() {
    }

    public DetalleVenta(int idDetalle, Producto producto, int cantidad, double precioUnitario) {
        setIdDetalle(idDetalle);
        setProducto(producto);
        setCantidad(cantidad);
        setPrecioUnitario(precioUnitario);
        calcularSubtotal();
    }

    public DetalleVenta(
            int idDetalle,
            Producto producto,
            String codigoProducto,
            String nombreProducto,
            int cantidad,
            double precioUnitario,
            double subtotalLinea) {
        setIdDetalle(idDetalle);
        this.producto = producto;
        this.codigoProducto = codigoProducto;
        this.nombreProducto = nombreProducto;
        setCantidad(cantidad);
        setPrecioUnitario(precioUnitario);
        this.subtotalLinea = redondear(subtotalLinea);
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        if (idDetalle < 0) {
            throw new IllegalArgumentException("El identificador de detalle no puede ser negativo.");
        }
        this.idDetalle = idDetalle;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("Debe indicar un producto válido para el detalle de venta.");
        }
        this.producto = producto;
        this.codigoProducto = producto.getCodigo();
        this.nombreProducto = producto.getNombre();
    }

    public String getCodigoProducto() {
        return codigoProducto != null ? codigoProducto : (producto != null ? producto.getCodigo() : "");
    }

    public String getNombreProducto() {
        return nombreProducto != null ? nombreProducto : (producto != null ? producto.getNombre() : "");
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser un número entero mayor a cero.");
        }
        this.cantidad = cantidad;
        calcularSubtotal();
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        if (Double.isNaN(precioUnitario) || Double.isInfinite(precioUnitario) || precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario del detalle debe ser mayor a cero.");
        }
        this.precioUnitario = redondear(precioUnitario);
        calcularSubtotal();
    }

    public double getSubtotalLinea() {
        return subtotalLinea;
    }

    public double calcularSubtotal() {
        this.subtotalLinea = redondear(this.cantidad * this.precioUnitario);
        return this.subtotalLinea;
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
