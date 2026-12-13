package principal;

import java.util.Scanner;

import clases.Categoria;
import clases.Usuario;
import servicios.CategoriaServicio;
import excepciones.CategoriaDuplicadaException;
import excepciones.CategoriaNoEncontradaException;
import excepciones.DatosInvalidosException;
import excepciones.PermisoDenegadoException;

public class MenuCategoria {

    private final Scanner scanner;
    private final CategoriaServicio categoriaServicio;

    public MenuCategoria(Scanner scanner,
                         CategoriaServicio categoriaServicio) {
        this.scanner = scanner;
        this.categoriaServicio = categoriaServicio;
    }

    // MENU DE CATEGORIAS

    public void iniciar(Usuario administrador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE CATEGORIAS ===");
            System.out.println("1. Registrar categoria");
            System.out.println("2. Modificar categoria");
            System.out.println("3. Buscar categoria");
            System.out.println("4. Listar categorias");
            System.out.println("5. Activar categoria");
            System.out.println("6. Desactivar categoria");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        registrarCategoria(administrador);
                        break;

                    case 2:
                        modificarCategoria(administrador);
                        break;

                    case 3:
                        buscarCategoria(administrador);
                        break;

                    case 4:
                        listarCategorias(administrador);
                        break;

                    case 5:
                        activarCategoria(administrador);
                        break;

                    case 6:
                        desactivarCategoria(administrador);
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcion invalida");
                }

            } catch (DatosInvalidosException |
                     CategoriaDuplicadaException |
                     CategoriaNoEncontradaException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // REGISTRAR CATEGORIA

    private void registrarCategoria(Usuario administrador)
            throws DatosInvalidosException,
                   CategoriaDuplicadaException,
                   PermisoDenegadoException {

        String nombre = leerTexto("Nombre: ");
        String descripcion = leerTexto("Descripcion: ");

        categoriaServicio.registrar(
                administrador, nombre, descripcion);

        System.out.println("Categoria registrada correctamente");
    }

    // MODIFICAR CATEGORIA

    private void modificarCategoria(Usuario administrador)
            throws CategoriaNoEncontradaException,
                   CategoriaDuplicadaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        int id = leerEntero("ID de la categoria: ");

        Categoria categoria =
                categoriaServicio.buscarPorId(administrador, id);

        System.out.println(categoria);

        String nombre = leerTexto("Nuevo nombre: ");
        String descripcion = leerTexto("Nueva descripcion: ");

        categoriaServicio.modificar(
                administrador, id, nombre, descripcion);

        System.out.println("Categoria modificada correctamente");
    }

    // BUSCAR CATEGORIA

    private void buscarCategoria(Usuario administrador)
            throws CategoriaNoEncontradaException,
                   PermisoDenegadoException {

        int id = leerEntero("ID de la categoria: ");

        Categoria categoria =
                categoriaServicio.buscarPorId(administrador, id);

        System.out.println(categoria);
    }

    // LISTAR CATEGORIAS

    private void listarCategorias(Usuario administrador)
            throws PermisoDenegadoException {

        System.out.println("\n=== LISTADO DE CATEGORIAS ===");

        var categorias = categoriaServicio.listar(administrador);

        if (categorias.isEmpty()) {
            System.out.println("No hay categorias registradas");
            return;
        }

        for (Categoria categoria : categorias) {
            System.out.println(categoria);
        }
    }

    // ACTIVAR CATEGORIA

    private void activarCategoria(Usuario administrador)
            throws CategoriaNoEncontradaException,
                   PermisoDenegadoException {

        int id = leerEntero("ID de la categoria: ");

        categoriaServicio.activar(administrador, id);

        System.out.println("Categoria activada correctamente");
    }

    // DESACTIVAR CATEGORIA

    private void desactivarCategoria(Usuario administrador)
            throws CategoriaNoEncontradaException,
                   PermisoDenegadoException {

        int id = leerEntero("ID de la categoria: ");

        categoriaServicio.desactivar(administrador, id);

        System.out.println("Categoria desactivada correctamente");
    }

    // LEER TEXTO

    private String leerTexto(String mensaje) {

        System.out.print(mensaje);

        return scanner.nextLine();
    }

    // LEER NUMEROS

    private int leerEntero(String mensaje) {

        while (true) {

            try {

                System.out.print(mensaje);

                return Integer.parseInt(scanner.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println("Debe ingresar un numero valido");
            }
        }
    }
}