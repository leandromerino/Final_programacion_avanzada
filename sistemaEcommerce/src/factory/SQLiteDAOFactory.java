package factory;

import dao.UsuarioDAO;
import dao.impl.UsuarioDAOImpl;

public class SQLiteDAOFactory extends DAOFactory {

    @Override
    public UsuarioDAO crearUsuarioDAO() {
        return new UsuarioDAOImpl();
    }
}