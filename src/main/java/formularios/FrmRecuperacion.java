/*
* Clase: FrmRecuperacion.java
* Autor: Daniel Alejandro Rodriguez Leon 
* Fecha: 26/11/2026
 **/
package formularios;

import dao.UsuarioDAO;
import dao.validaciones.UsuarioValidacion;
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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import puertos.Iautenticacion;


 // Recuperación de contraseña mediante contraseña temporal
 // El usuario escribe su correo y su teléfono y deben coincidir con el registro
 // el sistema genera una contraseña temporal y se la muestra.
 
public class FrmRecuperacion extends JFrame {

    private final JTextField txtCorreo = new JTextField(22);
    private final JTextField txtTelefono = new JTextField(22);
    private final JButton btnRecuperar = new JButton("Recuperar contraseña");
    private final JButton btnRegresar = new JButton("Regresar");

    public FrmRecuperacion() {
        setTitle("YyHarrington - Recuperar contraseña");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel lblTitulo = new JLabel("Recuperar contraseña", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(new Color(0, 102, 102));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 15, 0);
        panel.add(lblTitulo, g);

        agregarFila(panel, 1, "Correo electrónico", txtCorreo);
        agregarFila(panel, 2, "Teléfono registrado", txtTelefono);

        JPanel botones = new JPanel();
        botones.setBackground(Color.WHITE);
        btnRecuperar.setBackground(new Color(0, 102, 102));
        btnRecuperar.setForeground(Color.WHITE);
        botones.add(btnRecuperar);
        botones.add(btnRegresar);

        g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(15, 0, 0, 0);
        panel.add(botones, g);

        // Eventos
        btnRecuperar.addActionListener(e -> recuperar());
        btnRegresar.addActionListener(e -> regresar());
        getRootPane().setDefaultButton(btnRecuperar);

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }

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

    private void recuperar() {
        String correo = txtCorreo.getText();
        String telefono = txtTelefono.getText();
        String errorValidacion = UsuarioValidacion.ValidarRecuperacion(correo, telefono);
        if (errorValidacion != null) {
            JOptionPane.showMessageDialog(this, errorValidacion,
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnRecuperar.setEnabled(false);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        new javax.swing.SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                Iautenticacion auth = new UsuarioDAO();
                return auth.RecuperarClave(correo, telefono);
            }

            @Override
            protected void done() {
                btnRecuperar.setEnabled(true);
                setCursor(java.awt.Cursor.getDefaultCursor());
                try {
                    String temporal = get();
                    if (temporal != null) {
                        JOptionPane.showMessageDialog(FrmRecuperacion.this,
                                "Su contraseña temporal es:\n\n" + temporal
                                + "\n\nUsela para iniciar sesión.",
                                "Contraseña temporal", JOptionPane.INFORMATION_MESSAGE);
                        regresar();
                    } else {
                        JOptionPane.showMessageDialog(FrmRecuperacion.this,
                                "Correo o teléfono incorrectos.", "No se encontró la cuenta",
                                JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause();
                    String mensaje = causa == null
                            ? "No se pudo recuperar la contraseña." : causa.getMessage();
                    JOptionPane.showMessageDialog(FrmRecuperacion.this,
                            mensaje, "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void regresar() {
        new FrmLogin().setVisible(true);
        dispose();
    }
}
