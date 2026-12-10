package Presentacion;

import Logica.Producto;
import Logica.SistemaPOS;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Diálogo modal para alta y edición de un Producto.
 * Delega toda validación y parseo numérico a Logica.SistemaPOS.
 */
public class pProducto extends JDialog {

    private static final long serialVersionUID = 1L;

    private final SistemaPOS sistema;
    private final Producto productoExistente;
    private boolean guardado;

    private final JTextField txtCodigo;
    private final JTextField txtNombre;
    private final JTextField txtPrecio;
    private final JTextField txtStock;

    public pProducto(Window owner, SistemaPOS sistema, Producto productoExistente) {
        super(owner, productoExistente == null ? "Nuevo producto" : "Editar producto", ModalityType.APPLICATION_MODAL);
        this.sistema = sistema;
        this.productoExistente = productoExistente;

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(pUtil.CANVAS_BG);
        root.setBorder(new EmptyBorder(18, 20, 16, 20));

        JPanel form = pUtil.crearTarjeta(new GridBagLayout());

        txtCodigo = pUtil.crearCampoTextoMonoespaciado(24);
        txtNombre = pUtil.crearCampoTexto(24);
        txtPrecio = pUtil.crearCampoTextoMonoespaciado(24);
        txtStock = pUtil.crearCampoTextoMonoespaciado(24);

        if (productoExistente != null) {
            txtCodigo.setText(productoExistente.getCodigo());
            txtNombre.setText(productoExistente.getNombre());
            txtPrecio.setText(String.valueOf(productoExistente.getPrecioUnitario()));
            txtStock.setText(String.valueOf(productoExistente.getStock()));
        }

        agregarFila(form, 0, "Código de barras (8 a 13 dígitos) *", txtCodigo);
        agregarFila(form, 1, "Nombre del producto *", txtNombre);
        agregarFila(form, 2, "Precio unitario (Bs) *", txtPrecio);
        agregarFila(form, 3, "Stock disponible *", txtStock);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        JButton btnCancelar = pUtil.crearBotonSecundario("Cancelar");
        JButton btnGuardar = pUtil.crearBotonExito("Guardar");

        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardar());

        botones.add(btnCancelar);
        botones.add(btnGuardar);

        root.add(form, BorderLayout.CENTER);
        root.add(botones, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btnGuardar);

        pack();
        int ancho = Math.max(460, getWidth());
        int alto = Math.max(390, getHeight());
        setMinimumSize(new Dimension(ancho, alto));
        setSize(ancho, alto);
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void agregarFila(JPanel panel, int fila, String etiqueta, JTextField campo) {
        GridBagConstraints gbcLbl = new GridBagConstraints();
        gbcLbl.gridx = 0;
        gbcLbl.gridy = fila * 2;
        gbcLbl.weightx = 1.0;
        gbcLbl.fill = GridBagConstraints.HORIZONTAL;
        gbcLbl.anchor = GridBagConstraints.WEST;
        gbcLbl.insets = new Insets(fila == 0 ? 0 : 10, 0, 4, 0);
        panel.add(pUtil.crearEtiquetaCampo(etiqueta), gbcLbl);

        GridBagConstraints gbcCampo = new GridBagConstraints();
        gbcCampo.gridx = 0;
        gbcCampo.gridy = fila * 2 + 1;
        gbcCampo.weightx = 1.0;
        gbcCampo.fill = GridBagConstraints.HORIZONTAL;
        gbcCampo.insets = new Insets(0, 0, 0, 0);
        panel.add(campo, gbcCampo);
    }

    private void guardar() {
        Integer id = productoExistente != null ? productoExistente.getIdProducto() : null;
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        String precio = txtPrecio.getText();
        String stock = txtStock.getText();

        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.guardarProducto(id, codigo, nombre, precio, stock),
                p -> {
                    this.guardado = true;
                    pUtil.mostrarInfo(this, "Producto guardado",
                            "El producto '" + p.getNombre() + "' se guardó correctamente.");
                    dispose();
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    public boolean isGuardado() {
        return guardado;
    }
}
