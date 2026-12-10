package Presentacion;

import Logica.Cliente;
import Logica.SistemaPOS;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Vista de administración del catálogo de Clientes.
 */
public class pListarClientes extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaPOS sistema;
    private final JTextField txtBuscar;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private List<Cliente> clientesMostrados;

    public pListarClientes(SistemaPOS sistema) {
        this.sistema = sistema;
        this.clientesMostrados = new ArrayList<>();

        setLayout(new BorderLayout(0, 14));
        setBackground(pUtil.CANVAS_BG);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel barra = pUtil.crearTarjeta(new BorderLayout(12, 8));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelBusqueda.setOpaque(false);
        txtBuscar = pUtil.crearCampoTexto(24);
        JButton btnBuscar = pUtil.crearBotonPrimario("Buscar");
        JButton btnLimpiar = pUtil.crearBotonSecundario("Limpiar");
        JButton btnRefrescar = pUtil.crearBotonSecundario("Refrescar");

        panelBusqueda.add(pUtil.crearEtiquetaCampo("Filtro:"));
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnLimpiar);
        panelBusqueda.add(btnRefrescar);

        JPanel panelCrud = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelCrud.setOpaque(false);
        JButton btnNuevo = pUtil.crearBotonExito("Nuevo");
        JButton btnEditar = pUtil.crearBotonPrimario("Editar");
        JButton btnEliminar = pUtil.crearBotonPeligro("Eliminar");

        panelCrud.add(btnNuevo);
        panelCrud.add(btnEditar);
        panelCrud.add(btnEliminar);

        barra.add(panelBusqueda, BorderLayout.WEST);
        barra.add(panelCrud, BorderLayout.EAST);

        modelo = pUtil.crearModeloSoloLectura("ID", "CI", "Nombre", "NIT", "Razón Social");
        tabla = pUtil.crearTablaEstilizada(modelo, true);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(55);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(230);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(260);
        pUtil.aplicarColumnaMonoespaciada(tabla, 0);
        pUtil.aplicarColumnaMonoespaciada(tabla, 1);
        pUtil.aplicarColumnaMonoespaciada(tabla, 3);

        JPanel tarjetaTabla = pUtil.crearTarjeta(new BorderLayout());
        tarjetaTabla.add(pUtil.envolverScroll(tabla), BorderLayout.CENTER);

        add(barra, BorderLayout.NORTH);
        add(tarjetaTabla, BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> cargarClientes(txtBuscar.getText()));
        txtBuscar.addActionListener(e -> cargarClientes(txtBuscar.getText()));
        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            cargarClientes("");
        });
        btnRefrescar.addActionListener(e -> cargarClientes(txtBuscar.getText()));
        btnNuevo.addActionListener(e -> abrirModal(null));
        btnEditar.addActionListener(e -> editarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarSeleccionado();
                }
            }
        });
    }

    public void recargarDatos() {
        cargarClientes(txtBuscar.getText());
    }

    private void cargarClientes(String filtro) {
        pUtil.ejecutarEnFondo(
                this,
                () -> sistema.buscarClientes(filtro),
                lista -> {
                    clientesMostrados = new ArrayList<>(lista);
                    modelo.setRowCount(0);
                    for (Cliente c : clientesMostrados) {
                        modelo.addRow(new Object[]{
                                c.getIdPersona(),
                                c.getCi(),
                                c.getNombre(),
                                c.getNit(),
                                c.getRazonSocial()
                        });
                    }
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }

    private Cliente obtenerSeleccionado() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return null;
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        return clientesMostrados.get(filaModelo);
    }

    private void abrirModal(Cliente existente) {
        pCliente dialogo = new pCliente(pUtil.obtenerVentanaPadre(this), sistema, existente);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            cargarClientes(txtBuscar.getText());
        }
    }

    private void editarSeleccionado() {
        Cliente seleccionado = obtenerSeleccionado();
        if (seleccionado == null) {
            pUtil.mostrarAdvertencia(this, "Selección requerida", "Seleccione un cliente de la tabla para editar.");
            return;
        }
        abrirModal(seleccionado);
    }

    private void eliminarSeleccionado() {
        Cliente seleccionado = obtenerSeleccionado();
        if (seleccionado == null) {
            pUtil.mostrarAdvertencia(this, "Selección requerida", "Seleccione un cliente de la tabla para eliminar.");
            return;
        }
        boolean confirmado = pUtil.confirmar(
                this,
                "Confirmar baja de cliente",
                "¿Desea dar de baja al cliente '" + seleccionado.getNombre() + "' (NIT: " + seleccionado.getNit() + ")?"
        );
        if (!confirmado) {
            return;
        }
        pUtil.ejecutarEnFondo(
                this,
                () -> {
                    sistema.eliminarCliente(seleccionado.getIdPersona());
                    return null;
                },
                ok -> {
                    pUtil.mostrarInfo(this, "Cliente dado de baja", "El cliente fue dado de baja correctamente.");
                    cargarClientes(txtBuscar.getText());
                },
                ex -> pUtil.mostrarExcepcion(this, ex)
        );
    }
}
