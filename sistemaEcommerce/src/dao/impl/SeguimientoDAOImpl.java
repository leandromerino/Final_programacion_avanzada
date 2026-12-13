package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

import clases.EventoEstado;

import conexion.ConexionBD;
import dao.SeguimientoDAO;

import excepciones.DatosInvalidosException;
import excepciones.OrdenNoEncontradaException;
import excepciones.PermisoDenegadoException;

public class SeguimientoDAOImpl implements SeguimientoDAO {

    // OBTENER HISTORIAL DE ESTADOS

    @Override
    public List<EventoEstado> obtenerHistorial(
            String numeroOrden) {

        List<EventoEstado> historial = new ArrayList<>();

        String sql = """
                SELECT id,
                       numero_orden,
                       origen,
                       estado,
                       fecha
                FROM historial_estados
                WHERE numero_orden = ?
                ORDER BY id ASC
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt =
                     conexion.prepareStatement(sql)) {

            stmt.setString(1, numeroOrden);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    historial.add(new EventoEstado(
                            rs.getInt("id"),
                            rs.getString("numero_orden"),
                            rs.getString("origen"),
                            rs.getString("estado"),
                            LocalDateTime.parse(
                                    rs.getString("fecha"))
                    ));
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al consultar el historial", e);
        }

        return historial;
    }

    // CONFIRMAR ENTREGA DIGITAL

    @Override
    public void confirmarEntregaDigital(
            String numeroOrden, int operadorId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                validarOperador(conexion, operadorId);

                validarOrdenDigital(conexion, numeroOrden);

                actualizarOrden(conexion, numeroOrden);

                conexion.commit();

            } catch (SQLException |
                     DatosInvalidosException |
                     OrdenNoEncontradaException |
                     PermisoDenegadoException |
                     RuntimeException e) {

                realizarRollback(conexion, e);

                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al confirmar la entrega digital", e);
        }
    }

    // VALIDAR OPERADOR DE VENTAS

    private void validarOperador(Connection conexion,
                                 int operadorId)
            throws SQLException,
                   PermisoDenegadoException {

        String sql = """
                SELECT id
                FROM usuarios
                WHERE id = ?
                  AND rol = 'OPERADOR_VENTAS'
                  AND estado = 'ACTIVO'
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setInt(1, operadorId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new PermisoDenegadoException(
                            "No tiene permisos para confirmar entregas");
                }
            }
        }
    }

    // VALIDAR ORDEN DIGITAL

    private void validarOrdenDigital(
            Connection conexion,
            String numeroOrden)
            throws SQLException,
                   DatosInvalidosException,
                   OrdenNoEncontradaException {

        String sql = """
                SELECT o.estado AS estado_orden,
                       o.total_centavos,
                       p.estado AS estado_pago,
                       p.monto_centavos,
                       EXISTS (
                           SELECT 1
                           FROM items_orden i
                           WHERE i.numero_orden = o.numero
                       ) AS tiene_productos,
                       EXISTS (
                           SELECT 1
                           FROM items_orden i
                           WHERE i.numero_orden = o.numero
                             AND i.tipo_producto <> 'DIGITAL'
                       ) AS requiere_envio,
                       EXISTS (
                           SELECT 1
                           FROM envios e
                           WHERE e.numero_orden = o.numero
                       ) AS tiene_envio
                FROM ordenes o
                LEFT JOIN pagos p
                    ON p.numero_orden = o.numero
                WHERE o.numero = ?
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, numeroOrden);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new OrdenNoEncontradaException(
                            "No se encontro la orden");
                }

                if (rs.getInt("tiene_productos") == 0) {

                    throw new DatosInvalidosException(
                            "La orden no contiene productos");
                }

                if (rs.getInt("requiere_envio") != 0 ||
                        rs.getInt("tiene_envio") != 0) {

                    throw new DatosInvalidosException(
                            "La orden requiere una entrega fisica");
                }

                if (!"PAGADA".equals(
                        rs.getString("estado_orden"))) {

                    throw new DatosInvalidosException(
                            "La orden debe estar pagada");
                }

                if (!"APROBADO".equals(
                        rs.getString("estado_pago"))) {

                    throw new DatosInvalidosException(
                            "La orden no tiene un pago aprobado");
                }

                if (rs.getLong("total_centavos") !=
                        rs.getLong("monto_centavos")) {

                    throw new DatosInvalidosException(
                            "El importe del pago es incorrecto");
                }
            }
        }
    }

    // ACTUALIZAR ESTADO DE ORDEN

    private void actualizarOrden(Connection conexion,
                                  String numeroOrden)
            throws SQLException,
                   DatosInvalidosException {

        String sql = """
                UPDATE ordenes
                SET estado = 'ENTREGADA'
                WHERE numero = ?
                  AND estado = 'PAGADA'
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, numeroOrden);

            if (stmt.executeUpdate() != 1) {

                throw new DatosInvalidosException(
                        "No se pudo confirmar la entrega");
            }
        }
    }

    // ROLLBACK

    private void realizarRollback(Connection conexion,
                                   Throwable error) {

        try {

            conexion.rollback();

        } catch (SQLException e) {

            error.addSuppressed(e);
        }
    }
}