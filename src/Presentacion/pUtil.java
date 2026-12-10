package Presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Window;
import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Helpers exclusivos de interfaz gráfica Java Swing con estética minimalista y rústica
 * (papel cálido, tinta oscura, madera oscura, verde bosque y terracota).
 * No contiene lógica de negocio ni operaciones de lectura/escritura de archivos.
 */
public class pUtil {

    // Paleta minimalista y rústica (papel, tinta, madera oscura y verde bosque)
    public static final Color SIDEBAR_BG = new Color(0x24, 0x20, 0x1C);        // #24201C madera oscura
    public static final Color SIDEBAR_HOVER = new Color(0x31, 0x2B, 0x25);     // #312B25 madera media
    public static final Color SIDEBAR_ACTIVE = new Color(0x3B, 0x5E, 0x47);    // #3B5E47 verde bosque
    public static final Color SIDEBAR_ACCENT = new Color(0xC8, 0x8A, 0x3B);    // #C88A3B ocre / terracota
    public static final Color SIDEBAR_SECTION = new Color(0xA8, 0x9E, 0x8E);   // #A89E8E arena apagada
    public static final Color SIDEBAR_TEXT = new Color(0xF2, 0xED, 0xE2);      // #F2EDE2 crema

    public static final Color CANVAS_BG = new Color(0xF4, 0xF0, 0xE6);         // #F4F0E6 papel cálido
    public static final Color CARD_BG = new Color(0xFC, 0xFB, 0xF7);           // #FCFBF7 blanco cálido
    public static final Color BORDER_SUBTLE = new Color(0xD5, 0xCC, 0xB8);     // #D5CCB8 borde fino 1px
    public static final Color BORDER_INPUT = new Color(0xC4, 0xB9, 0xA3);      // #C4B9A3 borde campos/neutros
    public static final Color TEXT_PRIMARY = new Color(0x2A, 0x25, 0x20);      // #2A2520 tinta oscura
    public static final Color TEXT_MUTED = new Color(0x6E, 0x65, 0x5B);        // #6E655B tinta suave

    // Acciones sobrias
    public static final Color PRIMARY = new Color(0x4A, 0x5D, 0x5E);           // #4A5D5E azul pizarra apagado
    public static final Color PRIMARY_DARK = new Color(0x3B, 0x4B, 0x4C);      // #3B4B4C hover pizarra
    public static final Color SUCCESS = new Color(0x2E, 0x53, 0x39);           // #2E5339 verde pino (acción principal)
    public static final Color SUCCESS_DARK = new Color(0x23, 0x41, 0x2C);      // #23412C hover verde pino
    public static final Color SUCCESS_BG = new Color(0xE4, 0xED, 0xE6);        // #E4EDE6 verde oliva pálido
    public static final Color SUCCESS_TEXT = new Color(0x25, 0x4A, 0x30);      // #254A30 texto badge abierta
    public static final Color SUCCESS_BORDER = new Color(0xB8, 0xCE, 0xBE);    // #B8CEBE borde badge abierta

    public static final Color DANGER = new Color(0x9E, 0x3B, 0x2B);            // #9E3B2B ladrillo / terracota oscura
    public static final Color DANGER_DARK = new Color(0x82, 0x2E, 0x21);       // #822E21 hover ladrillo
    public static final Color DANGER_BG = new Color(0xF3, 0xE2, 0xDF);         // #F3E2DF arcilla pálida
    public static final Color DANGER_TEXT = new Color(0x8C, 0x2F, 0x23);       // #8C2F23 texto badge cerrada
    public static final Color DANGER_BORDER = new Color(0xDC, 0xBA, 0xB4);     // #DCBAB4 borde badge cerrada

    public static final Color WARNING = new Color(0xB8, 0x7A, 0x2E);           // #B87A2E ocre cálido
    public static final Color WARNING_BG = new Color(0xF6, 0xEB, 0xD8);        // #F6EBD8 pergamino ocre
    public static final Color WARNING_TEXT = new Color(0x8A, 0x56, 0x16);      // #8A5616 texto aviso ocre
    public static final Color WARNING_BORDER = new Color(0xDE, 0xC6, 0x9F);    // #DEC69F borde aviso

