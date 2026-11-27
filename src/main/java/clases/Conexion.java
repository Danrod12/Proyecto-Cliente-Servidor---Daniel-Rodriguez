/*
* Clase: Conexion.java
* Autores: Daniel Rodriguez y Edson Acuña 
* Fecha: 25/10/2026
 **/
package clases;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Conexión a MySQL mediante JDBC
 
public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3307/dbpcs"
            + "?useSSL=false&serverTimezone=America/Costa_Rica&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "rootdnsqL";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver de MySQL. "
                    + "Agregue mysql-connector-j a las librerías del proyecto.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}