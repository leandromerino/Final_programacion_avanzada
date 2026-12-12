package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:ecommerce.db";

    public static Connection conectar() throws SQLException {
        Properties propiedades = new Properties();
        propiedades.setProperty("foreign_keys", "true");

        return DriverManager.getConnection(URL, propiedades);
    }
}