package conexion;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBD {

    public static void inicializar() throws SQLException {

        // TABLA USUARIOS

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

        // TABLA CATEGORIAS

        String sqlCategorias = """
                CREATE TABLE IF NOT EXISTS categorias (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL COLLATE NOCASE UNIQUE,
                    descripcion TEXT NOT NULL,
                    estado TEXT NOT NULL,

                    CHECK (estado IN ('ACTIVA', 'INACTIVA'))
                )
                """;

        // TABLA PRODUCTOS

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

        // TABLA MOVIMIENTOS DE INVENTARIO

        String sqlMovimientosInventario = """
                CREATE TABLE IF NOT EXISTS movimientos_inventario (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    codigo_producto TEXT NOT NULL COLLATE NOCASE,
                    tipo TEXT NOT NULL,
                    stock_anterior INTEGER NOT NULL,
                    stock_nuevo INTEGER NOT NULL,
                    fecha TEXT NOT NULL,
                    motivo TEXT NOT NULL,

                    FOREIGN KEY (codigo_producto)
                        REFERENCES productos(codigo),

                    CHECK (stock_anterior >= 0),
                    CHECK (stock_nuevo >= 0),

                    CHECK (tipo IN ('STOCK_INICIAL', 'INGRESO',
                           'EGRESO', 'AJUSTE')),

                    CHECK (tipo <> 'STOCK_INICIAL'
                           OR stock_anterior = 0),

                    CHECK (tipo <> 'INGRESO'
                           OR stock_nuevo > stock_anterior),

                    CHECK (tipo <> 'EGRESO'
                           OR stock_nuevo < stock_anterior),

                    CHECK (tipo <> 'AJUSTE'
                           OR stock_nuevo <> stock_anterior)
                )
                """;

        // TABLA CARRITOS

        String sqlCarritos = """
                CREATE TABLE IF NOT EXISTS carritos (
                    cliente_id INTEGER PRIMARY KEY,

                    FOREIGN KEY (cliente_id)
                        REFERENCES usuarios(id)
                        ON DELETE CASCADE
                )
                """;

        // TABLA ITEMS DEL CARRITO

        String sqlItemsCarrito = """
                CREATE TABLE IF NOT EXISTS items_carrito (
                    cliente_id INTEGER NOT NULL,
                    codigo_producto TEXT NOT NULL COLLATE NOCASE,
                    cantidad INTEGER NOT NULL,
                    precio_unitario_centavos INTEGER NOT NULL,

                    PRIMARY KEY (cliente_id, codigo_producto),

                    FOREIGN KEY (cliente_id)
                        REFERENCES carritos(cliente_id)
                        ON DELETE CASCADE,

                    FOREIGN KEY (codigo_producto)
                        REFERENCES productos(codigo),

                    CHECK (cantidad > 0),
                    CHECK (precio_unitario_centavos > 0)
                )
                """;

        // TABLA ORDENES

        String sqlOrdenes = """
                CREATE TABLE IF NOT EXISTS ordenes (
                    numero TEXT PRIMARY KEY COLLATE NOCASE NOT NULL,
                    cliente_id INTEGER NOT NULL,
                    fecha TEXT NOT NULL,
                    total_centavos INTEGER NOT NULL,
                    estado TEXT NOT NULL,

                    FOREIGN KEY (cliente_id)
                        REFERENCES usuarios(id),

                    CHECK (total_centavos > 0),

                    CHECK (estado IN (
                        'CREADA',
                        'PENDIENTE_PAGO',
                        'PAGADA',
                        'PREPARACION',
                        'DESPACHADA',
                        'EN_TRANSITO',
                        'ENTREGADA',
                        'CANCELADA',
                        'DEVUELTA'
                    ))
                )
                """;

        // TABLA ITEMS DE ORDEN

        String sqlItemsOrden = """
                CREATE TABLE IF NOT EXISTS items_orden (
                    numero_orden TEXT NOT NULL COLLATE NOCASE,
                    codigo_producto TEXT NOT NULL COLLATE NOCASE,
                    nombre_producto TEXT NOT NULL,
                    tipo_producto TEXT NOT NULL,
                    cantidad INTEGER NOT NULL,
                    precio_unitario_centavos INTEGER NOT NULL,
                    peso_unitario REAL NOT NULL,

                    PRIMARY KEY (numero_orden, codigo_producto),

                    FOREIGN KEY (numero_orden)
                        REFERENCES ordenes(numero),

                    FOREIGN KEY (codigo_producto)
                        REFERENCES productos(codigo),

                    CHECK (cantidad > 0),
                    CHECK (precio_unitario_centavos > 0),
                    CHECK (peso_unitario >= 0),

                    CHECK (tipo_producto IN (
                        'FISICO', 'DIGITAL', 'IMPORTADO'
                    )),

                    CHECK (tipo_producto <> 'DIGITAL'
                           OR peso_unitario = 0)
                )
                """;

        // TABLA PAGOS

        String sqlPagos = """
                CREATE TABLE IF NOT EXISTS pagos (
                    numero_orden TEXT PRIMARY KEY COLLATE NOCASE NOT NULL,
                    tipo TEXT NOT NULL,
                    monto_centavos INTEGER NOT NULL,
                    fecha TEXT NOT NULL,
                    estado TEXT NOT NULL,

                    FOREIGN KEY (numero_orden)
                        REFERENCES ordenes(numero),

                    CHECK (monto_centavos > 0),

                    CHECK (tipo IN (
                        'TARJETA_CREDITO',
                        'TARJETA_DEBITO',
                        'TRANSFERENCIA_BANCARIA',
                        'BILLETERA_VIRTUAL',
                        'CONTRA_ENTREGA'
                    )),

                    CHECK (estado IN (
                        'PENDIENTE',
                        'APROBADO',
                        'RECHAZADO',
                        'CANCELADO'
                    )),

                    CHECK (estado <> 'PENDIENTE'
                           OR tipo = 'CONTRA_ENTREGA')
                )
                """;

        // TABLA ENVIOS

        String sqlEnvios = """
                CREATE TABLE IF NOT EXISTS envios (
                    codigo_seguimiento TEXT PRIMARY KEY
                        COLLATE NOCASE NOT NULL,

                    numero_orden TEXT NOT NULL COLLATE NOCASE UNIQUE,
                    direccion TEXT NOT NULL,
                    provincia TEXT NOT NULL,
                    ciudad TEXT NOT NULL,
                    codigo_postal TEXT NOT NULL,
                    pais TEXT NOT NULL,
                    tipo TEXT NOT NULL,
                    estado TEXT NOT NULL,
                    costo_centavos INTEGER NOT NULL,
                    fecha_creacion TEXT NOT NULL,
                    fecha_estimada TEXT NOT NULL,

                    FOREIGN KEY (numero_orden)
                        REFERENCES ordenes(numero),

                    CHECK (costo_centavos >= 0),

                    CHECK (tipo IN (
                        'RETIRO_SUCURSAL',
                        'ESTANDAR',
                        'EXPRESS',
                        'INTERNACIONAL'
                    )),

                    CHECK (estado IN (
                        'PENDIENTE',
                        'PREPARACION',
                        'DESPACHADO',
                        'EN_TRANSITO',
                        'ENTREGADO',
                        'DEMORADO',
                        'CANCELADO'
                    )),

                    CHECK (tipo <> 'RETIRO_SUCURSAL'
                           OR costo_centavos = 0),

                    CHECK (fecha_estimada >=
                           substr(fecha_creacion, 1, 10))
                )
                """;

        // TABLA HISTORIAL DE ESTADOS

        String sqlHistorialEstados = """
                CREATE TABLE IF NOT EXISTS historial_estados (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    numero_orden TEXT NOT NULL COLLATE NOCASE,
                    origen TEXT NOT NULL,
                    estado TEXT NOT NULL,
                    fecha TEXT NOT NULL,

                    FOREIGN KEY (numero_orden)
                        REFERENCES ordenes(numero),

                    CHECK (
                        (
                            origen = 'ORDEN'
                            AND estado IN (
                                'CREADA',
                                'PENDIENTE_PAGO',
                                'PAGADA',
                                'PREPARACION',
                                'DESPACHADA',
                                'EN_TRANSITO',
                                'ENTREGADA',
                                'CANCELADA',
                                'DEVUELTA'
                            )
                        )
                        OR
                        (
                            origen = 'ENVIO'
                            AND estado IN (
                                'PENDIENTE',
                                'PREPARACION',
                                'DESPACHADO',
                                'EN_TRANSITO',
                                'ENTREGADO',
                                'DEMORADO',
                                'CANCELADO'
                            )
                        )
                    )
                )
                """;

        // INDICES

        String sqlIndiceProductos = """
                CREATE INDEX IF NOT EXISTS idx_productos_categoria
                ON productos(categoria_id)
                """;

        String sqlIndiceMovimientos = """
                CREATE INDEX IF NOT EXISTS idx_movimientos_producto
                ON movimientos_inventario(codigo_producto)
                """;

        String sqlIndiceOrdenesCliente = """
                CREATE INDEX IF NOT EXISTS idx_ordenes_cliente
                ON ordenes(cliente_id)
                """;

        String sqlIndiceOrdenesEstado = """
                CREATE INDEX IF NOT EXISTS idx_ordenes_estado
                ON ordenes(estado)
                """;

        String sqlIndiceItemsOrdenProducto = """
                CREATE INDEX IF NOT EXISTS idx_items_orden_producto
                ON items_orden(codigo_producto)
                """;

        String sqlIndicePagosEstado = """
                CREATE INDEX IF NOT EXISTS idx_pagos_estado
                ON pagos(estado)
                """;

        String sqlIndicePagosTipo = """
                CREATE INDEX IF NOT EXISTS idx_pagos_tipo
                ON pagos(tipo)
                """;

        String sqlIndiceEnviosEstado = """
                CREATE INDEX IF NOT EXISTS idx_envios_estado
                ON envios(estado)
                """;

        String sqlIndiceHistorialOrden = """
                CREATE INDEX IF NOT EXISTS idx_historial_orden
                ON historial_estados(numero_orden, id)
                """;

        // TRIGGER STOCK INICIAL

        String sqlTriggerStockInicial = """
                CREATE TRIGGER IF NOT EXISTS trg_stock_inicial
                AFTER INSERT ON productos
                BEGIN

                    INSERT INTO movimientos_inventario (
                        codigo_producto,
                        tipo,
                        stock_anterior,
                        stock_nuevo,
                        fecha,
                        motivo
                    )
                    VALUES (
                        NEW.codigo,
                        'STOCK_INICIAL',
                        0,
                        NEW.stock,
                        strftime('%Y-%m-%dT%H:%M:%S',
                                 'now', 'localtime'),
                        'Registro inicial del producto'
                    );

                END
                """;

        String sqlStockProductosExistentes = """
                INSERT INTO movimientos_inventario (
                    codigo_producto,
                    tipo,
                    stock_anterior,
                    stock_nuevo,
                    fecha,
                    motivo
                )
                SELECT p.codigo,
                       'STOCK_INICIAL',
                       0,
                       p.stock,
                       strftime('%Y-%m-%dT%H:%M:%S',
                                'now', 'localtime'),
                       'Saldo al incorporar el inventario'
                FROM productos p
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM movimientos_inventario m
                    WHERE m.codigo_producto = p.codigo
                )
                """;

        // TRIGGER CARRITO POR CLIENTE

        String sqlTriggerCarritoCliente = """
                CREATE TRIGGER IF NOT EXISTS trg_carrito_cliente
                AFTER INSERT ON usuarios
                WHEN NEW.rol = 'CLIENTE'
                BEGIN

                    INSERT OR IGNORE INTO carritos (cliente_id)
                    VALUES (NEW.id);

                END
                """;

        String sqlTriggerCambioRol = """
                CREATE TRIGGER IF NOT EXISTS trg_carrito_cambio_rol
                AFTER UPDATE OF rol ON usuarios
                WHEN NEW.rol = 'CLIENTE'
                BEGIN

                    INSERT OR IGNORE INTO carritos (cliente_id)
                    VALUES (NEW.id);

                END
                """;

        String sqlCarritosExistentes = """
                INSERT OR IGNORE INTO carritos (cliente_id)
                SELECT id
                FROM usuarios
                WHERE rol = 'CLIENTE'
                """;

        // TRIGGER CANCELACION DE PAGO PENDIENTE

        String sqlTriggerCancelarPago = """
                CREATE TRIGGER IF NOT EXISTS trg_cancelar_pago
                AFTER UPDATE OF estado ON ordenes
                WHEN NEW.estado = 'CANCELADA'
                 AND OLD.estado <> 'CANCELADA'
                BEGIN

                    UPDATE pagos
                    SET estado = 'CANCELADO',
                        fecha = strftime(
                            '%Y-%m-%dT%H:%M:%S',
                            'now', 'localtime'
                        )
                    WHERE numero_orden = NEW.numero
                      AND estado = 'PENDIENTE';

                END
                """;

        // TRIGGER CANCELACION DE ENVIO PENDIENTE

        String sqlTriggerCancelarEnvio = """
                CREATE TRIGGER IF NOT EXISTS trg_cancelar_envio
                AFTER UPDATE OF estado ON ordenes
                WHEN NEW.estado = 'CANCELADA'
                 AND OLD.estado <> 'CANCELADA'
                BEGIN

                    UPDATE envios
                    SET estado = 'CANCELADO'
                    WHERE numero_orden = NEW.numero
                      AND estado = 'PENDIENTE';

                END
                """;

        // TRIGGER HISTORIAL DE NUEVAS ORDENES

        String sqlTriggerHistorialOrdenInicial = """
                CREATE TRIGGER IF NOT EXISTS trg_historial_orden_inicial
                AFTER INSERT ON ordenes
                BEGIN

                    INSERT INTO historial_estados (
                        numero_orden,
                        origen,
                        estado,
                        fecha
                    )
                    VALUES (
                        NEW.numero,
                        'ORDEN',
                        NEW.estado,
                        NEW.fecha
                    );

                END
                """;

        // TRIGGER CAMBIO DE ESTADO DE ORDEN

        String sqlTriggerHistorialOrden = """
                CREATE TRIGGER IF NOT EXISTS trg_historial_orden
                AFTER UPDATE OF estado ON ordenes
                WHEN OLD.estado <> NEW.estado
                BEGIN

                    INSERT INTO historial_estados (
                        numero_orden,
                        origen,
                        estado,
                        fecha
                    )
                    VALUES (
                        NEW.numero,
                        'ORDEN',
                        NEW.estado,
                        strftime('%Y-%m-%dT%H:%M:%S',
                                 'now', 'localtime')
                    );

                END
                """;

        // TRIGGER HISTORIAL DE NUEVOS ENVIOS

        String sqlTriggerHistorialEnvioInicial = """
                CREATE TRIGGER IF NOT EXISTS trg_historial_envio_inicial
                AFTER INSERT ON envios
                BEGIN

                    INSERT INTO historial_estados (
                        numero_orden,
                        origen,
                        estado,
                        fecha
                    )
                    VALUES (
                        NEW.numero_orden,
                        'ENVIO',
                        NEW.estado,
                        NEW.fecha_creacion
                    );

                END
                """;

        // TRIGGER CAMBIO DE ESTADO DE ENVIO

        String sqlTriggerHistorialEnvio = """
                CREATE TRIGGER IF NOT EXISTS trg_historial_envio
                AFTER UPDATE OF estado ON envios
                WHEN OLD.estado <> NEW.estado
                BEGIN

                    INSERT INTO historial_estados (
                        numero_orden,
                        origen,
                        estado,
                        fecha
                    )
                    VALUES (
                        NEW.numero_orden,
                        'ENVIO',
                        NEW.estado,
                        strftime('%Y-%m-%dT%H:%M:%S',
                                 'now', 'localtime')
                    );

                END
                """;

        // INCORPORAR ORDENES EXISTENTES AL HISTORIAL

        String sqlHistorialOrdenesExistentes = """
                INSERT INTO historial_estados (
                    numero_orden,
                    origen,
                    estado,
                    fecha
                )
                SELECT o.numero,
                       'ORDEN',
                       o.estado,
                       strftime('%Y-%m-%dT%H:%M:%S',
                                'now', 'localtime')
                FROM ordenes o
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM historial_estados h
                    WHERE h.numero_orden = o.numero
                      AND h.origen = 'ORDEN'
                )
                """;

        // INCORPORAR ENVIOS EXISTENTES AL HISTORIAL

        String sqlHistorialEnviosExistentes = """
                INSERT INTO historial_estados (
                    numero_orden,
                    origen,
                    estado,
                    fecha
                )
                SELECT e.numero_orden,
                       'ENVIO',
                       e.estado,
                       strftime('%Y-%m-%dT%H:%M:%S',
                                'now', 'localtime')
                FROM envios e
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM historial_estados h
                    WHERE h.numero_orden = e.numero_orden
                      AND h.origen = 'ENVIO'
                )
                """;

        // EJECUCION DE SENTENCIAS SQL

        try (Connection conexion = ConexionBD.conectar();
             Statement stmt = conexion.createStatement()) {

            conexion.setAutoCommit(false);

            try {

                // CREACION DE TABLAS

                stmt.executeUpdate(sqlUsuarios);
                stmt.executeUpdate(sqlCategorias);
                stmt.executeUpdate(sqlProductos);
                stmt.executeUpdate(sqlMovimientosInventario);
                stmt.executeUpdate(sqlCarritos);
                stmt.executeUpdate(sqlItemsCarrito);
                stmt.executeUpdate(sqlOrdenes);
                stmt.executeUpdate(sqlItemsOrden);
                stmt.executeUpdate(sqlPagos);
                stmt.executeUpdate(sqlEnvios);
                stmt.executeUpdate(sqlHistorialEstados);

                // CREACION DE INDICES

                stmt.executeUpdate(sqlIndiceProductos);
                stmt.executeUpdate(sqlIndiceMovimientos);
                stmt.executeUpdate(sqlIndiceOrdenesCliente);
                stmt.executeUpdate(sqlIndiceOrdenesEstado);
                stmt.executeUpdate(sqlIndiceItemsOrdenProducto);
                stmt.executeUpdate(sqlIndicePagosEstado);
                stmt.executeUpdate(sqlIndicePagosTipo);
                stmt.executeUpdate(sqlIndiceEnviosEstado);
                stmt.executeUpdate(sqlIndiceHistorialOrden);

                // INVENTARIO

                stmt.executeUpdate(sqlTriggerStockInicial);
                stmt.executeUpdate(sqlStockProductosExistentes);

                // CARRITOS

                stmt.executeUpdate(sqlTriggerCarritoCliente);
                stmt.executeUpdate(sqlTriggerCambioRol);
                stmt.executeUpdate(sqlCarritosExistentes);

                // PAGOS

                stmt.executeUpdate(sqlTriggerCancelarPago);

                // ENVIOS

                stmt.executeUpdate(sqlTriggerCancelarEnvio);

                // HISTORIAL DE ESTADOS

                stmt.executeUpdate(sqlTriggerHistorialOrdenInicial);
                stmt.executeUpdate(sqlTriggerHistorialOrden);
                stmt.executeUpdate(sqlTriggerHistorialEnvioInicial);
                stmt.executeUpdate(sqlTriggerHistorialEnvio);

                stmt.executeUpdate(sqlHistorialOrdenesExistentes);
                stmt.executeUpdate(sqlHistorialEnviosExistentes);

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