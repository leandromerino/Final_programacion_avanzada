package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

import clases.*;
import enums.*;
import excepciones.*;

import conexion.ConexionBD;
import dao.PostCompraDAO;

public class PostCompraDAOImpl implements PostCompraDAO {

    // REGISTRAR RECLAMO

    @Override
    public Reclamo registrarReclamo(
            int clienteId, String numero,
            String numeroOrden, String motivo)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return ejecutar(conexion -> {

            validarRol(conexion, clienteId, Rol.CLIENTE);

            validarOrdenCliente(
                    conexion, numeroOrden, clienteId);

            LocalDateTime fecha = LocalDateTime.now();

            String sql = """
                    INSERT INTO reclamos (
                        numero,
                        cliente_id,
                        numero_orden,
                        motivo,
                        fecha,
                        estado
                    )
                    VALUES (?, ?, ?, ?, ?, 'ABIERTO')
                    """;

            actualizar(conexion, sql,
                    numero, clienteId, numeroOrden,
                    motivo, fecha.toString());

            return new Reclamo(
                    numero,
                    clienteId,
                    numeroOrden,
                    motivo,
                    fecha,
                    EstadoReclamo.ABIERTO);
        });
    }

    // LISTAR RECLAMOS

    @Override
    public List<Reclamo> listarReclamos(int usuarioId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return ejecutar(conexion -> {

            Rol rol = obtenerRolActivo(
                    conexion, usuarioId);

            validarPermisoConsulta(rol);

            List<Reclamo> reclamos = new ArrayList<>();

            String sql = "SELECT * FROM reclamos";

            if (rol == Rol.CLIENTE) {

                sql += " WHERE cliente_id = ?";
            }

            sql += " ORDER BY fecha DESC";

            try (PreparedStatement stmt =
                    conexion.prepareStatement(sql)) {

                if (rol == Rol.CLIENTE) {

                    stmt.setInt(1, usuarioId);
                }

                try (ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {

                        reclamos.add(mapearReclamo(rs));
                    }
                }
            }

            return reclamos;
        });
    }

    // ACTUALIZAR ESTADO DEL RECLAMO

    @Override
    public void actualizarEstadoReclamo(
            int operadorId, String numero,
            EstadoReclamo nuevoEstado)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        ejecutar(conexion -> {

            validarRol(
                    conexion, operadorId,
                    Rol.OPERADOR_VENTAS);

            EstadoReclamo estadoAnterior;

            String sqlConsulta = """
                    SELECT estado
                    FROM reclamos
                    WHERE numero = ?
                    """;

            try (PreparedStatement stmt =
                    preparar(conexion, sqlConsulta, numero);
                 ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new DatosInvalidosException(
                            "No se encontro el reclamo");
                }

                estadoAnterior = EstadoReclamo.valueOf(
                        rs.getString("estado"));
            }

            boolean valido = switch (estadoAnterior) {

                case ABIERTO ->
                    nuevoEstado == EstadoReclamo.EN_REVISION;

                case EN_REVISION ->
                    nuevoEstado == EstadoReclamo.RESUELTO ||
                    nuevoEstado == EstadoReclamo.RECHAZADO;

                default -> false;
            };

            if (!valido) {

                throw new DatosInvalidosException(
                        "Cambio de estado no permitido");
            }

            String sql = """
                    UPDATE reclamos
                    SET estado = ?
                    WHERE numero = ?
                      AND estado = ?
                    """;

            if (actualizar(conexion, sql,
                    nuevoEstado.name(),
                    numero,
                    estadoAnterior.name()) != 1) {

                throw new DatosInvalidosException(
                        "No se pudo actualizar el reclamo");
            }

            return null;
        });
    }

    // REGISTRAR DEVOLUCION

    @Override
    public Devolucion registrarDevolucion(
            int clienteId, String numero,
            String numeroOrden, String codigoProducto,
            String motivo)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return ejecutar(conexion -> {

            validarRol(
                    conexion, clienteId, Rol.CLIENTE);

            String estadoOrden = validarOrdenCliente(
                    conexion, numeroOrden, clienteId);

            if (!"ENTREGADA".equals(estadoOrden)) {

                throw new DatosInvalidosException(
                        "Solo se pueden devolver compras entregadas");
            }

            validarPagoAprobado(conexion, numeroOrden);

            int cantidad;

            String sqlProducto = """
                    SELECT cantidad
                    FROM items_orden
                    WHERE numero_orden = ?
                      AND codigo_producto = ?
                    """;

            try (PreparedStatement stmt =
                    preparar(conexion, sqlProducto,
                            numeroOrden, codigoProducto);
                 ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new DatosInvalidosException(
                            "El producto no pertenece a la orden");
                }

                cantidad = rs.getInt("cantidad");
            }

            String sqlExistente = """
                    SELECT 1
                    FROM devoluciones
                    WHERE numero_orden = ?
                      AND codigo_producto = ?
                    """;

            try (PreparedStatement stmt =
                    preparar(conexion, sqlExistente,
                            numeroOrden, codigoProducto);
                 ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    throw new DatosInvalidosException(
                            "Ya existe una devolucion para ese producto");
                }
            }

            LocalDateTime fecha = LocalDateTime.now();

            String sql = """
                    INSERT INTO devoluciones (
                        numero,
                        cliente_id,
                        numero_orden,
                        codigo_producto,
                        cantidad,
                        motivo,
                        fecha,
                        estado
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, 'SOLICITADA')
                    """;

            actualizar(conexion, sql,
                    numero, clienteId, numeroOrden,
                    codigoProducto, cantidad,
                    motivo, fecha.toString());

            return new Devolucion(
                    numero,
                    clienteId,
                    numeroOrden,
                    codigoProducto,
                    cantidad,
                    motivo,
                    fecha,
                    EstadoDevolucion.SOLICITADA);
        });
    }

    // LISTAR DEVOLUCIONES

    @Override
    public List<Devolucion> listarDevoluciones(int usuarioId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return ejecutar(conexion -> {

            Rol rol = obtenerRolActivo(
                    conexion, usuarioId);

            validarPermisoConsulta(rol);

            List<Devolucion> devoluciones =
                    new ArrayList<>();

            String sql = "SELECT * FROM devoluciones";

            if (rol == Rol.CLIENTE) {

                sql += " WHERE cliente_id = ?";
            }

            sql += " ORDER BY fecha DESC";

            try (PreparedStatement stmt =
                    conexion.prepareStatement(sql)) {

                if (rol == Rol.CLIENTE) {

                    stmt.setInt(1, usuarioId);
                }

                try (ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {

                        devoluciones.add(
                                mapearDevolucion(rs));
                    }
                }
            }

            return devoluciones;
        });
    }

    // ACTUALIZAR ESTADO DE DEVOLUCION

    @Override
    public void actualizarEstadoDevolucion(
            int operadorId, String numero,
            EstadoDevolucion nuevoEstado)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        ejecutar(conexion -> {

            validarRol(
                    conexion, operadorId,
                    Rol.OPERADOR_VENTAS);

            Devolucion devolucion;

            String sqlConsulta = """
                    SELECT *
                    FROM devoluciones
                    WHERE numero = ?
                    """;

            try (PreparedStatement stmt =
                    preparar(conexion, sqlConsulta, numero);
                 ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new DatosInvalidosException(
                            "No se encontro la devolucion");
                }

                devolucion = mapearDevolucion(rs);
            }

            EstadoDevolucion anterior = devolucion.estado();

            boolean valido = switch (anterior) {

                case SOLICITADA ->
                    nuevoEstado == EstadoDevolucion.EN_REVISION;

                case EN_REVISION ->
                    nuevoEstado == EstadoDevolucion.APROBADA ||
                    nuevoEstado == EstadoDevolucion.RECHAZADA;

                default -> false;
            };

            if (!valido) {

                throw new DatosInvalidosException(
                        "Cambio de estado no permitido");
            }

            String sql = """
                    UPDATE devoluciones
                    SET estado = ?
                    WHERE numero = ?
                      AND estado = ?
                    """;

            if (actualizar(conexion, sql,
                    nuevoEstado.name(),
                    numero,
                    anterior.name()) != 1) {

                throw new DatosInvalidosException(
                        "No se pudo actualizar la devolucion");
            }

            // RESTITUIR STOCK SI FUE APROBADA

            if (nuevoEstado == EstadoDevolucion.APROBADA) {

                String estadoOrden = validarOrdenCliente(
                        conexion,
                        devolucion.numeroOrden(),
                        devolucion.clienteId());

                if (!"ENTREGADA".equals(estadoOrden)) {

                    throw new DatosInvalidosException(
                            "La orden no admite devoluciones");
                }

                validarPagoAprobado(
                        conexion, devolucion.numeroOrden());

                restituirStock(conexion, devolucion);

                actualizarOrdenDevuelta(
                        conexion, devolucion.numeroOrden());
            }

            return null;
        });
    }

    // RESTITUIR STOCK

    private void restituirStock(
            Connection conexion,
            Devolucion devolucion)
            throws SQLException, DatosInvalidosException {

        int stockAnterior;

        String sqlConsulta = """
                SELECT stock
                FROM productos
                WHERE codigo = ?
                """;

        try (PreparedStatement stmt =
                preparar(conexion, sqlConsulta,
                        devolucion.codigoProducto());
             ResultSet rs = stmt.executeQuery()) {

            if (!rs.next()) {

                throw new DatosInvalidosException(
                        "No se encontro el producto");
            }

            stockAnterior = rs.getInt("stock");
        }

        int stockNuevo;

        try {

            stockNuevo = Math.addExact(
                    stockAnterior, devolucion.cantidad());

        } catch (ArithmeticException e) {

            throw new DatosInvalidosException(
                    "El stock supera el limite permitido");
        }

        String sqlStock = """
                UPDATE productos
                SET stock = ?,
                    estado = CASE
                        WHEN estado = 'SIN_STOCK'
                            THEN 'ACTIVO'
                        ELSE estado
                    END
                WHERE codigo = ?
                  AND stock = ?
                """;

        if (actualizar(conexion, sqlStock,
                stockNuevo,
                devolucion.codigoProducto(),
                stockAnterior) != 1) {

            throw new DatosInvalidosException(
                    "No se pudo restituir el stock");
        }

        // REGISTRAR MOVIMIENTO DE INVENTARIO

        String sqlMovimiento = """
                INSERT INTO movimientos_inventario (
                    codigo_producto,
                    tipo,
                    stock_anterior,
                    stock_nuevo,
                    fecha,
                    motivo
                )
                VALUES (?, 'INGRESO', ?, ?, ?, ?)
                """;

        actualizar(conexion, sqlMovimiento,
                devolucion.codigoProducto(),
                stockAnterior,
                stockNuevo,
                LocalDateTime.now().toString(),
                "Devolucion " + devolucion.numero());
    }

    // ACTUALIZAR ORDEN A DEVUELTA

    private void actualizarOrdenDevuelta(
            Connection conexion,
            String numeroOrden)
            throws SQLException {

        String sql = """
                UPDATE ordenes
                SET estado = 'DEVUELTA'
                WHERE numero = ?
                  AND estado = 'ENTREGADA'
                  AND NOT EXISTS (
                      SELECT 1
                      FROM items_orden i
                      WHERE i.numero_orden = ordenes.numero
                        AND NOT EXISTS (
                            SELECT 1
                            FROM devoluciones d
                            WHERE d.numero_orden = i.numero_orden
                              AND d.codigo_producto = i.codigo_producto
                              AND d.cantidad = i.cantidad
                              AND d.estado = 'APROBADA'
                        )
                  )
                """;

        actualizar(conexion, sql, numeroOrden);
    }

    // GUARDAR CALIFICACION

    @Override
    public Calificacion guardarCalificacion(
            int clienteId, String codigoProducto,
            int puntuacion, String comentario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return ejecutar(conexion -> {

            validarRol(
                    conexion, clienteId, Rol.CLIENTE);

            if (puntuacion < 1 || puntuacion > 5) {

                throw new DatosInvalidosException(
                        "La puntuacion debe estar entre 1 y 5");
            }

            String sqlCompra = """
                    SELECT 1
                    FROM ordenes o
                    INNER JOIN items_orden i
                        ON i.numero_orden = o.numero
                    INNER JOIN pagos p
                        ON p.numero_orden = o.numero
                    WHERE o.cliente_id = ?
                      AND i.codigo_producto = ?
                      AND o.estado IN ('ENTREGADA', 'DEVUELTA')
                      AND p.estado = 'APROBADO'
                    LIMIT 1
                    """;

            try (PreparedStatement stmt =
                    preparar(conexion, sqlCompra,
                            clienteId, codigoProducto);
                 ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new DatosInvalidosException(
                            "Debe haber recibido el producto " +
                            "para poder calificarlo");
                }
            }

            LocalDateTime fecha = LocalDateTime.now();

            String sql = """
                    INSERT INTO calificaciones (
                        cliente_id,
                        codigo_producto,
                        puntuacion,
                        comentario,
                        fecha
                    )
                    VALUES (?, ?, ?, ?, ?)

                    ON CONFLICT (cliente_id, codigo_producto)
                    DO UPDATE SET
                        puntuacion = excluded.puntuacion,
                        comentario = excluded.comentario,
                        fecha = excluded.fecha
                    """;

            actualizar(conexion, sql,
                    clienteId, codigoProducto,
                    puntuacion, comentario,
                    fecha.toString());

            return new Calificacion(
                    clienteId,
                    codigoProducto,
                    puntuacion,
                    comentario,
                    fecha);
        });
    }

    // CONSULTAR CALIFICACIONES

    @Override
    public List<Calificacion> consultarCalificaciones(
            int usuarioId, String codigoProducto)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return ejecutar(conexion -> {

            obtenerRolActivo(conexion, usuarioId);

            List<Calificacion> calificaciones =
                    new ArrayList<>();

            String sql = """
                    SELECT *
                    FROM calificaciones
                    WHERE codigo_producto = ?
                    ORDER BY fecha DESC
                    """;

            try (PreparedStatement stmt =
                    preparar(conexion, sql, codigoProducto);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    calificaciones.add(new Calificacion(
                            rs.getInt("cliente_id"),
                            rs.getString("codigo_producto"),
                            rs.getInt("puntuacion"),
                            rs.getString("comentario"),
                            LocalDateTime.parse(
                                    rs.getString("fecha"))
                    ));
                }
            }

            return calificaciones;
        });
    }

    // VALIDAR ORDEN DEL CLIENTE

    private String validarOrdenCliente(
            Connection conexion,
            String numeroOrden,
            int clienteId)
            throws SQLException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        String sql = """
                SELECT cliente_id, estado
                FROM ordenes
                WHERE numero = ?
                """;

        try (PreparedStatement stmt =
                preparar(conexion, sql, numeroOrden);
             ResultSet rs = stmt.executeQuery()) {

            if (!rs.next()) {

                throw new OrdenNoEncontradaException(
                        "No se encontro la orden");
            }

            if (rs.getInt("cliente_id") != clienteId) {

                throw new PermisoDenegadoException(
                        "La orden pertenece a otro cliente");
            }

            return rs.getString("estado");
        }
    }

    // VALIDAR PAGO APROBADO

    private void validarPagoAprobado(
            Connection conexion,
            String numeroOrden)
            throws SQLException, DatosInvalidosException {

        String sql = """
                SELECT 1
                FROM pagos
                WHERE numero_orden = ?
                  AND estado = 'APROBADO'
                """;

        try (PreparedStatement stmt =
                preparar(conexion, sql, numeroOrden);
             ResultSet rs = stmt.executeQuery()) {

            if (!rs.next()) {

                throw new DatosInvalidosException(
                        "La compra no tiene un pago aprobado");
            }
        }
    }

    // OBTENER ROL ACTIVO

    private Rol obtenerRolActivo(
            Connection conexion, int usuarioId)
            throws SQLException, PermisoDenegadoException {

        String sql = """
                SELECT rol
                FROM usuarios
                WHERE id = ?
                  AND estado = 'ACTIVO'
                """;

        try (PreparedStatement stmt =
                preparar(conexion, sql, usuarioId);
             ResultSet rs = stmt.executeQuery()) {

            if (!rs.next()) {

                throw new PermisoDenegadoException(
                        "El usuario no se encuentra habilitado");
            }

            return Rol.valueOf(rs.getString("rol"));
        }
    }

    // VALIDAR ROL

    private void validarRol(
            Connection conexion,
            int usuarioId,
            Rol rolPermitido)
            throws SQLException, PermisoDenegadoException {

        if (obtenerRolActivo(conexion, usuarioId)
                != rolPermitido) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para esta operacion");
        }
    }

    // VALIDAR PERMISOS DE CONSULTA

    private void validarPermisoConsulta(Rol rol)
            throws PermisoDenegadoException {

        if (rol != Rol.CLIENTE &&
                rol != Rol.OPERADOR_VENTAS) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para consultar registros");
        }
    }

    // MAPEAR RECLAMO

    private Reclamo mapearReclamo(ResultSet rs)
            throws SQLException {

        return new Reclamo(
                rs.getString("numero"),
                rs.getInt("cliente_id"),
                rs.getString("numero_orden"),
                rs.getString("motivo"),
                LocalDateTime.parse(
                        rs.getString("fecha")),
                EstadoReclamo.valueOf(
                        rs.getString("estado"))
        );
    }

    // MAPEAR DEVOLUCION

    private Devolucion mapearDevolucion(ResultSet rs)
            throws SQLException {

        return new Devolucion(
                rs.getString("numero"),
                rs.getInt("cliente_id"),
                rs.getString("numero_orden"),
                rs.getString("codigo_producto"),
                rs.getInt("cantidad"),
                rs.getString("motivo"),
                LocalDateTime.parse(
                        rs.getString("fecha")),
                EstadoDevolucion.valueOf(
                        rs.getString("estado"))
        );
    }

    // PREPARAR SENTENCIA SQL

    private PreparedStatement preparar(
            Connection conexion,
            String sql,
            Object... parametros)
            throws SQLException {

        PreparedStatement stmt =
                conexion.prepareStatement(sql);

        try {

            for (int i = 0; i < parametros.length; i++) {

                stmt.setObject(i + 1, parametros[i]);
            }

            return stmt;

        } catch (SQLException e) {

            try {

                stmt.close();

            } catch (SQLException errorCierre) {

                e.addSuppressed(errorCierre);
            }

            throw e;
        }
    }

    // EJECUTAR INSERT O UPDATE

    private int actualizar(
            Connection conexion,
            String sql,
            Object... parametros)
            throws SQLException {

        try (PreparedStatement stmt =
                preparar(conexion, sql, parametros)) {

            return stmt.executeUpdate();
        }
    }

    // INTERFACE GENERICA PARA TRANSACCIONES

    @FunctionalInterface
    private interface Operacion<T> {

        T ejecutar(Connection conexion)
                throws SQLException,
                       DatosInvalidosException,
                       OrdenNoEncontradaException,
                       PermisoDenegadoException;
    }

    // EJECUTAR TRANSACCION

    private <T> T ejecutar(Operacion<T> operacion)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                T resultado = operacion.ejecutar(conexion);

                conexion.commit();

                return resultado;

            } catch (SQLException |
                     DatosInvalidosException |
                     OrdenNoEncontradaException |
                     PermisoDenegadoException |
                     RuntimeException e) {

                try {

                    conexion.rollback();

                } catch (SQLException errorRollback) {

                    e.addSuppressed(errorRollback);
                }

                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error en el modulo de post compra", e);
        }
    }
}