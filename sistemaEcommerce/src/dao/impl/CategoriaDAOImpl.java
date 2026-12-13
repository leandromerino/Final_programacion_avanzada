package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import clases.Categoria;
import conexion.ConexionBD;
import dao.CategoriaDAO;
import enums.EstadoCategoria;

public class CategoriaDAOImpl implements CategoriaDAO {

    @Override
    public void guardar(Categoria categoria) {

        String sql = """
                INSERT INTO categorias (nombre, descripcion, estado)
                VALUES (?, ?, ?)
                RETURNING id
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setString(1, categoria.getNombre());
            stmt.setString(2, categoria.getDescripcion());
            stmt.setString(3, categoria.getEstado().name());

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    categoria.setId(rs.getInt("id"));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Error al guardar categoria", e);
        }
    }

    @Override
    public Categoria buscarPorId(int id) {

        String sql = "SELECT * FROM categorias WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return mapearCategoria(rs);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar categoria", e);
        }

        return null;
    }

    @Override
    public Categoria buscarPorNombre(String nombre) {

        String sql = "SELECT * FROM categorias WHERE nombre = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setString(1, nombre);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return mapearCategoria(rs);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar categoria", e);
        }

        return null;
    }

    @Override
    public List<Categoria> obtenerTodos() {

        List<Categoria> categorias = new ArrayList<>();

        String sql = "SELECT * FROM categorias ORDER BY id";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categorias.add(mapearCategoria(rs));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar categorias", e);
        }

        return categorias;
    }

    @Override
    public void actualizar(Categoria categoria) {

        String sql = """
                UPDATE categorias
                SET nombre = ?,
                    descripcion = ?,
                    estado = ?
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setString(1, categoria.getNombre());
            stmt.setString(2, categoria.getDescripcion());
            stmt.setString(3, categoria.getEstado().name());
            stmt.setInt(4, categoria.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Error al actualizar categoria", e);
        }
    }

    private Categoria mapearCategoria(ResultSet rs) throws SQLException {

        return new Categoria(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                EstadoCategoria.valueOf(rs.getString("estado"))
        );
    }
}