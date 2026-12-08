/*
* Clase: PedidoDAO.java
* Autor: Daniel Alejandro Rodriguez Leon
*/
package dao;

import clases.Conexion;
import dominio.LineaPedido;
import dominio.PedidoClienteResumen;
import excepciones.PersistenciaException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.sql.ResultSet;

/** Guarda el encabezado y todas las líneas de un pedido de forma indivisible. */
public class PedidoDAO {
    public List<PedidoClienteResumen> listarPedidosDeClientes() throws PersistenciaException {
        String sql = """
                SELECT p.id_pedido, c.nombre AS cliente, c.correo, p.fecha, p.total, p.estado,
                       COALESCE(GROUP_CONCAT(
                           CONCAT(s.nombre, ' x', dp.cantidad)
                           ORDER BY s.nombre SEPARATOR ', '
                       ), 'Sin servicios') AS servicios
                FROM pedido p
                JOIN cliente c ON c.id_cliente = p.id_cliente
                LEFT JOIN detalle_pedido dp ON dp.id_pedido = p.id_pedido
                LEFT JOIN servicio s ON s.id_servicio = dp.id_servicio
                GROUP BY p.id_pedido, c.nombre, c.correo, p.fecha, p.total, p.estado
                ORDER BY c.nombre, p.fecha DESC, p.id_pedido DESC
                """;
        List<PedidoClienteResumen> pedidos = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pedidos.add(new PedidoClienteResumen(
                        rs.getInt("id_pedido"),
                        rs.getString("cliente"),
                        rs.getString("correo"),
                        rs.getDate("fecha").toLocalDate(),
                        rs.getString("servicios"),
                        rs.getBigDecimal("total"),
                        rs.getString("estado")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron consultar los pedidos de los clientes.", e);
        }
        return pedidos;
    }

    public boolean marcarComoCompletado(int idPedido) throws PersistenciaException {
        String sql = "UPDATE pedido SET estado = 'COMPLETADO' "
                + "WHERE id_pedido = ? AND estado = 'PENDIENTE'";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo marcar el pedido como completado.", e);
        }
    }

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
