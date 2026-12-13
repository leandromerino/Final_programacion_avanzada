package conexion;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorPostCompra {

    public static void inicializar() throws SQLException {

        // TABLA RECLAMOS

        String sqlReclamos = """
                CREATE TABLE IF NOT EXISTS reclamos (
                    numero TEXT PRIMARY KEY
                        COLLATE NOCASE NOT NULL,

                    cliente_id INTEGER NOT NULL,
                    numero_orden TEXT NOT NULL COLLATE NOCASE,
                    motivo TEXT NOT NULL,
                    fecha TEXT NOT NULL,
                    estado TEXT NOT NULL,

                    FOREIGN KEY (cliente_id)
                        REFERENCES usuarios(id),

                    FOREIGN KEY (numero_orden)
                        REFERENCES ordenes(numero),

                    CHECK (estado IN (
                        'ABIERTO',
                        'EN_REVISION',
                        'RESUELTO',
                        'RECHAZADO'
                    )),

                    CHECK (length(trim(motivo)) > 0)
                )
                """;

        // TABLA DEVOLUCIONES

        String sqlDevoluciones = """
                CREATE TABLE IF NOT EXISTS devoluciones (
                    numero TEXT PRIMARY KEY
                        COLLATE NOCASE NOT NULL,

                    cliente_id INTEGER NOT NULL,
                    numero_orden TEXT NOT NULL COLLATE NOCASE,
                    codigo_producto TEXT NOT NULL COLLATE NOCASE,
                    cantidad INTEGER NOT NULL,
                    motivo TEXT NOT NULL,
                    fecha TEXT NOT NULL,
                    estado TEXT NOT NULL,

                    UNIQUE (numero_orden, codigo_producto),

                    FOREIGN KEY (cliente_id)
                        REFERENCES usuarios(id),

                    FOREIGN KEY (numero_orden, codigo_producto)
                        REFERENCES items_orden(
                            numero_orden, codigo_producto
                        ),

                    CHECK (cantidad > 0),

                    CHECK (estado IN (
                        'SOLICITADA',
                        'EN_REVISION',
                        'APROBADA',
                        'RECHAZADA'
                    )),

                    CHECK (length(trim(motivo)) > 0)
                )
                """;

        // TABLA CALIFICACIONES

        String sqlCalificaciones = """
                CREATE TABLE IF NOT EXISTS calificaciones (
                    cliente_id INTEGER NOT NULL,
                    codigo_producto TEXT NOT NULL COLLATE NOCASE,
                    puntuacion INTEGER NOT NULL,
                    comentario TEXT NOT NULL,
                    fecha TEXT NOT NULL,

                    PRIMARY KEY (cliente_id, codigo_producto),

                    FOREIGN KEY (cliente_id)
                        REFERENCES usuarios(id),

                    FOREIGN KEY (codigo_producto)
                        REFERENCES productos(codigo),

                    CHECK (puntuacion BETWEEN 1 AND 5)
                )
                """;

        // INDICES

        String sqlIndiceReclamos = """
                CREATE INDEX IF NOT EXISTS idx_reclamos_estado
                ON reclamos(estado)
                """;

        String sqlIndiceReclamosCliente = """
                CREATE INDEX IF NOT EXISTS idx_reclamos_cliente
                ON reclamos(cliente_id)
                """;

        String sqlIndiceDevoluciones = """
                CREATE INDEX IF NOT EXISTS idx_devoluciones_cliente
                ON devoluciones(cliente_id)
                """;

        String sqlIndiceCalificaciones = """
                CREATE INDEX IF NOT EXISTS idx_calificaciones_producto
                ON calificaciones(codigo_producto)
                """;

        try (Connection conexion = ConexionBD.conectar();
             Statement stmt = conexion.createStatement()) {

            conexion.setAutoCommit(false);

            try {

                stmt.executeUpdate(sqlReclamos);
                stmt.executeUpdate(sqlDevoluciones);
                stmt.executeUpdate(sqlCalificaciones);

                stmt.executeUpdate(sqlIndiceReclamos);
                stmt.executeUpdate(sqlIndiceReclamosCliente);
                stmt.executeUpdate(sqlIndiceDevoluciones);
                stmt.executeUpdate(sqlIndiceCalificaciones);

                conexion.commit();

            } catch (SQLException e) {

                try {

                    conexion.rollback();

                } catch (SQLException errorRollback) {

                    e.addSuppressed(errorRollback);
                }

                throw e;
            }
        }
    }
}