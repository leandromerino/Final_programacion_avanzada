package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;

import clases.Reporte;
import conexion.ConexionBD;
import dao.ReporteDAO;

import enums.TipoReporte;

import excepciones.DatosInvalidosException;
import excepciones.PermisoDenegadoException;

public class ReporteDAOImpl implements ReporteDAO {

    // GENERAR REPORTE

    @Override
    public Reporte generarReporte(
            TipoReporte tipo, int administradorId)
            throws DatosInvalidosException,
                   PermisoDenegadoException {

        if (tipo == null) {

            throw new DatosInvalidosException(
                    "Debe seleccionar un reporte");
        }

        try (Connection conexion = ConexionBD.conectar()) {

            validarAdministrador(
                    conexion, administradorId);

            String sql = obtenerConsulta(tipo);

            return ejecutarConsulta(
                    conexion, tipo.getDescripcion(), sql);

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al generar el reporte: " +
                    e.getMessage(), e);
        }
    }

    // OBTENER CONSULTA SQL

    private String obtenerConsulta(TipoReporte tipo) {

        return switch (tipo) {

            // 1. CANTIDAD TOTAL DE USUARIOS

            case TOTAL_USUARIOS -> """
                    SELECT COUNT(*) AS Total_usuarios
                    FROM usuarios
                    """;

            // 2. CANTIDAD DE CLIENTES

            case TOTAL_CLIENTES -> """
                    SELECT COUNT(*) AS Total_clientes
                    FROM usuarios
                    WHERE rol = 'CLIENTE'
                    """;

            // 3. CANTIDAD DE PRODUCTOS

            case TOTAL_PRODUCTOS -> """
                    SELECT COUNT(*) AS Total_productos
                    FROM productos
                    """;

            // 4. PRODUCTOS POR CATEGORIA

            case PRODUCTOS_POR_CATEGORIA -> """
                    SELECT c.nombre AS Categoria,
                           COUNT(p.codigo) AS Cantidad,
                           COALESCE(
                               GROUP_CONCAT(p.nombre, ', '),
                               'Sin productos'
                           ) AS Productos
                    FROM categorias c
                    LEFT JOIN productos p
                        ON p.categoria_id = c.id
                    GROUP BY c.id, c.nombre
                    ORDER BY Cantidad DESC, Categoria
                    """;

            // 5. PRODUCTOS SIN STOCK

            case PRODUCTOS_SIN_STOCK -> """
                    SELECT p.codigo AS Codigo,
                           p.nombre AS Producto,
                           c.nombre AS Categoria,
                           p.stock AS Stock,
                           p.estado AS Estado
                    FROM productos p
                    INNER JOIN categorias c
                        ON c.id = p.categoria_id
                    WHERE p.stock = 0
                    ORDER BY p.nombre
                    """;

            // 6. PRODUCTOS MAS VENDIDOS

            case PRODUCTOS_MAS_VENDIDOS -> """
                    SELECT p.codigo AS Codigo,
                           p.nombre AS Producto,
                           SUM(i.cantidad) AS Unidades_vendidas,
                           SUM(i.cantidad *
                               i.precio_unitario_centavos)
                               AS Ventas_centavos
                    FROM items_orden i
                    INNER JOIN productos p
                        ON p.codigo = i.codigo_producto
                    INNER JOIN ordenes o
                        ON o.numero = i.numero_orden
                    INNER JOIN pagos pa
                        ON pa.numero_orden = o.numero
                    WHERE pa.estado = 'APROBADO'
                      AND o.estado <> 'CANCELADA'
                    GROUP BY p.codigo, p.nombre
                    ORDER BY Unidades_vendidas DESC,
                             Producto
                    """;

            // 7. ORDENES GENERADAS

            case ORDENES_GENERADAS -> """
                    SELECT o.numero AS Orden,
                           u.nombre || ' ' ||
                               u.apellido AS Cliente,
                           o.fecha AS Fecha,
                           o.estado AS Estado,
                           o.total_centavos
                               AS Total_productos_centavos
                    FROM ordenes o
                    INNER JOIN usuarios u
                        ON u.id = o.cliente_id
                    ORDER BY o.fecha DESC, o.numero
                    """;

            // 8. ORDENES POR ESTADO

            case ORDENES_POR_ESTADO -> """
                    SELECT estado AS Estado,
                           COUNT(*) AS Cantidad
                    FROM ordenes
                    GROUP BY estado
                    ORDER BY Cantidad DESC, Estado
                    """;

            // 9. RECAUDACION TOTAL

            case RECAUDACION_TOTAL -> """
                    SELECT COUNT(*) AS Pagos_aprobados,
                           COALESCE(
                               SUM(monto_centavos), 0
                           ) AS Recaudacion_centavos
                    FROM pagos
                    WHERE estado = 'APROBADO'
                    """;

            // 10. RECAUDACION POR METODO DE PAGO

            case RECAUDACION_POR_METODO -> """
                    SELECT tipo AS Metodo_pago,
                           COUNT(*) AS Cantidad_pagos,
                           SUM(monto_centavos)
                               AS Recaudacion_centavos
                    FROM pagos
                    WHERE estado = 'APROBADO'
                    GROUP BY tipo
                    ORDER BY Recaudacion_centavos DESC,
                             Metodo_pago
                    """;

            // 11. CLIENTES CON MAS COMPRAS

            case CLIENTES_CON_MAS_COMPRAS -> """
                    SELECT u.id AS ID,
                           u.nombre || ' ' ||
                               u.apellido AS Cliente,
                           COUNT(o.numero) AS Compras,
                           SUM(p.monto_centavos)
                               AS Importe_centavos
                    FROM usuarios u
                    INNER JOIN ordenes o
                        ON o.cliente_id = u.id
                    INNER JOIN pagos p
                        ON p.numero_orden = o.numero
                    WHERE p.estado = 'APROBADO'
                      AND o.estado <> 'CANCELADA'
                    GROUP BY u.id, u.nombre, u.apellido
                    ORDER BY Compras DESC,
                             Importe_centavos DESC,
                             ID
                    """;

            // 12. RECLAMOS ABIERTOS

            case RECLAMOS_ABIERTOS -> """
                    SELECT r.numero AS Reclamo,
                           u.nombre || ' ' ||
                               u.apellido AS Cliente,
                           r.numero_orden AS Orden,
                           r.motivo AS Motivo,
                           r.fecha AS Fecha,
                           r.estado AS Estado
                    FROM reclamos r
                    INNER JOIN usuarios u
                        ON u.id = r.cliente_id
                    WHERE r.estado = 'ABIERTO'
                    ORDER BY r.fecha DESC
                    """;

            // 13. RECLAMOS RESUELTOS

            case RECLAMOS_RESUELTOS -> """
                    SELECT r.numero AS Reclamo,
                           u.nombre || ' ' ||
                               u.apellido AS Cliente,
                           r.numero_orden AS Orden,
                           r.motivo AS Motivo,
                           r.fecha AS Fecha,
                           r.estado AS Estado
                    FROM reclamos r
                    INNER JOIN usuarios u
                        ON u.id = r.cliente_id
                    WHERE r.estado = 'RESUELTO'
                    ORDER BY r.fecha DESC
                    """;

            // 14. ENVIOS PENDIENTES

            case ENVIOS_PENDIENTES -> """
                    SELECT e.codigo_seguimiento AS Seguimiento,
                           e.numero_orden AS Orden,
                           e.tipo AS Tipo,
                           e.estado AS Estado,
                           e.ciudad AS Ciudad,
                           e.fecha_estimada AS Fecha_estimada
                    FROM envios e
                    WHERE e.estado NOT IN (
                        'ENTREGADO', 'CANCELADO'
                    )
                    ORDER BY e.fecha_estimada
                    """;

            // 15. ENVIOS ENTREGADOS

            case ENVIOS_ENTREGADOS -> """
                    SELECT e.codigo_seguimiento AS Seguimiento,
                           e.numero_orden AS Orden,
                           e.tipo AS Tipo,
                           e.ciudad AS Ciudad,
                           e.estado AS Estado,
                           (
                               SELECT MAX(h.fecha)
                               FROM historial_estados h
                               WHERE h.numero_orden = e.numero_orden
                                 AND h.origen = 'ENVIO'
                                 AND h.estado = 'ENTREGADO'
                           ) AS Entrega_registrada
                    FROM envios e
                    WHERE e.estado = 'ENTREGADO'
                    ORDER BY Entrega_registrada DESC
                    """;
        };
    }

    // EJECUTAR CONSULTA Y GENERAR REPORTE

    private Reporte ejecutarConsulta(
            Connection conexion,
            String titulo,
            String sql)
            throws SQLException {

        List<String> columnas = new ArrayList<>();

        List<List<String>> filas = new ArrayList<>();

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql);

             ResultSet rs = stmt.executeQuery()) {

            ResultSetMetaData metadata =
                    rs.getMetaData();

            int cantidadColumnas =
                    metadata.getColumnCount();

            // OBTENER NOMBRES DE COLUMNAS

            for (int i = 1; i <= cantidadColumnas; i++) {

                String nombre = metadata
                        .getColumnLabel(i);

                if (nombre.endsWith("_centavos")) {

                    nombre = nombre.substring(
                            0, nombre.length() -
                               "_centavos".length());
                }

                columnas.add(nombre.replace('_', ' '));
            }

            // OBTENER REGISTROS

            while (rs.next()) {

                List<String> fila = new ArrayList<>();

                for (int i = 1;
                        i <= cantidadColumnas; i++) {

                    String nombre =
                            metadata.getColumnLabel(i);

                    String valor;

                    // CONVERTIR CENTAVOS A PESOS

                    if (nombre.endsWith("_centavos")) {

                        long centavos = rs.getLong(i);

                        valor = rs.wasNull()
                                ? "-"
                                : "$" + BigDecimal.valueOf(
                                        centavos, 2)
                                        .toPlainString();

                    } else {

                        valor = rs.getString(i);

                        if (valor == null) {

                            valor = "-";
                        }
                    }

                    fila.add(valor);
                }

                filas.add(fila);
            }
        }

        return new Reporte(titulo, columnas, filas);
    }

    // VALIDAR ADMINISTRADOR

    private void validarAdministrador(
            Connection conexion,
            int administradorId)
            throws SQLException,
                   PermisoDenegadoException {

        String sql = """
                SELECT id
                FROM usuarios
                WHERE id = ?
                  AND rol = 'ADMINISTRADOR'
                  AND estado = 'ACTIVO'
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setInt(1, administradorId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new PermisoDenegadoException(
                            "Solo un administrador activo " +
                            "puede generar reportes");
                }
            }
        }
    }
}