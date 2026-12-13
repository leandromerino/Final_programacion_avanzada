package principal;

import java.sql.SQLException;
import java.util.Scanner;

import conexion.InicializadorBD;
import dao.UsuarioDAO;
import dao.CategoriaDAO;
import factory.DAOFactory;
import factory.SQLiteDAOFactory;
import servicios.UsuarioServicio;
import servicios.CategoriaServicio;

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

            // SERVICIOS

            UsuarioServicio usuarioServicio =
                    new UsuarioServicio(usuarioDAO);

            CategoriaServicio categoriaServicio =
                    new CategoriaServicio(categoriaDAO, usuarioDAO);

            // MENUS

            MenuCategoria menuCategoria =
                    new MenuCategoria(scanner, categoriaServicio);

            MenuUsuario menuUsuario =
                    new MenuUsuario(scanner, usuarioServicio,
                            menuCategoria);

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