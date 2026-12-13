package factory;

import dao.UsuarioDAO;
import dao.CategoriaDAO;

public abstract class DAOFactory {

    public abstract UsuarioDAO crearUsuarioDAO();

    public abstract CategoriaDAO crearCategoriaDAO();
}