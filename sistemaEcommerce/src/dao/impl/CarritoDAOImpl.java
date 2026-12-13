package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import clases.Carrito;
import clases.ItemCarrito;
import clases.Categoria;
import clases.Producto;
import clases.ProductoFisico;
import clases.ProductoDigital;
import clases.ProductoImportado;

import conexion.ConexionBD;
import dao.CarritoDAO;

import enums.EstadoCategoria;
import enums.EstadoProducto;
import enums.TipoProducto;

public class CarritoDAOImpl implements CarritoDAO {

    // OBTENER CARRITO POR CLIENTE

    @Override
    public Carrito obtenerPorCliente(int clienteId) {

        List<ItemCarrito> items = new ArrayList<>();

        String sql = """
                SELECT p.*,
                       ic.cantidad AS cantidad_carrito,
                       ic.precio_unitario_centavos,
                       c.nombre AS categoria_nombre,
                       c.descripcion AS categoria_descripcion,
                       c.estado AS categoria_estado
                FROM items_carrito ic
                INNER JOIN productos p
                    ON ic.codigo_producto = p.codigo
                INNER JOIN categorias c
                    ON p.categoria_id = c.id
                WHERE ic.cliente_id = ?
                ORDER BY p.codigo
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setInt(1, clienteId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    Producto producto = mapearProducto(rs);

                    int cantidad = rs.getInt("cantidad_carrito");

                    BigDecimal precioUnitario = BigDecimal.valueOf(
                            rs.getLong("precio_unitario_centavos"), 2);

                    ItemCarrito item = new ItemCarrito(
                            producto, cantidad, precioUnitario);

                    items.add(item);
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al obtener el carrito", e);
        }

        return new Carrito(clienteId, items);
    }

    // AGREGAR O ACTUALIZAR ITEM

    @Override
    public void guardarItem(int clienteId, ItemCarrito item) {

        String sql = """
                INSERT INTO items_carrito (
                    cliente_id,
                    codigo_producto,
                    cantidad,
                    precio_unitario_centavos
                )
                VALUES (?, ?, ?, ?)

                ON CONFLICT (cliente_id, codigo_producto)
                DO UPDATE SET
                    cantidad = excluded.cantidad,
                    precio_unitario_centavos =
                        excluded.precio_unitario_centavos
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            long precioCentavos = item.getPrecioUnitario()
                    .movePointRight(2)
                    .longValueExact();

            stmt.setInt(1, clienteId);
            stmt.setString(2, item.getProducto().getCodigo());
            stmt.setInt(3, item.getCantidad());
            stmt.setLong(4, precioCentavos);

            stmt.executeUpdate();

        } catch (SQLException | ArithmeticException e) {

            throw new IllegalStateException(
                    "Error al guardar producto en el carrito", e);
        }
    }

    // ELIMINAR ITEM

    @Override
    public boolean eliminarItem(int clienteId,
                                String codigoProducto) {

        String sql = """
                DELETE FROM items_carrito
                WHERE cliente_id = ?
                  AND codigo_producto = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setInt(1, clienteId);
            stmt.setString(2, codigoProducto);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al eliminar producto del carrito", e);
        }
    }

    // VACIAR CARRITO

    @Override
    public void vaciar(int clienteId) {

        String sql = """
                DELETE FROM items_carrito
                WHERE cliente_id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setInt(1, clienteId);

            stmt.executeUpdate();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al vaciar el carrito", e);
        }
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
}