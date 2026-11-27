/*
* Clase: BitacoraDAO.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package dao;

import clases.Conexion;
import excepciones.PersistenciaException;
import dominio.BitacoraAcceso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BitacoraDAO {
    public void registrar(String correo, boolean exitoso) throws PersistenciaException {
        String sql = "INSERT INTO bitacora_acceso(correo, resultado, fecha_hora) VALUES(?,?,?)";
        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo == null || correo.isBlank() ? "(sin correo)" : correo.trim().toLowerCase());
            ps.setBoolean(2, exitoso);
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) { throw new PersistenciaException("No se pudo guardar el intento de acceso.", e); }
    }

    public List<BitacoraAcceso> listar() throws PersistenciaException {
        List<BitacoraAcceso> lista = new ArrayList<>();
        String sql = "SELECT correo, resultado, fecha_hora FROM bitacora_acceso ORDER BY fecha_hora DESC";
        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new BitacoraAcceso(rs.getString("correo"), rs.getBoolean("resultado"),
                    rs.getTimestamp("fecha_hora").toLocalDateTime()));
        } catch (SQLException e) { throw new PersistenciaException("No se pudo consultar la bitácora.", e); }
        return lista;
    }
}
