/*
* Clase: Persona.java
* Autores: Daniel Rodriguez y Edson Acuña 
* Fecha: 26/11/2026
 **/
package dominio;

public class Persona {

    private String nombre;
    private String telefono;

    public Persona(String nombre, String telefono) {
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}
