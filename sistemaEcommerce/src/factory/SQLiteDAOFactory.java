package factory;

import dao.UsuarioDAO;
import dao.CategoriaDAO;
import dao.ProductoDAO;
import dao.InventarioDAO;
import dao.CarritoDAO;
import dao.OrdenDAO;
import dao.PagoDAO;

import dao.impl.UsuarioDAOImpl;
import dao.impl.CategoriaDAOImpl;
import dao.impl.ProductoDAOImpl;
import dao.impl.InventarioDAOImpl;
import dao.impl.CarritoDAOImpl;
import dao.impl.OrdenDAOImpl;
import dao.impl.PagoDAOImpl;

public class SQLiteDAOFactory extends DAOFactory {

    @Override
    public UsuarioDAO crearUsuarioDAO() {

        return new UsuarioDAOImpl();
    }

    @Override
    public CategoriaDAO crearCategoriaDAO() {

        return new CategoriaDAOImpl();
    }

    @Override
    public ProductoDAO crearProductoDAO() {

        return new ProductoDAOImpl();
    }

    @Override
    public InventarioDAO crearInventarioDAO() {

        return new InventarioDAOImpl();
    }

    @Override
    public CarritoDAO crearCarritoDAO() {

        return new CarritoDAOImpl();
    }

    @Override
    public OrdenDAO crearOrdenDAO() {

        return new OrdenDAOImpl();
    }

    @Override
    public PagoDAO crearPagoDAO() {

        return new PagoDAOImpl();
    }
}