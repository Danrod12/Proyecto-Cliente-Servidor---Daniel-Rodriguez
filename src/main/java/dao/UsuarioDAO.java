/*
* Clase: UsuarioDAO.java
* Autores: Daniel Rodriguez y Edson Acuña 
* Fecha: 26/11/2026
 **/
package dao;

import clases.ClsEncriptar;
import clases.Conexion;
import dominio.Usuario;
import excepciones.PersistenciaException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import puertos.Iautenticacion;

public class UsuarioDAO implements Iautenticacion {

    // LOGIN: busca el correo, calcula el hash con el salt guardado y compara
    
    @Override
    public boolean ValidarAcceso(Usuario u) throws PersistenciaException {
        String correo = u.getCorreo() == null ? "" : u.getCorreo().trim().toLowerCase();
        String sql = "SELECT clave, salt, rol, activo FROM usuario WHERE correo = ?";
        boolean acceso = false;

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && rs.getBoolean("activo")) {
                    String hash = ClsEncriptar.encriptaSHA256(u.getClave(), rs.getString("salt"));
                    acceso = hash.equalsIgnoreCase(rs.getString("clave"));
                    if (acceso) u.setRol(rs.getString("rol"));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el acceso del usuario.", e);
        }
        registrarIntento(correo, acceso);
        return acceso;
    }

    private void registrarIntento(String correo, boolean exitoso) throws PersistenciaException {
        new BitacoraDAO().registrar(correo, exitoso);
    }

    public boolean existeCorreo(String correo) throws PersistenciaException {
        String sql = "SELECT 1 FROM usuario WHERE LOWER(correo) = ? LIMIT 1";
        String correoNormalizado = correo == null ? "" : correo.trim().toLowerCase();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correoNormalizado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo verificar el correo del usuario.", e);
        }
    }

    
    // REGISTRO: valida, genera el hash y guarda en MySQL
    
    @Override
    public boolean Registrar(Usuario u) throws PersistenciaException {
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
            String mensaje = e.getErrorCode() == 1062
                    ? "El correo electrónico ya existe."
                    : "No se pudo registrar el usuario.";
            throw new PersistenciaException(mensaje, e);
        }
    }

    
    // BUSCAR: trae los datos del usuario 
    
    @Override
    public Usuario BuscarPorCorreo(String correo) throws PersistenciaException {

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
            throw new PersistenciaException("No se pudieron consultar los datos del usuario.", e);
        }
    }

    
    // RECUPERACION: contraseña temporal - Se verifica que el correo y el teléfono coincidan con el registro
    
    @Override
    public String RecuperarClave(String correo, String telefono) throws PersistenciaException {
        String sqlBuscar = "SELECT telefono FROM usuario WHERE correo = ?";
        String sqlActualizar = "UPDATE usuario SET clave = ?, salt = ? WHERE correo = ?";
        String correoLimpio = correo.trim().toLowerCase();

        try (Connection con = Conexion.getConnection()) {

            // Verificar que el teléfono coincida con el registrado
            try (PreparedStatement ps = con.prepareStatement(sqlBuscar)) {
                ps.setString(1, correoLimpio);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }

                    String guardado = rs.getString("telefono").replaceAll("[\\s-]", "");
                    String ingresado = telefono.replaceAll("[\\s-]", "");

                    if (!guardado.equals(ingresado)) {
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
            throw new PersistenciaException("No se pudo recuperar la contraseña.", e);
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
    public ArrayList<Usuario> Listar() throws PersistenciaException {
        return Listar("");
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
