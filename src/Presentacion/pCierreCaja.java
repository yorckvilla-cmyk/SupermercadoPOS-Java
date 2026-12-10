package Presentacion;

import Logica.CierreCaja;
import Logica.IImprimible;
import Logica.SistemaPOS;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Vista de Arqueo del turno actual e Historial de cierres de caja (JTabbedPane con 2 pestañas).
 */
public class pCierreCaja extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaPOS sistema;
    private final Runnable onEstadoCajaCambio;

    // Pestaña 1: Arqueo en vivo
    private final pUtil.TarjetaKPI kpiMontoInicial;
    private final pUtil.TarjetaKPI kpiEfectivo;
    private final pUtil.TarjetaKPI kpiTarjetaQr;
    private final pUtil.TarjetaKPI kpiEsperado;
    private final JTextArea txtArqueoVivo;
    private final JButton btnExportarArqueo;
    private final JButton btnConfirmarCierre;
    private CierreCaja arqueoActual;

    // Pestaña 2: Historial de cierres
    private final JTextField txtFechaFiltro;
    private final DefaultTableModel modeloHistorial;
    private final JTable tablaHistorial;
    private final JTextArea txtHistorialPreview;
    private List<CierreCaja> cierresMostrados;
    private IImprimible imprimibleHistorialActual;

    public pCierreCaja(SistemaPOS sistema, Runnable onEstadoCajaCambio) {
        this.sistema = sistema;
        this.onEstadoCajaCambio = onEstadoCajaCambio;
        this.cierresMostrados = new ArrayList<>();

        setLayout(new BorderLayout());
        setBackground(pUtil.CANVAS_BG);
        setBorder(new EmptyBorder(12, 18, 16, 18));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(pUtil.FONT_BUTTON);

        // =====================================================================
        // PESTAÑA 1: ARQUEO DEL TURNO ACTUAL
        // =====================================================================
        JPanel tabArqueo = new JPanel(new BorderLayout(0, 14));
        tabArqueo.setBackground(pUtil.CANVAS_BG);
        tabArqueo.setBorder(new EmptyBorder(14, 4, 4, 4));

        JPanel filaKpis = new JPanel(new GridLayout(1, 4, 12, 0));
        filaKpis.setOpaque(false);
        kpiMontoInicial = new pUtil.TarjetaKPI("Monto inicial", "Bs 0.00", "Fondo de apertura", pUtil.PRIMARY);
        kpiEfectivo = new pUtil.TarjetaKPI("Ventas en efectivo", "Bs 0.00", "Cobros en efectivo", pUtil.SUCCESS);
        kpiTarjetaQr = new pUtil.TarjetaKPI("Ventas tarjeta y QR", "Bs 0.00", "Pagos electrónicos", pUtil.WARNING);
        kpiEsperado = new pUtil.TarjetaKPI("Efectivo esperado", "Bs 0.00", "Fondo + efectivo", pUtil.DANGER);

        filaKpis.add(kpiMontoInicial);
        filaKpis.add(kpiEfectivo);
        filaKpis.add(kpiTarjetaQr);
        filaKpis.add(kpiEsperado);

        txtArqueoVivo = pUtil.crearAreaMonoespaciada();
        JPanel cardPreviewArqueo = pUtil.crearTarjeta(new BorderLayout(0, 10));
        cardPreviewArqueo.add(pUtil.crearTituloSeccion("Vista previa del arqueo en vivo"), BorderLayout.NORTH);
        cardPreviewArqueo.add(pUtil.envolverScroll(txtArqueoVivo), BorderLayout.CENTER);

        JPanel accionesArqueo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesArqueo.setOpaque(false);
        JButton btnRefrescarArqueo = pUtil.crearBotonSecundario("Refrescar");
        btnExportarArqueo = pUtil.crearBotonPrimario("Exportar .txt");
        btnConfirmarCierre = pUtil.crearBotonPeligro("Confirmar cierre de caja");
        accionesArqueo.add(btnRefrescarArqueo);
        accionesArqueo.add(btnExportarArqueo);
        accionesArqueo.add(btnConfirmarCierre);
        cardPreviewArqueo.add(accionesArqueo, BorderLayout.SOUTH);

        tabArqueo.add(filaKpis, BorderLayout.NORTH);
        tabArqueo.add(cardPreviewArqueo, BorderLayout.CENTER);

        // =====================================================================
        // PESTAÑA 2: HISTORIAL DE CIERRES
        // =====================================================================
        JPanel tabHistorial = new JPanel(new BorderLayout(0, 14));
        tabHistorial.setBackground(pUtil.CANVAS_BG);
        tabHistorial.setBorder(new EmptyBorder(14, 4, 4, 4));

        JPanel barraHist = pUtil.crearTarjeta(new GridLayout(2, 1, 0, 8));
        JPanel panelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelFiltro.setOpaque(false);
        txtFechaFiltro = pUtil.crearCampoTextoMonoespaciado(11);
        txtFechaFiltro.setText(sistema.obtenerFechaHoyIso());

        JButton btnFiltrar = pUtil.crearBotonPrimario("Filtrar");
        JButton btnMostrarTodos = pUtil.crearBotonSecundario("Mostrar todos");
        JButton btnRefrescarHist = pUtil.crearBotonSecundario("Refrescar");

        panelFiltro.add(pUtil.crearEtiquetaCampo("Fecha (AAAA-MM-DD):"));
        panelFiltro.add(txtFechaFiltro);
        panelFiltro.add(btnFiltrar);
        panelFiltro.add(btnMostrarTodos);
        panelFiltro.add(btnRefrescarHist);

        JPanel panelAccionesHist = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelAccionesHist.setOpaque(false);
        JButton btnResumenDia = pUtil.crearBotonSecundario("Resumen del día");
        JButton btnLeerDat = pUtil.crearBotonPrimario("Leer respaldo .dat");
        JButton btnExportarHist = pUtil.crearBotonExito("Exportar .txt");
        panelAccionesHist.add(btnResumenDia);
        panelAccionesHist.add(btnLeerDat);
        panelAccionesHist.add(btnExportarHist);

        barraHist.add(panelFiltro);
        barraHist.add(panelAccionesHist);

        modeloHistorial = pUtil.crearModeloSoloLectura(
                "ID", "Fecha cierre", "Cajero", "Ventas", "Efectivo", "Tarjeta", "QR", "Total general"
        );
        tablaHistorial = pUtil.crearTablaEstilizada(modeloHistorial, true);
        tablaHistorial.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tablaHistorial.getColumnModel().getColumn(0).setPreferredWidth(42);
        tablaHistorial.getColumnModel().getColumn(1).setPreferredWidth(145);
        tablaHistorial.getColumnModel().getColumn(2).setPreferredWidth(120);
        tablaHistorial.getColumnModel().getColumn(3).setPreferredWidth(58);
        tablaHistorial.getColumnModel().getColumn(4).setPreferredWidth(92);
        tablaHistorial.getColumnModel().getColumn(5).setPreferredWidth(90);
        tablaHistorial.getColumnModel().getColumn(6).setPreferredWidth(86);
        tablaHistorial.getColumnModel().getColumn(7).setPreferredWidth(104);
        pUtil.aplicarColumnaMonoespaciada(tablaHistorial, 0);
        pUtil.aplicarColumnaMonoespaciada(tablaHistorial, 1);
        pUtil.alinearColumnaDerecha(tablaHistorial, 3);
        pUtil.alinearColumnaDerecha(tablaHistorial, 4);
        pUtil.alinearColumnaDerecha(tablaHistorial, 5);
        pUtil.alinearColumnaDerecha(tablaHistorial, 6);
        pUtil.alinearColumnaDerecha(tablaHistorial, 7);

        JPanel cardTablaHist = pUtil.crearTarjeta(new BorderLayout(0, 8));
        cardTablaHist.setPreferredSize(new Dimension(560, 0));
        cardTablaHist.add(pUtil.crearTituloSeccion("Cierres registrados"), BorderLayout.NORTH);
        cardTablaHist.add(pUtil.envolverScroll(tablaHistorial), BorderLayout.CENTER);

        txtHistorialPreview = pUtil.crearAreaMonoespaciada();
        txtHistorialPreview.setFont(new Font("Consolas", Font.PLAIN, 11));
        JPanel cardPreviewHist = pUtil.crearTarjeta(new BorderLayout(0, 8));
        cardPreviewHist.setPreferredSize(new Dimension(450, 0));
        cardPreviewHist.add(pUtil.crearTituloSeccion("Detalle / Respaldo seleccionado"), BorderLayout.NORTH);
        cardPreviewHist.add(pUtil.envolverScroll(txtHistorialPreview), BorderLayout.CENTER);

        JSplitPane splitHist = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, cardTablaHist, cardPreviewHist);
        splitHist.setResizeWeight(0.58);
        splitHist.setBorder(null);
        splitHist.setOpaque(false);
        splitHist.setDividerSize(10);

        tabHistorial.add(barraHist, BorderLayout.NORTH);
        tabHistorial.add(splitHist, BorderLayout.CENTER);

        tabs.addTab("Arqueo del turno actual", tabArqueo);
        tabs.addTab("Historial de cierres", tabHistorial);
        add(tabs, BorderLayout.CENTER);

        // Eventos Pestaña 1
        btnRefrescarArqueo.addActionListener(e -> cargarArqueoActual());
        btnExportarArqueo.addActionListener(e -> exportarImprimible(arqueoActual, "arqueo-turno-actual.txt"));
        btnConfirmarCierre.addActionListener(e -> confirmarCierre());

        // Eventos Pestaña 2
        btnFiltrar.addActionListener(e -> filtrarHistorial());
        txtFechaFiltro.addActionListener(e -> filtrarHistorial());
        btnMostrarTodos.addActionListener(e -> cargarTodosLosCierres());
        btnRefrescarHist.addActionListener(e -> cargarTodosLosCierres());
        btnResumenDia.addActionListener(e -> mostrarResumenDia());
        btnLeerDat.addActionListener(e -> leerRespaldoDatSeleccionado());
        btnExportarHist.addActionListener(e -> exportarImprimible(imprimibleHistorialActual, "cierre-caja.txt"));

        tablaHistorial.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarCierreSeleccionado();
            }
        });
    }

    public void recargarDatos() {
        cargarArqueoActual();
        cargarTodosLosCierres();
    }

    private void cargarArqueoActual() {
        pUtil.ejecutarEnFondo(
                this,
                sistema::obtenerArqueoActual,
                arqueo -> {
                    this.arqueoActual = arqueo;
                    if (arqueo == null) {
                        kpiMontoInicial.actualizar(sistema.formatearMoneda(0.0), "Caja cerrada");
                        kpiEfectivo.actualizar(sistema.formatearMoneda(0.0), "0 ventas");
                        kpiTarjetaQr.actualizar(sistema.formatearMoneda(0.0), "Sin turno activo");
                        kpiEsperado.actualizar(sistema.formatearMoneda(0.0), "Caja cerrada");
                        btnExportarArqueo.setEnabled(false);
                        btnConfirmarCierre.setEnabled(false);
                    } else {
                        kpiMontoInicial.actualizar(
                                sistema.formatearMoneda(arqueo.getMontoInicial()),
                                "Apertura: " + sistema.formatearFechaHora(arqueo.getFechaApertura())
                        );
                        kpiEfectivo.actualizar(
                                sistema.formatearMoneda(arqueo.getTotalEfectivo()),
                                arqueo.getCantidadVentas() + " venta(s) en turno"
                        );
                        kpiTarjetaQr.actualizar(
                                sistema.formatearMoneda(arqueo.getTotalTarjetaYQR()),
                                "Tarjeta: " + sistema.formatearMoneda(arqueo.getTotalTarjeta())
                                        + " · QR: " + sistema.formatearMoneda(arqueo.getTotalQR())
                        );
                        kpiEsperado.actualizar(
                                sistema.formatearMoneda(arqueo.getEfectivoEsperado()),
                                "Total vendido: " + sistema.formatearMoneda(arqueo.getTotalGeneral())
                        );
                        btnExportarArqueo.setEnabled(true);
                        btnConfirmarCierre.setEnabled(true);
                    }
                    txtArqueoVivo.setText(sistema.obtenerTextoArqueoActual(arqueo));
                    txtArqueoVivo.setCaretPosition(0);
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void confirmarCierre() {
        boolean confirmado = pUtil.confirmar(
                this,
                "Confirmar cierre de caja",
                "¿Desea cerrar el turno actual de la Caja Nº 1 y generar el acta + respaldo binario (.dat)?"
        );
        if (!confirmado) {
            return;
        }
        pUtil.ejecutarEnFondo(
                this,
                sistema::cerrarCaja,
                cierre -> {
                    pUtil.mostrarInfo(
                            this,
                            "Cierre registrado",
                            "Cierre #" + cierre.getIdCierre() + " registrado correctamente.\n"
                                    + "Efectivo esperado: " + sistema.formatearMoneda(cierre.getEfectivoEsperado()) + "\n"
                                    + "Respaldo binario: " + sistema.obtenerRutaArchivoCierreDat(cierre.getIdCierre()).toAbsolutePath()
                    );
                    if (onEstadoCajaCambio != null) {
                        onEstadoCajaCambio.run();
                    }
                    recargarDatos();
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void cargarTodosLosCierres() {
        pUtil.ejecutarEnFondo(
                this,
                sistema::listarCierres,
                this::poblarTablaHistorial,
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void filtrarHistorial() {
        String fecha = txtFechaFiltro.getText();
        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.filtrarCierresPorFecha(fecha),
                this::poblarTablaHistorial,
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void poblarTablaHistorial(List<CierreCaja> lista) {
        cierresMostrados = new ArrayList<>(lista);
        modeloHistorial.setRowCount(0);
        for (CierreCaja c : cierresMostrados) {
            modeloHistorial.addRow(new Object[]{
                    c.getIdCierre(),
                    sistema.formatearFechaHora(c.getFechaCierre()),
                    c.getNombreCajero(),
                    c.getCantidadVentas(),
                    sistema.formatearMoneda(c.getTotalEfectivo()),
                    sistema.formatearMoneda(c.getTotalTarjeta()),
                    sistema.formatearMoneda(c.getTotalQR()),
                    sistema.formatearMoneda(c.getTotalGeneral())
            });
        }
        if (!cierresMostrados.isEmpty()) {
            tablaHistorial.setRowSelectionInterval(0, 0);
        } else {
            imprimibleHistorialActual = null;
            txtHistorialPreview.setText("No existen cierres de caja para el criterio consultado.");
        }
    }

    private CierreCaja obtenerCierreSeleccionado() {
        int filaVista = tablaHistorial.getSelectedRow();
        if (filaVista < 0 || cierresMostrados.isEmpty()) {
            return null;
        }
        int filaModelo = tablaHistorial.convertRowIndexToModel(filaVista);
        return cierresMostrados.get(filaModelo);
    }

    private void mostrarCierreSeleccionado() {
        CierreCaja cierre = obtenerCierreSeleccionado();
        if (cierre == null) {
            imprimibleHistorialActual = null;
            txtHistorialPreview.setText("");
            return;
        }
        imprimibleHistorialActual = cierre;
        txtHistorialPreview.setText(sistema.obtenerTextoImprimible(cierre));
        txtHistorialPreview.setCaretPosition(0);
    }

    private void mostrarResumenDia() {
        String fecha = txtFechaFiltro.getText();
        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.generarResumenDia(fecha),
                resumen -> {
                    imprimibleHistorialActual = resumen;
                    txtHistorialPreview.setText(sistema.obtenerTextoImprimible(resumen));
                    txtHistorialPreview.setCaretPosition(0);
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void leerRespaldoDatSeleccionado() {
        CierreCaja seleccionado = obtenerCierreSeleccionado();
        if (seleccionado == null) {
            pUtil.mostrarAdvertencia(this, "Selección requerida", "Seleccione un cierre de la tabla para leer su respaldo .dat.");
            return;
        }
        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.leerRespaldoCierreDat(seleccionado.getIdCierre()),
                textoDat -> {
                    txtHistorialPreview.setText(textoDat);
                    txtHistorialPreview.setCaretPosition(0);
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private void exportarImprimible(IImprimible imprimible, String nombreSugerido) {
        if (imprimible == null) {
            pUtil.mostrarAdvertencia(this, "Sin documento", "No hay ningún arqueo, cierre o resumen activo para exportar.");
            return;
        }
        Path destino = pUtil.seleccionarRutaExportacionTxt(this, nombreSugerido);
        if (destino == null) {
            return;
        }
        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.exportarImprimibleTxt(imprimible, destino),
                ruta -> pUtil.mostrarInfo(this, "Exportación exitosa",
                        "Documento exportado correctamente en:\n" + ruta.toAbsolutePath()),
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }
}
