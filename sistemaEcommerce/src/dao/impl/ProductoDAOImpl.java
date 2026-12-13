package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import clases.Categoria;
import clases.Producto;
import clases.ProductoFisico;
import clases.ProductoDigital;
import clases.ProductoImportado;
import conexion.ConexionBD;
import dao.ProductoDAO;
import enums.EstadoCategoria;
import enums.EstadoProducto;
import enums.TipoProducto;

public class ProductoDAOImpl implements ProductoDAO {

    private static final String SQL_SELECT = """
            SELECT p.*,
                   c.nombre AS categoria_nombre,
                   c.descripcion AS categoria_descripcion,
                   c.estado AS categoria_estado
            FROM productos p
            INNER JOIN categorias c ON p.categoria_id = c.id
            """;

    // GUARDAR PRODUCTO

    @Override
    public void guardar(Producto producto) {

        String sql = """
                INSERT INTO productos
                (codigo, nombre, descripcion, precio,
                 categoria_id, stock, peso, estado,
                 descuento, tipo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setString(1, producto.getCodigo());
            stmt.setString(2, producto.getNombre());
            stmt.setString(3, producto.getDescripcion());
            stmt.setDouble(4, producto.getPrecio());
            stmt.setInt(5, producto.getCategoria().getId());
            stmt.setInt(6, producto.getStock());
            stmt.setDouble(7, producto.getPeso());
            stmt.setString(8, producto.getEstado().name());
            stmt.setDouble(9, producto.getDescuento());
            stmt.setString(10, producto.getTipo().name());

            stmt.executeUpdate();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al guardar producto", e);
        }
    }

    // BUSCAR PRODUCTO POR CODIGO

    @Override
    public Producto buscarPorCodigo(String codigo) {

        String sql = SQL_SELECT + " WHERE p.codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setString(1, codigo);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return mapearProducto(rs);
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al buscar producto", e);
        }

        return null;
    }

    // LISTAR PRODUCTOS

    @Override
    public List<Producto> obtenerTodos() {

        List<Producto> productos = new ArrayList<>();

        String sql = SQL_SELECT + " ORDER BY p.codigo";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                productos.add(mapearProducto(rs));
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al listar productos", e);
        }

        return productos;
    }

    // BUSCAR PRODUCTOS POR CATEGORIA

    @Override
    public List<Producto> buscarPorCategoria(int idCategoria) {

        List<Producto> productos = new ArrayList<>();

        String sql = SQL_SELECT +
                " WHERE p.categoria_id = ? ORDER BY p.codigo";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setInt(1, idCategoria);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    productos.add(mapearProducto(rs));
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al buscar productos por categoria", e);
        }

        return productos;
    }

    // ACTUALIZAR PRODUCTO

    @Override
    public void actualizar(Producto producto) {

        String sql = """
                UPDATE productos
                SET nombre = ?,
                    descripcion = ?,
                    precio = ?,
                    categoria_id = ?,
                    peso = ?,
                    estado = CASE
                        WHEN ? IN ('ACTIVO', 'SIN_STOCK')
                            THEN CASE
                                WHEN stock = 0 THEN 'SIN_STOCK'
                                ELSE 'ACTIVO'
                            END
                        ELSE ?
                    END,
                    descuento = ?
                WHERE codigo = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setString(1, producto.getNombre());
            stmt.setString(2, producto.getDescripcion());
            stmt.setDouble(3, producto.getPrecio());
            stmt.setInt(4, producto.getCategoria().getId());
            stmt.setDouble(5, producto.getPeso());
            stmt.setString(6, producto.getEstado().name());
            stmt.setString(7, producto.getEstado().name());
            stmt.setDouble(8, producto.getDescuento());
            stmt.setString(9, producto.getCodigo());

            stmt.executeUpdate();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al actualizar producto", e);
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