package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import clases.Categoria;
import clases.Producto;
import clases.ProductoFisico;
import clases.ProductoDigital;
import clases.ProductoImportado;
import clases.ItemOrden;
import clases.OrdenCompra;

import conexion.ConexionBD;
import dao.OrdenDAO;

import enums.EstadoOrden;
import enums.EstadoProducto;
import enums.EstadoCategoria;
import enums.TipoProducto;

import excepciones.CarritoVacioException;
import excepciones.DatosInvalidosException;
import excepciones.StockInsuficienteException;
import excepciones.ProductoNoEncontradoException;
import excepciones.PermisoDenegadoException;
import excepciones.OrdenNoEncontradaException;

public class OrdenDAOImpl implements OrdenDAO {

    // CREAR ORDEN DESDE EL CARRITO

    @Override
    public void crearDesdeCarrito(OrdenCompra orden)
            throws CarritoVacioException,
                   DatosInvalidosException,
                   StockInsuficienteException,
                   ProductoNoEncontradoException,
                   PermisoDenegadoException {

        if (orden == null) {
            throw new DatosInvalidosException(
                    "La orden es obligatoria");
        }

        if (orden.getEstado() != EstadoOrden.CREADA &&
                orden.getEstado() != EstadoOrden.PENDIENTE_PAGO) {

            throw new DatosInvalidosException(
                    "Estado inicial de la orden invalido");
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                validarCliente(conexion, orden.getClienteId());

                Map<String, Integer> stocks =
                        validarCarrito(conexion, orden);

                insertarOrden(conexion, orden);

                for (ItemOrden item : orden.getItems()) {

                    int stockAnterior = stocks.get(
                            normalizarCodigo(item.getCodigoProducto()));

                    int stockNuevo =
                            stockAnterior - item.getCantidad();

                    insertarItem(conexion, orden, item);

                    descontarStock(conexion, item,
                            stockAnterior, stockNuevo);

                    registrarMovimiento(
                            conexion,
                            item.getCodigoProducto(),
                            "EGRESO",
                            stockAnterior,
                            stockNuevo,
                            orden.getFecha(),
                            "Orden de compra: " + orden.getNumero());
                }

                vaciarCarrito(conexion, orden.getClienteId());

                conexion.commit();

            } catch (SQLException |
                     CarritoVacioException |
                     DatosInvalidosException |
                     StockInsuficienteException |
                     ProductoNoEncontradoException |
                     PermisoDenegadoException |
                     RuntimeException e) {

                realizarRollback(conexion, e);

                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al generar la orden de compra", e);
        }
    }

    // CANCELAR ORDEN

    @Override
    public void cancelarOrden(String numero, int usuarioId)
            throws OrdenNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        if (numero == null || numero.isBlank()) {

            throw new DatosInvalidosException(
                    "El numero de orden es obligatorio");
        }

        numero = numero.trim().toUpperCase(Locale.ROOT);

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                validarCancelacion(conexion, numero, usuarioId);

                actualizarEstadoCancelado(conexion, numero);

                List<ItemOrden> items =
                        obtenerItemsOrden(conexion, numero);

                if (items.isEmpty()) {

                    throw new DatosInvalidosException(
                            "La orden no contiene productos");
                }

                LocalDateTime fecha = LocalDateTime.now();

                for (ItemOrden item : items) {

                    int stockAnterior = obtenerStock(
                            conexion, item.getCodigoProducto());

                    if (item.getCantidad() >
                            Integer.MAX_VALUE - stockAnterior) {

                        throw new DatosInvalidosException(
                                "Se supera la cantidad maxima de stock");
                    }

                    int stockNuevo =
                            stockAnterior + item.getCantidad();

                    devolverStock(
                            conexion,
                            item.getCodigoProducto(),
                            stockAnterior,
                            stockNuevo);

                    registrarMovimiento(
                            conexion,
                            item.getCodigoProducto(),
                            "INGRESO",
                            stockAnterior,
                            stockNuevo,
                            fecha,
                            "Cancelacion de orden: " + numero);
                }

