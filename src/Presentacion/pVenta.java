package Presentacion;

import Logica.Cajero;
import Logica.Cliente;
import Logica.DetalleVenta;
import Logica.Producto;
import Logica.SistemaPOS;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Vista principal del Punto de Venta (POS).
 * Delega el 100% de cálculos en vivo, validaciones de stock, descuentos y pagos a Logica.SistemaPOS.
 */
public class pVenta extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String SIN_CLIENTE_ETIQUETA = "Sin cliente (ticket)";

    private final SistemaPOS sistema;
    private final Runnable onEstadoCajaCambio;

    private final JComboBox<Cajero> cmbCajero;
    private final JComboBox<Object> cmbCliente;
    private final JComboBox<String> cmbTipoComprobante;

    private final JTextField txtCodigoBarras;
    private final JTextField txtCantidad;
    private final DefaultTableModel modeloCarrito;
    private final JTable tablaCarrito;

    private final JComboBox<String> cmbTipoDescuento;
    private final JTextField txtValorDescuento;

    private final JComboBox<String> cmbMetodoPago;
    private final CardLayout cardPagoLayout;
    private final JPanel panelCamposPago;

    // Campos dinámicos por método de pago
    private final JTextField txtMontoRecibido;
    private final JLabel lblCambioValor;
    private final JTextField txtUltimos4;
    private final JComboBox<String> cmbTipoTarjeta;
    private final JTextField txtNumAutorizacion;
    private final JTextField txtCodTransaccion;
    private final JTextField txtBancoOrigen;

    // Resumen en vivo (valores provistos por SistemaPOS.calcularTotalesPreview)
    private final JLabel lblSubtotalValor;
    private final JLabel lblDescuentoValor;
    private final JLabel lblTotalValor;
    private final JLabel lblAvisoPreview;

    public pVenta(SistemaPOS sistema, Runnable onEstadoCajaCambio) {
        this.sistema = sistema;
        this.onEstadoCajaCambio = onEstadoCajaCambio;

        setLayout(new BorderLayout(0, 12));
        setBackground(pUtil.CANVAS_BG);
        setBorder(new EmptyBorder(14, 18, 14, 18));

        // =====================================================================
        // SECCIÓN SUPERIOR: DATOS DE VENTA + ENTRADA DE CÓDIGO DE BARRAS
        // =====================================================================
        JPanel superior = new JPanel(new BorderLayout(0, 10));
        superior.setOpaque(false);

        JPanel cardDatosVenta = pUtil.crearTarjeta();
        cardDatosVenta.setLayout(new GridLayout(1, 3, 14, 0));

        cmbCajero = pUtil.crearComboBox();
        cmbCliente = pUtil.crearComboBox();
        cmbTipoComprobante = pUtil.crearComboBox();
        cmbTipoComprobante.addItem("Ticket");
        cmbTipoComprobante.addItem("Factura");

        cardDatosVenta.add(pUtil.crearPanelFilaFormulario("Cajero *", cmbCajero));
        cardDatosVenta.add(pUtil.crearPanelFilaFormulario("Cliente (obligatorio para Factura)", cmbCliente));
        cardDatosVenta.add(pUtil.crearPanelFilaFormulario("Tipo de comprobante *", cmbTipoComprobante));

        JPanel cardEscaneo = pUtil.crearTarjeta(new BorderLayout(10, 6));
        JPanel izqEscaneo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izqEscaneo.setOpaque(false);

        txtCodigoBarras = pUtil.crearCampoTextoMonoespaciado(18);
        txtCantidad = pUtil.crearCampoTextoMonoespaciado(5);
        txtCantidad.setText("1");

        JButton btnAgregar = pUtil.crearBotonPrimario("Agregar");
        JButton btnBuscarCatalogo = pUtil.crearBotonSecundario("Buscar en catálogo");
        JButton btnQuitarItem = pUtil.crearBotonPeligro("Quitar ítem");

        izqEscaneo.add(pUtil.crearEtiquetaCampo("Código de barras:"));
        izqEscaneo.add(txtCodigoBarras);
        izqEscaneo.add(pUtil.crearEtiquetaCampo("Cantidad:"));
        izqEscaneo.add(txtCantidad);
        izqEscaneo.add(btnAgregar);
        izqEscaneo.add(btnBuscarCatalogo);

        JPanel derEscaneo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        derEscaneo.setOpaque(false);
        derEscaneo.add(btnQuitarItem);

        cardEscaneo.add(izqEscaneo, BorderLayout.WEST);
        cardEscaneo.add(derEscaneo, BorderLayout.EAST);

        superior.add(cardDatosVenta, BorderLayout.NORTH);
        superior.add(cardEscaneo, BorderLayout.SOUTH);

        // =====================================================================
        // SECCIÓN CENTRAL: TABLA DE CARRITO
        // =====================================================================
        modeloCarrito = pUtil.crearModeloSoloLectura("Código", "Producto", "Cantidad", "Precio unit.", "Subtotal");
        tablaCarrito = pUtil.crearTablaEstilizada(modeloCarrito, false);
        tablaCarrito.getColumnModel().getColumn(0).setPreferredWidth(135);
        tablaCarrito.getColumnModel().getColumn(1).setPreferredWidth(320);
        tablaCarrito.getColumnModel().getColumn(2).setPreferredWidth(85);
        tablaCarrito.getColumnModel().getColumn(3).setPreferredWidth(115);
        tablaCarrito.getColumnModel().getColumn(4).setPreferredWidth(120);
        pUtil.aplicarColumnaMonoespaciada(tablaCarrito, 0);
        pUtil.alinearColumnaDerecha(tablaCarrito, 2);
        pUtil.alinearColumnaDerecha(tablaCarrito, 3);
        pUtil.alinearColumnaDerecha(tablaCarrito, 4);

        JPanel cardCarrito = pUtil.crearTarjeta(new BorderLayout(0, 6));
        cardCarrito.add(pUtil.crearTituloSeccion("Detalle del carrito de compra"), BorderLayout.NORTH);
        cardCarrito.add(pUtil.envolverScroll(tablaCarrito), BorderLayout.CENTER);

        // =====================================================================
        // SECCIÓN INFERIOR: DESCUENTO + PAGO + RESUMEN Y COBRO
        // =====================================================================
        JPanel inferior = new JPanel(new GridLayout(1, 3, 12, 0));
        inferior.setOpaque(false);

        // Columna 1: Descuento
        JPanel cardDescuento = pUtil.crearTarjeta(new BorderLayout(0, 10));
        cardDescuento.add(pUtil.crearTituloSeccion("Descuento"), BorderLayout.NORTH);

        JPanel camposDesc = new JPanel(new GridLayout(2, 1, 0, 8));
        camposDesc.setOpaque(false);
        cmbTipoDescuento = pUtil.crearComboBox();
        cmbTipoDescuento.addItem("Sin descuento");
        cmbTipoDescuento.addItem("Porcentaje (%)");
        cmbTipoDescuento.addItem("Monto fijo (Bs)");

        txtValorDescuento = pUtil.crearCampoTextoMonoespaciado(12);
        txtValorDescuento.setEnabled(false);

        camposDesc.add(pUtil.crearPanelFilaFormulario("Tipo de descuento", cmbTipoDescuento));
        camposDesc.add(pUtil.crearPanelFilaFormulario("Valor", txtValorDescuento));
        cardDescuento.add(camposDesc, BorderLayout.CENTER);

        // Columna 2: Método de pago (campos dinámicos)
        JPanel cardPago = pUtil.crearTarjeta(new BorderLayout(0, 10));
        JPanel topPago = new JPanel(new BorderLayout(8, 0));
        topPago.setOpaque(false);
        topPago.add(pUtil.crearTituloSeccion("Método de pago"), BorderLayout.WEST);

        cmbMetodoPago = pUtil.crearComboBox();
        cmbMetodoPago.setPreferredSize(new Dimension(130, 32));
        cmbMetodoPago.addItem("Efectivo");
        cmbMetodoPago.addItem("Tarjeta");
        cmbMetodoPago.addItem("QR");
        topPago.add(cmbMetodoPago, BorderLayout.EAST);

        cardPagoLayout = new CardLayout();
        panelCamposPago = new JPanel(cardPagoLayout);
        panelCamposPago.setOpaque(false);

        // Subpanel Efectivo
        JPanel pEfectivo = new JPanel(new GridLayout(2, 1, 0, 8));
        pEfectivo.setOpaque(false);
        txtMontoRecibido = pUtil.crearCampoTextoMonoespaciado(12);
        lblCambioValor = new JLabel("Bs 0.00");
        lblCambioValor.setFont(new Font("Consolas", Font.BOLD, 17));
        lblCambioValor.setForeground(pUtil.SUCCESS);
        pEfectivo.add(pUtil.crearPanelFilaFormulario("Monto recibido (Bs)", txtMontoRecibido));
        pEfectivo.add(pUtil.crearPanelFilaFormulario("Cambio a devolver", lblCambioValor));

        // Subpanel Tarjeta
        JPanel pTarjeta = new JPanel(new GridLayout(2, 2, 8, 6));
        pTarjeta.setOpaque(false);
        txtUltimos4 = pUtil.crearCampoTextoMonoespaciado(6);
        cmbTipoTarjeta = pUtil.crearComboBox();
        cmbTipoTarjeta.setPreferredSize(new Dimension(115, 36));
        cmbTipoTarjeta.addItem("VISA");
        cmbTipoTarjeta.addItem("MASTERCARD");
        cmbTipoTarjeta.addItem("DÉBITO");
        txtNumAutorizacion = pUtil.crearCampoTextoMonoespaciado(9);
        pTarjeta.add(pUtil.crearPanelFilaFormulario("Últimos 4 dígitos", txtUltimos4));
        pTarjeta.add(pUtil.crearPanelFilaFormulario("Tipo tarjeta", cmbTipoTarjeta));
        pTarjeta.add(pUtil.crearPanelFilaFormulario("Nº autorización", txtNumAutorizacion));
        pTarjeta.add(new JLabel(""));

        // Subpanel QR
        JPanel pQr = new JPanel(new GridLayout(2, 1, 0, 8));
        pQr.setOpaque(false);
        txtCodTransaccion = pUtil.crearCampoTextoMonoespaciado(14);
        txtBancoOrigen = pUtil.crearCampoTexto(14);
        pQr.add(pUtil.crearPanelFilaFormulario("Código transacción QR", txtCodTransaccion));
        pQr.add(pUtil.crearPanelFilaFormulario("Banco de origen", txtBancoOrigen));

        panelCamposPago.add(pEfectivo, "Efectivo");
        panelCamposPago.add(pTarjeta, "Tarjeta");
        panelCamposPago.add(pQr, "QR");

        cardPago.add(topPago, BorderLayout.NORTH);
        cardPago.add(panelCamposPago, BorderLayout.CENTER);

        // Columna 3: Resumen y botones de acción
        JPanel cardResumen = pUtil.crearTarjeta(new BorderLayout(0, 8));
        cardResumen.add(pUtil.crearTituloSeccion("Resumen de cobro"), BorderLayout.NORTH);

        JPanel filasResumen = new JPanel(new GridLayout(4, 1, 0, 4));
        filasResumen.setOpaque(false);

        lblSubtotalValor = new JLabel("Bs 0.00");
        lblSubtotalValor.setFont(pUtil.FONT_MONO_BOLD);
        lblSubtotalValor.setForeground(pUtil.TEXT_PRIMARY);
        lblDescuentoValor = new JLabel("Bs 0.00");
        lblDescuentoValor.setFont(pUtil.FONT_MONO_BOLD);
        lblDescuentoValor.setForeground(pUtil.WARNING);
        lblTotalValor = new JLabel("Bs 0.00");
        lblTotalValor.setFont(new Font("Consolas", Font.BOLD, 22));
        lblTotalValor.setForeground(pUtil.SUCCESS);
        lblAvisoPreview = new JLabel(" ");
        lblAvisoPreview.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAvisoPreview.setForeground(pUtil.DANGER);

        filasResumen.add(crearLineaResumen("Subtotal:", lblSubtotalValor));
        filasResumen.add(crearLineaResumen("Descuento:", lblDescuentoValor));
        filasResumen.add(crearLineaResumen("Total a pagar:", lblTotalValor));
        filasResumen.add(lblAvisoPreview);

        JPanel botonesCobro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botonesCobro.setOpaque(false);
        JButton btnVaciar = pUtil.crearBotonSecundario("Vaciar carrito");
        JButton btnCobrar = pUtil.crearBotonExito("Cobrar y emitir");
        botonesCobro.add(btnVaciar);
        botonesCobro.add(btnCobrar);

        cardResumen.add(filasResumen, BorderLayout.CENTER);
        cardResumen.add(botonesCobro, BorderLayout.SOUTH);

        inferior.add(cardDescuento);
        inferior.add(cardPago);
        inferior.add(cardResumen);

        add(superior, BorderLayout.NORTH);
        add(cardCarrito, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);

        // =====================================================================
        // EVENTOS
        // =====================================================================
        btnAgregar.addActionListener(e -> agregarPorCodigo());
        txtCodigoBarras.addActionListener(e -> agregarPorCodigo());
        txtCantidad.addActionListener(e -> agregarPorCodigo());
        btnBuscarCatalogo.addActionListener(e -> abrirBuscadorCatalogo());
        btnQuitarItem.addActionListener(e -> quitarItemSeleccionado());
        btnVaciar.addActionListener(e -> {
            sistema.vaciarCarrito();
            refrescarTablaYPreview();
        });
        btnCobrar.addActionListener(e -> cobrarYEmitir());

        cmbTipoDescuento.addActionListener(e -> {
            boolean sinDesc = cmbTipoDescuento.getSelectedIndex() == 0;
            txtValorDescuento.setEnabled(!sinDesc);
            if (sinDesc) {
                txtValorDescuento.setText("");
            }
            actualizarPreviewTotales();
        });

        cmbMetodoPago.addActionListener(e -> {
            String seleccion = String.valueOf(cmbMetodoPago.getSelectedItem());
            cardPagoLayout.show(panelCamposPago, seleccion);
            actualizarPreviewTotales();
        });

        DocumentListener liveListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarPreviewTotales();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarPreviewTotales();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarPreviewTotales();
            }
        };
        txtValorDescuento.getDocument().addDocumentListener(liveListener);
        txtMontoRecibido.getDocument().addDocumentListener(liveListener);
    }

    private JPanel crearLineaResumen(String etiqueta, JLabel lblValor) {
        JPanel linea = new JPanel(new BorderLayout());
        linea.setOpaque(false);
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(pUtil.FONT_BODY);
        lbl.setForeground(pUtil.TEXT_MUTED);
        linea.add(lbl, BorderLayout.WEST);
        linea.add(lblValor, BorderLayout.EAST);
        return linea;
    }

    public void recargarDatos() {
        record CombosPOS(List<Cajero> cajeros, List<Cliente> clientes) {
        }

        pUtil.ejecutarEnFondo(
                this,
                () -> new CombosPOS(sistema.listarCajeros(), sistema.listarClientes()),
                datos -> {
                    Cajero cajeroPrev = (Cajero) cmbCajero.getSelectedItem();
                    cmbCajero.removeAllItems();
                    for (Cajero c : datos.cajeros()) {
                        cmbCajero.addItem(c);
                        if (cajeroPrev != null && cajeroPrev.getIdPersona() == c.getIdPersona()) {
                            cmbCajero.setSelectedItem(c);
                        }
                    }

                    Object clientePrev = cmbCliente.getSelectedItem();
                    cmbCliente.removeAllItems();
                    cmbCliente.addItem(SIN_CLIENTE_ETIQUETA);
                    for (Cliente cli : datos.clientes()) {
                        cmbCliente.addItem(cli);
                        if (clientePrev instanceof Cliente prev && prev.getIdPersona() == cli.getIdPersona()) {
                            cmbCliente.setSelectedItem(cli);
                        }
                    }
                    refrescarTablaYPreview();
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void agregarPorCodigo() {
        String codigo = txtCodigoBarras.getText();
        String cantidad = txtCantidad.getText();

        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.validarYAgregarAlCarrito(codigo, cantidad),
                detalle -> {
                    txtCodigoBarras.setText("");
                    txtCantidad.setText("1");
                    txtCodigoBarras.requestFocusInWindow();
                    refrescarTablaYPreview();
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void quitarItemSeleccionado() {
        int fila = tablaCarrito.getSelectedRow();
        try {
            sistema.quitarDelCarrito(fila);
            refrescarTablaYPreview();
        } catch (RuntimeException ex) {
            pUtil.mostrarExcepcion(this, ex);
        }
    }

    private void refrescarTablaYPreview() {
        modeloCarrito.setRowCount(0);
        for (DetalleVenta d : sistema.getCarritoActual()) {
            modeloCarrito.addRow(new Object[]{
                    d.getCodigoProducto(),
                    d.getNombreProducto(),
                    d.getCantidad(),
                    sistema.formatearMoneda(d.getPrecioUnitario()),
                    sistema.formatearMoneda(d.getSubtotalLinea())
            });
        }
        actualizarPreviewTotales();
    }

    private void actualizarPreviewTotales() {
        SistemaPOS.TotalesPreview preview = sistema.calcularTotalesPreview(
                String.valueOf(cmbTipoDescuento.getSelectedItem()),
                txtValorDescuento.getText(),
                String.valueOf(cmbMetodoPago.getSelectedItem()),
                txtMontoRecibido.getText()
        );
        lblSubtotalValor.setText(preview.subtotalTexto());
        lblDescuentoValor.setText(preview.descuentoTexto());
        lblTotalValor.setText(preview.totalFinalTexto());
        lblCambioValor.setText(preview.cambioTexto());
        lblCambioValor.setForeground(preview.efectivoSuficiente() ? pUtil.SUCCESS : pUtil.DANGER);
        lblAvisoPreview.setText(preview.mensajeEstado().isBlank() ? " " : preview.mensajeEstado());
    }

    private void cobrarYEmitir() {
        Cajero cajero = (Cajero) cmbCajero.getSelectedItem();
        Object clienteSel = cmbCliente.getSelectedItem();
        Cliente cliente = (clienteSel instanceof Cliente c) ? c : null;
        String tipoComp = String.valueOf(cmbTipoComprobante.getSelectedItem());
        String tipoDesc = String.valueOf(cmbTipoDescuento.getSelectedItem());
        String valorDesc = txtValorDescuento.getText();
        String metodoPago = String.valueOf(cmbMetodoPago.getSelectedItem());
        String montoRecibido = txtMontoRecibido.getText();
        String ultimos4 = txtUltimos4.getText();
        String tipoTarjeta = String.valueOf(cmbTipoTarjeta.getSelectedItem());
        String numAut = txtNumAutorizacion.getText();
        String codTx = txtCodTransaccion.getText();
        String banco = txtBancoOrigen.getText();

        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.registrarVenta(
                        cajero,
                        cliente,
                        tipoComp,
                        tipoDesc,
                        valorDesc,
                        metodoPago,
                        montoRecibido,
                        ultimos4,
                        tipoTarjeta,
                        numAut,
                        codTx,
                        banco
                ),
                comprobante -> {
                    limpiarCamposPostVenta();
                    refrescarTablaYPreview();
                    if (onEstadoCajaCambio != null) {
                        onEstadoCajaCambio.run();
                    }
                    pComprobante.mostrarModal(pUtil.obtenerVentanaPadre(this), sistema, comprobante);
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void limpiarCamposPostVenta() {
        cmbTipoDescuento.setSelectedIndex(0);
        txtValorDescuento.setText("");
        txtMontoRecibido.setText("");
        txtUltimos4.setText("");
        txtNumAutorizacion.setText("");
        txtCodTransaccion.setText("");
        txtBancoOrigen.setText("");
        txtCantidad.setText("1");
    }

    private void abrirBuscadorCatalogo() {
        Window owner = pUtil.obtenerVentanaPadre(this);
        JDialog dialogo = new JDialog(owner, "Buscar producto en catálogo", JDialog.ModalityType.APPLICATION_MODAL);
        dialogo.setSize(700, 460);
        dialogo.setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(pUtil.CANVAS_BG);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel top = pUtil.crearTarjeta(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JTextField txtFiltro = pUtil.crearCampoTexto(24);
        JTextField txtCantModal = pUtil.crearCampoTexto(5);
        txtCantModal.setText(txtCantidad.getText());
        JButton btnFiltrar = pUtil.crearBotonPrimario("Buscar");
        top.add(pUtil.crearEtiquetaCampo("Producto / Código:"));
        top.add(txtFiltro);
        top.add(btnFiltrar);
        top.add(pUtil.crearEtiquetaCampo("Cant.:"));
        top.add(txtCantModal);

        DefaultTableModel modeloModal = pUtil.crearModeloSoloLectura("Código", "Producto", "Precio", "Stock");
        JTable tablaModal = pUtil.crearTablaEstilizada(modeloModal, true);
        pUtil.aplicarColumnaMonoespaciada(tablaModal, 0);
        pUtil.alinearColumnaDerecha(tablaModal, 2);
        pUtil.alinearColumnaDerecha(tablaModal, 3);
        List<Producto> resultados = new ArrayList<>();

        Runnable cargar = () -> pUtil.ejecutarEnFondo(
                dialogo,
                () -> sistema.buscarProductos(txtFiltro.getText()),
                lista -> {
                    resultados.clear();
                    resultados.addAll(lista);
                    modeloModal.setRowCount(0);
                    for (Producto p : resultados) {
                        modeloModal.addRow(new Object[]{
                                p.getCodigo(),
                                p.getNombre(),
                                sistema.formatearMoneda(p.getPrecioUnitario()),
                                p.getStock()
                        });
                    }
                },
                ex -> pUtil.mostrarExcepcion(dialogo, ex)
        );

        Runnable seleccionar = () -> {
            int filaVista = tablaModal.getSelectedRow();
            if (filaVista < 0) {
                pUtil.mostrarAdvertencia(dialogo, "Selección requerida", "Seleccione un producto de la tabla.");
                return;
            }
            Producto elegido = resultados.get(tablaModal.convertRowIndexToModel(filaVista));
            pUtil.ejecutarEnFondo(
                    dialogo,
                    () -> sistema.validarYAgregarProductoAlCarrito(elegido, txtCantModal.getText()),
                    detalle -> {
                        refrescarTablaYPreview();
                        dialogo.dispose();
                    },
                    ex -> pUtil.mostrarExcepcion(dialogo, ex)
            );
        };

        btnFiltrar.addActionListener(e -> cargar.run());
        txtFiltro.addActionListener(e -> cargar.run());
        tablaModal.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    seleccionar.run();
                }
            }
        });

        JPanel centro = pUtil.crearTarjeta(new BorderLayout());
        centro.add(pUtil.envolverScroll(tablaModal), BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pie.setOpaque(false);
        JButton btnCerrar = pUtil.crearBotonSecundario("Cerrar");
        JButton btnElegir = pUtil.crearBotonExito("Agregar al carrito");
        btnCerrar.addActionListener(e -> dialogo.dispose());
        btnElegir.addActionListener(e -> seleccionar.run());
        pie.add(btnCerrar);
        pie.add(btnElegir);

        root.add(top, BorderLayout.NORTH);
        root.add(centro, BorderLayout.CENTER);
        root.add(pie, BorderLayout.SOUTH);
        dialogo.setContentPane(root);
        cargar.run();
        dialogo.setVisible(true);
    }
}
