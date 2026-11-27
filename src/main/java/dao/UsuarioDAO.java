/*
* Clase: UsuarioDAO.java
* Autores: Daniel Rodriguez y Edson Acuña 
* Fecha: 26/11/2026
 **/
package dao;

import clases.ClsEncriptar;
import clases.Conexion;
import dao.validaciones.UsuarioValidacion;
import dominio.Usuario;
import excepciones.PersistenciaException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import puertos.Iautenticacion;

public class UsuarioDAO implements Iautenticacion {

    private static void mostrarError(String mensaje) {
        Runnable mostrar = () -> JOptionPane.showMessageDialog(null, mensaje, "Error!", JOptionPane.ERROR_MESSAGE);
        if (javax.swing.SwingUtilities.isEventDispatchThread()) mostrar.run();
        else javax.swing.SwingUtilities.invokeLater(mostrar);
    }

    // LOGIN: busca el correo, calcula el hash con el salt guardado y compara
    
    @Override
    public boolean ValidarAcceso(Usuario u) {
        String correo = u.getCorreo() == null ? "" : u.getCorreo().trim().toLowerCase();
        if (!UsuarioValidacion.ValidarLogin(u)) {
            registrarIntento(correo, false);
            return false;
        }

        String sql = "SELECT clave, salt, rol, activo FROM usuario WHERE correo = ?";
        boolean acceso = false;

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getCorreo());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && rs.getBoolean("activo")) {
                    String hash = ClsEncriptar.encriptaSHA256(u.getClave(), rs.getString("salt"));
                    acceso = hash.equalsIgnoreCase(rs.getString("clave"));
                    if (acceso) u.setRol(rs.getString("rol"));
                }
            }

        } catch (SQLException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
        registrarIntento(correo, acceso);
        if (!acceso) mostrarError("Correo o contraseña incorrectos, o usuario desactivado!");
        return acceso;
    }

    private void registrarIntento(String correo, boolean exitoso) {
        try { new BitacoraDAO().registrar(correo, exitoso); }
        catch (PersistenciaException e) { mostrarError(e.getMessage()); }
    }

    
    // REGISTRO: valida, genera el hash y guarda en MySQL
    
    @Override
    public boolean Registrar(Usuario u) {

        if (!UsuarioValidacion.ValidarRegistro(u)) {
            return false;
        }

        u.setSalt(ClsEncriptar.generarSalt());
        u.setClave(ClsEncriptar.encriptaSHA256(u.getClave(), u.getSalt()));

        String sql = "INSERT INTO usuario(nombre, telefono, puesto, correo, clave, salt, rol, activo) "
                + "VALUES(?,?,?,?,?,?,?,?)";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getTelefono());
            ps.setString(3, u.getPuesto());
            ps.setString(4, u.getCorreo());
            ps.setString(5, u.getClave());
            ps.setString(6, u.getSalt());
            ps.setString(7, "USUARIO");
            ps.setBoolean(8, true);

            ps.executeUpdate();

            return true;

        } catch (SQLException e) {

            String mensaje;

            switch (e.getErrorCode()) {
                case 1062:
                    mensaje = "El correo electrónico ya existe!";
                    break;
                default:
                    mensaje = "Error de base de datos: " + e.getMessage();
            }

            mostrarError(mensaje);
            return false;
        }
    }

    
    // BUSCAR: trae los datos del usuario 
    
    @Override
    public Usuario BuscarPorCorreo(String correo) {

        String sql = "SELECT nombre, telefono, puesto, correo, rol, activo FROM usuario WHERE correo = ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo.trim().toLowerCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = new Usuario(
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("puesto"),
                            rs.getString("correo"));
                    usuario.setRol(rs.getString("rol"));
                    usuario.setActivo(rs.getBoolean("activo"));
                    return usuario;
                }
                return null;
            }

        } catch (SQLException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
            return null;
        }
    }

    
    // RECUPERACION: contraseña temporal - Se verifica que el correo y el teléfono coincidan con el registro
    
    @Override
    public String RecuperarClave(String correo, String telefono) {

        if (!UsuarioValidacion.ValidarRecuperacion(correo, telefono)) {
            return null;
        }

        String sqlBuscar = "SELECT telefono FROM usuario WHERE correo = ?";
        String sqlActualizar = "UPDATE usuario SET clave = ?, salt = ? WHERE correo = ?";
        String correoLimpio = correo.trim().toLowerCase();

        try (Connection con = Conexion.getConnection()) {

            // Verificar que el teléfono coincida con el registrado
            try (PreparedStatement ps = con.prepareStatement(sqlBuscar)) {
                ps.setString(1, correoLimpio);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        mostrarError("Correo o teléfono incorrectos!");
                        return null;
                    }

                    String guardado = rs.getString("telefono").replaceAll("[\\s-]", "");
                    String ingresado = telefono.replaceAll("[\\s-]", "");

                    if (!guardado.equals(ingresado)) {
                        mostrarError("Correo o teléfono incorrectos!");
                        return null;
                    }
                }
            }

            // Generar contraseña temporal y guardarla 
            String temporal = generarTemporal();
            String salt = ClsEncriptar.generarSalt();
            String hash = ClsEncriptar.encriptaSHA256(temporal, salt);

            try (PreparedStatement ps = con.prepareStatement(sqlActualizar)) {
                ps.setString(1, hash);
                ps.setString(2, salt);
                ps.setString(3, correoLimpio);
                ps.executeUpdate();
            }

            return temporal;

        } catch (SQLException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
            return null;
        }
    }

    // Contraseña temporal de 8 caracteres 
    private String generarTemporal() {
        String letras = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
        SecureRandom azar = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(letras.charAt(azar.nextInt(letras.length())));
        }
        return sb.toString();
    }

    
    // LISTAR: todos los usuarios registrados
    
    @Override
    public ArrayList<Usuario> Listar() {
        try { return Listar(""); }
        catch (PersistenciaException e) { mostrarError(e.getMessage()); return new ArrayList<>(); }
    }

    public ArrayList<Usuario> Listar(String filtro) throws PersistenciaException {
        ArrayList<Usuario> lista = new ArrayList<>();
        String sql = "SELECT nombre, telefono, puesto, correo, rol, activo FROM usuario WHERE nombre LIKE ? OR correo LIKE ? ORDER BY nombre";
        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String q = "%" + (filtro == null ? "" : filtro.trim()) + "%";
            ps.setString(1, q); ps.setString(2, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario usuario = new Usuario(rs.getString("nombre"), rs.getString("telefono"), rs.getString("puesto"), rs.getString("correo"));
                    usuario.setRol(rs.getString("rol")); usuario.setActivo(rs.getBoolean("activo")); lista.add(usuario);
                }
            }
        } catch (SQLException e) { throw new PersistenciaException("No se pudieron consultar los usuarios.", e); }
        return lista;
    }

    public void actualizarAdministracion(Usuario u) throws PersistenciaException {
        String sql = "UPDATE usuario SET nombre=?, telefono=?, puesto=?, rol=?, activo=? WHERE correo=?";
        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre()); ps.setString(2, u.getTelefono()); ps.setString(3, u.getPuesto());
            ps.setString(4, u.getRol()); ps.setBoolean(5, u.isActivo()); ps.setString(6, u.getCorreo());
            if (ps.executeUpdate() == 0) throw new PersistenciaException("No se encontró el usuario seleccionado.");
        } catch (SQLException e) { throw new PersistenciaException("No se pudo actualizar el usuario.", e); }
    }
}
