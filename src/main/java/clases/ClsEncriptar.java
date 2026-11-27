/*
* Clase: ClsEncriptar.java
* Autores: Daniel Rodriguez y Edson Acuña 
* Fecha: 25/10/2026
 **/
package clases;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;


public class ClsEncriptar {
    // Genera un salt aleatorio compuesto por caracteres alfanumericos

    public static String generarSalt() {
        final String CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder(5);
        for (int i = 0; i < 5; i++) {
            int index = rnd.nextInt(CHARSET.length());
            sb.append(CHARSET.charAt(index));
        }
        return sb.toString();
    }

    
    public static String encriptaSHA256(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String combined = password + salt; // concatenar password y salt
            byte[] hash = digest.digest(combined.getBytes("UTF-8"));
            return bytesAHex(hash);
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException ex) {
            throw new RuntimeException("Error generando hash SHA-256", ex);
        }
    }

    // Comprueba si la contraseña plain coincide con el hash dado usando el mismo salt
 

    // Convierte array de bytes a String hex
    private static String bytesAHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) sb.append('0');
            sb.append(hex);
        }
        return sb.toString();
    }
}