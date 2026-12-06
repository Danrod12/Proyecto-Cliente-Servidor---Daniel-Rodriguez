/*
* Clase: UsuarioValidacion.java
* Autor: Daniel Alejandro Rodriguez Leon 
* Fecha: 25/10/2026
 **/

package dao.validaciones;

import dominio.Usuario;
public class UsuarioValidacion {

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static String ValidarLogin(Usuario u) {
        if (u == null || vacio(u.getCorreo()) || vacio(u.getClave())) {
            return "Debe ingresar el correo y la contraseña!";
        }
        return null;
    }

    public static String ValidarRegistro(Usuario u) {
        if (u == null || vacio(u.getNombre()) || vacio(u.getTelefono()) || vacio(u.getPuesto())
                || vacio(u.getCorreo()) || vacio(u.getClave())) {
            return "Debe llenar todos los datos solicitados!";
        }

        if (!u.getCorreo().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            return "El correo electrónico no es válido!";
        }

        String tel = u.getTelefono().replaceAll("[\\s-]", "");
        if (!tel.matches("(\\+?506)?\\d{8}")) {
            return "El teléfono debe tener 8 dígitos (ej: 8888-8888)!";
        }

        if (u.getClave().length() < 6) {
            return "La contraseña debe tener mínimo 6 caracteres!";
        }

        return null;
    }

    public static String ValidarRecuperacion(String correo, String telefono) {
        if (vacio(correo) || vacio(telefono)) {
            return "Debe ingresar el correo y el teléfono!";
        }
        return null;
    }
}
