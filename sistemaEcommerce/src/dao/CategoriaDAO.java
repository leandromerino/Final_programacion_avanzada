package dao;

import java.util.List;
import clases.Categoria;

public interface CategoriaDAO {

    void guardar(Categoria categoria);

    Categoria buscarPorId(int id);

    Categoria buscarPorNombre(String nombre);

    List<Categoria> obtenerTodos();

    void actualizar(Categoria categoria);
}