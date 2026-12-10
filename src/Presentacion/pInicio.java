package Presentacion;

import Logica.SistemaPOS;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Ventana principal del sistema SupermercadoPOS.
 * Instancia una única fachada Logica.SistemaPOS y gestiona la navegación con CardLayout.
 */
public class pInicio extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String CARD_VENTA = "VENTA";
    private static final String CARD_CAJA = "CAJA";
    private static final String CARD_CIERRES = "CIERRES";
    private static final String CARD_PRODUCTOS = "PRODUCTOS";
    private static final String CARD_CLIENTES = "CLIENTES";
    private static final String CARD_CAJEROS = "CAJEROS";
    private static final String CARD_COMPROBANTES = "COMPROBANTES";
    private static final String CARD_REPORTE = "REPORTE";

    private final SistemaPOS sistema;
    private final CardLayout cardLayout;
    private final JPanel panelContenido;

    private final JLabel lblTituloVista;
    private final JLabel lblSubtituloVista;
    private final JLabel lblBadgeCaja;

    private final Map<String, JButton> botonesMenu;

    private final pVenta vistaVenta;
    private final pCaja vistaCaja;
    private final pCierreCaja vistaCierres;
    private final pListarProductos vistaProductos;
    private final pListarClientes vistaClientes;
    private final pListarCajeros vistaCajeros;
    private final pComprobante vistaComprobantes;
    private final pReporteCajero vistaReporte;

    public pInicio() {
        super("SupermercadoPOS — Punto de Venta y Facturación");
        this.sistema = new SistemaPOS("SUPERMERCADO POS BOLIVIA");
        this.botonesMenu = new LinkedHashMap<>();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 740));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(pUtil.CANVAS_BG);

        // =====================================================================
        // BARRA LATERAL AZUL MARINO (#0F172A)
        // =====================================================================
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(pUtil.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(245, 0));

        JPanel marca = new JPanel();
        marca.setOpaque(false);
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x3A, 0x33, 0x2C)),
                new EmptyBorder(20, 20, 16, 20)
        ));
        JLabel lblApp = new JLabel("SupermercadoPOS");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblApp.setForeground(pUtil.SIDEBAR_TEXT);
        JLabel lblSubApp = new JLabel("Punto de Venta · Bolivia (Bs)");
        lblSubApp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubApp.setForeground(pUtil.SIDEBAR_SECTION);
        marca.add(lblApp);
        marca.add(Box.createVerticalStrut(3));
        marca.add(lblSubApp);

        JPanel menuLista = new JPanel();
        menuLista.setOpaque(false);
        menuLista.setLayout(new BoxLayout(menuLista, BoxLayout.Y_AXIS));
        menuLista.setBorder(new EmptyBorder(4, 12, 12, 12));

        agregarSeccionMenu(menuLista, "OPERACIÓN");
        agregarItemMenu(menuLista, CARD_VENTA, "Punto de venta", "Registro de ventas, descuentos y facturación");
        agregarItemMenu(menuLista, CARD_CAJA, "Caja y apertura", "Control de apertura de turno y fondo inicial");
        agregarItemMenu(menuLista, CARD_CIERRES, "Arqueo y cierres", "Arqueo en vivo, cierre de turno y respaldos .dat");

        menuLista.add(Box.createVerticalStrut(12));
        agregarSeccionMenu(menuLista, "CATÁLOGOS");
        agregarItemMenu(menuLista, CARD_PRODUCTOS, "Productos", "Administración de códigos de barras, precios y stock");
        agregarItemMenu(menuLista, CARD_CLIENTES, "Clientes", "Gestión de clientes y datos de facturación (NIT)");
        agregarItemMenu(menuLista, CARD_CAJEROS, "Cajeros", "Administración de personal y turnos de caja");

        menuLista.add(Box.createVerticalStrut(12));
        agregarSeccionMenu(menuLista, "CONSULTAS");
        agregarItemMenu(menuLista, CARD_COMPROBANTES, "Comprobantes", "Historial de facturas y tickets emitidos");
        agregarItemMenu(menuLista, CARD_REPORTE, "Reporte por cajero", "Consolidado de ventas por cajero y rango de fechas");

        JPanel pieSidebar = new JPanel(new BorderLayout());
        pieSidebar.setOpaque(false);
        pieSidebar.setBorder(new EmptyBorder(12, 12, 16, 12));
        JButton btnSalir = crearBotonSidebar("Salir del sistema", true);
        btnSalir.addActionListener(e -> {
            if (pUtil.confirmar(this, "Salir del sistema", "¿Desea cerrar SupermercadoPOS?")) {
                dispose();
                System.exit(0);
            }
        });
        pieSidebar.add(btnSalir, BorderLayout.CENTER);

        sidebar.add(marca, BorderLayout.NORTH);
        sidebar.add(menuLista, BorderLayout.CENTER);
        sidebar.add(pieSidebar, BorderLayout.SOUTH);

        // =====================================================================
        // ENCABEZADO SUPERIOR + CONTENEDOR CARDLAYOUT
        // =====================================================================
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setBackground(pUtil.CANVAS_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(pUtil.CARD_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, pUtil.BORDER_SUBTLE),
                new EmptyBorder(14, 22, 14, 22)
        ));

        JPanel titulosHeader = new JPanel();
        titulosHeader.setOpaque(false);
        titulosHeader.setLayout(new BoxLayout(titulosHeader, BoxLayout.Y_AXIS));
        lblTituloVista = new JLabel("Punto de venta");
        lblTituloVista.setFont(pUtil.FONT_TITLE);
        lblTituloVista.setForeground(pUtil.TEXT_PRIMARY);
        lblSubtituloVista = new JLabel("Registro de ventas, descuentos y facturación");
        lblSubtituloVista.setFont(pUtil.FONT_SUBTITLE);
        lblSubtituloVista.setForeground(pUtil.TEXT_MUTED);
        titulosHeader.add(lblTituloVista);
        titulosHeader.add(Box.createVerticalStrut(2));
        titulosHeader.add(lblSubtituloVista);

        lblBadgeCaja = new JLabel("• Verificando caja...") {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 3, 3);
                Object borde = getClientProperty("badgeBorder");
                g2.setColor(borde instanceof Color c ? c : pUtil.BORDER_SUBTLE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 3, 3);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblBadgeCaja.setOpaque(false);
        lblBadgeCaja.setFont(pUtil.FONT_MONO_BOLD);
        lblBadgeCaja.setBorder(new EmptyBorder(7, 14, 7, 14));
        lblBadgeCaja.setBackground(pUtil.SECONDARY_BG);
        lblBadgeCaja.setForeground(pUtil.TEXT_PRIMARY);
        lblBadgeCaja.putClientProperty("badgeBorder", pUtil.BORDER_INPUT);

        JPanel contenedorBadge = new JPanel(new BorderLayout());
        contenedorBadge.setOpaque(false);
        contenedorBadge.add(lblBadgeCaja, BorderLayout.CENTER);

        header.add(titulosHeader, BorderLayout.WEST);
        header.add(contenedorBadge, BorderLayout.EAST);

        // Vistas del CardLayout
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(pUtil.CANVAS_BG);

        Runnable refrescarBadge = this::actualizarBadgeCaja;

        vistaVenta = new pVenta(sistema, refrescarBadge);
        vistaCaja = new pCaja(sistema, refrescarBadge, () -> mostrarVista(CARD_CIERRES, "Arqueo y cierres", "Arqueo en vivo, cierre de turno y respaldos .dat"));
        vistaCierres = new pCierreCaja(sistema, refrescarBadge);
        vistaProductos = new pListarProductos(sistema);
        vistaClientes = new pListarClientes(sistema);
        vistaCajeros = new pListarCajeros(sistema);
        vistaComprobantes = new pComprobante(sistema);
        vistaReporte = new pReporteCajero(sistema);

        panelContenido.add(vistaVenta, CARD_VENTA);
        panelContenido.add(vistaCaja, CARD_CAJA);
        panelContenido.add(vistaCierres, CARD_CIERRES);
        panelContenido.add(vistaProductos, CARD_PRODUCTOS);
        panelContenido.add(vistaClientes, CARD_CLIENTES);
        panelContenido.add(vistaCajeros, CARD_CAJEROS);
        panelContenido.add(vistaComprobantes, CARD_COMPROBANTES);
        panelContenido.add(vistaReporte, CARD_REPORTE);

        derecha.add(header, BorderLayout.NORTH);
        derecha.add(panelContenido, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(derecha, BorderLayout.CENTER);
        setContentPane(root);

        mostrarVista(CARD_VENTA, "Punto de venta", "Registro de ventas, descuentos y facturación");
        actualizarBadgeCaja();
    }

    private void agregarSeccionMenu(JPanel contenedor, String titulo) {
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(pUtil.SIDEBAR_SECTION);
        lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenedor.add(lbl);
    }

    private void agregarItemMenu(JPanel contenedor, String cardId, String texto, String subtitulo) {
        JButton btn = crearBotonSidebar(texto, false);
        btn.addActionListener(e -> mostrarVista(cardId, texto, subtitulo));
        botonesMenu.put(cardId, btn);
        contenedor.add(btn);
        contenedor.add(Box.createVerticalStrut(4));
    }

    private JButton crearBotonSidebar(String texto, boolean esSalida) {
        JButton btn = new JButton(texto) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean activo = Boolean.TRUE.equals(getClientProperty("activo"));
                Color bg;
                if (esSalida) {
                    bg = getModel().isRollover() ? pUtil.DANGER_DARK : pUtil.DANGER;
                } else if (activo) {
                    bg = pUtil.SIDEBAR_ACTIVE;
                } else if (getModel().isRollover()) {
                    bg = pUtil.SIDEBAR_HOVER;
                } else {
                    bg = pUtil.SIDEBAR_BG;
                }
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 3, 3);
                if (!esSalida && activo) {
                    g2.setColor(pUtil.SIDEBAR_ACCENT);
                    g2.fillRect(0, 0, 4, getHeight());
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(pUtil.FONT_BUTTON);
        btn.setForeground(pUtil.SIDEBAR_TEXT);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 16, 10, 14));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void mostrarVista(String cardId, String titulo, String subtitulo) {
        cardLayout.show(panelContenido, cardId);
        lblTituloVista.setText(titulo);
        lblSubtituloVista.setText(subtitulo);

        for (Map.Entry<String, JButton> entry : botonesMenu.entrySet()) {
            boolean activo = entry.getKey().equals(cardId);
            JButton btn = entry.getValue();
            btn.putClientProperty("activo", activo);
            btn.setForeground(pUtil.SIDEBAR_TEXT);
            btn.repaint();
        }

        switch (cardId) {
            case CARD_VENTA -> vistaVenta.recargarDatos();
            case CARD_CAJA -> vistaCaja.recargarDatos();
            case CARD_CIERRES -> vistaCierres.recargarDatos();
            case CARD_PRODUCTOS -> vistaProductos.recargarDatos();
            case CARD_CLIENTES -> vistaClientes.recargarDatos();
            case CARD_CAJEROS -> vistaCajeros.recargarDatos();
            case CARD_COMPROBANTES -> vistaComprobantes.recargarDatos();
            case CARD_REPORTE -> vistaReporte.recargarDatos();
            default -> {
            }
        }
        actualizarBadgeCaja();
    }

    private void actualizarBadgeCaja() {
        pUtil.ejecutarEnFondo(
                null,
                sistema::obtenerEstadoCaja,
                estado -> {
                    lblBadgeCaja.setText(estado.badgeTexto());
                    if (estado.abierta()) {
                        lblBadgeCaja.setBackground(pUtil.SUCCESS_BG);
                        lblBadgeCaja.setForeground(pUtil.SUCCESS_TEXT);
                        lblBadgeCaja.putClientProperty("badgeBorder", pUtil.SUCCESS_BORDER);
                    } else {
                        lblBadgeCaja.setBackground(pUtil.DANGER_BG);
                        lblBadgeCaja.setForeground(pUtil.DANGER_TEXT);
                        lblBadgeCaja.putClientProperty("badgeBorder", pUtil.DANGER_BORDER);
                    }
                    lblBadgeCaja.repaint();
                },
                ex -> {
                    lblBadgeCaja.setText("• Sin conexión con MySQL");
                    lblBadgeCaja.setBackground(pUtil.WARNING_BG);
                    lblBadgeCaja.setForeground(pUtil.WARNING_TEXT);
                    lblBadgeCaja.putClientProperty("badgeBorder", pUtil.WARNING_BORDER);
                    lblBadgeCaja.repaint();
                }
        );
    }

    public static void main(String[] args) {
        pUtil.configurarLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            pInicio ventana = new pInicio();
            ventana.setVisible(true);
        });
    }
}
