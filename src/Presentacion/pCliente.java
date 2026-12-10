package Presentacion;

import Logica.Cliente;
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
 * Diálogo modal para alta y edición de un Cliente.
 */
public class pCliente extends JDialog {

    private static final long serialVersionUID = 1L;

    private final SistemaPOS sistema;
    private final Cliente clienteExistente;
    private boolean guardado;

    private final JTextField txtCi;
    private final JTextField txtNombre;
    private final JTextField txtNit;
    private final JTextField txtRazonSocial;

    public pCliente(Window owner, SistemaPOS sistema, Cliente clienteExistente) {
        super(owner, clienteExistente == null ? "Nuevo cliente" : "Editar cliente", ModalityType.APPLICATION_MODAL);
        this.sistema = sistema;
        this.clienteExistente = clienteExistente;

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(pUtil.CANVAS_BG);
        root.setBorder(new EmptyBorder(18, 20, 16, 20));

        JPanel form = pUtil.crearTarjeta(new GridBagLayout());

        txtCi = pUtil.crearCampoTextoMonoespaciado(24);
        txtNombre = pUtil.crearCampoTexto(24);
        txtNit = pUtil.crearCampoTextoMonoespaciado(24);
        txtRazonSocial = pUtil.crearCampoTexto(24);

        if (clienteExistente != null) {
            txtCi.setText(clienteExistente.getCi());
            txtNombre.setText(clienteExistente.getNombre());
            txtNit.setText(clienteExistente.getNit());
            txtRazonSocial.setText(clienteExistente.getRazonSocial());
        }

        agregarFila(form, 0, "CI (ej. 10925362 o 10925362-1A) *", txtCi);
        agregarFila(form, 1, "Nombre completo *", txtNombre);
        agregarFila(form, 2, "NIT (5 a 15 dígitos) *", txtNit);
        agregarFila(form, 3, "Razón social *", txtRazonSocial);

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
        int ancho = Math.max(470, getWidth());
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
        Integer id = clienteExistente != null ? clienteExistente.getIdPersona() : null;
        String ci = txtCi.getText();
        String nombre = txtNombre.getText();
        String nit = txtNit.getText();
        String razonSocial = txtRazonSocial.getText();

        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.guardarCliente(id, ci, nombre, nit, razonSocial),
                c -> {
                    this.guardado = true;
                    pUtil.mostrarInfo(this, "Cliente guardado",
                            "El cliente '" + c.getNombre() + "' se guardó correctamente.");
                    dispose();
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    public boolean isGuardado() {
        return guardado;
    }
}
