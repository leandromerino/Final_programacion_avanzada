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

        String sqlProductos = """
                CREATE TABLE IF NOT EXISTS productos (
                    codigo TEXT PRIMARY KEY COLLATE NOCASE NOT NULL,
                    nombre TEXT NOT NULL,
                    descripcion TEXT NOT NULL,
                    precio REAL NOT NULL,
                    categoria_id INTEGER NOT NULL,
                    stock INTEGER NOT NULL,
                    peso REAL NOT NULL,
                    estado TEXT NOT NULL,
                    descuento REAL NOT NULL DEFAULT 0,
                    tipo TEXT NOT NULL,

                    FOREIGN KEY (categoria_id)
                        REFERENCES categorias(id),

                    CHECK (precio > 0),
                    CHECK (stock >= 0),
                    CHECK (peso >= 0),
                    CHECK (descuento >= 0 AND descuento < 100),

                    CHECK (estado IN ('ACTIVO', 'INACTIVO',
                           'SIN_STOCK', 'SUSPENDIDO')),

                    CHECK (tipo IN ('FISICO', 'DIGITAL',
                           'IMPORTADO')),

                    CHECK (tipo <> 'DIGITAL' OR peso = 0)
                )
                """;

        String sqlIndiceProductos = """
                CREATE INDEX IF NOT EXISTS idx_productos_categoria
                ON productos(categoria_id)
                """;

        try (Connection conexion = ConexionBD.conectar();
             Statement stmt = conexion.createStatement()) {

            stmt.executeUpdate(sqlUsuarios);
            stmt.executeUpdate(sqlCategorias);
            stmt.executeUpdate(sqlProductos);
            stmt.executeUpdate(sqlIndiceProductos);
        }
    }
}