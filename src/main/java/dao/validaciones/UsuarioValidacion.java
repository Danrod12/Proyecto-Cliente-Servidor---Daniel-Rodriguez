/*
* Clase: UsuarioValidacion.java
* Autores: Daniel Rodriguez y Edson Acuña 
* Fecha: 25/10/2026
 **/

package dao.validaciones;

import dominio.Usuario;
import javax.swing.JOptionPane;

public class UsuarioValidacion {

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje, "Error!", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean ValidarLogin(Usuario u) {
        if (vacio(u.getCorreo()) || vacio(u.getClave())) {
            mostrarError("Debe ingresar el correo y la contraseña!");
            return false;
        }
        return true;
    }

    public static boolean ValidarRegistro(Usuario u) {
        try {
            if (vacio(u.getNombre()) || vacio(u.getTelefono()) || vacio(u.getPuesto())
                    || vacio(u.getCorreo()) || vacio(u.getClave())) {
                throw new Exception("Debe llenar todos los datos solicitados!");
            }

            if (!u.getCorreo().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
                throw new Exception("El correo electrónico no es válido!");
            }

            String tel = u.getTelefono().replaceAll("[\\s-]", "");
            if (!tel.matches("(\\+?506)?\\d{8}")) {
                throw new Exception("El teléfono debe tener 8 dígitos (ej: 8888-8888)!");
            }

            if (u.getClave().length() < 6) {
                throw new Exception("La contraseña debe tener mínimo 6 caracteres!");
            }

            return true;
        } catch (Exception e) {
            mostrarError(e.getMessage());
            return false;
        }
    }

    public static boolean ValidarRecuperacion(String correo, String telefono) {
        if (vacio(correo) || vacio(telefono)) {
            mostrarError("Debe ingresar el correo y el teléfono!");
            return false;
        }
        return true;
    }
}