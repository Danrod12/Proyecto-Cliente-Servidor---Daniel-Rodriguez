/*
* Clase: ClienteDAO.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package dao;

import clases.Conexion;
import excepciones.PersistenciaException;
import dominio.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    public List<Cliente> listar(String filtro) throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre, telefono, correo FROM cliente WHERE nombre LIKE ? OR correo LIKE ? ORDER BY nombre";
        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String q = "%" + (filtro == null ? "" : filtro.trim()) + "%"; ps.setString(1, q); ps.setString(2, q);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) lista.add(new Cliente(rs.getInt("id_cliente"), rs.getString("nombre"), rs.getString("telefono"), rs.getString("correo"))); }
        } catch (SQLException e) { throw new PersistenciaException("No se pudieron consultar los clientes.", e); }
        return lista;
    }
    public void guardar(Cliente c) throws PersistenciaException {
        boolean nuevo = c.getId() == 0;
        String sql = nuevo ? "INSERT INTO cliente(nombre,telefono,correo) VALUES(?,?,?)" : "UPDATE cliente SET nombre=?, telefono=?, correo=? WHERE id_cliente=?";
        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1,c.getNombre()); ps.setString(2,c.getTelefono()); ps.setString(3,c.getCorreo()); if (!nuevo) ps.setInt(4,c.getId()); ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) { throw new PersistenciaException("El correo del cliente ya está registrado.", e); }
        catch (SQLException e) { throw new PersistenciaException("No se pudo guardar el cliente.", e); }
    }
    public boolean existeCorreo(String correo, int idExcluir) throws PersistenciaException {
        String sql = "SELECT 1 FROM cliente WHERE LOWER(correo) = ? AND id_cliente <> ? LIMIT 1";
        String correoNormalizado = correo == null ? "" : correo.trim().toLowerCase();
        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correoNormalizado);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new PersistenciaException("No se pudo verificar el correo del cliente.", e); }
    }
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM cliente WHERE id_cliente=?")) { ps.setInt(1,id); ps.executeUpdate(); }
        catch (SQLIntegrityConstraintViolationException e) { throw new PersistenciaException("No se puede eliminar el cliente porque tiene pedidos asociados.", e); }
        catch (SQLException e) { throw new PersistenciaException("No se pudo eliminar el cliente.", e); }
    }
}