                conexion.commit();

            } catch (SQLException |
                     OrdenNoEncontradaException |
                     DatosInvalidosException |
                     PermisoDenegadoException |
                     RuntimeException e) {

                realizarRollback(conexion, e);

                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al cancelar la orden", e);
        }
    }

    // VALIDAR CANCELACION

    private void validarCancelacion(Connection conexion,
            String numero, int usuarioId)
            throws SQLException,
                   OrdenNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String sqlUsuario = """
                SELECT rol
                FROM usuarios
                WHERE id = ?
                  AND estado = 'ACTIVO'
                """;

        String rol;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sqlUsuario)) {

            stmt.setInt(1, usuarioId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new PermisoDenegadoException(
                            "El usuario no se encuentra activo");
                }

                rol = rs.getString("rol");
            }
        }

        if (!rol.equals("CLIENTE") &&
                !rol.equals("OPERADOR_VENTAS")) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para cancelar ordenes");
        }

        String sqlOrden = """
                SELECT cliente_id, estado
                FROM ordenes
                WHERE numero = ?
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sqlOrden)) {

            stmt.setString(1, numero);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new OrdenNoEncontradaException(
                            "No se encontro la orden: " + numero);
                }

                int clienteId = rs.getInt("cliente_id");

                EstadoOrden estado = EstadoOrden.valueOf(
                        rs.getString("estado"));

                if (rol.equals("CLIENTE") &&
                        clienteId != usuarioId) {

                    throw new PermisoDenegadoException(
                            "No puede cancelar una orden de otro cliente");
                }

                if (estado != EstadoOrden.CREADA &&
                        estado != EstadoOrden.PENDIENTE_PAGO) {

                    throw new DatosInvalidosException(
                            "No se puede cancelar una orden en estado " +
                            estado);
                }
            }
        }
    }

    // ACTUALIZAR ESTADO A CANCELADA

    private void actualizarEstadoCancelado(
            Connection conexion, String numero)
            throws SQLException, DatosInvalidosException {

        String sql = """
                UPDATE ordenes
                SET estado = 'CANCELADA'
                WHERE numero = ?
                  AND estado IN ('CREADA', 'PENDIENTE_PAGO')
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, numero);

            if (stmt.executeUpdate() == 0) {

                throw new DatosInvalidosException(
                        "La orden no puede ser cancelada");
            }
        }
    }

    // OBTENER ITEMS DE UNA ORDEN

    private List<ItemOrden> obtenerItemsOrden(
            Connection conexion, String numero)
            throws SQLException {

        List<ItemOrden> items = new ArrayList<>();

        String sql = """
                SELECT *
                FROM items_orden
                WHERE numero_orden = ?
                ORDER BY codigo_producto
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, numero);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    items.add(mapearItem(rs));
                }
            }
        }

        return items;
    }

    // OBTENER STOCK ACTUAL

    private int obtenerStock(Connection conexion, String codigo)
            throws SQLException, DatosInvalidosException {

        String sql = """
                SELECT stock
                FROM productos
                WHERE codigo = ?
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, codigo);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new DatosInvalidosException(
                            "No se encontro el producto: " + codigo);
                }

                return rs.getInt("stock");
            }
        }
    }

    // DEVOLVER STOCK

    private void devolverStock(Connection conexion,
            String codigo, int stockAnterior, int stockNuevo)
            throws SQLException, DatosInvalidosException {

        String sql = """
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

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setInt(1, stockNuevo);
            stmt.setInt(2, stockNuevo);
            stmt.setString(3, codigo);
            stmt.setInt(4, stockAnterior);

            if (stmt.executeUpdate() == 0) {

                throw new DatosInvalidosException(
                        "No se pudo devolver el stock de " + codigo);
            }
        }
    }

    // VALIDAR CLIENTE

    private void validarCliente(Connection conexion, int clienteId)
            throws SQLException, PermisoDenegadoException {

        String sql = """
                SELECT id
                FROM usuarios
                WHERE id = ?
                  AND rol = 'CLIENTE'
                  AND estado = 'ACTIVO'
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setInt(1, clienteId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new PermisoDenegadoException(
                            "El cliente no se encuentra habilitado");
                }
            }
        }
    }

    // VALIDAR CARRITO

    private Map<String, Integer> validarCarrito(
            Connection conexion, OrdenCompra orden)
            throws SQLException,
                   CarritoVacioException,
                   DatosInvalidosException,
                   StockInsuficienteException,
                   ProductoNoEncontradoException {

        Map<String, ItemOrden> itemsOrden = new HashMap<>();

        Map<String, Integer> stocks = new HashMap<>();

        for (ItemOrden item : orden.getItems()) {

            String codigo = normalizarCodigo(
                    item.getCodigoProducto());

            if (itemsOrden.putIfAbsent(codigo, item) != null) {

                throw new DatosInvalidosException(
                        "Existen productos duplicados en la orden");
            }
        }

        String sql = """
                SELECT p.*,
                       ic.codigo_producto AS codigo_carrito,
                       ic.cantidad AS cantidad_carrito,
                       ic.precio_unitario_centavos,
                       c.nombre AS categoria_nombre,
                       c.descripcion AS categoria_descripcion,
                       c.estado AS categoria_estado
                FROM items_carrito ic
                LEFT JOIN productos p
                    ON ic.codigo_producto = p.codigo
                LEFT JOIN categorias c
                    ON p.categoria_id = c.id
                WHERE ic.cliente_id = ?
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setInt(1, orden.getClienteId());

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    String codigo = normalizarCodigo(
                            rs.getString("codigo_carrito"));

                    if (rs.getString("codigo") == null) {

                        throw new ProductoNoEncontradoException(
                                "No se encontro el producto: " + codigo);
                    }

                    Producto producto = mapearProducto(rs);

                    ItemOrden item = itemsOrden.get(codigo);

                    if (item == null) {

                        throw new DatosInvalidosException(
                                "El carrito fue modificado");
                    }

                    int cantidad = rs.getInt("cantidad_carrito");

                    if (cantidad <= 0 ||
                            cantidad != item.getCantidad()) {

                        throw new DatosInvalidosException(
                                "La cantidad del producto fue modificada");
                    }

                    if (cantidad > producto.getStock()) {

                        throw new StockInsuficienteException(
                                "Stock insuficiente para " +
                                codigo + ". Disponible: " +
                                producto.getStock());
                    }

                    if (!producto.validarDisponibilidad(cantidad)) {

                        throw new DatosInvalidosException(
                                "Producto no disponible: " + codigo);
                    }

                    double precioFinal =
                            producto.calcularPrecioFinal();

                    if (!Double.isFinite(precioFinal) ||
                            precioFinal <= 0) {

                        throw new DatosInvalidosException(
                                "Precio final invalido: " + codigo);
                    }

                    BigDecimal precioActual =
                            BigDecimal.valueOf(precioFinal)
                                    .setScale(2, RoundingMode.HALF_UP);

                    BigDecimal precioCarrito =
                            BigDecimal.valueOf(
                                    rs.getLong(
                                            "precio_unitario_centavos"),
                                    2);

                    if (precioActual.compareTo(precioCarrito) != 0 ||
                            precioCarrito.compareTo(
                                    item.getPrecioUnitario()) != 0) {

                        throw new DatosInvalidosException(
                                "El precio del producto " +
                                codigo + " fue modificado");
                    }

                    if (!producto.getNombre().equals(
                            item.getNombreProducto()) ||
                            producto.getTipo() != item.getTipoProducto() ||
                            Double.compare(producto.getPeso(),
                                    item.getPesoUnitario()) != 0) {

                        throw new DatosInvalidosException(
                                "Los datos del producto cambiaron: " +
                                codigo);
                    }

                    stocks.put(codigo, producto.getStock());
                }
            }
        }

        if (stocks.isEmpty()) {

            throw new CarritoVacioException(
                    "El carrito se encuentra vacio");
        }

        if (stocks.size() != itemsOrden.size()) {

            throw new DatosInvalidosException(
                    "Los productos de la orden no coinciden con el carrito");
        }

        return stocks;
    }

    // INSERTAR ORDEN

    private void insertarOrden(Connection conexion, OrdenCompra orden)
            throws SQLException, DatosInvalidosException {

        String sql = """
                INSERT INTO ordenes (
                    numero,
                    cliente_id,
                    fecha,
                    total_centavos,
                    estado
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, orden.getNumero());
            stmt.setInt(2, orden.getClienteId());
            stmt.setString(3, orden.getFecha().toString());

            stmt.setLong(4, convertirACentavos(
                    orden.calcularTotal()));

            stmt.setString(5, orden.getEstado().name());

            stmt.executeUpdate();
        }
    }

    // INSERTAR ITEM DE LA ORDEN

    private void insertarItem(Connection conexion,
            OrdenCompra orden, ItemOrden item)
            throws SQLException, DatosInvalidosException {

        String sql = """
                INSERT INTO items_orden (
                    numero_orden,
                    codigo_producto,
                    nombre_producto,
                    tipo_producto,
                    cantidad,
                    precio_unitario_centavos,
                    peso_unitario
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, orden.getNumero());
            stmt.setString(2, item.getCodigoProducto());
            stmt.setString(3, item.getNombreProducto());
            stmt.setString(4, item.getTipoProducto().name());
            stmt.setInt(5, item.getCantidad());

            stmt.setLong(6, convertirACentavos(
                    item.getPrecioUnitario()));

            stmt.setDouble(7, item.getPesoUnitario());

            stmt.executeUpdate();
        }
    }

    // DESCONTAR STOCK

    private void descontarStock(Connection conexion,
            ItemOrden item, int stockAnterior, int stockNuevo)
            throws SQLException, StockInsuficienteException {

        String sql = """
                UPDATE productos
                SET stock = ?,
                    estado = CASE
                        WHEN ? = 0 THEN 'SIN_STOCK'
                        ELSE 'ACTIVO'
                    END
                WHERE codigo = ?
                  AND stock = ?
                  AND stock >= ?
                  AND estado = 'ACTIVO'
                  AND EXISTS (
                      SELECT 1
                      FROM categorias c
                      WHERE c.id = productos.categoria_id
                        AND c.estado = 'ACTIVA'
                  )
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setInt(1, stockNuevo);
            stmt.setInt(2, stockNuevo);
            stmt.setString(3, item.getCodigoProducto());
            stmt.setInt(4, stockAnterior);
            stmt.setInt(5, item.getCantidad());

            if (stmt.executeUpdate() == 0) {

                throw new StockInsuficienteException(
                        "El stock o la disponibilidad del producto " +
                        item.getCodigoProducto() +
                        " fue modificado. Intente nuevamente");
            }
        }
    }

    // REGISTRAR MOVIMIENTO DE INVENTARIO

    private void registrarMovimiento(Connection conexion,
            String codigo, String tipo,
            int stockAnterior, int stockNuevo,
            LocalDateTime fecha, String motivo)
            throws SQLException {

        String sql = """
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

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setString(1, codigo);
            stmt.setString(2, tipo);
            stmt.setInt(3, stockAnterior);
            stmt.setInt(4, stockNuevo);
            stmt.setString(5, fecha.toString());
            stmt.setString(6, motivo);

            stmt.executeUpdate();
        }
    }

    // VACIAR CARRITO

    private void vaciarCarrito(Connection conexion, int clienteId)
            throws SQLException {

        String sql = """
                DELETE FROM items_carrito
                WHERE cliente_id = ?
                """;

        try (PreparedStatement stmt =
                conexion.prepareStatement(sql)) {

            stmt.setInt(1, clienteId);

            stmt.executeUpdate();
        }
    }

    // BUSCAR ORDEN POR NUMERO

    @Override
    public OrdenCompra buscarPorNumero(String numero) {

        List<OrdenCompra> ordenes = consultarOrdenes(
                " WHERE o.numero = ?", numero);

        if (ordenes.isEmpty()) {
            return null;
        }

        return ordenes.get(0);
    }

    // LISTAR ORDENES POR CLIENTE

    @Override
    public List<OrdenCompra> listarPorCliente(int clienteId) {

        return consultarOrdenes(
                " WHERE o.cliente_id = ?", clienteId);
    }

    // LISTAR TODAS LAS ORDENES

    @Override
    public List<OrdenCompra> obtenerTodos() {

        return consultarOrdenes("", null);
    }

    // CONSULTAR ORDENES Y SUS PRODUCTOS

    private List<OrdenCompra> consultarOrdenes(
            String filtro, Object parametro) {

        List<OrdenCompra> ordenes = new ArrayList<>();

        String sql = """
                SELECT o.numero,
                       o.cliente_id,
                       o.fecha,
                       o.estado,
                       i.codigo_producto,
                       i.nombre_producto,
                       i.tipo_producto,
                       i.cantidad,
                       i.precio_unitario_centavos,
                       i.peso_unitario
                FROM ordenes o
                INNER JOIN items_orden i
                    ON o.numero = i.numero_orden
                """ + filtro +
                " ORDER BY o.fecha DESC, o.numero, i.codigo_producto";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            if (parametro != null) {

                stmt.setObject(1, parametro);
            }

            try (ResultSet rs = stmt.executeQuery()) {

                String numeroActual = null;
                int clienteId = 0;
                LocalDateTime fecha = null;
                EstadoOrden estado = null;

                List<ItemOrden> items = new ArrayList<>();

                while (rs.next()) {

                    String numero = rs.getString("numero");

                    if (!numero.equals(numeroActual)) {

                        if (numeroActual != null) {

                            ordenes.add(new OrdenCompra(
                                    numeroActual,
                                    clienteId,
                                    fecha,
                                    items,
                                    estado));
                        }

                        numeroActual = numero;

                        clienteId = rs.getInt("cliente_id");

                        fecha = LocalDateTime.parse(
                                rs.getString("fecha"));

                        estado = EstadoOrden.valueOf(
                                rs.getString("estado"));

                        items = new ArrayList<>();
                    }

                    items.add(mapearItem(rs));
                }

                if (numeroActual != null) {

                    ordenes.add(new OrdenCompra(
                            numeroActual,
                            clienteId,
                            fecha,
                            items,
                            estado));
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al consultar ordenes", e);
        }

        return ordenes;
    }

    // MAPEAR ITEM DE ORDEN

    private ItemOrden mapearItem(ResultSet rs)
            throws SQLException {

        return new ItemOrden(
                rs.getString("codigo_producto"),
                rs.getString("nombre_producto"),
                TipoProducto.valueOf(
                        rs.getString("tipo_producto")),
                rs.getInt("cantidad"),
                BigDecimal.valueOf(
                        rs.getLong("precio_unitario_centavos"), 2),
                rs.getDouble("peso_unitario")
        );
    }

    // MAPEAR PRODUCTO

    private Producto mapearProducto(ResultSet rs)
            throws SQLException {

        Categoria categoria = new Categoria(
                rs.getInt("categoria_id"),
                rs.getString("categoria_nombre"),
                rs.getString("categoria_descripcion"),
                EstadoCategoria.valueOf(
                        rs.getString("categoria_estado"))
        );

        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String descripcion = rs.getString("descripcion");

        double precio = rs.getDouble("precio");
        int stock = rs.getInt("stock");
        double peso = rs.getDouble("peso");
        double descuento = rs.getDouble("descuento");

        EstadoProducto estado = EstadoProducto.valueOf(
                rs.getString("estado"));

        TipoProducto tipo = TipoProducto.valueOf(
                rs.getString("tipo"));

        switch (tipo) {

            case FISICO:

                return new ProductoFisico(
                        codigo, nombre, descripcion,
                        precio, categoria, stock, peso,
                        estado, descuento);

            case DIGITAL:

                return new ProductoDigital(
                        codigo, nombre, descripcion,
                        precio, categoria, stock,
                        estado, descuento);

            case IMPORTADO:

                return new ProductoImportado(
                        codigo, nombre, descripcion,
                        precio, categoria, stock, peso,
                        estado, descuento);

            default:

                throw new IllegalStateException(
                        "Tipo de producto desconocido");
        }
    }

    // CONVERTIR IMPORTES A CENTAVOS

    private long convertirACentavos(BigDecimal importe)
            throws DatosInvalidosException {

        if (importe == null || importe.signum() <= 0) {

            throw new DatosInvalidosException(
                    "El importe debe ser mayor a cero");
        }

        try {

            return importe.movePointRight(2)
                    .longValueExact();

        } catch (ArithmeticException e) {

            throw new DatosInvalidosException(
                    "El importe supera el valor permitido");
        }
    }

    // REALIZAR ROLLBACK

    private void realizarRollback(Connection conexion, Throwable error) {

        try {

            conexion.rollback();

        } catch (SQLException e) {

            error.addSuppressed(e);
        }
    }

    // NORMALIZAR CODIGO

    private String normalizarCodigo(String codigo) {

        return codigo.trim().toUpperCase(Locale.ROOT);
    }
}