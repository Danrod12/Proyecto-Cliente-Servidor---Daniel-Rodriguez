/*
* Clase: PnlClientes.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package formularios;

import archivos.ArchivoCsv;
import dao.ClienteDAO;
import dominio.Cliente;
import excepciones.PersistenciaException;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;


// Módulo para consultar y administrar los clientes de YyHarrington.

public class PnlClientes extends JPanel {

    private final ClienteDAO dao = new ClienteDAO();
    private final JTextField txtBuscar = new JTextField(18);
    private final JLabel lblEstado = new JLabel(" ");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Teléfono", "Correo"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public PnlClientes() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnBuscar = new JButton("Buscar");
        JButton btnNuevo = new JButton("Nuevo");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnExportar = new JButton("Exportar CSV");

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Nombre o correo:"));
        arriba.add(txtBuscar);
        arriba.add(btnBuscar);

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        abajo.add(btnNuevo);
        abajo.add(btnEditar);
        abajo.add(btnEliminar);
        abajo.add(btnExportar);
        abajo.add(lblEstado);

        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> cargar());
        txtBuscar.addActionListener(e -> cargar());
        btnNuevo.addActionListener(e -> editar(null));
        btnEditar.addActionListener(e -> editarSeleccionado());
        btnEliminar.addActionListener(e -> eliminar());
        btnExportar.addActionListener(e -> exportar());
        cargar();
    }

    private Cliente seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        fila = tabla.convertRowIndexToModel(fila);
        return new Cliente((int) modelo.getValueAt(fila, 0),
                (String) modelo.getValueAt(fila, 1),
                (String) modelo.getValueAt(fila, 2),
                (String) modelo.getValueAt(fila, 3));
    }

    private void cargar() {
        String filtro = txtBuscar.getText();
        ejecutar("Consultando clientes...", () -> dao.listar(filtro), clientes -> {
            modelo.setRowCount(0);
            for (Cliente cliente : clientes) {
                modelo.addRow(new Object[]{cliente.getId(), cliente.getNombre(),
                    cliente.getTelefono(), cliente.getCorreo()});
            }
        });
    }

    private void editarSeleccionado() {
        Cliente cliente = seleccionado();
        if (cliente == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        editar(cliente);
    }

    private void editar(Cliente actual) {
        JTextField txtNombre = new JTextField(actual == null ? "" : actual.getNombre(), 16);
        JTextField txtTelefono = new JTextField(actual == null ? "" : actual.getTelefono(), 16);
        JTextField txtCorreo = new JTextField(actual == null ? "" : actual.getCorreo(), 16);
        String titulo = actual == null ? "Nuevo cliente" : "Editar cliente";
        JDialog dialogo = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(this), titulo,
                Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        campos.add(new JLabel("Nombre completo:"));
        campos.add(txtNombre);
        campos.add(new JLabel("Teléfono:"));
        campos.add(txtTelefono);
        campos.add(new JLabel("Correo:"));
        campos.add(txtCorreo);

        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contenido.add(campos, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);
        dialogo.setContentPane(contenido);

        btnCancelar.addActionListener(e -> dialogo.dispose());
        btnGuardar.addActionListener(e -> {
            String telefonoLimpio = txtTelefono.getText().replaceAll("[\\s-]", "");
            boolean correoValido = txtCorreo.getText().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
            boolean telefonoValido = telefonoLimpio.matches("(\\+?506)?\\d{8}");
            if (txtNombre.getText().isBlank() || !correoValido || !telefonoValido) {
                JOptionPane.showMessageDialog(dialogo,
                        "Ingrese nombre, correo válido y teléfono de 8 dígitos.",
                        "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Cliente cliente = new Cliente(actual == null ? 0 : actual.getId(),
                    txtNombre.getText().trim(), txtTelefono.getText().trim(),
                    txtCorreo.getText().trim().toLowerCase());
            btnGuardar.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    if (dao.existeCorreo(cliente.getCorreo(), cliente.getId())) {
                        throw new PersistenciaException("Ese correo ya pertenece a otro cliente.");
                    }
                    dao.guardar(cliente);
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        dialogo.dispose();
                        cargar();
                    } catch (Exception ex) {
                        btnGuardar.setEnabled(true);
                        Throwable causa = ex.getCause();
                        String mensaje = causa == null ? "No se pudo guardar el cliente." : causa.getMessage();
                        JOptionPane.showMessageDialog(dialogo, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });

        dialogo.getRootPane().setDefaultButton(btnGuardar);
        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void eliminar() {
        Cliente cliente = seleccionado();
        if (cliente == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla.");
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Eliminar a " + cliente.getNombre() + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        ejecutar("Eliminando cliente...", () -> {
            dao.eliminar(cliente.getId());
            return true;
        }, resultado -> cargar());
    }

    private void exportar() {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("clientes.csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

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
        ejecutar("Exportando CSV...", () -> {
            new ArchivoCsv().exportar(encabezados, filas, archivo);
            return true;
        }, resultado -> JOptionPane.showMessageDialog(this, "Archivo CSV exportado."));
    }

    private <T> void ejecutar(String estado, Tarea<T> tarea, Finalizar<T> finalizar) {
        lblEstado.setText(estado);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return tarea.ejecutar();
            }

            @Override
            protected void done() {
                setCursor(java.awt.Cursor.getDefaultCursor());
                lblEstado.setText(" ");
                try {
                    finalizar.aceptar(get());
                } catch (Exception ex) {
                    Throwable causa = ex.getCause();
                    String mensaje = causa == null
                            ? "No se pudo completar la operación." : causa.getMessage();
                    JOptionPane.showMessageDialog(PnlClientes.this, mensaje,
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private interface Tarea<T> {
        T ejecutar() throws Exception;
    }

    private interface Finalizar<T> {
        void aceptar(T resultado);
    }
}
