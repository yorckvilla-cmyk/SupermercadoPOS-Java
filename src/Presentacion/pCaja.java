package Presentacion;

import Logica.Cajero;
import Logica.SistemaPOS;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Vista de gestión de Caja Nº 1 y apertura de turno.
 */
public class pCaja extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaPOS sistema;
    private final Runnable onEstadoCajaCambio;

    private final pUtil.TarjetaKPI kpiEstado;
    private final pUtil.TarjetaKPI kpiUltimaApertura;
    private final pUtil.TarjetaKPI kpiEfectivoEsperado;

    private final JComboBox<Cajero> cmbCajero;
    private final JTextField txtMontoInicial;
    private final JButton btnAbrirCaja;
    private final JLabel lblAvisoEstado;
    private final JLabel lblConfigDat;

    public pCaja(SistemaPOS sistema, Runnable onEstadoCajaCambio, Runnable onIrACierre) {
        this.sistema = sistema;
        this.onEstadoCajaCambio = onEstadoCajaCambio;

        setLayout(new BorderLayout(0, 16));
        setBackground(pUtil.CANVAS_BG);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        // 3 tarjetas superiores
        JPanel filaKpis = new JPanel(new GridLayout(1, 3, 14, 0));
        filaKpis.setOpaque(false);

        kpiEstado = new pUtil.TarjetaKPI("Estado de caja Nº 1", "Cargando...", "Consultando estado actual", pUtil.PRIMARY);
        kpiEstado.usarFuenteTexto();
        kpiUltimaApertura = new pUtil.TarjetaKPI("Última apertura", "-", "Cajero y fecha de turno", pUtil.WARNING);
        kpiUltimaApertura.usarFuenteTexto();
        kpiEfectivoEsperado = new pUtil.TarjetaKPI("Efectivo esperado en caja", "Bs 0.00", "Fondo inicial + efectivo", pUtil.SUCCESS);

        filaKpis.add(kpiEstado);
        filaKpis.add(kpiUltimaApertura);
        filaKpis.add(kpiEfectivoEsperado);

        // Formulario central: Apertura de turno
        JPanel tarjetaApertura = pUtil.crearTarjeta(new BorderLayout(0, 14));
        JPanel headerForm = new JPanel(new BorderLayout());
        headerForm.setOpaque(false);
        headerForm.add(pUtil.crearTituloSeccion("Apertura de turno"), BorderLayout.WEST);

        lblAvisoEstado = new JLabel(" ");
        lblAvisoEstado.setFont(pUtil.FONT_LABEL);
        lblAvisoEstado.setForeground(pUtil.TEXT_MUTED);
        headerForm.add(lblAvisoEstado, BorderLayout.EAST);

        JPanel campos = new JPanel(new GridLayout(1, 2, 16, 0));
        campos.setOpaque(false);

        cmbCajero = pUtil.crearComboBox();
        txtMontoInicial = pUtil.crearCampoTextoMonoespaciado(16);
        txtMontoInicial.setText("500.00");

        campos.add(pUtil.crearPanelFilaFormulario("Cajero responsable *", cmbCajero));
        campos.add(pUtil.crearPanelFilaFormulario("Monto inicial de fondo (Bs) *", txtMontoInicial));

        JPanel accionesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        accionesForm.setOpaque(false);
        JButton btnRefrescar = pUtil.crearBotonSecundario("Refrescar");
        JButton btnIrCierre = pUtil.crearBotonPrimario("Ir a arqueo y cierre");
        btnAbrirCaja = pUtil.crearBotonExito("Abrir caja Nº 1");

        accionesForm.add(btnRefrescar);
        accionesForm.add(btnIrCierre);
        accionesForm.add(btnAbrirCaja);

        tarjetaApertura.add(headerForm, BorderLayout.NORTH);
        tarjetaApertura.add(campos, BorderLayout.CENTER);
        tarjetaApertura.add(accionesForm, BorderLayout.SOUTH);

        JPanel contenedorCentro = new JPanel(new BorderLayout());
        contenedorCentro.setOpaque(false);
        contenedorCentro.add(tarjetaApertura, BorderLayout.NORTH);

        // Pie con lectura de configuracion-caja.dat
        JPanel tarjetaPie = pUtil.crearTarjeta(new BorderLayout(0, 6));
        tarjetaPie.add(pUtil.crearTituloSeccion("Respaldo local binario (configuracion-caja.dat)"), BorderLayout.NORTH);
        lblConfigDat = new JLabel("Leyendo configuracion-caja.dat...");
        lblConfigDat.setFont(pUtil.FONT_MONO);
        lblConfigDat.setForeground(pUtil.TEXT_MUTED);
        tarjetaPie.add(lblConfigDat, BorderLayout.CENTER);

        add(filaKpis, BorderLayout.NORTH);
        add(contenedorCentro, BorderLayout.CENTER);
        add(tarjetaPie, BorderLayout.SOUTH);

        // Eventos
        btnRefrescar.addActionListener(e -> recargarDatos());
        btnIrCierre.addActionListener(e -> {
            if (onIrACierre != null) {
                onIrACierre.run();
            }
        });
        btnAbrirCaja.addActionListener(e -> abrirTurno());
    }

    public void recargarDatos() {
        record DatosVistaCaja(SistemaPOS.EstadoCajaInfo estado, List<Cajero> cajeros, String textoConfigDat) {
        }

        pUtil.ejecutarEnFondo(
                this,
                () -> {
                    SistemaPOS.EstadoCajaInfo estado = sistema.obtenerEstadoCaja();
                    List<Cajero> cajeros = sistema.listarCajeros();
                    String config = sistema.leerConfiguracionCajaDat();
                    return new DatosVistaCaja(estado, cajeros, config);
                },
                datos -> {
                    cmbCajero.removeAllItems();
                    for (Cajero c : datos.cajeros()) {
                        cmbCajero.addItem(c);
                    }
                    aplicarEstado(datos.estado(), datos.textoConfigDat());
                },
                ex -> {
                    kpiEstado.actualizar("Sin conexión", "No se pudo consultar el estado de la caja");
                    kpiEstado.setColorValor(pUtil.DANGER);
                    kpiUltimaApertura.actualizar("-", "Sin datos disponibles");
                    kpiEfectivoEsperado.actualizar("Bs 0.00", "Verifique la conexión con MySQL");
                    cmbCajero.setEnabled(false);
                    txtMontoInicial.setEnabled(false);
                    btnAbrirCaja.setEnabled(false);
                    lblAvisoEstado.setText("No se pudo conectar con la base de datos. Presione Refrescar al restablecer MySQL.");
                    lblAvisoEstado.setForeground(pUtil.DANGER);
                    lblConfigDat.setText(sistema.leerConfiguracionCajaDat());
                    pUtil.mostrarExcepcion(this, ex);
                }
        );
    }

    private void aplicarEstado(SistemaPOS.EstadoCajaInfo estado, String textoConfigDat) {
        kpiEstado.actualizar(
                estado.estadoTexto(),
                estado.abierta() ? "Fondo inicial: " + estado.montoInicialTexto() : "Lista para iniciar un nuevo turno"
        );
        kpiEstado.setColorValor(estado.abierta() ? pUtil.SUCCESS : pUtil.DANGER);

        kpiUltimaApertura.actualizar(
                estado.fechaApertura() != null ? sistema.formatearFechaHora(estado.fechaApertura()) : "Sin registros",
                estado.cajeroApertura() != null ? "Cajero: " + estado.cajeroApertura().getNombre() : "Sin cajero registrado"
        );

        kpiEfectivoEsperado.actualizar(
                estado.efectivoEsperadoTexto(),
                estado.abierta() ? "Turno en curso" : "Caja cerrada"
        );

        boolean habilitadoAbrir = !estado.abierta();
        cmbCajero.setEnabled(habilitadoAbrir);
        txtMontoInicial.setEnabled(habilitadoAbrir);
        btnAbrirCaja.setEnabled(habilitadoAbrir);

        lblAvisoEstado.setText(estado.abierta()
                ? "La caja ya está abierta. Cierre el turno actual antes de abrir uno nuevo."
                : "Ingrese el fondo inicial y seleccione el cajero para abrir el turno.");
        lblAvisoEstado.setForeground(estado.abierta() ? pUtil.WARNING : pUtil.TEXT_MUTED);
        lblConfigDat.setText(textoConfigDat);
    }

    private void abrirTurno() {
        Cajero cajero = (Cajero) cmbCajero.getSelectedItem();
        String montoTexto = txtMontoInicial.getText();
        record ResultadoApertura(SistemaPOS.EstadoCajaInfo estado, String textoConfigDat) {
        }

        pUtil.ejecutarEnFondo(
                this,
                () -> {
                    SistemaPOS.EstadoCajaInfo estado = sistema.abrirCaja(cajero, montoTexto);
                    String config = sistema.leerConfiguracionCajaDat();
                    return new ResultadoApertura(estado, config);
                },
                res -> {
                    aplicarEstado(res.estado(), res.textoConfigDat());
                    if (onEstadoCajaCambio != null) {
                        onEstadoCajaCambio.run();
                    }
                    pUtil.mostrarInfo(
                            this,
                            "Caja abierta",
                            "Turno iniciado correctamente en Caja Nº " + res.estado().numeroCaja()
                                    + " con fondo inicial de " + res.estado().montoInicialTexto() + "."
                    );
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }
}
