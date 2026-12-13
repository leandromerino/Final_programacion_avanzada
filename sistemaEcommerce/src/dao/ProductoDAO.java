package dao;

import java.util.List;
import clases.Producto;

public interface ProductoDAO {

    void guardar(Producto producto);

    Producto buscarPorCodigo(String codigo);

    List<Producto> obtenerTodos();

    List<Producto> buscarPorCategoria(int idCategoria);

    void actualizar(Producto producto);
}