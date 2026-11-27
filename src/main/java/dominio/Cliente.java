/*
* Clase: Cliente.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package dominio;

public class Cliente {
    private int id;
    private String nombre;
    private String telefono;
    private String correo;

    public Cliente(int id, String nombre, String telefono, String correo) {
        this.id = id; this.nombre = nombre; this.telefono = telefono; this.correo = correo;
    }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    @Override public String toString() { return nombre + " (" + correo + ")"; }
}
