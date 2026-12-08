/*
* Clase: PedidoClienteResumen.java
* Autor: Daniel Alejandro Rodriguez Leon
*/
package dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Información de un pedido para mostrarlo en el módulo administrativo. */
public class PedidoClienteResumen {
    private final int idPedido;
    private final String nombreCliente;
    private final String correoCliente;
    private final LocalDate fecha;
    private final String servicios;
    private final BigDecimal total;
    private final String estado;

    public PedidoClienteResumen(int idPedido, String nombreCliente, String correoCliente,
            LocalDate fecha, String servicios, BigDecimal total, String estado) {
        this.idPedido = idPedido;
        this.nombreCliente = nombreCliente;
        this.correoCliente = correoCliente;
        this.fecha = fecha;
        this.servicios = servicios;
        this.total = total;
        this.estado = estado;
    }

    public int getIdPedido() { return idPedido; }
    public String getNombreCliente() { return nombreCliente; }
    public String getCorreoCliente() { return correoCliente; }
    public LocalDate getFecha() { return fecha; }
    public String getServicios() { return servicios; }
    public BigDecimal getTotal() { return total; }
    public String getEstado() { return estado; }
}
