/*
* Clase: Servicio.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package dominio;

import java.math.BigDecimal;

public class Servicio {
    private int id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    public Servicio(int id, String nombre, String descripcion, BigDecimal precio) {
        this.id = id; this.nombre = nombre; this.descripcion = descripcion; this.precio = precio;
    }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecio() { return precio; }
    @Override public String toString() { return nombre + " - ₡" + precio; }
}
