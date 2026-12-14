package principal;

import java.util.Scanner;

import clases.Categoria;
import clases.Usuario;

import enums.EstadoCategoria;
import excepciones.*;
import servicios.CategoriaServicio;

public class MenuCategoria {

    private final ValidacionMenu entrada;
    private final CategoriaServicio categoriaServicio;

    public MenuCategoria(
            Scanner scanner,
            CategoriaServicio categoriaServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.categoriaServicio = categoriaServicio;
    }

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

            opcion = entrada.opcion(0, 1, 2, 3, 4, 5, 6);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> registrarCategoria(administrador));

                case 2 -> entrada.ejecutar(
                        () -> modificarCategoria(administrador));

                case 3 -> entrada.ejecutar(
                        () -> System.out.println(
                                seleccionarCategoria(administrador)));

                case 4 -> entrada.ejecutar(
                        () -> entrada.mostrar(
                                categoriaServicio.listar(administrador)));

                case 5 -> entrada.ejecutar(
                        () -> cambiarEstado(administrador, true));

                case 6 -> entrada.ejecutar(
                        () -> cambiarEstado(administrador, false));
            }

        } while (opcion != 0);
    }

    // REGISTRAR CATEGORIA

    private void registrarCategoria(Usuario administrador)
            throws Exception {

        String nombre = solicitarNombreDisponible(
                administrador, 0);

        String descripcion = entrada.textoObligatorio(
                "Descripcion: ", "descripcion");

        categoriaServicio.registrar(
                administrador, nombre, descripcion);

        System.out.println(
                "Categoria registrada correctamente.");
    }

    // MODIFICAR CATEGORIA

    private void modificarCategoria(Usuario administrador)
            throws Exception {

        Categoria categoria = seleccionarCategoria(
                administrador);

        System.out.println(categoria);

        String nombre = solicitarNombreDisponible(
                administrador, categoria.getId());

        String descripcion = entrada.textoObligatorio(
                "Nueva descripcion: ", "descripcion");

        categoriaServicio.modificar(
                administrador,
                categoria.getId(),
                nombre,
                descripcion);

        System.out.println(
                "Categoria modificada correctamente.");
    }

    // VALIDAR NOMBRE DUPLICADO

    private String solicitarNombreDisponible(
            Usuario administrador, int idActual)
            throws Exception {

        return entrada.campo(() -> {

            String nombre = entrada.textoObligatorio(
                    "Nombre de la categoria: ", "nombre");

            boolean existe = categoriaServicio
                    .listar(administrador)
                    .stream()
                    .anyMatch(c ->
                            c.getId() != idActual &&
                            c.getNombre().equalsIgnoreCase(nombre));

            if (existe) {

                throw new CategoriaDuplicadaException(
                        "Ya existe una categoria con ese nombre.");
            }

            return nombre;
        });
    }

    // SELECCIONAR CATEGORIA

    private Categoria seleccionarCategoria(
            Usuario administrador)
            throws Exception {

        entrada.mostrar(
                categoriaServicio.listar(administrador));

        return entrada.campo(() -> {

            int id = entrada.enteroPositivo(
                    "ID de la categoria: ");

            Categoria categoria =
                    categoriaServicio.buscarPorId(administrador, id);

            if (categoria == null) {

                throw new CategoriaNoEncontradaException(
                        "No existe una categoria con ID " + id + ".");
            }

            return categoria;
        });
    }

    // CAMBIAR ESTADO

    private void cambiarEstado(
            Usuario administrador, boolean activar)
            throws Exception {

        Categoria categoria = seleccionarCategoria(
                administrador);

        EstadoCategoria nuevoEstado = activar
                ? EstadoCategoria.ACTIVA
                : EstadoCategoria.INACTIVA;

        if (categoria.getEstado() == nuevoEstado) {

            throw new DatosInvalidosException(
                    "La categoria ya se encuentra " + nuevoEstado + ".");
        }

        if (!entrada.confirmar(
                "Confirma el cambio de estado? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        if (activar) {

            categoriaServicio.activar(
                    administrador, categoria.getId());

        } else {

            categoriaServicio.desactivar(
                    administrador, categoria.getId());
        }

        System.out.println(
                "Estado de la categoria actualizado correctamente.");
    }
}