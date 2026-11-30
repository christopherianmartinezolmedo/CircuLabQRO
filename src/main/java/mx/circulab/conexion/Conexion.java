package mx.circulab.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    // Cambia estos datos si tu instalación de MySQL usa otras credenciales.
    // También puedes indicarlos al ejecutar: -Dcirculab.usuario=root -Dcirculab.password=tuClave
    private static final String URL = System.getProperty("circulab.url",
            "jdbc:mysql://localhost:3306/circulab_qro?useSSL=false&serverTimezone=America/Mexico_City"
                    + "&allowPublicKeyRetrieval=true&characterEncoding=UTF-8");
    private static final String USUARIO = System.getProperty("circulab.usuario", "root");
    private static final String PASSWORD = System.getProperty("circulab.password", "");

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
