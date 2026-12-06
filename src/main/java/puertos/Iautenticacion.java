/*
* Clase: Iautenticacion.java
* Autores: Daniel Rodriguez y Edson Acuña 
* Fecha: 25/10/2026
 **/
package puertos;

import dominio.Usuario;
import excepciones.PersistenciaException;
import java.util.ArrayList;

public interface Iautenticacion {

    boolean Registrar(Usuario u) throws PersistenciaException;

    boolean ValidarAcceso(Usuario u) throws PersistenciaException;

    ArrayList<Usuario> Listar() throws PersistenciaException;

    // Devuelve los datos del usuario 
    Usuario BuscarPorCorreo(String correo) throws PersistenciaException;

    // Recuperacion: si el correo y el telefono coinciden, genera una contraseña temporal, la guarda y la devuelve. Devuelve null si no coinciden
    String RecuperarClave(String correo, String telefono) throws PersistenciaException;
}
