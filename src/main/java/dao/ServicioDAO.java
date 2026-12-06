/*
* Clase: ServicioDAO.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package dao;

import clases.Conexion;
import excepciones.PersistenciaException;
import dominio.Servicio;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ServicioDAO {
    public List<Servicio> listar(String filtro) throws PersistenciaException {
        List<Servicio> lista = new ArrayList<>();
        String sql = "SELECT id_servicio,nombre,descripcion,precio FROM servicio WHERE nombre LIKE ? ORDER BY nombre";
        try (Connection con=Conexion.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setString(1,"%"+(filtro==null?"":filtro.trim())+"%");
            try(ResultSet rs=ps.executeQuery()){while(rs.next())lista.add(new Servicio(rs.getInt("id_servicio"),rs.getString("nombre"),rs.getString("descripcion"),rs.getBigDecimal("precio")));}
        } catch(SQLException e){throw new PersistenciaException("No se pudieron consultar los servicios.",e);} return lista;
    }
    public List<Servicio> listarTodos() throws PersistenciaException { return listar(""); }
    public void guardar(Servicio s) throws PersistenciaException {
        boolean nuevo=s.getId()==0; String sql=nuevo?"INSERT INTO servicio(nombre,descripcion,precio) VALUES(?,?,?)":"UPDATE servicio SET nombre=?,descripcion=?,precio=? WHERE id_servicio=?";
        try(Connection con=Conexion.getConnection();PreparedStatement ps=con.prepareStatement(sql)){ps.setString(1,s.getNombre());ps.setString(2,s.getDescripcion());ps.setBigDecimal(3,s.getPrecio());if(!nuevo)ps.setInt(4,s.getId());ps.executeUpdate();}
        catch(SQLIntegrityConstraintViolationException e){throw new PersistenciaException("Ya existe un servicio con ese nombre o está relacionado con pedidos.",e);}
        catch(SQLException e){throw new PersistenciaException("No se pudo guardar el servicio.",e);}
    }
    public boolean existeNombre(String nombre, int idExcluir) throws PersistenciaException {
        String sql = "SELECT 1 FROM servicio WHERE LOWER(nombre) = ? AND id_servicio <> ? LIMIT 1";
        String nombreNormalizado = nombre == null ? "" : nombre.trim().toLowerCase();
        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreNormalizado);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new PersistenciaException("No se pudo verificar el nombre del servicio.", e); }
    }
    public void eliminar(int id) throws PersistenciaException {
        try(Connection con=Conexion.getConnection();PreparedStatement ps=con.prepareStatement("DELETE FROM servicio WHERE id_servicio=?")){ps.setInt(1,id);ps.executeUpdate();}
        catch(SQLIntegrityConstraintViolationException e){throw new PersistenciaException("No se puede eliminar el servicio porque está incluido en pedidos.",e);}
        catch(SQLException e){throw new PersistenciaException("No se pudo eliminar el servicio.",e);}
    }
}
