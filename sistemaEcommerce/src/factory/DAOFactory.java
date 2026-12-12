package factory;

import dao.UsuarioDAO;

public abstract class DAOFactory {

    public abstract UsuarioDAO crearUsuarioDAO();
}