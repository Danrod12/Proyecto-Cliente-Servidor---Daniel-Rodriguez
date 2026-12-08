/*
* Clase: PnlPedidosAdmin.java
* Autor: Daniel Alejandro Rodriguez Leon
*/
package formularios;

import archivos.ArchivoCsv;
import dao.PedidoDAO;
import dominio.PedidoClienteResumen;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/** Panel administrativo para consultar y completar pedidos de clientes. */
public class PnlPedidosAdmin extends JPanel {
    private final PedidoDAO dao = new PedidoDAO();
    private final JLabel lblEstado = new JLabel(" ");
    private final JButton btnActualizar = new JButton("Actualizar pedidos");
    private final JButton btnCompletar = new JButton("Marcar como completado");
    private final JButton btnExportar = new JButton("Exportar CSV");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Pedido", "Cliente", "Correo", "Fecha", "Servicios", "Total", "Estado"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    public PnlPedidosAdmin() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(btnActualizar);
        acciones.add(btnCompletar);
        acciones.add(btnExportar);
        acciones.add(lblEstado);

        add(acciones, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnActualizar.addActionListener(e -> cargarPedidos());
        btnCompletar.addActionListener(e -> completarSeleccionado());
        btnExportar.addActionListener(e -> exportarPedidos());
        tabla.getSelectionModel().addListSelectionListener(e -> actualizarBotonCompletar());
        btnCompletar.setEnabled(false);
        cargarPedidos();
    }

    private void cargarPedidos() {
        btnActualizar.setEnabled(false);
        btnCompletar.setEnabled(false);
        btnExportar.setEnabled(false);
        lblEstado.setText("Cargando pedidos...");
        new SwingWorker<List<PedidoClienteResumen>, Void>() {
            @Override protected List<PedidoClienteResumen> doInBackground() throws Exception {
                return dao.listarPedidosDeClientes();
            }

            @Override protected void done() {
                lblEstado.setText(" ");
                btnActualizar.setEnabled(true);
                btnExportar.setEnabled(true);
                try {
                    List<PedidoClienteResumen> pedidos = get();
                    modelo.setRowCount(0);
                    for (PedidoClienteResumen pedido : pedidos) {
                        modelo.addRow(new Object[]{pedido.getIdPedido(), pedido.getNombreCliente(),
                            pedido.getCorreoCliente(), pedido.getFecha(), pedido.getServicios(),
                            "₡" + pedido.getTotal().toPlainString(), pedido.getEstado()});
                    }
                    actualizarBotonCompletar();
                } catch (Exception ex) {
                    mostrarError(ex);
                }
            }
        }.execute();
    }

    private void exportarPedidos() {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("pedidos_clientes.csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        String[] encabezados = new String[modelo.getColumnCount()];
        Object[][] filas = new Object[modelo.getRowCount()][modelo.getColumnCount()];
        for (int columna = 0; columna < encabezados.length; columna++) {
            encabezados[columna] = modelo.getColumnName(columna);
        }
        for (int fila = 0; fila < filas.length; fila++) {
            for (int columna = 0; columna < encabezados.length; columna++) {
                filas[fila][columna] = modelo.getValueAt(fila, columna);
            }
        }

        File archivo = selector.getSelectedFile();
        btnExportar.setEnabled(false);
        lblEstado.setText("Exportando pedidos...");
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                new ArchivoCsv().exportar(encabezados, filas, archivo);
                return null;
            }

            @Override protected void done() {
                btnExportar.setEnabled(true);
                lblEstado.setText(" ");
                try {
                    get();
                    JOptionPane.showMessageDialog(PnlPedidosAdmin.this,
                            "Archivo CSV de pedidos exportado correctamente.");
                } catch (Exception ex) {
                    mostrarError(ex);
                }
            }
        }.execute();
    }

    private void completarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un pedido.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        fila = tabla.convertRowIndexToModel(fila);
        int idPedido = (int) modelo.getValueAt(fila, 0);
        String estado = (String) modelo.getValueAt(fila, 6);
        if (!"PENDIENTE".equals(estado)) {
            JOptionPane.showMessageDialog(this, "Ese pedido ya está completado.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Marcar el pedido #" + idPedido + " como completado?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmacion != JOptionPane.YES_OPTION) return;

        btnCompletar.setEnabled(false);
        lblEstado.setText("Actualizando pedido...");
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                return dao.marcarComoCompletado(idPedido);
            }

            @Override protected void done() {
                lblEstado.setText(" ");
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(PnlPedidosAdmin.this,
                                "El pedido quedó marcado como completado.");
                    } else {
                        JOptionPane.showMessageDialog(PnlPedidosAdmin.this,
                                "El pedido ya no está pendiente. Se actualizará la lista.",
                                "Aviso", JOptionPane.INFORMATION_MESSAGE);
                    }
                    cargarPedidos();
                } catch (Exception ex) {
                    mostrarError(ex);
                    actualizarBotonCompletar();
                }
            }
        }.execute();
    }

    private void actualizarBotonCompletar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            btnCompletar.setEnabled(false);
            return;
        }
        fila = tabla.convertRowIndexToModel(fila);
        btnCompletar.setEnabled("PENDIENTE".equals(modelo.getValueAt(fila, 6)));
    }

    private void mostrarError(Exception ex) {
        Throwable causa = ex.getCause();
        String mensaje = causa == null ? "No se pudo completar la operación." : causa.getMessage();
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
