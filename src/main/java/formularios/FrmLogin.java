/*
* Clase: FrmLogin.java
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
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import puertos.Iautenticacion;


// Ventana de inicio de sesión 

public class FrmLogin extends JFrame {

    private final JTextField txtCorreo = new JTextField(22);
    private final JPasswordField txtClave = new JPasswordField(22);
    private final JButton btnIngresar = new JButton("Iniciar sesión");
    private final JButton btnOlvido = new JButton("¿Olvidó su contraseña?");
    private final JButton btnRegistrarse = new JButton("Registrarse");

    public FrmLogin() {
        setTitle("YyHarrington - Inicio de sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 45, 30, 45));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 0);

        JLabel lblTitulo = new JLabel("YyHarrington", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(new Color(0, 102, 102));
        g.gridy = 0;
        panel.add(lblTitulo, g);

        JLabel lblSub = new JLabel("Inicie sesión para continuar", SwingConstants.CENTER);
        lblSub.setForeground(Color.GRAY);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 20, 0);
        panel.add(lblSub, g);

        g.insets = new Insets(5, 0, 5, 0);
        g.gridy = 2;
        panel.add(new JLabel("Correo electrónico"), g);
        g.gridy = 3;
        panel.add(txtCorreo, g);
        g.gridy = 4;
        panel.add(new JLabel("Contraseña"), g);
        g.gridy = 5;
        panel.add(txtClave, g);

        btnIngresar.setBackground(new Color(0, 102, 102));
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g.gridy = 6;
        g.insets = new Insets(18, 0, 5, 0);
        panel.add(btnIngresar, g);

        g.gridy = 7;
        g.insets = new Insets(5, 0, 5, 0);
        panel.add(btnOlvido, g);
        g.gridy = 8;
        panel.add(btnRegistrarse, g);

        // Eventos
        btnIngresar.addActionListener(e -> ingresar());
        btnOlvido.addActionListener(e -> abrirRecuperacion());
        btnRegistrarse.addActionListener(e -> abrirRegistro());
        getRootPane().setDefaultButton(btnIngresar); // Enter = iniciar sesión

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }

    private void ingresar() {
        Usuario usuario = new Usuario(txtCorreo.getText(), new String(txtClave.getPassword()));
        String errorValidacion = UsuarioValidacion.ValidarLogin(usuario);
        if (errorValidacion != null) {
            javax.swing.JOptionPane.showMessageDialog(this, errorValidacion,
                    "Validación", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        btnIngresar.setEnabled(false);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        new javax.swing.SwingWorker<Usuario, Void>() {
            @Override protected Usuario doInBackground() throws Exception {
                Iautenticacion auth = new UsuarioDAO();
                if (!auth.ValidarAcceso(usuario)) return null;
                return auth.BuscarPorCorreo(usuario.getCorreo());
            }
            @Override protected void done() {
                btnIngresar.setEnabled(true);
                setCursor(java.awt.Cursor.getDefaultCursor());
                try {
                    Usuario datos = get();
                    if (datos != null) {
                        new FrmPrincipal(datos).setVisible(true);
                        dispose();
                    } else {
                        javax.swing.JOptionPane.showMessageDialog(FrmLogin.this,
                                "Correo o contraseña incorrectos, o usuario desactivado!",
                                "Acceso denegado", javax.swing.JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause();
                    String mensaje = causa == null
                            ? "No se pudo completar el inicio de sesión." : causa.getMessage();
                    javax.swing.JOptionPane.showMessageDialog(FrmLogin.this,
                            mensaje, "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void abrirRegistro() {
        new FrmRegistro().setVisible(true);
        dispose();
    }

    private void abrirRecuperacion() {
        new FrmRecuperacion().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            System.out.println("No se pudo aplicar Nimbus: " + ex.getMessage());
        }

        java.awt.EventQueue.invokeLater(() -> new FrmLogin().setVisible(true));
    }
}
