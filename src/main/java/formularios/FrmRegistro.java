/*
* Clase: FrmRegistro.java
* Autor: Daniel Alejandro Rodriguez Leon 
* Fecha: 26/11/2026
 **/
package formularios;

import dao.UsuarioDAO;
import dao.validaciones.UsuarioValidacion;
import dominio.Usuario;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;


 // Formulario de registro de nuevos usuarios.
 // Datos: nombre completo, teléfono, otro dato adicional (puesto), correo y contraseña.
 
public class FrmRegistro extends JFrame {

    private final JTextField txtNombre = new JTextField(22);
    private final JTextField txtTelefono = new JTextField(22);
    private final JTextField txtPuesto = new JTextField(22);
    private final JTextField txtCorreo = new JTextField(22);
    private final JPasswordField txtClave = new JPasswordField(22);

    private final JButton btnGuardar = new JButton("Guardar");
    private final JButton btnLimpiar = new JButton("Limpiar");
    private final JButton btnRegresar = new JButton("Regresar");

    public FrmRegistro() {
        setTitle("YyHarrington - Registro de usuario");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel lblTitulo = new JLabel("Registro de usuario", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(new Color(0, 102, 102));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 15, 0);
        panel.add(lblTitulo, g);

        // Campos 
        agregarFila(panel, 1, "Nombre completo", txtNombre);
        agregarFila(panel, 2, "Teléfono", txtTelefono);
        agregarFila(panel, 3, "Puesto", txtPuesto);
        agregarFila(panel, 4, "Correo electrónico", txtCorreo);
        agregarFila(panel, 5, "Contraseña", txtClave);

        // Botones
        JPanel botones = new JPanel();
        botones.setBackground(Color.WHITE);
        btnGuardar.setBackground(new Color(0, 102, 102));
        btnGuardar.setForeground(Color.WHITE);
        botones.add(btnGuardar);
        botones.add(btnLimpiar);
        botones.add(btnRegresar);

        g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 6;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(15, 0, 0, 0);
        panel.add(botones, g);

        // Eventos
        btnGuardar.addActionListener(e -> guardar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnRegresar.addActionListener(e -> regresar());

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }

    // Agrega una fila de "etiqueta + campo" 
    private void agregarFila(JPanel panel, int fila, String texto, JComponent campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = fila;
        g.insets = new Insets(5, 0, 5, 10);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        panel.add(new JLabel(texto), g);

        g.gridx = 1;
        g.insets = new Insets(5, 0, 5, 0);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        panel.add(campo, g);
    }

    private void guardar() {
        Usuario usuario = new Usuario(
                txtNombre.getText(),
                txtTelefono.getText(),
                txtPuesto.getText(),
                txtCorreo.getText(),
                new String(txtClave.getPassword())
        );

        String errorValidacion = UsuarioValidacion.ValidarRegistro(usuario);
        if (errorValidacion != null) {
            javax.swing.JOptionPane.showMessageDialog(this, errorValidacion,
                    "Validación", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnGuardar.setEnabled(false);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        new javax.swing.SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                UsuarioDAO dao = new UsuarioDAO();
                if (dao.existeCorreo(usuario.getCorreo())) {
                    return false;
                }
                return dao.Registrar(usuario);
            }

            @Override
            protected void done() {
                btnGuardar.setEnabled(true);
                setCursor(java.awt.Cursor.getDefaultCursor());
                try {
                    if (get()) {
                        javax.swing.JOptionPane.showMessageDialog(FrmRegistro.this,
                                "Usuario creado con éxito!");
                        regresar();
                    } else {
                        javax.swing.JOptionPane.showMessageDialog(FrmRegistro.this,
                                "Ese correo electrónico ya está registrado.", "Dato repetido",
                                javax.swing.JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause();
                    String mensaje = causa == null
                            ? "No se pudo guardar el usuario." : causa.getMessage();
                    javax.swing.JOptionPane.showMessageDialog(FrmRegistro.this,
                            mensaje, "Error",
                            javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void limpiar() {
        txtNombre.setText("");
        txtTelefono.setText("");
        txtPuesto.setText("");
        txtCorreo.setText("");
        txtClave.setText("");
        txtNombre.requestFocus();
    }

    private void regresar() {
        new FrmLogin().setVisible(true);
        dispose();
    }
}
