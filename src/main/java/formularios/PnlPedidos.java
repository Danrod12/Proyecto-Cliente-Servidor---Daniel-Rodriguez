/*
* Clase: PnlPedidos.java
* Autores: Daniel Rodriguez y Edson Acuña
*/
package formularios;

import dao.ClienteDAO;
import dao.PedidoDAO;
import dao.ServicioDAO;
import dominio.Cliente;
import dominio.LineaPedido;
import dominio.Servicio;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** Permite armar un pedido con varias líneas de servicio. */
public class PnlPedidos extends JPanel {
    private final JComboBox<Cliente> cboClientes = new JComboBox<>();
    private final JComboBox<Servicio> cboServicios = new JComboBox<>();
    private final JSpinner spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
    private final JLabel lblEstado = new JLabel(" ");
    private final JLabel lblTotal = new JLabel("Total: ₡0.00");
    private final JButton btnRegistrar = new JButton("Registrar pedido");
    private final JButton btnActualizar = new JButton("Actualizar listas");
    private final List<LineaPedido> lineas = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Servicio", "Cantidad", "Precio unitario", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    public PnlPedidos() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Cliente:"));
        formulario.add(cboClientes);
        formulario.add(new JLabel("Servicio:"));
        formulario.add(cboServicios);
        formulario.add(new JLabel("Cantidad:"));
        formulario.add(spnCantidad);
        JButton btnAgregar = new JButton("Agregar servicio");
        JButton btnQuitar = new JButton("Quitar línea seleccionada");
        formulario.add(btnAgregar);
        formulario.add(btnQuitar);
        add(formulario, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(8, 8));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(btnRegistrar);
        acciones.add(btnActualizar);
        acciones.add(lblTotal);
        pie.add(acciones, BorderLayout.NORTH);
        pie.add(lblEstado, BorderLayout.SOUTH);
        add(pie, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregarLinea());
        btnQuitar.addActionListener(e -> quitarLinea());
        btnRegistrar.addActionListener(e -> registrar());
        btnActualizar.addActionListener(e -> cargarOpciones());
        cargarOpciones();
    }

    private void cargarOpciones() {
        Cliente clienteActual = (Cliente) cboClientes.getSelectedItem();
        Servicio servicioActual = (Servicio) cboServicios.getSelectedItem();
        Integer idClienteActual = clienteActual == null ? null : clienteActual.getId();
        Integer idServicioActual = servicioActual == null ? null : servicioActual.getId();
        lblEstado.setText("Cargando clientes y servicios...");
        setControlesActivos(false);
        new SwingWorker<Object[], Void>() {
            @Override protected Object[] doInBackground() throws Exception {
                return new Object[]{new ClienteDAO().listar(""), new ServicioDAO().listarTodos()};
            }
            @Override @SuppressWarnings("unchecked") protected void done() {
                lblEstado.setText(" ");
                btnActualizar.setEnabled(true);
                try {
                    Object[] resultado = get();
                    cboClientes.removeAllItems();
                    cboServicios.removeAllItems();
                    for (Cliente cliente : (List<Cliente>) resultado[0]) cboClientes.addItem(cliente);
                    for (Servicio servicio : (List<Servicio>) resultado[1]) cboServicios.addItem(servicio);
                    seleccionarCliente(idClienteActual);
                    seleccionarServicio(idServicioActual);
                    actualizarEstadoControles();
                } catch (Exception ex) { mostrarError(ex); }
            }
        }.execute();
    }

    private void seleccionarCliente(Integer idCliente) {
        if (idCliente == null) return;
        for (int i = 0; i < cboClientes.getItemCount(); i++) {
            if (cboClientes.getItemAt(i).getId() == idCliente) {
                cboClientes.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarServicio(Integer idServicio) {
        if (idServicio == null) return;
        for (int i = 0; i < cboServicios.getItemCount(); i++) {
            if (cboServicios.getItemAt(i).getId() == idServicio) {
                cboServicios.setSelectedIndex(i);
                return;
            }
        }
    }

    private void agregarLinea() {
        Cliente cliente = (Cliente) cboClientes.getSelectedItem();
        Servicio servicio = (Servicio) cboServicios.getSelectedItem();
        if (cliente == null || servicio == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente y un servicio.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int cantidad = (int) spnCantidad.getValue();
        spnCantidad.setValue(1);
        for (int i = 0; i < lineas.size(); i++) {
            LineaPedido actual = lineas.get(i);
            if (actual.getIdServicio() == servicio.getId()) {
                lineas.set(i, new LineaPedido(actual.getIdServicio(), actual.getNombreServicio(),
                        actual.getCantidad() + cantidad, actual.getPrecioUnitario()));
                refrescarTabla();
                return;
            }
        }
        lineas.add(new LineaPedido(servicio.getId(), servicio.getNombre(), cantidad, servicio.getPrecio()));
        refrescarTabla();
    }

    private void quitarLinea() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una línea del pedido.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        lineas.remove(tabla.convertRowIndexToModel(fila));
        refrescarTabla();
    }

    private void refrescarTabla() {
        modelo.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (LineaPedido linea : lineas) {
            modelo.addRow(new Object[]{linea.getNombreServicio(), linea.getCantidad(),
                "₡" + linea.getPrecioUnitario().toPlainString(), "₡" + linea.getSubtotal().toPlainString()});
            total = total.add(linea.getSubtotal());
        }
        lblTotal.setText("Total: ₡" + total.toPlainString());
        actualizarEstadoControles();
    }

    private void registrar() {
        Cliente cliente = (Cliente) cboClientes.getSelectedItem();
        if (cliente == null || lineas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente y agregue al menos un servicio.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<LineaPedido> copiaLineas = List.copyOf(lineas);
        setControlesActivos(false);
        btnActualizar.setEnabled(false);
        lblEstado.setText("Guardando pedido con " + copiaLineas.size() + " líneas...");
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                new PedidoDAO().registrar(cliente.getId(), copiaLineas);
                return null;
            }
            @Override protected void done() {
                setCursor(java.awt.Cursor.getDefaultCursor());
                btnActualizar.setEnabled(true);
                lblEstado.setText(" ");
                try {
                    get();
                    lineas.clear();
                    refrescarTabla();
                    JOptionPane.showMessageDialog(PnlPedidos.this, "Pedido registrado correctamente.");
                } catch (Exception ex) { mostrarError(ex); }
                actualizarEstadoControles();
            }
        }.execute();
    }

    private void setControlesActivos(boolean activos) {
        cboClientes.setEnabled(activos);
        cboServicios.setEnabled(activos);
        spnCantidad.setEnabled(activos);
        btnRegistrar.setEnabled(activos && !lineas.isEmpty());
        tabla.setEnabled(activos);
    }

    private void actualizarEstadoControles() {
        boolean listo = cboClientes.getItemCount() > 0 && cboServicios.getItemCount() > 0;
        // Todas las líneas del pedido pertenecen al cliente elegido al comenzar.
        cboClientes.setEnabled(listo && lineas.isEmpty());
        cboServicios.setEnabled(listo);
        spnCantidad.setEnabled(listo);
        tabla.setEnabled(true);
        btnRegistrar.setEnabled(listo && !lineas.isEmpty());
    }

    private void mostrarError(Exception ex) {
        Throwable causa = ex.getCause();
        String mensaje = causa == null ? "No se pudo completar la operación." : causa.getMessage();
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
