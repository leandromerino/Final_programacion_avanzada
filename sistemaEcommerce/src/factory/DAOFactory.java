package factory;

import dao.*;

public abstract class DAOFactory {

    public abstract UsuarioDAO crearUsuarioDAO();

    public abstract CategoriaDAO crearCategoriaDAO();

    public abstract ProductoDAO crearProductoDAO();

    public abstract InventarioDAO crearInventarioDAO();

    public abstract CarritoDAO crearCarritoDAO();

    public abstract OrdenDAO crearOrdenDAO();

    public abstract PagoDAO crearPagoDAO();

    public abstract EnvioDAO crearEnvioDAO();

    public abstract SeguimientoDAO crearSeguimientoDAO();

    public abstract PostCompraDAO crearPostCompraDAO();

    public abstract ReporteDAO crearReporteDAO();
}