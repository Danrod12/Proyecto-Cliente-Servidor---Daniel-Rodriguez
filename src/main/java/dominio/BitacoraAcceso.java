/*
* Clase: BitacoraAcceso.java
* Autores: Daniel Rodriguez y Edson Acuña
* Fecha: 26/11/2026
 **/
package dominio;

import java.time.LocalDateTime;

public class BitacoraAcceso {
    private final String correo;
    private final boolean exitoso;
    private final LocalDateTime fecha;
    public BitacoraAcceso(String correo, boolean exitoso, LocalDateTime fecha) {
        this.correo = correo; this.exitoso = exitoso; this.fecha = fecha;
    }
    public String getCorreo() { return correo; }
    public boolean isExitoso() { return exitoso; }
    public LocalDateTime getFecha() { return fecha; }
}