    public static final Color SECONDARY_BG = new Color(0xEA, 0xE3, 0xD2);      // #EAE3D2 pergamino / lino
    public static final Color SECONDARY_HOVER = new Color(0xDF, 0xD6, 0xC0);   // #DFD6C0 hover pergamino
    public static final Color TABLE_ALT = new Color(0xF6, 0xF2, 0xE9);         // #F6F2E9 fila alternada
    public static final Color TABLE_LINE = new Color(0xE2, 0xDA, 0xCB);        // #E2DACB líneas tabla
    public static final Color TABLE_SELECT = new Color(0xDD, 0xE7, 0xDF);      // #DDE7DF selección salvia suave

    // Tipografías (Segoe UI + Consolas para estilo caja registradora clásica)
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_KPI_TITLE = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_KPI_VALUE = new Font("Consolas", Font.BOLD, 19);
    public static final Font FONT_KPI_TEXT = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_MONO_INPUT = new Font("Consolas", Font.PLAIN, 13);
    public static final Font FONT_MONO_BOLD = new Font("Consolas", Font.BOLD, 13);

    private pUtil() {
    }

    public static void configurarLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Se mantiene el Look & Feel predeterminado.
        }
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BUTTON);
        UIManager.put("OptionPane.background", CANVAS_BG);
        UIManager.put("Panel.background", CANVAS_BG);
        UIManager.put("TabbedPane.font", FONT_BUTTON);
        UIManager.put("TabbedPane.background", CANVAS_BG);
        UIManager.put("TabbedPane.selected", CARD_BG);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("Label.font", FONT_BODY);
    }

    public static JPanel crearTarjeta() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, false),
                new EmptyBorder(16, 18, 16, 18)
        ));
        return panel;
    }

    public static JPanel crearTarjeta(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(CARD_BG);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, false),
                new EmptyBorder(16, 18, 16, 18)
        ));
        return panel;
    }

    public static class TarjetaKPI extends JPanel {
        private static final long serialVersionUID = 1L;
        private final JLabel lblValor;
        private final JLabel lblDetalle;

        public TarjetaKPI(String titulo, String valorInicial, String detalleInicial, Color colorAcento) {
            setLayout(new BorderLayout(0, 6));
            setBackground(CARD_BG);
            setBorder(new CompoundBorder(
                    BorderFactory.createCompoundBorder(
                            new LineBorder(BORDER_SUBTLE, 1, false),
                            BorderFactory.createMatteBorder(0, 3, 0, 0, colorAcento)
                    ),
                    new EmptyBorder(12, 14, 12, 14)
            ));

            JLabel lblTitulo = new JLabel(titulo.toUpperCase());
            lblTitulo.setFont(FONT_KPI_TITLE);
            lblTitulo.setForeground(TEXT_MUTED);

            lblValor = new JLabel(valorInicial);
            lblValor.setFont(FONT_KPI_VALUE);
            lblValor.setForeground(TEXT_PRIMARY);

            lblDetalle = new JLabel(detalleInicial != null ? detalleInicial : " ");
            lblDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblDetalle.setForeground(TEXT_MUTED);

            add(lblTitulo, BorderLayout.NORTH);
            add(lblValor, BorderLayout.CENTER);
            add(lblDetalle, BorderLayout.SOUTH);
        }

        public void actualizar(String valor, String detalle) {
            lblValor.setText(valor != null ? valor : "-");
            lblDetalle.setText(detalle != null ? detalle : " ");
        }

        public void setColorValor(Color color) {
            lblValor.setForeground(color);
        }

        public void usarFuenteTexto() {
            lblValor.setFont(FONT_KPI_TEXT);
        }
    }

    /**
     * Acción secundaria destacada (Buscar / Filtrar / Editar / Agregar / Generar) en azul pizarra apagado.
     */
    public static JButton crearBotonPrimario(String texto) {
        return crearBotonEstilizado(texto, PRIMARY, SIDEBAR_TEXT, PRIMARY_DARK, null);
    }

    /**
     * Acción principal positiva (Guardar / Cobrar y emitir / Abrir caja / Nuevo / Exportar .txt) en verde pino.
     */
    public static JButton crearBotonExito(String texto) {
        return crearBotonEstilizado(texto, SUCCESS, SIDEBAR_TEXT, SUCCESS_DARK, null);
    }

    /**
     * Acción destructiva (Eliminar / Quitar ítem / Cerrar caja / Salir) en ladrillo/terracota oscura.
     */
    public static JButton crearBotonPeligro(String texto) {
        return crearBotonEstilizado(texto, DANGER, SIDEBAR_TEXT, DANGER_DARK, null);
    }

    /**
     * Acción neutra (Limpiar / Refrescar / Cancelar / Mostrar todos / Vaciar carrito) en pergamino con borde fino.
     */
    public static JButton crearBotonSecundario(String texto) {
        return crearBotonEstilizado(texto, SECONDARY_BG, TEXT_PRIMARY, SECONDARY_HOVER, BORDER_INPUT);
    }

    private static JButton crearBotonEstilizado(String texto, Color fondo, Color textoColor, Color hover, Color bordeColor) {
        JButton btn = new JButton(texto) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color actual = !isEnabled()
                        ? new Color(0xDC, 0xD5, 0xC6)
                        : (getModel().isRollover() ? hover : fondo);
                g2.setColor(actual);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 3, 3);
                if (bordeColor != null) {
                    g2.setColor(bordeColor);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 3, 3);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(textoColor);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 15, 8, 15));
        btn.setMargin(new Insets(6, 14, 6, 14));
        return btn;
    }

    public static JTextField crearCampoTexto(int columnas) {
        JTextField campo = new JTextField(columnas);
        campo.setFont(FONT_BODY);
        campo.setForeground(TEXT_PRIMARY);
        campo.setBackground(Color.WHITE);
        campo.setCaretColor(TEXT_PRIMARY);
        campo.setBorder(bordeCampo());
        Dimension pref = new Dimension(Math.max(80, campo.getPreferredSize().width), 36);
        campo.setPreferredSize(pref);
        campo.setMinimumSize(new Dimension(70, 36));
        return campo;
    }

    public static JTextField crearCampoTextoMonoespaciado(int columnas) {
        JTextField campo = crearCampoTexto(columnas);
        campo.setFont(FONT_MONO_INPUT);
        return campo;
    }

    public static <T> JComboBox<T> crearComboBox() {
        JComboBox<T> combo = new JComboBox<>();
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_PRIMARY);
        combo.setPreferredSize(new Dimension(150, 36));
        combo.setMinimumSize(new Dimension(100, 36));
        return combo;
    }

    public static Border bordeCampo() {
        return new CompoundBorder(
                new LineBorder(BORDER_INPUT, 1, false),
                new EmptyBorder(5, 10, 5, 10)
        );
    }

    public static JLabel crearEtiquetaCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    public static JLabel crearTituloSeccion(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_SECTION);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    public static JTextArea crearAreaMonoespaciada() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(FONT_MONO);
        area.setBackground(new Color(0xF9, 0xF6, 0xEE));
        area.setForeground(TEXT_PRIMARY);
        area.setMargin(new Insets(12, 14, 12, 14));
        return area;
    }

    public static DefaultTableModel crearModeloSoloLectura(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable crearTablaEstilizada(DefaultTableModel modelo, boolean ordenable) {
        JTable tabla = new JTable(modelo);
        tabla.setFont(FONT_BODY);
        tabla.setRowHeight(31);
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(TABLE_LINE);
        tabla.setBackground(CARD_BG);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(TABLE_SELECT);
        tabla.setSelectionForeground(TEXT_PRIMARY);
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(ordenable);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setBackground(SECONDARY_BG);
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(SECONDARY_BG);
                lbl.setForeground(TEXT_PRIMARY);
                lbl.setFont(FONT_LABEL);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                        new EmptyBorder(0, 8, 0, 8)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setFont(FONT_BODY);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_BG : TABLE_ALT);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(TABLE_SELECT);
                    c.setForeground(TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, renderer);
        return tabla;
    }

    /**
     * Alinea una columna numérica o de montos (Bs) a la derecha usando fuente monoespaciada Consolas.
     */
    public static void alinearColumnaDerecha(JTable tabla, int columna) {
        DefaultTableCellRenderer right = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                c.setFont(FONT_MONO);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_BG : TABLE_ALT);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(TABLE_SELECT);
                    c.setForeground(TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(0, 8, 0, 10));
                return c;
            }
        };
        tabla.getColumnModel().getColumn(columna).setCellRenderer(right);
    }

    /**
     * Renderiza una columna de código/ID/número de comprobante en fuente monoespaciada Consolas.
     */
    public static void aplicarColumnaMonoespaciada(JTable tabla, int columna) {
        DefaultTableCellRenderer mono = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setFont(FONT_MONO);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_BG : TABLE_ALT);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(TABLE_SELECT);
                    c.setForeground(TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        tabla.getColumnModel().getColumn(columna).setCellRenderer(mono);
    }

    public static JScrollPane envolverScroll(Component comp) {
        JScrollPane scroll = new JScrollPane(comp);
        scroll.setBorder(new LineBorder(BORDER_SUBTLE, 1, false));
        scroll.getViewport().setBackground(CARD_BG);
        return scroll;
    }

    public static JPanel crearPanelFilaFormulario(String etiqueta, Component campo) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel lbl = crearEtiquetaCampo(etiqueta);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        if (campo instanceof javax.swing.JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        p.add(campo);
        return p;
    }

    /**
     * Ejecuta una consulta o acción en segundo plano con SwingWorker para evitar congelar la UI.
     */
    public static <T> void ejecutarEnFondo(
            Component padre,
            Supplier<T> tarea,
            Consumer<T> alExito,
            Consumer<Throwable> alError) {

        if (padre != null) {
            padre.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }
        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() {
                return tarea.get();
            }

            @Override
            protected void done() {
                if (padre != null) {
                    padre.setCursor(Cursor.getDefaultCursor());
                }
                try {
                    T resultado = get();
                    if (alExito != null) {
                        alExito.accept(resultado);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause() != null ? e.getCause() : e;
                    invocarManejadorError(padre, alError, causa);
                } catch (RuntimeException e) {
                    invocarManejadorError(padre, alError, e);
                }
            }
        };
        worker.execute();
    }

    private static void invocarManejadorError(Component padre, Consumer<Throwable> alError, Throwable causa) {
        try {
            if (alError != null) {
                alError.accept(causa);
            } else {
                mostrarExcepcion(padre, causa);
            }
        } catch (RuntimeException exSecundaria) {
            mostrarExcepcion(padre, exSecundaria);
        }
    }

    public static void mostrarInfo(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void mostrarAdvertencia(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.WARNING_MESSAGE);
    }

    public static void mostrarError(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarExcepcion(Component padre, Throwable ex) {
        String mensaje = (ex != null && ex.getMessage() != null && !ex.getMessage().isBlank())
                ? ex.getMessage()
                : "Ocurrió un error inesperado al procesar la operación.";
        if (ex instanceof IllegalArgumentException) {
            mostrarAdvertencia(padre, "Validación", mensaje);
        } else {
            mostrarError(padre, "Error del sistema", mensaje);
        }
    }

    public static boolean confirmar(Component padre, String titulo, String mensaje) {
        int r = JOptionPane.showConfirmDialog(
                padre,
                mensaje,
                titulo,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return r == JOptionPane.YES_OPTION;
    }

    /**
     * Abre únicamente un diálogo JFileChooser y devuelve la ruta (Path) elegida por el usuario.
     * No realiza ninguna lectura ni escritura de archivo.
     */
    public static Path seleccionarRutaExportacionTxt(Component padre, String nombreSugerido) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Exportar documento a texto (.txt)");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        if (nombreSugerido != null && !nombreSugerido.isBlank()) {
            chooser.setSelectedFile(new File(nombreSugerido));
        }
        int opcion = chooser.showSaveDialog(padre);
        if (opcion == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            return chooser.getSelectedFile().toPath();
        }
        return null;
    }

    public static Window obtenerVentanaPadre(Component comp) {
        return SwingUtilities.getWindowAncestor(comp);
    }
}
