package Presentacion;

import Logica.Cajero;
import Logica.ReporteVentasCajero;
import Logica.SistemaPOS;
import Logica.Venta;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Vista de Reporte de ventas filtrado por cajero y rango de fechas (AAAA-MM-DD).
 */
public class pReporteCajero extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaPOS sistema;
    private final JComboBox<Cajero> cmbCajero;
    private final JTextField txtDesde;
    private final JTextField txtHasta;

    private final pUtil.TarjetaKPI kpiCajero;
    private final pUtil.TarjetaKPI kpiCantidad;
    private final pUtil.TarjetaKPI kpiTotal;

    private final DefaultTableModel modelo;
    private final JTable tabla;
    private ReporteVentasCajero reporteActual;

    public pReporteCajero(SistemaPOS sistema) {
        this.sistema = sistema;

        setLayout(new BorderLayout(0, 14));
        setBackground(pUtil.CANVAS_BG);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        // Filtros superiores
        JPanel barra = pUtil.crearTarjeta(new BorderLayout(10, 8));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);

        cmbCajero = pUtil.crearComboBox();
        cmbCajero.setPreferredSize(new Dimension(210, 36));
        txtDesde = pUtil.crearCampoTextoMonoespaciado(9);
        txtHasta = pUtil.crearCampoTextoMonoespaciado(9);
        txtDesde.setText(sistema.obtenerFechaHaceDiasIso(7));
        txtHasta.setText(sistema.obtenerFechaHoyIso());

        JButton btnGenerar = pUtil.crearBotonPrimario("Generar");
        JButton btnRefrescar = pUtil.crearBotonSecundario("Refrescar");

        filtros.add(pUtil.crearEtiquetaCampo("Cajero:"));
        filtros.add(cmbCajero);
        filtros.add(pUtil.crearEtiquetaCampo("Desde:"));
        filtros.add(txtDesde);
        filtros.add(pUtil.crearEtiquetaCampo("Hasta:"));
        filtros.add(txtHasta);
        filtros.add(btnGenerar);
        filtros.add(btnRefrescar);

        JPanel accionesDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesDer.setOpaque(false);
        JButton btnExportar = pUtil.crearBotonExito("Exportar .txt");
        accionesDer.add(btnExportar);

        barra.add(filtros, BorderLayout.WEST);
        barra.add(accionesDer, BorderLayout.EAST);

        // 3 tarjetas resumen
        JPanel filaKpis = new JPanel(new GridLayout(1, 3, 14, 0));
        filaKpis.setOpaque(false);

        kpiCajero = new pUtil.TarjetaKPI("Cajero consultado", "-", "Seleccione un cajero y presione Generar", pUtil.PRIMARY);
        kpiCajero.usarFuenteTexto();
        kpiCantidad = new pUtil.TarjetaKPI("Cantidad de ventas", "0", "Ventas en el rango consultado", pUtil.WARNING);
        kpiTotal = new pUtil.TarjetaKPI("Monto total vendido", "Bs 0.00", "Suma de ventas netas", pUtil.SUCCESS);

        filaKpis.add(kpiCajero);
        filaKpis.add(kpiCantidad);
        filaKpis.add(kpiTotal);

        // Tabla de detalle
        modelo = pUtil.crearModeloSoloLectura(
                "Fecha / Hora", "Comprobante", "Tipo", "Cliente", "Método Pago", "Descuento", "Total"
        );
        tabla = pUtil.crearTablaEstilizada(modelo, true);
        pUtil.aplicarColumnaMonoespaciada(tabla, 0);
        pUtil.aplicarColumnaMonoespaciada(tabla, 1);
        pUtil.alinearColumnaDerecha(tabla, 5);
        pUtil.alinearColumnaDerecha(tabla, 6);

        JPanel cardTabla = pUtil.crearTarjeta(new BorderLayout(0, 8));
        cardTabla.add(pUtil.crearTituloSeccion("Detalle de ventas del cajero"), BorderLayout.NORTH);
        cardTabla.add(pUtil.envolverScroll(tabla), BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        centro.add(filaKpis, BorderLayout.NORTH);
        centro.add(cardTabla, BorderLayout.CENTER);

        add(barra, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);

        // Eventos
        btnGenerar.addActionListener(e -> generarReporte());
        txtDesde.addActionListener(e -> generarReporte());
        txtHasta.addActionListener(e -> generarReporte());
        btnRefrescar.addActionListener(e -> recargarDatos());
        btnExportar.addActionListener(e -> exportarReporte());
    }

    public void recargarDatos() {
        pUtil.ejecutarEnFondo(
                this,
                sistema::listarCajeros,
                cajeros -> {
                    Cajero previo = (Cajero) cmbCajero.getSelectedItem();
                    cmbCajero.removeAllItems();
                    for (Cajero c : cajeros) {
                        cmbCajero.addItem(c);
                        if (previo != null && previo.getIdPersona() == c.getIdPersona()) {
                            cmbCajero.setSelectedItem(c);
                        }
                    }
                    if (!cajeros.isEmpty()) {
                        generarReporte();
                    }
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void generarReporte() {
        Cajero seleccionado = (Cajero) cmbCajero.getSelectedItem();
        String desde = txtDesde.getText();
        String hasta = txtHasta.getText();

        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.generarReporteCajero(seleccionado, desde, hasta),
                reporte -> {
                    this.reporteActual = reporte;
                    kpiCajero.actualizar(
                            reporte.getCajero().getNombre(),
                            reporte.getCajero().getCodigoEmpleado() + " · Turno " + reporte.getCajero().getTurno()
                    );
                    kpiCantidad.actualizar(
                            String.valueOf(reporte.getCantidadVentas()),
                            "Del " + desde.trim() + " al " + hasta.trim()
                    );
                    kpiTotal.actualizar(
                            sistema.formatearMoneda(reporte.getMontoTotalVendido()),
                            "Total facturado en Bolivianos"
                    );

                    modelo.setRowCount(0);
                    List<Venta> ventas = reporte.getVentas();
                    for (Venta v : ventas) {
                        modelo.addRow(new Object[]{
                                sistema.formatearFechaHora(v.getFechaHora()),
                                v.getComprobante() != null ? v.getComprobante().getNumero() : "-",
                                v.getComprobante() != null ? v.getComprobante().getTipo() : "-",
                                v.getCliente() != null ? v.getCliente().getNombre() : "Consumidor final",
                                v.getMetodoPago() != null ? v.getMetodoPago().obtenerTipo() : "-",
                                sistema.formatearMoneda(v.getTotalDescuento()),
                                sistema.formatearMoneda(v.getTotalFinal())
                        });
                    }
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void exportarReporte() {
        if (reporteActual == null) {
            pUtil.mostrarAdvertencia(this, "Sin reporte", "Genere primero un reporte para poder exportarlo a .txt.");
            return;
        }
        String sugerido = "reporte-" + reporteActual.getCajero().getCodigoEmpleado() + ".txt";
        Path destino = pUtil.seleccionarRutaExportacionTxt(this, sugerido);
        if (destino == null) {
            return;
        }
        ReporteVentasCajero elegido = reporteActual;
        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.exportarImprimibleTxt(elegido, destino),
                ruta -> pUtil.mostrarInfo(this, "Reporte exportado",
                        "El reporte se guardó correctamente en:\n" + ruta.toAbsolutePath()),
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }
}
