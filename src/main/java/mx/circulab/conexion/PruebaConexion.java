package mx.circulab.conexion;

import java.sql.Connection;

/** Ejecuta esta clase para comprobar que la aplicación llega a la base circulab_qro. */
public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection cn = Conexion.obtenerConexion()) {
            System.out.println("Conexión exitosa a: " + cn.getCatalog()
                    + " (" + cn.getMetaData().getDatabaseProductName() + " "
                    + cn.getMetaData().getDatabaseProductVersion() + ")");
        } catch (Exception ex) {
            System.out.println("No fue posible conectar: " + ex.getMessage());
        }
    }
}
