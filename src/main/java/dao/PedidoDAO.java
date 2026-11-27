/*
* Clase: PedidoDAO.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package dao;

import clases.Conexion;
import excepciones.PersistenciaException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/** Guarda un pedido y su servicio como una sola operación indivisible. */
public class PedidoDAO {
    public void registrar(int idCliente, int idServicio, int cantidad, BigDecimal precio) throws PersistenciaException {
        String sqlPedido = "INSERT INTO pedido(id_cliente, fecha, total) VALUES(?,?,?)";
        String sqlDetalle = "INSERT INTO detalle_pedido(id_pedido, id_servicio, cantidad, precio_unitario) VALUES(?,?,?,?)";
        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                int idPedido;
                try (PreparedStatement ps = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idCliente); ps.setDate(2, java.sql.Date.valueOf(LocalDate.now()));
                    ps.setBigDecimal(3, precio.multiply(BigDecimal.valueOf(cantidad)));
                    ps.executeUpdate();
                    try (var rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("No se generó el identificador del pedido.");
                        idPedido = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(sqlDetalle)) {
                    ps.setInt(1, idPedido); ps.setInt(2, idServicio); ps.setInt(3, cantidad); ps.setBigDecimal(4, precio); ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                try { con.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            }
        } catch (SQLException e) { throw new PersistenciaException("No se pudo registrar el pedido. Se revirtieron todos sus cambios.", e); }
    }
}
