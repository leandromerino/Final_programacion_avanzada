package dao.impl;

import java.math.BigDecimal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import clases.Envio;

import conexion.ConexionBD;
import dao.EnvioDAO;

import enums.EstadoEnvio;
import enums.TipoEnvio;

import excepciones.DatosInvalidosException;
import excepciones.OrdenNoEncontradaException;
import excepciones.EnvioNoEncontradoException;
import excepciones.PermisoDenegadoException;
import excepciones.PagoRechazadoException;

import pagos.PagoContraEntrega;

public class EnvioDAOImpl implements EnvioDAO {

    // REGISTRAR ENVIO

    @Override
    public void registrar(Envio envio, int usuarioId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        if (envio == null ||
                envio.getEstado() != EstadoEnvio.PENDIENTE) {

            throw new DatosInvalidosException(
                    "Envio inicial invalido");
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                String rol = obtenerRolActivo(
                        conexion, usuarioId);

                if (!rol.equals("CLIENTE") &&
                        !rol.equals("RESPONSABLE_LOGISTICA")) {

                    throw new PermisoDenegadoException(
                            "No tiene permisos para registrar envios");
                }

                validarOrden(conexion, envio, usuarioId, rol);

                guardarEnvio(conexion, envio);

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
                    "Error al registrar el envio", e);
        }
    }

    // VALIDAR ORDEN

    private void validarOrden(Connection conexion,
                              Envio envio,
                              int usuarioId,
                              String rol)
            throws SQLException,
                   DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        String sql = """
                SELECT o.cliente_id,
                       o.estado,
                       o.total_centavos,
                       p.estado AS estado_pago,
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
                       ) AS envio_existente
                FROM ordenes o
                LEFT JOIN pagos p
                    ON p.numero_orden = o.numero
                WHERE o.numero = ?
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, envio.getNumeroOrden());

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new OrdenNoEncontradaException(
                            "No se encontro la orden");
                }

                if (rol.equals("CLIENTE") &&
                        rs.getInt("cliente_id") != usuarioId) {

                    throw new PermisoDenegadoException(
                            "La orden pertenece a otro cliente");
                }

                if (rs.getInt("requiere_envio") == 0) {

                    throw new DatosInvalidosException(
                            "La orden no requiere envio");
                }

                if (rs.getInt("envio_existente") == 1) {

                    throw new DatosInvalidosException(
                            "La orden ya tiene un envio registrado");
                }

                String estado = rs.getString("estado");

                if (!Set.of("CREADA",
                            "PENDIENTE_PAGO",
                            "PAGADA").contains(estado)) {

                    throw new DatosInvalidosException(
                            "Estado de orden no permitido");
                }

                String estadoPago =
                        rs.getString("estado_pago");

                if ((estado.equals("PAGADA") ||
                     "APROBADO".equals(estadoPago) ||
                     "PENDIENTE".equals(estadoPago)) &&
                     envio.getTipo() != TipoEnvio.RETIRO_SUCURSAL) {

                    throw new DatosInvalidosException(
                            "La orden ya tiene un pago registrado. " +
                            "Solo se permite retiro gratuito");
                }

                try {

                    Math.addExact(
                            rs.getLong("total_centavos"),
                            envio.getCosto()
                                 .movePointRight(2)
                                 .longValueExact());

                } catch (ArithmeticException e) {

                    throw new DatosInvalidosException(
                            "El importe total supera el limite permitido");
                }
            }
        }
    }

    // GUARDAR ENVIO

    private void guardarEnvio(Connection conexion,
                              Envio envio)
            throws SQLException {

        String sql = """
                INSERT INTO envios (
                    codigo_seguimiento,
                    numero_orden,
                    direccion,
                    provincia,
                    ciudad,
                    codigo_postal,
                    pais,
                    tipo,
                    estado,
                    costo_centavos,
                    fecha_creacion,
                    fecha_estimada
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, envio.getCodigoSeguimiento());
            stmt.setString(2, envio.getNumeroOrden());
            stmt.setString(3, envio.getDireccion());
            stmt.setString(4, envio.getProvincia());
            stmt.setString(5, envio.getCiudad());
            stmt.setString(6, envio.getCodigoPostal());
            stmt.setString(7, envio.getPais());
            stmt.setString(8, envio.getTipo().name());
            stmt.setString(9, envio.getEstado().name());

            stmt.setLong(10, envio.getCosto()
                    .movePointRight(2)
                    .longValueExact());

            stmt.setString(11,
                    envio.getFechaCreacion().toString());

            stmt.setString(12,
                    envio.getFechaEstimada().toString());

            stmt.executeUpdate();
        }
    }

    // ACTUALIZAR ESTADO DEL ENVIO

    @Override
    public void actualizarEstado(
            String codigoSeguimiento,
            EstadoEnvio nuevoEstado,
            int responsableId,
            BigDecimal importeRecibido)
            throws EnvioNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        if (codigoSeguimiento == null ||
                codigoSeguimiento.isBlank() ||
                nuevoEstado == null) {

            throw new DatosInvalidosException(
                    "Los datos del envio son obligatorios");
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                String rol = obtenerRolActivo(
                        conexion, responsableId);

                if (!rol.equals("RESPONSABLE_LOGISTICA") &&
                        !(rol.equals("OPERADOR_VENTAS") &&
                          nuevoEstado == EstadoEnvio.PREPARACION)) {

                    throw new PermisoDenegadoException(
                            "No tiene permisos para actualizar el envio");
                }

                String numeroOrden;
                String estadoOrden;
                String estadoPago;
                String tipoPago;

                EstadoEnvio estadoAnterior;
                TipoEnvio tipoEnvio;

                long montoPago;
                long totalCompra;

                String sql = """
                        SELECT e.*,
                               o.estado AS estado_orden,
                               o.total_centavos,
                               p.estado AS estado_pago,
                               p.tipo AS tipo_pago,
                               p.monto_centavos
                        FROM envios e
                        INNER JOIN ordenes o
                            ON o.numero = e.numero_orden
                        LEFT JOIN pagos p
                            ON p.numero_orden = o.numero
                        WHERE e.codigo_seguimiento = ?
                        """;

                try (PreparedStatement stmt =
                        conexion.prepareStatement(sql)) {

                    stmt.setString(1, codigoSeguimiento);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {

                            throw new EnvioNoEncontradoException(
                                    "No se encontro el envio");
                        }

                        numeroOrden =
                                rs.getString("numero_orden");

                        estadoOrden =
                                rs.getString("estado_orden");

                        estadoPago =
                                rs.getString("estado_pago");

                        tipoPago =
                                rs.getString("tipo_pago");

                        estadoAnterior = EstadoEnvio.valueOf(
                                rs.getString("estado"));

                        tipoEnvio = TipoEnvio.valueOf(
                                rs.getString("tipo"));

                        montoPago =
                                rs.getLong("monto_centavos");

                        totalCompra = Math.addExact(
                                rs.getLong("total_centavos"),
                                rs.getLong("costo_centavos"));
                    }
                }

                if (Set.of("CANCELADA",
                           "DEVUELTA",
                           "ENTREGADA").contains(estadoOrden)) {

                    throw new DatosInvalidosException(
                            "No se puede modificar el envio de esta orden");
                }

                if (!transicionValida(
                        estadoAnterior, nuevoEstado, tipoEnvio)) {

                    throw new DatosInvalidosException(
                            "No se permite cambiar de " +
                            estadoAnterior + " a " + nuevoEstado);
                }

                boolean contraEntrega =
                        "CONTRA_ENTREGA".equals(tipoPago) &&
                        "PENDIENTE".equals(estadoPago);

                if (!"APROBADO".equals(estadoPago) &&
                        !contraEntrega) {

                    throw new DatosInvalidosException(
                            "Primero debe registrarse el pago");
                }

                if (montoPago != totalCompra) {

                    throw new DatosInvalidosException(
                            "El monto del pago no coincide " +
                            "con el total de la compra");
                }

                // CONFIRMAR PAGO CONTRA ENTREGA

                if (nuevoEstado == EstadoEnvio.ENTREGADO &&
                        contraEntrega) {

                    confirmarPagoContraEntrega(
                            conexion,
                            numeroOrden,
                            montoPago,
                            importeRecibido);
                }

                // ACTUALIZAR ENVIO

                guardarEstadoEnvio(
                        conexion,
                        codigoSeguimiento,
                        estadoAnterior,
                        nuevoEstado);

                // ACTUALIZAR ORDEN

                actualizarEstadoOrden(
                        conexion,
                        numeroOrden,
                        estadoOrden,
                        nuevoEstado);

                conexion.commit();

            } catch (SQLException |
                     EnvioNoEncontradoException |
                     DatosInvalidosException |
                     PermisoDenegadoException |
                     PagoRechazadoException |
                     RuntimeException e) {

                realizarRollback(conexion, e);

                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al actualizar el envio", e);
        }
    }

    // VALIDAR TRANSICIONES DE ESTADO

    private boolean transicionValida(
            EstadoEnvio anterior,
            EstadoEnvio nuevo,
            TipoEnvio tipo) {

        return switch (anterior) {

            case PENDIENTE ->
                nuevo == EstadoEnvio.PREPARACION;

            case PREPARACION ->
                tipo == TipoEnvio.RETIRO_SUCURSAL
                    ? nuevo == EstadoEnvio.ENTREGADO
                    : nuevo == EstadoEnvio.DESPACHADO;

            case DESPACHADO ->
                nuevo == EstadoEnvio.EN_TRANSITO;

            case EN_TRANSITO ->
                nuevo == EstadoEnvio.DEMORADO ||
                nuevo == EstadoEnvio.ENTREGADO;

            case DEMORADO ->
                nuevo == EstadoEnvio.EN_TRANSITO ||
                nuevo == EstadoEnvio.ENTREGADO;

            default -> false;
        };
    }

    // CONFIRMAR PAGO CONTRA ENTREGA

    private void confirmarPagoContraEntrega(
            Connection conexion,
            String numeroOrden,
            long montoPago,
            BigDecimal importeRecibido)
            throws SQLException,
                   PagoRechazadoException,
                   DatosInvalidosException {

        BigDecimal monto = BigDecimal.valueOf(montoPago, 2);

        if (importeRecibido == null ||
                importeRecibido.compareTo(monto) != 0 ||
                BigDecimal.valueOf(monto.doubleValue())
                          .compareTo(monto) != 0) {

            throw new PagoRechazadoException(
                    "El importe recibido es incorrecto");
        }

        PagoContraEntrega procesador =
                new PagoContraEntrega(
                        true, importeRecibido.doubleValue());

        if (!procesador.procesarPago(monto.doubleValue())) {

            throw new PagoRechazadoException(
                    "El pago contra entrega fue rechazado");
        }

        String sql = """
                UPDATE pagos
                SET estado = 'APROBADO',
                    fecha = ?
                WHERE numero_orden = ?
                  AND estado = 'PENDIENTE'
                  AND tipo = 'CONTRA_ENTREGA'
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, LocalDateTime.now().toString());
            stmt.setString(2, numeroOrden);

            if (stmt.executeUpdate() != 1) {

                throw new DatosInvalidosException(
                        "No se pudo confirmar el pago");
            }
        }
    }

    // GUARDAR ESTADO DEL ENVIO

    private void guardarEstadoEnvio(
            Connection conexion,
            String codigoSeguimiento,
            EstadoEnvio estadoAnterior,
            EstadoEnvio nuevoEstado)
            throws SQLException, DatosInvalidosException {

        String sql = """
                UPDATE envios
                SET estado = ?
                WHERE codigo_seguimiento = ?
                  AND estado = ?
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, nuevoEstado.name());
            stmt.setString(2, codigoSeguimiento);
            stmt.setString(3, estadoAnterior.name());

            if (stmt.executeUpdate() != 1) {

                throw new DatosInvalidosException(
                        "No se pudo actualizar el estado del envio");
            }
        }
    }

    // ACTUALIZAR ESTADO DE LA ORDEN

    private void actualizarEstadoOrden(
            Connection conexion,
            String numeroOrden,
            String estadoAnterior,
            EstadoEnvio estadoEnvio)
            throws SQLException, DatosInvalidosException {

        String nuevoEstado = switch (estadoEnvio) {

            case PREPARACION -> "PREPARACION";
            case DESPACHADO -> "DESPACHADA";
            case EN_TRANSITO -> "EN_TRANSITO";
            case ENTREGADO -> "ENTREGADA";

            default -> estadoAnterior;
        };

        String sql = """
                UPDATE ordenes
                SET estado = ?
                WHERE numero = ?
                  AND estado = ?
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, nuevoEstado);
            stmt.setString(2, numeroOrden);
            stmt.setString(3, estadoAnterior);

            if (stmt.executeUpdate() != 1) {

                throw new DatosInvalidosException(
                        "No se pudo actualizar el estado de la orden");
            }
        }
    }

    // BUSCAR ENVIO POR CODIGO

    @Override
    public Envio buscarPorCodigo(String codigoSeguimiento) {

        List<Envio> envios = consultarEnvios(
                " WHERE e.codigo_seguimiento = ?",
                codigoSeguimiento);

        return envios.isEmpty() ? null : envios.get(0);
    }

    // BUSCAR ENVIO POR ORDEN

    @Override
    public Envio buscarPorOrden(String numeroOrden) {

        List<Envio> envios = consultarEnvios(
                " WHERE e.numero_orden = ?",
                numeroOrden);

        return envios.isEmpty() ? null : envios.get(0);
    }

    // LISTAR ENVIOS DE UN CLIENTE

    @Override
    public List<Envio> listarPorCliente(int clienteId) {

        return consultarEnvios(
                " WHERE o.cliente_id = ?", clienteId);
    }

    // OBTENER TODOS LOS ENVIOS

    @Override
    public List<Envio> obtenerTodos() {

        return consultarEnvios("", null);
    }

    // CONSULTAR ENVIOS

    private List<Envio> consultarEnvios(
            String filtro, Object parametro) {

        List<Envio> envios = new ArrayList<>();

        String sql = """
                SELECT e.*
                FROM envios e
                INNER JOIN ordenes o
                    ON o.numero = e.numero_orden
                """ + filtro + """
                 ORDER BY e.fecha_creacion DESC,
                          e.codigo_seguimiento
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt =
                     conexion.prepareStatement(sql)) {

            if (parametro != null || !filtro.isEmpty()) {

                stmt.setObject(1, parametro);
            }

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    envios.add(mapearEnvio(rs));
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al consultar los envios", e);
        }

        return envios;
    }

    // MAPEAR ENVIO

    private Envio mapearEnvio(ResultSet rs)
            throws SQLException {

        return new Envio(

                rs.getString("codigo_seguimiento"),
                rs.getString("numero_orden"),
                rs.getString("direccion"),
                rs.getString("provincia"),
                rs.getString("ciudad"),
                rs.getString("codigo_postal"),
                rs.getString("pais"),

                TipoEnvio.valueOf(
                        rs.getString("tipo")),

                EstadoEnvio.valueOf(
                        rs.getString("estado")),

                BigDecimal.valueOf(
                        rs.getLong("costo_centavos"), 2),

                LocalDateTime.parse(
                        rs.getString("fecha_creacion")),

                LocalDate.parse(
                        rs.getString("fecha_estimada"))
        );
    }

    // OBTENER ROL DEL USUARIO ACTIVO

    private String obtenerRolActivo(
            Connection conexion, int usuarioId)
            throws SQLException, PermisoDenegadoException {

        String sql = """
                SELECT rol
                FROM usuarios
                WHERE id = ?
                  AND estado = 'ACTIVO'
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new PermisoDenegadoException(
                            "El usuario no se encuentra habilitado");
                }

                return rs.getString("rol");
            }
        }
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