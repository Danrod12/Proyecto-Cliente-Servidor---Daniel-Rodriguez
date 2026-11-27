/*
* Clase: Iautenticacion.java
* Autores: Daniel Rodriguez y Edson Acuña 
* Fecha: 25/10/2026
 **/
package puertos;

import dominio.Usuario;
import java.util.ArrayList;

public interface Iautenticacion {

    boolean Registrar(Usuario u);

    boolean ValidarAcceso(Usuario u);

    ArrayList<Usuario> Listar();

    // Devuelve los datos del usuario 
    Usuario BuscarPorCorreo(String correo);

    // Recuperacion: si el correo y el telefono coinciden, genera una contraseña temporal, la guarda y la devuelve. Devuelve null si no coinciden
    String RecuperarClave(String correo, String telefono);
}