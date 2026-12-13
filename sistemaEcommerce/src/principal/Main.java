package principal;

import java.sql.SQLException;
import java.util.Scanner;

import conexion.InicializadorBD;

import dao.UsuarioDAO;
import dao.CategoriaDAO;
import dao.ProductoDAO;
import dao.InventarioDAO;
import dao.CarritoDAO;
import dao.OrdenDAO;

import factory.DAOFactory;
import factory.SQLiteDAOFactory;

import servicios.UsuarioServicio;
import servicios.CategoriaServicio;
import servicios.ProductoServicio;
import servicios.InventarioServicio;
import servicios.CarritoServicio;
import servicios.OrdenServicio;

public class Main {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            // INICIALIZAR BASE DE DATOS

            InicializadorBD.inicializar();

            // FACTORY

            DAOFactory factory = new SQLiteDAOFactory();

            // DAO

            UsuarioDAO usuarioDAO = factory.crearUsuarioDAO();
            CategoriaDAO categoriaDAO = factory.crearCategoriaDAO();
            ProductoDAO productoDAO = factory.crearProductoDAO();
            InventarioDAO inventarioDAO = factory.crearInventarioDAO();
            CarritoDAO carritoDAO = factory.crearCarritoDAO();
            OrdenDAO ordenDAO = factory.crearOrdenDAO();

            // SERVICIOS

            UsuarioServicio usuarioServicio =
                    new UsuarioServicio(usuarioDAO);

            CategoriaServicio categoriaServicio =
                    new CategoriaServicio(
                            categoriaDAO, usuarioDAO);

            ProductoServicio productoServicio =
                    new ProductoServicio(
                            productoDAO, categoriaDAO, usuarioDAO);

            InventarioServicio inventarioServicio =
                    new InventarioServicio(
                            inventarioDAO, productoDAO, usuarioDAO);

            CarritoServicio carritoServicio =
                    new CarritoServicio(
                            carritoDAO, productoDAO, usuarioDAO);

            OrdenServicio ordenServicio =
                    new OrdenServicio(
                            ordenDAO, usuarioDAO, carritoServicio);

            // MENUS

            MenuCategoria menuCategoria =
                    new MenuCategoria(scanner, categoriaServicio);

            MenuProducto menuProducto =
                    new MenuProducto(scanner, productoServicio,
                            categoriaServicio);

            MenuInventario menuInventario =
                    new MenuInventario(scanner, inventarioServicio);

            MenuCarrito menuCarrito =
                    new MenuCarrito(scanner, carritoServicio);

            MenuOrden menuOrden =
                    new MenuOrden(scanner, ordenServicio,
                            carritoServicio);

            MenuUsuario menuUsuario =
                    new MenuUsuario(scanner, usuarioServicio,
                            menuCategoria, menuProducto,
                            menuInventario, menuCarrito,
                            menuOrden);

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