/*
* Clase: Conexion.java
* Autor: Daniel Alejandro Rodriguez Leon
* Fecha: 25/10/2026
 **/
package clases;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Conexión a MySQL mediante JDBC
public class Conexion {

    private static final Path ARCHIVO_CONFIGURACION = Path.of("db.properties");

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver de MySQL. "
                    + "Agregue mysql-connector-j a las librerías del proyecto.", e);
        }

        Properties configuracion = new Properties();
        try (InputStream entrada = Files.newInputStream(ARCHIVO_CONFIGURACION)) {
            configuracion.load(entrada);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer db.properties desde la carpeta del proyecto.", e);
        }

        String url = configuracion.getProperty("db.url");
        String usuario = configuracion.getProperty("db.user");
        String contrasena = configuracion.getProperty("db.password");
        if (url == null || usuario == null || contrasena == null) {
            throw new SQLException("db.properties debe incluir db.url, db.user y db.password.");
        }

        return DriverManager.getConnection(url.trim(), usuario.trim(), contrasena.trim());
    }
}
