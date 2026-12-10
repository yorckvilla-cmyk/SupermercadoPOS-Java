package Presentacion;

import Logica.Comprobante;
import Logica.SistemaPOS;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Vista de consulta de Comprobantes (Facturas y Tickets).
 * Soporta modo panel integrado (lista + vista previa) y modo diálogo modal tras emitir una venta.
 */
public class pComprobante extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaPOS sistema;
    private final JTextField txtBuscar;
    private final JComboBox<String> cmbTipo;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JTextArea txtVistaPrevia;
    private List<Comprobante> comprobantesMostrados;
    private Comprobante comprobanteActual;

    public pComprobante(SistemaPOS sistema) {
        this.sistema = sistema;
        this.comprobantesMostrados = new ArrayList<>();

        setLayout(new BorderLayout(0, 14));
        setBackground(pUtil.CANVAS_BG);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        // Barra superior de búsqueda
        JPanel barra = pUtil.crearTarjeta(new BorderLayout(12, 8));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);

        txtBuscar = pUtil.crearCampoTexto(22);
        cmbTipo = pUtil.crearComboBox();
        cmbTipo.setPreferredSize(new Dimension(130, 34));
        cmbTipo.addItem("TODOS");
        cmbTipo.addItem("FACTURA");
        cmbTipo.addItem("TICKET");

        JButton btnBuscar = pUtil.crearBotonPrimario("Buscar");
        JButton btnLimpiar = pUtil.crearBotonSecundario("Limpiar");
        JButton btnRefrescar = pUtil.crearBotonSecundario("Refrescar");

        filtros.add(pUtil.crearEtiquetaCampo("Buscar:"));
        filtros.add(txtBuscar);
        filtros.add(pUtil.crearEtiquetaCampo("Tipo:"));
        filtros.add(cmbTipo);
        filtros.add(btnBuscar);
        filtros.add(btnLimpiar);
        filtros.add(btnRefrescar);

        JPanel accionesDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesDer.setOpaque(false);
        JButton btnExportar = pUtil.crearBotonExito("Exportar .txt");
        accionesDer.add(btnExportar);

        barra.add(filtros, BorderLayout.WEST);
        barra.add(accionesDer, BorderLayout.EAST);

        // Panel izquierdo: tabla de comprobantes
        modelo = pUtil.crearModeloSoloLectura("Número", "Tipo", "Fecha emisión", "Cliente / NIT", "Total");
        tabla = pUtil.crearTablaEstilizada(modelo, true);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(85);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(135);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(155);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(85);
        pUtil.aplicarColumnaMonoespaciada(tabla, 0);
        pUtil.aplicarColumnaMonoespaciada(tabla, 2);
        pUtil.alinearColumnaDerecha(tabla, 4);

        JPanel panelIzq = pUtil.crearTarjeta(new BorderLayout(0, 8));
        panelIzq.setPreferredSize(new Dimension(470, 0));
        panelIzq.add(pUtil.crearTituloSeccion("Comprobantes emitidos"), BorderLayout.NORTH);
        panelIzq.add(pUtil.envolverScroll(tabla), BorderLayout.CENTER);

        // Panel derecho: vista previa monoespaciada (fuente 11pt para ver factura completa sin scroll horizontal)
        txtVistaPrevia = pUtil.crearAreaMonoespaciada();
        txtVistaPrevia.setFont(new Font("Consolas", Font.PLAIN, 11));
        JPanel panelDer = pUtil.crearTarjeta(new BorderLayout(0, 8));
        panelDer.setMinimumSize(new Dimension(470, 0));
        panelDer.setPreferredSize(new Dimension(510, 0));
        panelDer.add(pUtil.crearTituloSeccion("Vista previa del comprobante"), BorderLayout.NORTH);
        panelDer.add(pUtil.envolverScroll(txtVistaPrevia), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelIzq, panelDer);
        split.setResizeWeight(0.45);
        split.setBorder(null);
        split.setOpaque(false);
        split.setDividerSize(10);

        add(barra, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        // Eventos
        btnBuscar.addActionListener(e -> cargarComprobantes());
        txtBuscar.addActionListener(e -> cargarComprobantes());
        cmbTipo.addActionListener(e -> cargarComprobantes());
        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            cmbTipo.setSelectedIndex(0);
            cargarComprobantes();
        });
        btnRefrescar.addActionListener(e -> cargarComprobantes());
        btnExportar.addActionListener(e -> exportarSeleccionado());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccionado();
            }
        });
    }

    public void recargarDatos() {
        cargarComprobantes();
    }

    private void cargarComprobantes() {
        String filtro = txtBuscar.getText();
        String tipo = String.valueOf(cmbTipo.getSelectedItem());

        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.buscarComprobantes(filtro, tipo),
                lista -> {
                    comprobantesMostrados = new ArrayList<>(lista);
                    modelo.setRowCount(0);
                    for (Comprobante c : comprobantesMostrados) {
                        modelo.addRow(new Object[]{
                                c.getNumero(),
                                c.getTipo(),
                                sistema.formatearFechaHora(c.getFechaEmision()),
                                c.obtenerResumenCliente(),
                                sistema.formatearMoneda(c.getMontoTotal())
                        });
                    }
                    if (!comprobantesMostrados.isEmpty()) {
                        tabla.setRowSelectionInterval(0, 0);
                    } else {
                        comprobanteActual = null;
                        txtVistaPrevia.setText("No se encontraron comprobantes con los criterios seleccionados.");
                    }
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void mostrarSeleccionado() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0 || comprobantesMostrados.isEmpty()) {
            comprobanteActual = null;
            txtVistaPrevia.setText("");
            return;
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        comprobanteActual = comprobantesMostrados.get(filaModelo);
        txtVistaPrevia.setText(sistema.obtenerTextoImprimible(comprobanteActual));
        txtVistaPrevia.setCaretPosition(0);
    }

    private void exportarSeleccionado() {
        if (comprobanteActual == null) {
            pUtil.mostrarAdvertencia(this, "Sin selección", "Seleccione un comprobante de la lista para exportar.");
            return;
        }
        String nombreSugerido = "comprobante-" + comprobanteActual.getNumero() + ".txt";
        Path destino = pUtil.seleccionarRutaExportacionTxt(this, nombreSugerido);
        if (destino == null) {
            return;
        }
        Comprobante elegido = comprobanteActual;
        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.exportarImprimibleTxt(elegido, destino),
                rutaGuardada -> pUtil.mostrarInfo(
                        this,
                        "Exportación exitosa",
                        "Comprobante exportado correctamente en:\n" + rutaGuardada.toAbsolutePath()
                ),
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    /**
     * Muestra un comprobante recién emitido en modo diálogo modal con opción de exportar a .txt.
     */
    public static void mostrarModal(Window owner, SistemaPOS sistema, Comprobante comprobante) {
        JDialog dialogo = new JDialog(
                owner,
                "Comprobante emitido — " + comprobante.getTipo() + " " + comprobante.getNumero(),
                JDialog.ModalityType.APPLICATION_MODAL
        );
        dialogo.setSize(620, 560);
        dialogo.setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(pUtil.CANVAS_BG);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel cabecera = pUtil.crearTarjeta(new BorderLayout());
        JLabel lbl = new JLabel("Venta registrada correctamente · " + comprobante.getTipo() + " Nº " + comprobante.getNumero());
        lbl.setFont(pUtil.FONT_SECTION);
        lbl.setForeground(pUtil.SUCCESS);
        cabecera.add(lbl, BorderLayout.WEST);

        JTextArea area = pUtil.crearAreaMonoespaciada();
        area.setText(sistema.obtenerTextoImprimible(comprobante));
        area.setCaretPosition(0);

        JPanel centro = pUtil.crearTarjeta(new BorderLayout());
        centro.add(pUtil.envolverScroll(area), BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pie.setOpaque(false);
        JButton btnExportar = pUtil.crearBotonExito("Exportar .txt");
        JButton btnCerrar = pUtil.crearBotonPrimario("Cerrar");

        btnExportar.addActionListener(e -> {
            Path destino = pUtil.seleccionarRutaExportacionTxt(dialogo, "comprobante-" + comprobante.getNumero() + ".txt");
            if (destino == null) {
                return;
            }
            pUtil.ejecutarEnFondo(
                    dialogo,
                    () -> sistema.exportarImprimibleTxt(comprobante, destino),
                    ruta -> pUtil.mostrarInfo(dialogo, "Exportación exitosa",
                            "Archivo guardado correctamente en:\n" + ruta.toAbsolutePath()),
                    ex -> pUtil.mostrarExcepcion(dialogo, ex)
            );
        });
        btnCerrar.addActionListener(e -> dialogo.dispose());

        pie.add(btnExportar);
        pie.add(btnCerrar);

        root.add(cabecera, BorderLayout.NORTH);
        root.add(centro, BorderLayout.CENTER);
        root.add(pie, BorderLayout.SOUTH);
        dialogo.setContentPane(root);
        dialogo.setVisible(true);
    }
}
