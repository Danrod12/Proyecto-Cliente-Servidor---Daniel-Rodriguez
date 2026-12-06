package dominio;

import java.math.BigDecimal;

/** Una línea de servicio incluida en un pedido. */
public class LineaPedido {
    private final int idServicio;
    private final String nombreServicio;
    private final int cantidad;
    private final BigDecimal precioUnitario;

    public LineaPedido(int idServicio, String nombreServicio, int cantidad, BigDecimal precioUnitario) {
        if (idServicio <= 0 || cantidad <= 0 || precioUnitario == null || precioUnitario.signum() <= 0) {
            throw new IllegalArgumentException("La línea del pedido no es válida.");
        }
        this.idServicio = idServicio;
        this.nombreServicio = nombreServicio;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public int getIdServicio() { return idServicio; }
    public String getNombreServicio() { return nombreServicio; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getSubtotal() { return precioUnitario.multiply(BigDecimal.valueOf(cantidad)); }
}
