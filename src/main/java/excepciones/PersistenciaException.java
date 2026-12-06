/*
* Clase: PersistenciaException.java
* Autor: Daniel Alejandro Rodriguez Leon
* Fecha: 26/11/2026
 **/
package excepciones;

public class PersistenciaException extends Exception {
    public PersistenciaException(String mensaje, Throwable causa) { super(mensaje, causa); }
    public PersistenciaException(String mensaje) { super(mensaje); }
}
