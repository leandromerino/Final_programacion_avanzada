package principal;

import java.sql.SQLException;
import java.util.Scanner;

import conexion.InicializadorBD;
import dao.UsuarioDAO;
import factory.DAOFactory;
import factory.SQLiteDAOFactory;
import servicios.UsuarioServicio;

public class Main {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            InicializadorBD.inicializar();

            DAOFactory factory = new SQLiteDAOFactory();

            UsuarioDAO usuarioDAO = factory.crearUsuarioDAO();

            UsuarioServicio usuarioServicio =
                    new UsuarioServicio(usuarioDAO);

            MenuUsuario menu = new MenuUsuario(
                    scanner, usuarioServicio);

            if (usuarioDAO.obtenerTodos().isEmpty()) {

                menu.crearAdministradorInicial();
            }

            menu.iniciar();

        } catch (SQLException | IllegalStateException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}