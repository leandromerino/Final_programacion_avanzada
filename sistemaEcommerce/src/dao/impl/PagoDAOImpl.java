package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

import clases.Pago;

import conexion.ConexionBD;
import dao.PagoDAO;

import enums.TipoPago;
import enums.EstadoPago;
import enums.EstadoOrden;

import excepciones.DatosInvalidosException;
import excepciones.OrdenNoEncontradaException;
import excepciones.PermisoDenegadoException;

public class PagoDAOImpl implements PagoDAO {

    // REGISTRAR RESULTADO DEL PAGO

    @Override
    public void registrarResultado(Pago pago, int operadorId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        if (pago == null) {

            throw new DatosInvalidosException(
                    "El pago es obligatorio");
        }

        validarEstadoPago(pago);

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                // VALIDAR OPERADOR

                validarOperador(conexion, operadorId);

                // VALIDAR ORDEN Y PAGO

                validarOrden(conexion, pago);

                // REGISTRAR PAGO

                guardarPago(conexion, pago);

                // ACTUALIZAR ESTADO DE LA ORDEN

                if (pago.estaAprobado()) {

                    actualizarOrdenPagada(
                            conexion, pago.getNumeroOrden());
                }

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
                    "Error al registrar el pago", e);
        }
    }

    // VALIDAR ESTADO DEL PAGO

    private void validarEstadoPago(Pago pago)
            throws DatosInvalidosException {

        if (pago.getTipo() == TipoPago.CONTRA_ENTREGA) {

            if (pago.getEstado() != EstadoPago.PENDIENTE) {

                throw new DatosInvalidosException(
                        "El pago contra entrega debe registrarse " +
                        "inicialmente como pendiente");
            }

        } else {

            if (pago.getEstado() != EstadoPago.APROBADO &&
                    pago.getEstado() != EstadoPago.RECHAZADO) {

                throw new DatosInvalidosException(
                        "Estado de pago invalido");
            }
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
                            "No tiene permisos para procesar pagos");
                }
            }
        }
    }

    // VALIDAR ORDEN Y PAGO EXISTENTE

    private void validarOrden(Connection conexion, Pago pago)
            throws SQLException,
                   OrdenNoEncontradaException,
                   DatosInvalidosException {

        String sql = """
                SELECT o.estado AS estado_orden,
                       o.total_centavos,
                       p.estado AS estado_pago
                FROM ordenes o
                LEFT JOIN pagos p
                    ON o.numero = p.numero_orden
                WHERE o.numero = ?
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, pago.getNumeroOrden());

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new OrdenNoEncontradaException(
                            "No se encontro la orden: " +
                            pago.getNumeroOrden());
                }

                EstadoOrden estadoOrden = EstadoOrden.valueOf(
                        rs.getString("estado_orden"));

                if (estadoOrden != EstadoOrden.PENDIENTE_PAGO &&
                        estadoOrden != EstadoOrden.CREADA) {

                    throw new DatosInvalidosException(
                            "No se puede procesar un pago para " +
                            "una orden en estado " + estadoOrden);
                }

                BigDecimal totalOrden = BigDecimal.valueOf(
                        rs.getLong("total_centavos"), 2);

                if (totalOrden.compareTo(pago.getMonto()) != 0) {

                    throw new DatosInvalidosException(
                            "El monto del pago no coincide " +
                            "con el total de la orden");
                }

                String estadoPago = rs.getString("estado_pago");

                if (estadoPago != null) {

                    EstadoPago estadoExistente =
                            EstadoPago.valueOf(estadoPago);

                    if (estadoExistente == EstadoPago.APROBADO) {

                        throw new DatosInvalidosException(
                                "La orden ya se encuentra pagada");
                    }

                    if (estadoExistente == EstadoPago.PENDIENTE) {

                        throw new DatosInvalidosException(
                                "La orden ya tiene un pago " +
                                "contra entrega pendiente");
                    }

                    if (estadoExistente == EstadoPago.CANCELADO) {

                        throw new DatosInvalidosException(
                                "El pago se encuentra cancelado");
                    }
                }
            }
        }

        // VALIDAR PAGO CONTRA ENTREGA

        if (pago.getTipo() == TipoPago.CONTRA_ENTREGA) {

            validarProductosFisicos(
                    conexion, pago.getNumeroOrden());
        }
    }

    // VALIDAR QUE LA ORDEN REQUIERA ENVIO

    private void validarProductosFisicos(Connection conexion,
                                         String numeroOrden)
            throws SQLException, DatosInvalidosException {

        String sql = """
                SELECT 1
                FROM items_orden
                WHERE numero_orden = ?
                  AND tipo_producto IN ('FISICO', 'IMPORTADO')
                LIMIT 1
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, numeroOrden);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new DatosInvalidosException(
                            "El pago contra entrega no esta disponible " +
                            "para compras exclusivamente digitales");
                }
            }
        }
    }

    // GUARDAR PAGO

    private void guardarPago(Connection conexion, Pago pago)
            throws SQLException, DatosInvalidosException {

        String sql = """
                INSERT INTO pagos (
                    numero_orden,
                    tipo,
                    monto_centavos,
                    fecha,
                    estado
                )
                VALUES (?, ?, ?, ?, ?)

                ON CONFLICT (numero_orden)
                DO UPDATE SET
                    tipo = excluded.tipo,
                    monto_centavos = excluded.monto_centavos,
                    fecha = excluded.fecha,
                    estado = excluded.estado
                WHERE pagos.estado = 'RECHAZADO'
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, pago.getNumeroOrden());
            stmt.setString(2, pago.getTipo().name());

            stmt.setLong(3, pago.getMonto()
                    .movePointRight(2)
                    .longValueExact());

            stmt.setString(4, pago.getFecha().toString());
            stmt.setString(5, pago.getEstado().name());

            if (stmt.executeUpdate() == 0) {

                throw new DatosInvalidosException(
                        "No se puede registrar nuevamente este pago");
            }
        }
    }

    // ACTUALIZAR ORDEN A PAGADA

    private void actualizarOrdenPagada(Connection conexion,
                                        String numeroOrden)
            throws SQLException, DatosInvalidosException {

        String sql = """
                UPDATE ordenes
                SET estado = 'PAGADA'
                WHERE numero = ?
                  AND estado IN ('CREADA', 'PENDIENTE_PAGO')
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, numeroOrden);

            if (stmt.executeUpdate() == 0) {

                throw new DatosInvalidosException(
                        "No se pudo actualizar el estado de la orden");
            }
        }
    }

    // BUSCAR PAGO POR ORDEN

    @Override
    public Pago buscarPorOrden(String numeroOrden) {

        String sql = """
                SELECT *
                FROM pagos
                WHERE numero_orden = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt =
                     conexion.prepareStatement(sql)) {

            stmt.setString(1, numeroOrden);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return mapearPago(rs);
                }

                return null;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al consultar el pago", e);
        }
    }

    // OBTENER TODOS LOS PAGOS

    @Override
    public List<Pago> obtenerTodos() {

        List<Pago> pagos = new ArrayList<>();

        String sql = """
                SELECT *
                FROM pagos
                ORDER BY fecha DESC, numero_orden
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt =
                     conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                pagos.add(mapearPago(rs));
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al listar los pagos", e);
        }

        return pagos;
    }

    // MAPEAR PAGO

    private Pago mapearPago(ResultSet rs)
            throws SQLException {

        return new Pago(
                rs.getString("numero_orden"),

                TipoPago.valueOf(
                        rs.getString("tipo")),

                BigDecimal.valueOf(
                        rs.getLong("monto_centavos"), 2),

                LocalDateTime.parse(
                        rs.getString("fecha")),

                EstadoPago.valueOf(
                        rs.getString("estado"))
        );
    }

    // REALIZAR ROLLBACK

    private void realizarRollback(Connection conexion,
                                   Throwable error) {

        try {

            conexion.rollback();

        } catch (SQLException e) {

            error.addSuppressed(e);
        }
    }
}