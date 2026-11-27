/*
* Clase: Usuario.java
* Autores: Daniel Rodriguez y Edson Acuña 
* Fecha: 26/11/2026
 **/
package dominio;

public class Usuario extends Persona {

    private String correo;
    private String clave;
    private String salt;
    private String puesto;   
    private String rol = "USUARIO";
    private boolean activo = true;

    // Constructor para el login
    public Usuario(String correo, String clave) {
        super(null, null);
        this.correo = correo.trim().toLowerCase();
        this.clave = clave;
    }

    // Constructor para el registro
    public Usuario(String nombre, String telefono, String puesto, String correo, String clave) {
        super(nombre.trim(), telefono.trim());
        this.puesto = puesto.trim();
        this.correo = correo.trim().toLowerCase();
        this.clave = clave;
    }

    // Constructor para los datos que se leen de la base de datos 
    public Usuario(String nombre, String telefono, String puesto, String correo) {
        super(nombre, telefono);
        this.puesto = puesto;
        this.correo = correo;
    }

    public String getCorreo() { return correo; }
    public String getClave() { return clave; }
    public String getSalt() { return salt; }
    public String getPuesto() { return puesto; }
    public String getRol() { return rol; }
    public boolean isActivo() { return activo; }

    public void setClave(String clave) { this.clave = clave; }
    public void setSalt(String salt) { this.salt = salt; }
    public void setPuesto(String puesto) { this.puesto = puesto; }
    public void setRol(String rol) { this.rol = rol; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return "Usuario{correo=" + correo + ", nombre=" + getNombre() + "}";
    }
}
