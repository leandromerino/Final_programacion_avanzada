package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import clases.Pago;
import conexion.ConexionBD;
import dao.PagoDAO;

import enums.*;
import excepciones.*;

public class PagoDAOImpl implements PagoDAO {

    // REGISTRAR RESULTADO

    @Override
    public void registrarResultado(Pago pago, int usuarioId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        if (pago == null) {

            throw new DatosInvalidosException(
                    "El pago es obligatorio.");
        }

        validarEstadoPago(pago);

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                Rol rol = validarUsuario(conexion, usuarioId);

                validarOrden(
                        conexion, pago, usuarioId, rol);

                guardarPago(conexion, pago);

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
                    "No se pudo registrar el pago en la base de datos.",
                    e);
        }
    }

    // VALIDAR ESTADO DEL PAGO

    private void validarEstadoPago(Pago pago)
            throws DatosInvalidosException {

        if (pago.getTipo() == TipoPago.CONTRA_ENTREGA) {

            if (pago.getEstado() != EstadoPago.PENDIENTE) {

                throw new DatosInvalidosException(
                        "El pago contra entrega debe quedar pendiente.");
            }

        } else {

            if (pago.getEstado() != EstadoPago.APROBADO &&
                    pago.getEstado() != EstadoPago.RECHAZADO) {

                throw new DatosInvalidosException(
                        "El estado del pago es invalido.");
            }
        }
    }

    // VALIDAR USUARIO Y ROL

    private Rol validarUsuario(Connection conexion,
                              int usuarioId)
            throws SQLException,
                   PermisoDenegadoException {

        String sql = """
                SELECT rol
                FROM usuarios
                WHERE id = ?
                  AND estado = 'ACTIVO'
                  AND rol IN ('CLIENTE', 'OPERADOR_VENTAS')
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new PermisoDenegadoException(
                            "El usuario no tiene permisos " +
                            "para realizar pagos.");
                }

                return Rol.valueOf(rs.getString("rol"));
            }
        }
    }

    // VALIDAR ORDEN, CLIENTE, ENVIO Y PAGO

    private void validarOrden(
            Connection conexion,
            Pago pago,
            int usuarioId,
            Rol rol)
            throws SQLException,
                   OrdenNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String sql = """
                SELECT o.cliente_id,
                       o.estado AS estado_orden,
                       o.total_centavos,
                       p.estado AS estado_pago,
                       e.estado AS estado_envio,
                       e.costo_centavos,
                       EXISTS (
                           SELECT 1
                           FROM items_orden i
                           WHERE i.numero_orden = o.numero
                             AND i.tipo_producto <> 'DIGITAL'
                       ) AS requiere_envio
                FROM ordenes o
                LEFT JOIN pagos p
                    ON p.numero_orden = o.numero
                LEFT JOIN envios e
                    ON e.numero_orden = o.numero
                WHERE o.numero = ?
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, pago.getNumeroOrden());

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new OrdenNoEncontradaException(
                            "No se encontro la orden ingresada.");
                }

                // VALIDAR QUE SEA UNA ORDEN PROPIA

                if (rol == Rol.CLIENTE &&
                        rs.getInt("cliente_id") != usuarioId) {

                    throw new PermisoDenegadoException(
                            "No puede pagar una orden " +
                            "que pertenece a otro cliente.");
                }

                // VALIDAR ESTADO DE LA ORDEN

                String estadoOrden =
                        rs.getString("estado_orden");

                if (!Set.of("CREADA", "PENDIENTE_PAGO")
                        .contains(estadoOrden)) {

                    throw new DatosInvalidosException(
                            "La orden no puede pagarse porque " +
                            "se encuentra en estado " +
                            estadoOrden + ".");
                }

                // VALIDAR PAGO EXISTENTE

                String estadoPago =
                        rs.getString("estado_pago");

                if (estadoPago != null &&
                        !estadoPago.equals("RECHAZADO")) {

                    throw new DatosInvalidosException(
                            "La orden ya tiene un pago registrado " +
                            "con estado " + estadoPago + ".");
                }

                // VALIDAR ENVIO

                boolean requiereEnvio =
                        rs.getInt("requiere_envio") != 0;

                String estadoEnvio =
                        rs.getString("estado_envio");

                if (requiereEnvio && estadoEnvio == null) {

                    throw new DatosInvalidosException(
                            "Debe registrar un envio antes de pagar.");
                }

                if (requiereEnvio &&
                        !"PENDIENTE".equals(estadoEnvio)) {

                    throw new DatosInvalidosException(
                            "El envio no se encuentra en " +
                            "un estado valido para realizar el pago.");
                }

                // VALIDAR PAGO CONTRA ENTREGA

                if (!requiereEnvio &&
                        pago.getTipo() == TipoPago.CONTRA_ENTREGA) {

                    throw new DatosInvalidosException(
                            "El pago contra entrega solo esta " +
                            "disponible para compras con envio fisico.");
                }

                // VALIDAR IMPORTE TOTAL

                long totalCentavos;

                try {

                    totalCentavos = Math.addExact(
                            rs.getLong("total_centavos"),
                            rs.getLong("costo_centavos"));

                } catch (ArithmeticException e) {

                    throw new DatosInvalidosException(
                            "El importe supera el limite permitido.");
                }

                BigDecimal total = BigDecimal.valueOf(
                        totalCentavos, 2);

                if (total.compareTo(pago.getMonto()) != 0) {

                    throw new DatosInvalidosException(
                            "El importe del pago no coincide " +
                            "con el total de la compra.");
                }
            }
        }
    }

    // GUARDAR PAGO

    private void guardarPago(Connection conexion,
                            Pago pago)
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

            if (stmt.executeUpdate() != 1) {

                throw new DatosInvalidosException(
                        "La orden ya tiene un pago registrado " +
                        "que no puede reemplazarse.");
            }
        }
    }

    // ACTUALIZAR ORDEN A PAGADA

    private void actualizarOrdenPagada(
            Connection conexion,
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

            if (stmt.executeUpdate() != 1) {

                throw new DatosInvalidosException(
                        "No se pudo actualizar el estado de la orden.");
            }
        }
    }

    // BUSCAR PAGO POR ORDEN

    @Override
    public Pago buscarPorOrden(String numeroOrden) {

        if (numeroOrden == null || numeroOrden.isBlank()) {

            return null;
        }

        List<Pago> pagos = consultarPagos(numeroOrden);

        return pagos.isEmpty() ? null : pagos.get(0);
    }

    // OBTENER TODOS LOS PAGOS

    @Override
    public List<Pago> obtenerTodos() {

        return consultarPagos(null);
    }

    // CONSULTAR PAGOS

    private List<Pago> consultarPagos(String numeroOrden) {

        List<Pago> pagos = new ArrayList<>();

        String sql = "SELECT * FROM pagos";

        if (numeroOrden != null) {

            sql += " WHERE numero_orden = ?";
        }

        sql += " ORDER BY fecha DESC";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt =
                     conexion.prepareStatement(sql)) {

            if (numeroOrden != null) {

                stmt.setString(1, numeroOrden);
            }

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    pagos.add(mapearPago(rs));
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudieron consultar los pagos.", e);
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