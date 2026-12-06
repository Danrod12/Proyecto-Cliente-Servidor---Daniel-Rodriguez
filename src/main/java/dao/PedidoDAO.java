/*
* Clase: PedidoDAO.java
* Autores: Daniel Rodriguez y Edson Acuña
*/
package dao;

import clases.Conexion;
import dominio.LineaPedido;
import excepciones.PersistenciaException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

/** Guarda el encabezado y todas las líneas de un pedido de forma indivisible. */
public class PedidoDAO {
    public void registrar(int idCliente, List<LineaPedido> lineas) throws PersistenciaException {
        if (idCliente <= 0 || lineas == null || lineas.isEmpty()) {
            throw new PersistenciaException("Seleccione un cliente y agregue al menos un servicio.");
        }

        BigDecimal total = lineas.stream()
                .map(LineaPedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String sqlPedido = "INSERT INTO pedido(id_cliente, fecha, total) VALUES(?,?,?)";
        String sqlDetalle = "INSERT INTO detalle_pedido(id_pedido, id_servicio, cantidad, precio_unitario) VALUES(?,?,?,?)";

        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                int idPedido;
                try (PreparedStatement ps = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idCliente);
                    ps.setDate(2, java.sql.Date.valueOf(LocalDate.now()));
                    ps.setBigDecimal(3, total);
                    ps.executeUpdate();
                    try (var rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("No se generó el identificador del pedido.");
                        idPedido = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(sqlDetalle)) {
                    for (LineaPedido linea : lineas) {
                        ps.setInt(1, idPedido);
                        ps.setInt(2, linea.getIdServicio());
                        ps.setInt(3, linea.getCantidad());
                        ps.setBigDecimal(4, linea.getPrecioUnitario());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                try { con.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            }
        } catch (SQLException | RuntimeException e) {
            throw new PersistenciaException("No se pudo registrar el pedido. Se revirtieron todos sus cambios.", e);
        }
    }
}
