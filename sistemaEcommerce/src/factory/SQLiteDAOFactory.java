package factory;

import dao.*;
import dao.impl.*;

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

    @Override
    public EnvioDAO crearEnvioDAO() {

        return new EnvioDAOImpl();
    }

    @Override
    public SeguimientoDAO crearSeguimientoDAO() {

        return new SeguimientoDAOImpl();
    }

    @Override
    public PostCompraDAO crearPostCompraDAO() {

        return new PostCompraDAOImpl();
    }

    @Override
    public ReporteDAO crearReporteDAO() {

        return new ReporteDAOImpl();
    }
}