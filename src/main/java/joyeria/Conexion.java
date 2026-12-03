package joyeria;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión a SQL Server. CAMBIE ESTOS DATOS según su computadora.
 * Se usa autenticación de SQL Server (usuario y contraseña), por ejemplo el usuario "sa".
 */
public class Conexion {
    private static final String SERVIDOR = "localhost";
    private static final String INSTANCIA = "";        // Ej: "SQLEXPRESS". Déjelo vacío si usa el puerto 1433.
    private static final String PUERTO = "1433";
    private static final String BASE_DE_DATOS = "JoyeriaDB";
   private static final String USUARIO = "joyeria_app";
private static final String CLAVE = "Joyeria123!";

    public static Connection obtener() throws SQLException {
        String destino = INSTANCIA.isEmpty() ? SERVIDOR + ":" + PUERTO : SERVIDOR;
        String url = "jdbc:sqlserver://" + destino
                + (INSTANCIA.isEmpty() ? "" : ";instanceName=" + INSTANCIA)
                + ";databaseName=" + BASE_DE_DATOS
                + ";encrypt=true;trustServerCertificate=true;loginTimeout=8";
        return DriverManager.getConnection(url, USUARIO, CLAVE); //Prueba
    }
}
