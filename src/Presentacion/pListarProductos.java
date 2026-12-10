package Presentacion;

import Logica.Producto;
import Logica.SistemaPOS;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Vista de administración del catálogo de Productos.
 */
public class pListarProductos extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaPOS sistema;
    private final JTextField txtBuscar;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private List<Producto> productosMostrados;

    public pListarProductos(SistemaPOS sistema) {
        this.sistema = sistema;
        this.productosMostrados = new ArrayList<>();

        setLayout(new BorderLayout(0, 14));
        setBackground(pUtil.CANVAS_BG);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        // Barra superior: búsqueda + acciones de función única
        JPanel barra = pUtil.crearTarjeta(new BorderLayout(12, 8));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelBusqueda.setOpaque(false);
        txtBuscar = pUtil.crearCampoTexto(24);
        txtBuscar.putClientProperty("JTextField.placeholderText", "Código o nombre...");
        JButton btnBuscar = pUtil.crearBotonPrimario("Buscar");
        JButton btnLimpiar = pUtil.crearBotonSecundario("Limpiar");
        JButton btnRefrescar = pUtil.crearBotonSecundario("Refrescar");

        panelBusqueda.add(pUtil.crearEtiquetaCampo("Filtro:"));
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnLimpiar);
        panelBusqueda.add(btnRefrescar);

        JPanel panelCrud = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelCrud.setOpaque(false);
        JButton btnNuevo = pUtil.crearBotonExito("Nuevo");
        JButton btnEditar = pUtil.crearBotonPrimario("Editar");
        JButton btnEliminar = pUtil.crearBotonPeligro("Eliminar");

        panelCrud.add(btnNuevo);
        panelCrud.add(btnEditar);
        panelCrud.add(btnEliminar);

        barra.add(panelBusqueda, BorderLayout.WEST);
        barra.add(panelCrud, BorderLayout.EAST);

        // Tabla principal ordenable
        modelo = pUtil.crearModeloSoloLectura("ID", "Código de barras", "Producto", "Precio unitario", "Stock");
        tabla = pUtil.crearTablaEstilizada(modelo, true);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(55);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(320);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(90);
        pUtil.aplicarColumnaMonoespaciada(tabla, 0);
        pUtil.aplicarColumnaMonoespaciada(tabla, 1);
        pUtil.alinearColumnaDerecha(tabla, 3);
        pUtil.alinearColumnaDerecha(tabla, 4);

        JPanel tarjetaTabla = pUtil.crearTarjeta(new BorderLayout());
        tarjetaTabla.add(pUtil.envolverScroll(tabla), BorderLayout.CENTER);

        add(barra, BorderLayout.NORTH);
        add(tarjetaTabla, BorderLayout.CENTER);

        // Eventos
        btnBuscar.addActionListener(e -> cargarProductos(txtBuscar.getText()));
        txtBuscar.addActionListener(e -> cargarProductos(txtBuscar.getText()));
        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            cargarProductos("");
        });
        btnRefrescar.addActionListener(e -> cargarProductos(txtBuscar.getText()));
        btnNuevo.addActionListener(e -> abrirModal(null));
        btnEditar.addActionListener(e -> editarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarSeleccionado();
                }
            }
        });
    }

    public void recargarDatos() {
        cargarProductos(txtBuscar.getText());
    }

    private void cargarProductos(String filtro) {
        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.buscarProductos(filtro),
                lista -> {
                    productosMostrados = new ArrayList<>(lista);
                    modelo.setRowCount(0);
                    for (Producto p : productosMostrados) {
                        modelo.addRow(new Object[]{
                                p.getIdProducto(),
                                p.getCodigo(),
                                p.getNombre(),
                                sistema.formatearMoneda(p.getPrecioUnitario()),
                                p.getStock()
                        });
                    }
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private Producto obtenerSeleccionado() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return null;
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        return productosMostrados.get(filaModelo);
    }

    private void abrirModal(Producto existente) {
        pProducto dialogo = new pProducto(pUtil.obtenerVentanaPadre(this), sistema, existente);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            cargarProductos(txtBuscar.getText());
        }
    }

    private void editarSeleccionado() {
        Producto seleccionado = obtenerSeleccionado();
        if (seleccionado == null) {
            pUtil.mostrarAdvertencia(this, "Selección requerida", "Seleccione un producto de la tabla para editar.");
            return;
        }
        abrirModal(seleccionado);
    }

    private void eliminarSeleccionado() {
        Producto seleccionado = obtenerSeleccionado();
        if (seleccionado == null) {
            pUtil.mostrarAdvertencia(this, "Selección requerida", "Seleccione un producto de la tabla para eliminar.");
            return;
        }
        boolean confirmado = pUtil.confirmar(
                this,
                "Confirmar baja de producto",
                "¿Desea dar de baja el producto '" + seleccionado.getNombre() + "' (" + seleccionado.getCodigo() + ")?"
        );
        if (!confirmado) {
            return;
        }
        pUtil.ejecutarEnFondo(
                this,
                () -> {
                    sistema.eliminarProducto(seleccionado.getIdProducto());
                    return null;
                },
                ok -> {
                    pUtil.mostrarInfo(this, "Producto dado de baja", "El producto fue dado de baja correctamente.");
                    cargarProductos(txtBuscar.getText());
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }
}
