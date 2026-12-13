package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import clases.MovimientoInventario;
import conexion.ConexionBD;
import dao.InventarioDAO;
import enums.TipoMovimientoInventario;

public class InventarioDAOImpl implements InventarioDAO {

    // ACTUALIZAR STOCK Y REGISTRAR MOVIMIENTO

    @Override
    public boolean actualizarStockYRegistrarMovimiento(
            MovimientoInventario movimiento) {

        if (movimiento.getTipo() ==
                TipoMovimientoInventario.STOCK_INICIAL) {

            throw new IllegalArgumentException(
                    "El stock inicial se registra automaticamente");
        }

        String sqlActualizar = """
                UPDATE productos
                SET stock = ?,
                    estado = CASE
                        WHEN estado IN ('INACTIVO', 'SUSPENDIDO')
                            THEN estado
                        WHEN ? = 0
                            THEN 'SIN_STOCK'
                        ELSE 'ACTIVO'
                    END
                WHERE codigo = ?
                  AND stock = ?
                """;

        String sqlMovimiento = """
                INSERT INTO movimientos_inventario (
                    codigo_producto,
                    tipo,
                    stock_anterior,
                    stock_nuevo,
                    fecha,
                    motivo
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                // ACTUALIZAR STOCK

                try (PreparedStatement stmt =
                        conexion.prepareStatement(sqlActualizar)) {

                    stmt.setInt(1, movimiento.getStockNuevo());
                    stmt.setInt(2, movimiento.getStockNuevo());
                    stmt.setString(3, movimiento.getCodigoProducto());
                    stmt.setInt(4, movimiento.getStockAnterior());

                    int filas = stmt.executeUpdate();

                    if (filas == 0) {

                        conexion.rollback();

                        return false;
                    }
                }

                // REGISTRAR MOVIMIENTO

                try (PreparedStatement stmt =
                        conexion.prepareStatement(sqlMovimiento)) {

                    stmt.setString(1, movimiento.getCodigoProducto());
                    stmt.setString(2, movimiento.getTipo().name());
                    stmt.setInt(3, movimiento.getStockAnterior());
                    stmt.setInt(4, movimiento.getStockNuevo());
                    stmt.setString(5, movimiento.getFecha().toString());
                    stmt.setString(6, movimiento.getMotivo());

                    stmt.executeUpdate();
                }

                conexion.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al registrar movimiento de inventario", e);
        }
    }

    // OBTENER HISTORIAL POR PRODUCTO

    @Override
    public List<MovimientoInventario> obtenerHistorial(
            String codigoProducto) {

        List<MovimientoInventario> movimientos = new ArrayList<>();

        String sql = """
                SELECT *
                FROM movimientos_inventario
                WHERE codigo_producto = ?
                ORDER BY id DESC
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setString(1, codigoProducto);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    movimientos.add(mapearMovimiento(rs));
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al consultar historial de inventario", e);
        }

        return movimientos;
    }

    // OBTENER TODOS LOS MOVIMIENTOS

    @Override
    public List<MovimientoInventario> obtenerTodos() {

        List<MovimientoInventario> movimientos = new ArrayList<>();

        String sql = """
                SELECT *
                FROM movimientos_inventario
                ORDER BY id DESC
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                movimientos.add(mapearMovimiento(rs));
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al listar movimientos de inventario", e);
        }

        return movimientos;
    }

    // MAPEAR MOVIMIENTO

    private MovimientoInventario mapearMovimiento(ResultSet rs)
            throws SQLException {

        return new MovimientoInventario(
                rs.getInt("id"),
                rs.getString("codigo_producto"),
                TipoMovimientoInventario.valueOf(
                        rs.getString("tipo")),
                rs.getInt("stock_anterior"),
                rs.getInt("stock_nuevo"),
                LocalDateTime.parse(rs.getString("fecha")),
                rs.getString("motivo")
        );
    }
}