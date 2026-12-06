/*
* Clase: PnlServicios.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package formularios;

import archivos.ArchivoCsv;
import dao.ServicioDAO;
import dominio.Servicio;
import excepciones.PersistenciaException;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.math.BigDecimal;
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


// Módulo para consultar y administrar los servicios de YyHarrington.

public class PnlServicios extends JPanel {

    private final ServicioDAO dao = new ServicioDAO();
    private final JTextField txtBuscar = new JTextField(18);
    private final JLabel lblEstado = new JLabel(" ");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Servicio", "Descripción", "Precio"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public PnlServicios() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnBuscar = new JButton("Buscar");
        JButton btnNuevo = new JButton("Nuevo");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnExportar = new JButton("Exportar CSV");

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Servicio:"));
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

    private Servicio seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        fila = tabla.convertRowIndexToModel(fila);
        return new Servicio((int) modelo.getValueAt(fila, 0),
                (String) modelo.getValueAt(fila, 1),
                (String) modelo.getValueAt(fila, 2),
                new BigDecimal(modelo.getValueAt(fila, 3).toString()));
    }

    private void cargar() {
        String filtro = txtBuscar.getText();
        ejecutar("Consultando servicios...", () -> dao.listar(filtro), lista -> {
            modelo.setRowCount(0);
            for (Servicio servicio : lista) {
                modelo.addRow(new Object[]{servicio.getId(), servicio.getNombre(),
                    servicio.getDescripcion(), servicio.getPrecio()});
            }
        });
    }

    private void editarSeleccionado() {
        Servicio servicio = seleccionado();
        if (servicio == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un servicio de la tabla.");
            return;
        }
        editar(servicio);
    }

    private void editar(Servicio actual) {
        JTextField txtNombre = new JTextField(actual == null ? "" : actual.getNombre(), 16);
        JTextField txtDescripcion = new JTextField(actual == null ? "" : actual.getDescripcion(), 16);
        JTextField txtPrecio = new JTextField(
                actual == null ? "" : actual.getPrecio().toPlainString(), 16);
        String titulo = actual == null ? "Nuevo servicio" : "Editar servicio";
        JDialog dialogo = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(this), titulo,
                Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        campos.add(new JLabel("Nombre:"));
        campos.add(txtNombre);
        campos.add(new JLabel("Descripción:"));
        campos.add(txtDescripcion);
        campos.add(new JLabel("Precio (mayor que 0):"));
        campos.add(txtPrecio);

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
            BigDecimal precio;
            try {
                precio = new BigDecimal(txtPrecio.getText().trim());
                if (txtNombre.getText().isBlank() || precio.signum() <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo,
                        "Complete el nombre e ingrese un precio numérico mayor que cero.",
                        "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Servicio servicio = new Servicio(actual == null ? 0 : actual.getId(),
                    txtNombre.getText().trim(), txtDescripcion.getText().trim(), precio);
            btnGuardar.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    if (dao.existeNombre(servicio.getNombre(), servicio.getId())) {
                        throw new PersistenciaException("Ya existe un servicio con ese nombre.");
                    }
                    dao.guardar(servicio);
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
                        String mensaje = causa == null ? "No se pudo guardar el servicio." : causa.getMessage();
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
        Servicio servicio = seleccionado();
        if (servicio == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un servicio de la tabla.");
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el servicio " + servicio.getNombre() + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        ejecutar("Eliminando servicio...", () -> {
            dao.eliminar(servicio.getId());
            return true;
        }, resultado -> cargar());
    }

    private void exportar() {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("servicios.csv"));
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
                    JOptionPane.showMessageDialog(PnlServicios.this, mensaje,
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
