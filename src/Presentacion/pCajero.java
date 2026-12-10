package Presentacion;

import Logica.Cajero;
import Logica.SistemaPOS;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Diálogo modal para alta y edición de un Cajero.
 */
public class pCajero extends JDialog {

    private static final long serialVersionUID = 1L;

    private final SistemaPOS sistema;
    private final Cajero cajeroExistente;
    private boolean guardado;

    private final JTextField txtCi;
    private final JTextField txtNombre;
    private final JTextField txtCodigoEmpleado;
    private final JComboBox<String> cmbTurno;

    public pCajero(Window owner, SistemaPOS sistema, Cajero cajeroExistente) {
        super(owner, cajeroExistente == null ? "Nuevo cajero" : "Editar cajero", ModalityType.APPLICATION_MODAL);
        this.sistema = sistema;
        this.cajeroExistente = cajeroExistente;

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(pUtil.CANVAS_BG);
        root.setBorder(new EmptyBorder(18, 20, 16, 20));

        JPanel form = pUtil.crearTarjeta(new GridBagLayout());

        txtCi = pUtil.crearCampoTextoMonoespaciado(24);
        txtNombre = pUtil.crearCampoTexto(24);
        txtCodigoEmpleado = pUtil.crearCampoTextoMonoespaciado(24);
        cmbTurno = pUtil.crearComboBox();
        cmbTurno.addItem("Mañana");
        cmbTurno.addItem("Tarde");
        cmbTurno.addItem("Noche");

        if (cajeroExistente != null) {
            txtCi.setText(cajeroExistente.getCi());
            txtNombre.setText(cajeroExistente.getNombre());
            txtCodigoEmpleado.setText(cajeroExistente.getCodigoEmpleado());
            cmbTurno.setSelectedItem(cajeroExistente.getTurno());
        }

        agregarFila(form, 0, "CI (ej. 10925362 o 10925362-1A) *", txtCi);
        agregarFila(form, 1, "Nombre completo *", txtNombre);
        agregarFila(form, 2, "Código de empleado (ej. CAJ-004) *", txtCodigoEmpleado);
        agregarFila(form, 3, "Turno *", cmbTurno);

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

    private void agregarFila(JPanel panel, int fila, String etiqueta, Component campo) {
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
        Integer id = cajeroExistente != null ? cajeroExistente.getIdPersona() : null;
        String ci = txtCi.getText();
        String nombre = txtNombre.getText();
        String codigo = txtCodigoEmpleado.getText();
        String turno = String.valueOf(cmbTurno.getSelectedItem());

        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.guardarCajero(id, ci, nombre, codigo, turno),
                c -> {
                    this.guardado = true;
                    pUtil.mostrarInfo(this, "Cajero guardado",
                            "El cajero '" + c.getNombre() + "' se guardó correctamente.");
                    dispose();
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    public boolean isGuardado() {
        return guardado;
    }
}
