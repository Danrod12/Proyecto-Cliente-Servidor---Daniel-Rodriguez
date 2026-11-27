/*
* Clase: PnlUsuarios.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package formularios;

import dao.UsuarioDAO;
import dominio.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;


// Panel de administración, disponible solo para el rol Administrador.

public class PnlUsuarios extends JPanel {

    private final UsuarioDAO dao = new UsuarioDAO();
    private final String correoAdministrador;
    private final JTextField txtBuscar = new JTextField(18);
    private final JLabel lblEstado = new JLabel(" ");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Nombre", "Teléfono", "Puesto", "Correo", "Rol", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public PnlUsuarios(String correoAdministrador) {
        super(new BorderLayout(8, 8));
        this.correoAdministrador = correoAdministrador;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnBuscar = new JButton("Buscar");
        JButton btnEditar = new JButton("Editar usuario seleccionado");
        JButton btnActualizar = new JButton("Actualizar");

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Nombre o correo:"));
        arriba.add(txtBuscar);
        arriba.add(btnBuscar);

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        abajo.add(btnEditar);
        abajo.add(btnActualizar);
        abajo.add(lblEstado);

        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> cargar());
        txtBuscar.addActionListener(e -> cargar());
        btnEditar.addActionListener(e -> editar());
        btnActualizar.addActionListener(e -> cargar());
        cargar();
    }

    private void cargar() {
        String filtro = txtBuscar.getText();
        ejecutar(() -> dao.Listar(filtro), lista -> {
            modelo.setRowCount(0);
            for (Usuario usuario : lista) {
                modelo.addRow(new Object[]{usuario.getNombre(), usuario.getTelefono(),
                    usuario.getPuesto(), usuario.getCorreo(), usuario.getRol(),
                    usuario.isActivo() ? "Activo" : "Desactivado"});
            }
        });
    }

    private void editar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario.");
            return;
        }
        fila = tabla.convertRowIndexToModel(fila);

        Usuario usuario = new Usuario(
                (String) modelo.getValueAt(fila, 0),
                (String) modelo.getValueAt(fila, 1),
                (String) modelo.getValueAt(fila, 2),
                (String) modelo.getValueAt(fila, 3));
        usuario.setRol((String) modelo.getValueAt(fila, 4));
        usuario.setActivo("Activo".equals(modelo.getValueAt(fila, 5)));

        JTextField txtNombre = new JTextField(usuario.getNombre());
        JTextField txtTelefono = new JTextField(usuario.getTelefono());
        JTextField txtPuesto = new JTextField(usuario.getPuesto());
        JComboBox<String> cboRol = new JComboBox<>(new String[]{"USUARIO", "ADMINISTRADOR"});
        cboRol.setSelectedItem(usuario.getRol());
        JCheckBox chkActivo = new JCheckBox("Usuario activo", usuario.isActivo());

        // Evita que el administrador se quite sus propios permisos durante la sesión.
        boolean esSesionActual = usuario.getCorreo().equalsIgnoreCase(correoAdministrador);
        if (esSesionActual) {
            cboRol.setEnabled(false);
            chkActivo.setEnabled(false);
        }

        Object[] campos = {"Nombre:", txtNombre, "Teléfono:", txtTelefono,
            "Puesto:", txtPuesto, "Rol:", cboRol, "Estado:", chkActivo};
        int opcion = JOptionPane.showConfirmDialog(this, campos, "Editar usuario",
                JOptionPane.OK_CANCEL_OPTION);
        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }
        if (txtNombre.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.");
            return;
        }

        usuario.setNombre(txtNombre.getText().trim());
        usuario.setTelefono(txtTelefono.getText().trim());
        usuario.setPuesto(txtPuesto.getText().trim());
        usuario.setRol((String) cboRol.getSelectedItem());
        usuario.setActivo(chkActivo.isSelected());
        ejecutar(() -> {
            dao.actualizarAdministracion(usuario);
            return true;
        }, resultado -> cargar());
    }

    private <T> void ejecutar(Tarea<T> tarea, Finalizar<T> finalizar) {
        lblEstado.setText("Procesando...");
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
                    JOptionPane.showMessageDialog(PnlUsuarios.this, mensaje,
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
