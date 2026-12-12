package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import clases.Usuario;
import conexion.ConexionBD;
import dao.UsuarioDAO;
import enums.EstadoUsuario;
import enums.Rol;

public class UsuarioDAOImpl implements UsuarioDAO {

    @Override
    public void guardar(Usuario usuario) {

        String sql = """
                INSERT INTO usuarios
                (nombre, apellido, email, contrasena, fecha_alta, estado, rol)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getApellido());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getContrasena());
            stmt.setString(5, usuario.getFechaAlta().toString());
            stmt.setString(6, usuario.getEstado().name());
            stmt.setString(7, usuario.getRol().name());

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    usuario.setId(rs.getInt("id"));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Error al guardar usuario", e);
        }
    }

    @Override
    public Usuario buscarPorId(int id) {

        String sql = "SELECT * FROM usuarios WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar usuario", e);
        }

        return null;
    }

    @Override
    public Usuario buscarPorEmail(String email) {

        String sql = "SELECT * FROM usuarios WHERE email = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar email", e);
        }

        return null;
    }

    @Override
    public List<Usuario> obtenerTodos() {

        List<Usuario> usuarios = new ArrayList<>();

        String sql = "SELECT * FROM usuarios ORDER BY id";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar usuarios", e);
        }

        return usuarios;
    }

    @Override
    public void actualizar(Usuario usuario) {

        String sql = """
                UPDATE usuarios
                SET nombre = ?,
                    apellido = ?,
                    email = ?,
                    contrasena = ?,
                    fecha_alta = ?,
                    estado = ?,
                    rol = ?
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getApellido());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getContrasena());
            stmt.setString(5, usuario.getFechaAlta().toString());
            stmt.setString(6, usuario.getEstado().name());
            stmt.setString(7, usuario.getRol().name());
            stmt.setInt(8, usuario.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Error al actualizar usuario", e);
        }
    }

    @Override
    public void eliminar(int id) {

        String sql = "DELETE FROM usuarios WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Error al eliminar usuario", e);
        }
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {

        return new Usuario(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getString("email"),
                rs.getString("contrasena"),
                LocalDate.parse(rs.getString("fecha_alta")),
                EstadoUsuario.valueOf(rs.getString("estado")),
                Rol.valueOf(rs.getString("rol"))
        );
    }
}