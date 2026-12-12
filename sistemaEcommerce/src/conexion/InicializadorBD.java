package conexion;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBD {

    public static void inicializar() throws SQLException {

        String sqlUsuarios = """
                CREATE TABLE IF NOT EXISTS usuarios (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL,
                    apellido TEXT NOT NULL,
                    email TEXT NOT NULL COLLATE NOCASE UNIQUE,
                    contrasena TEXT NOT NULL,
                    fecha_alta TEXT NOT NULL,
                    estado TEXT NOT NULL,
                    rol TEXT NOT NULL,
                    CHECK (estado IN ('ACTIVO', 'INACTIVO')),
                    CHECK (rol IN ('CLIENTE', 'ADMINISTRADOR',
                           'OPERADOR_VENTAS', 'RESPONSABLE_LOGISTICA'))
                )
                """;

        String sqlCategorias = """
                CREATE TABLE IF NOT EXISTS categorias (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL COLLATE NOCASE UNIQUE,
                    descripcion TEXT NOT NULL,
                    estado TEXT NOT NULL,
                    CHECK (estado IN ('ACTIVA', 'INACTIVA'))
                )
                """;

        try (Connection conexion = ConexionBD.conectar();
             Statement stmt = conexion.createStatement()) {

            stmt.executeUpdate(sqlUsuarios);
            stmt.executeUpdate(sqlCategorias);
        }
    }
}