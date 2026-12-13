package factory;

import dao.UsuarioDAO;
import dao.CategoriaDAO;
import dao.ProductoDAO;
import dao.InventarioDAO;
import dao.CarritoDAO;
import dao.OrdenDAO;
import dao.PagoDAO;

public abstract class DAOFactory {

    public abstract UsuarioDAO crearUsuarioDAO();

    public abstract CategoriaDAO crearCategoriaDAO();

    public abstract ProductoDAO crearProductoDAO();

    public abstract InventarioDAO crearInventarioDAO();

    public abstract CarritoDAO crearCarritoDAO();

    public abstract OrdenDAO crearOrdenDAO();

    public abstract PagoDAO crearPagoDAO();
}