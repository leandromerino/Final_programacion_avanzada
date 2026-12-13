package factory;

import dao.UsuarioDAO;
import dao.CategoriaDAO;
import dao.impl.UsuarioDAOImpl;
import dao.impl.CategoriaDAOImpl;

public class SQLiteDAOFactory extends DAOFactory {

    @Override
    public UsuarioDAO crearUsuarioDAO() {
        return new UsuarioDAOImpl();
    }

    @Override
    public CategoriaDAO crearCategoriaDAO() {
        return new CategoriaDAOImpl();
    }
}