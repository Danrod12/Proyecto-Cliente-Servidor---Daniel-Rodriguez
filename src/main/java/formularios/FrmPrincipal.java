/*
* Clase: FrmPrincipal.java
* Autor: Daniel Alejandro Rodriguez Leon
* Fecha: 26/11/2026
 **/
package formularios;

import dominio.Usuario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;


// Ventana a la que se accede cuando el inicio de sesión es correcto.
// Los módulos de administración solo se agregan para el rol Administrador.

public class FrmPrincipal extends JFrame {

    private final Usuario usuario;

    // Conserva el constructor que utilizaba el primer avance.
    public FrmPrincipal(String nombre) {
        this(crearUsuarioBasico(nombre));
    }

    public FrmPrincipal(Usuario usuario) {
        this.usuario = usuario;
        setTitle("YyHarrington - Sistema");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel lblSesion = new JLabel(
                "  Sesión: " + usuario.getNombre() + " | Rol: " + usuario.getRol());
        lblSesion.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSesion.setForeground(new Color(0, 102, 102));

        JTabbedPane modulos = new JTabbedPane();
        modulos.addTab("Clientes", new PnlClientes());
        modulos.addTab("Servicios", new PnlServicios());
        modulos.addTab("Pedidos", new PnlPedidos());

        if (esAdministrador()) {
            modulos.addTab("Administrar usuarios", new PnlUsuarios(usuario.getCorreo()));
            modulos.addTab("Bitácora de accesos", new PnlBitacora());
            modulos.addTab("Pedidos de clientes", new PnlPedidosAdmin());
        }

        JMenuBar barra = new JMenuBar();
        JMenu menu = new JMenu("Sistema");
        JMenuItem cerrar = new JMenuItem("Cerrar sesión");
        cerrar.addActionListener(e -> cerrarSesion());
        menu.add(cerrar);
        barra.add(menu);
        setJMenuBar(barra);

        add(lblSesion, BorderLayout.NORTH);
        add(modulos, BorderLayout.CENTER);
        setSize(900, 580);
        setLocationRelativeTo(null);
    }

    private boolean esAdministrador() {
        return "ADMINISTRADOR".equalsIgnoreCase(usuario.getRol());
    }

    private static Usuario crearUsuarioBasico(String nombre) {
        Usuario usuario = new Usuario(nombre, "", "", "");
        usuario.setRol("USUARIO");
        return usuario;
    }

    private void cerrarSesion() {
        new FrmLogin().setVisible(true);
        dispose();
    }
}
