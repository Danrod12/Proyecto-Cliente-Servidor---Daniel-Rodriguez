/*
* Clase: PnlPedidos.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 27/11/2026
 **/
package formularios;

import dao.ClienteDAO;
import dao.PedidoDAO;
import dao.ServicioDAO;
import dominio.Cliente;
import dominio.Servicio;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SwingWorker;
import javax.swing.SpinnerNumberModel;


// Registra un pedido y su detalle dentro de una transacción.

public class PnlPedidos extends JPanel {

    private final JComboBox<Cliente> cboClientes = new JComboBox<>();
    private final JComboBox<Servicio> cboServicios = new JComboBox<>();
    private final JSpinner spnCantidad = new JSpinner(
            new SpinnerNumberModel(1, 1, 10000, 1));
    private final JLabel lblEstado = new JLabel(" ");
    private final JButton btnRegistrar = new JButton("Registrar pedido");
    private final JButton btnActualizar = new JButton("Actualizar listas");

    public PnlPedidos() {
        setLayout(new GridLayout(0, 2, 8, 8));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        add(new JLabel("Cliente:"));
        add(cboClientes);
        add(new JLabel("Servicio:"));
        add(cboServicios);
        add(new JLabel("Cantidad:"));
        add(spnCantidad);
        add(btnRegistrar);
        add(btnActualizar);
        add(new JLabel("Estado:"));
        add(lblEstado);

        btnRegistrar.addActionListener(e -> registrar());
        btnActualizar.addActionListener(e -> cargarOpciones());
        cargarOpciones();
    }

    private void cargarOpciones() {
        // Se limpian las listas antes de consultarlas para no duplicar opciones.
        cboClientes.removeAllItems();
        cboServicios.removeAllItems();
        lblEstado.setText("Cargando clientes y servicios...");
        btnRegistrar.setEnabled(false);
        btnActualizar.setEnabled(false);

        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                List<Cliente> clientes = new ClienteDAO().listar("");
                List<Servicio> servicios = new ServicioDAO().listarTodos();
                return new Object[]{clientes, servicios};
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                lblEstado.setText(" ");
                btnActualizar.setEnabled(true);
                try {
                    Object[] resultado = get();
                    for (Cliente cliente : (List<Cliente>) resultado[0]) {
                        cboClientes.addItem(cliente);
                    }
                    for (Servicio servicio : (List<Servicio>) resultado[1]) {
                        cboServicios.addItem(servicio);
                    }
                    btnRegistrar.setEnabled(
                            cboClientes.getItemCount() > 0 && cboServicios.getItemCount() > 0);
                } catch (Exception ex) {
                    mostrarError(ex);
                }
            }
        }.execute();
    }

    private void registrar() {
        Cliente cliente = (Cliente) cboClientes.getSelectedItem();
        Servicio servicio = (Servicio) cboServicios.getSelectedItem();
        if (cliente == null || servicio == null) {
            JOptionPane.showMessageDialog(this,
                    "Debe existir al menos un cliente y un servicio.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidad = (int) spnCantidad.getValue();
        btnRegistrar.setEnabled(false);
        btnActualizar.setEnabled(false);
        lblEstado.setText("Guardando pedido y detalle...");
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                new PedidoDAO().registrar(cliente.getId(), servicio.getId(),
                        cantidad, servicio.getPrecio());
                return null;
            }

            @Override
            protected void done() {
                setCursor(java.awt.Cursor.getDefaultCursor());
                btnRegistrar.setEnabled(true);
                btnActualizar.setEnabled(true);
                lblEstado.setText(" ");
                try {
                    get();
                    JOptionPane.showMessageDialog(PnlPedidos.this,
                            "Pedido registrado correctamente.");
                } catch (Exception ex) {
                    mostrarError(ex);
                }
            }
        }.execute();
    }

    private void mostrarError(Exception ex) {
        Throwable causa = ex.getCause();
        String mensaje = causa == null
                ? "No se pudo completar la operación." : causa.getMessage();
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
