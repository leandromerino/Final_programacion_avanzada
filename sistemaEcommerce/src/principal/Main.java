package principal;

import java.sql.SQLException;
import java.util.Scanner;

import conexion.InicializadorBD;
import conexion.InicializadorPostCompra;

import dao.*;

import factory.DAOFactory;
import factory.SQLiteDAOFactory;

import servicios.*;

public class Main {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            // INICIALIZAR BASE DE DATOS

            InicializadorBD.inicializar();

            InicializadorPostCompra.inicializar();

            // FACTORY

            DAOFactory factory = new SQLiteDAOFactory();

            // DAO

            UsuarioDAO usuarioDAO =
                    factory.crearUsuarioDAO();

            CategoriaDAO categoriaDAO =
                    factory.crearCategoriaDAO();

            ProductoDAO productoDAO =
                    factory.crearProductoDAO();

            InventarioDAO inventarioDAO =
                    factory.crearInventarioDAO();

            CarritoDAO carritoDAO =
                    factory.crearCarritoDAO();

            OrdenDAO ordenDAO =
                    factory.crearOrdenDAO();

            PagoDAO pagoDAO =
                    factory.crearPagoDAO();

            EnvioDAO envioDAO =
                    factory.crearEnvioDAO();

            SeguimientoDAO seguimientoDAO =
                    factory.crearSeguimientoDAO();

            PostCompraDAO postCompraDAO =
                    factory.crearPostCompraDAO();

            ReporteDAO reporteDAO =
                    factory.crearReporteDAO();

            // SERVICIOS

            UsuarioServicio usuarioServicio =
                    new UsuarioServicio(usuarioDAO);

            CategoriaServicio categoriaServicio =
                    new CategoriaServicio(
                            categoriaDAO, usuarioDAO);

            ProductoServicio productoServicio =
                    new ProductoServicio(
                            productoDAO,
                            categoriaDAO,
                            usuarioDAO);

            InventarioServicio inventarioServicio =
                    new InventarioServicio(
                            inventarioDAO,
                            productoDAO,
                            usuarioDAO);

            CarritoServicio carritoServicio =
                    new CarritoServicio(
                            carritoDAO,
                            productoDAO,
                            usuarioDAO);

            OrdenServicio ordenServicio =
                    new OrdenServicio(
                            ordenDAO,
                            usuarioDAO,
                            carritoServicio);

            PagoServicio pagoServicio =
                    new PagoServicio(
                            pagoDAO,
                            usuarioDAO,
                            ordenServicio,
                            envioDAO);

            EnvioServicio envioServicio =
                    new EnvioServicio(
                            envioDAO,
                            ordenDAO,
                            usuarioDAO);

            SeguimientoServicio seguimientoServicio =
                    new SeguimientoServicio(
                            seguimientoDAO,
                            ordenDAO,
                            envioDAO,
                            pagoDAO,
                            usuarioDAO);

            PostCompraServicio postCompraServicio =
                    new PostCompraServicio(postCompraDAO);

            ReporteServicio reporteServicio =
                    new ReporteServicio(
                            reporteDAO, usuarioDAO);

            // MENUS

            MenuCategoria menuCategoria =
                    new MenuCategoria(
                            scanner, categoriaServicio);

            MenuProducto menuProducto =
                    new MenuProducto(
                            scanner,
                            productoServicio,
                            categoriaServicio);

            MenuInventario menuInventario =
                    new MenuInventario(
                            scanner, inventarioServicio);

            MenuCarrito menuCarrito =
                    new MenuCarrito(
                            scanner,
                            carritoServicio,
                            productoServicio);

            MenuOrden menuOrden =
                    new MenuOrden(
                            scanner,
                            ordenServicio,
                            carritoServicio);

            MenuPago menuPago =
                    new MenuPago(
                            scanner, pagoServicio);

            MenuEnvio menuEnvio =
                    new MenuEnvio(
                            scanner, envioServicio);

            MenuSeguimiento menuSeguimiento =
                    new MenuSeguimiento(
                            scanner, seguimientoServicio);

            MenuPostCompra menuPostCompra =
                    new MenuPostCompra(
                            scanner, postCompraServicio);

            MenuReporte menuReporte =
                    new MenuReporte(
                            scanner, reporteServicio);

            MenuUsuario menuUsuario =
                    new MenuUsuario(
                            scanner,
                            usuarioServicio,
                            menuCategoria,
                            menuProducto,
                            menuInventario,
                            menuCarrito,
                            menuOrden,
                            menuPago,
                            menuEnvio,
                            menuSeguimiento,
                            menuPostCompra,
                            menuReporte);

            // ADMINISTRADOR INICIAL

            if (usuarioDAO.obtenerTodos().isEmpty()) {

                menuUsuario.crearAdministradorInicial();
            }

            // INICIAR SISTEMA

            menuUsuario.iniciar();

        } catch (SQLException | IllegalStateException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}