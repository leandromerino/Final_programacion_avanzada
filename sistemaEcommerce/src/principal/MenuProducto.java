package principal;

import java.util.List;
import java.util.Scanner;

import clases.Categoria;
import clases.Producto;
import clases.Usuario;

import enums.TipoProducto;
import enums.EstadoCategoria;

import servicios.ProductoServicio;
import servicios.CategoriaServicio;

import excepciones.ProductoDuplicadoException;
import excepciones.ProductoNoEncontradoException;
import excepciones.CategoriaNoEncontradaException;
import excepciones.DatosInvalidosException;
import excepciones.PermisoDenegadoException;

public class MenuProducto {

    private final Scanner scanner;
    private final ProductoServicio productoServicio;
    private final CategoriaServicio categoriaServicio;

    public MenuProducto(Scanner scanner,
                        ProductoServicio productoServicio,
                        CategoriaServicio categoriaServicio) {

        this.scanner = scanner;
        this.productoServicio = productoServicio;
        this.categoriaServicio = categoriaServicio;
    }

    // MENU ADMINISTRADOR

    public void iniciar(Usuario administrador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE PRODUCTOS ===");
            System.out.println("1. Registrar producto");
            System.out.println("2. Modificar producto");
            System.out.println("3. Buscar producto");
            System.out.println("4. Listar productos");
            System.out.println("5. Listar productos por categoria");
            System.out.println("6. Activar producto");
            System.out.println("7. Desactivar producto");
            System.out.println("8. Suspender producto");
            System.out.println("9. Aplicar descuento");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        registrarProducto(administrador);
                        break;

                    case 2:
                        modificarProducto(administrador);
                        break;

                    case 3:
                        buscarProducto(administrador);
                        break;

                    case 4:
                        listarProductos(administrador);
                        break;

                    case 5:
                        listarPorCategoria(administrador);
                        break;

                    case 6:
                        activarProducto(administrador);
                        break;

                    case 7:
                        desactivarProducto(administrador);
                        break;

                    case 8:
                        suspenderProducto(administrador);
                        break;

                    case 9:
                        aplicarDescuento(administrador);
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcion invalida");
                }

            } catch (DatosInvalidosException |
                     ProductoDuplicadoException |
                     ProductoNoEncontradoException |
                     CategoriaNoEncontradaException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // MENU CONSULTA DEL CLIENTE

    public void iniciarConsulta(Usuario cliente) {

        int opcion;

        do {

            System.out.println("\n=== CATALOGO DE PRODUCTOS ===");
            System.out.println("1. Listar productos disponibles");
            System.out.println("2. Buscar producto");
            System.out.println("3. Listar productos por categoria");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        listarProductos(cliente);
                        break;

                    case 2:
                        buscarProducto(cliente);
                        break;

                    case 3:
                        listarPorCategoria(cliente);
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcion invalida");
                }

            } catch (DatosInvalidosException |
                     ProductoNoEncontradoException |
                     CategoriaNoEncontradaException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // REGISTRAR PRODUCTO

    private void registrarProducto(Usuario administrador)
            throws DatosInvalidosException,
                   ProductoDuplicadoException,
                   CategoriaNoEncontradaException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo: ");
        String nombre = leerTexto("Nombre: ");
        String descripcion = leerTexto("Descripcion: ");

        double precio = leerDecimal("Precio: ");

        TipoProducto tipo = seleccionarTipo();

        int idCategoria = seleccionarCategoria(administrador);

        int stock = leerEntero("Stock inicial: ");

        double peso = 0;

        if (tipo != TipoProducto.DIGITAL) {
            peso = leerDecimal("Peso en kg: ");
        }

        Producto producto = productoServicio.registrar(
                administrador, codigo, nombre, descripcion,
                precio, idCategoria, stock, peso, tipo);

        System.out.println("Producto registrado correctamente");
        System.out.println(producto.mostrarInformacion());
    }

    // MODIFICAR PRODUCTO

    private void modificarProducto(Usuario administrador)
            throws ProductoNoEncontradoException,
                   CategoriaNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        Producto producto = productoServicio.buscarPorCodigo(
                administrador, codigo);

        System.out.println(producto.mostrarInformacion());

        String nombre = leerTexto("Nuevo nombre: ");
        String descripcion = leerTexto("Nueva descripcion: ");

        double precio = leerDecimal("Nuevo precio: ");

        int idCategoria = seleccionarCategoria(administrador);

        double peso = 0;

        if (producto.getTipo() != TipoProducto.DIGITAL) {
            peso = leerDecimal("Nuevo peso en kg: ");
        }

        productoServicio.modificar(
                administrador, codigo, nombre,
                descripcion, precio, idCategoria, peso);

        System.out.println("Producto modificado correctamente");
    }

    // BUSCAR PRODUCTO

    private void buscarProducto(Usuario usuario)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        Producto producto = productoServicio.buscarPorCodigo(
                usuario, codigo);

        System.out.println(producto.mostrarInformacion());
    }

    // LISTAR PRODUCTOS

    private void listarProductos(Usuario usuario)
            throws PermisoDenegadoException {

        System.out.println("\n=== LISTADO DE PRODUCTOS ===");

        List<Producto> productos = productoServicio.listar(usuario);

        mostrarProductos(productos);
    }

    // LISTAR PRODUCTOS POR CATEGORIA

    private void listarPorCategoria(Usuario usuario)
            throws CategoriaNoEncontradaException,
                   PermisoDenegadoException {

        System.out.println("\n=== CATEGORIAS DEL CATALOGO ===");

        List<Producto> productos = productoServicio.listar(usuario);

        if (productos.isEmpty()) {

            System.out.println("No hay productos disponibles");
            return;
        }

        java.util.HashSet<Integer> categoriasMostradas =
                new java.util.HashSet<>();

        for (Producto producto : productos) {

            Categoria categoria = producto.getCategoria();

            if (categoriasMostradas.add(categoria.getId())) {

                System.out.println(categoria.getId() + ". " +
                        categoria.getNombre());
            }
        }

        int idCategoria = leerEntero("ID de la categoria: ");

        mostrarProductos(
                productoServicio.listarPorCategoria(
                        usuario, idCategoria));
    }

    // MOSTRAR PRODUCTOS

    private void mostrarProductos(List<Producto> productos) {

        if (productos.isEmpty()) {

            System.out.println("No hay productos para mostrar");
            return;
        }

        for (Producto producto : productos) {

            System.out.println(producto.mostrarInformacion());
        }
    }

    // ACTIVAR PRODUCTO

    private void activarProducto(Usuario administrador)
            throws ProductoNoEncontradoException,
                   CategoriaNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        productoServicio.activar(administrador, codigo);

        System.out.println("Producto habilitado correctamente");
    }

    // DESACTIVAR PRODUCTO

    private void desactivarProducto(Usuario administrador)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        productoServicio.desactivar(administrador, codigo);

        System.out.println("Producto desactivado correctamente");
    }

    // SUSPENDER PRODUCTO

    private void suspenderProducto(Usuario administrador)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        productoServicio.suspender(administrador, codigo);

        System.out.println("Producto suspendido correctamente");
    }

    // APLICAR DESCUENTO

    private void aplicarDescuento(Usuario administrador)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        double porcentaje = leerDecimal(
                "Porcentaje de descuento: ");

        productoServicio.aplicarDescuento(
                administrador, codigo, porcentaje);

        System.out.println("Descuento aplicado correctamente");
    }

    // SELECCIONAR CATEGORIA

    private int seleccionarCategoria(Usuario administrador)
            throws PermisoDenegadoException,
                   DatosInvalidosException {

        List<Categoria> categorias =
                categoriaServicio.listar(administrador);

        boolean hayActivas = false;

        System.out.println("\n=== CATEGORIAS DISPONIBLES ===");

        for (Categoria categoria : categorias) {

            if (categoria.getEstado() == EstadoCategoria.ACTIVA) {

                System.out.println(categoria.getId() + ". " +
                        categoria.getNombre());

                hayActivas = true;
            }
        }

        if (!hayActivas) {

            throw new DatosInvalidosException(
                    "Primero debe registrar una categoria activa");
        }

        return leerEntero("Seleccione el ID de la categoria: ");
    }

    // SELECCIONAR TIPO DE PRODUCTO

    private TipoProducto seleccionarTipo()
            throws DatosInvalidosException {

        System.out.println("\n=== TIPO DE PRODUCTO ===");
        System.out.println("1. Fisico");
        System.out.println("2. Digital");
        System.out.println("3. Importado");

        int opcion = leerEntero("Seleccione un tipo: ");

        switch (opcion) {

            case 1:
                return TipoProducto.FISICO;

            case 2:
                return TipoProducto.DIGITAL;

            case 3:
                return TipoProducto.IMPORTADO;

            default:
                throw new DatosInvalidosException(
                        "Tipo de producto invalido");
        }
    }

    // LEER TEXTO

    private String leerTexto(String mensaje) {

        System.out.print(mensaje);

        return scanner.nextLine();
    }

    // LEER NUMEROS ENTEROS

    private int leerEntero(String mensaje) {

        while (true) {

            try {

                System.out.print(mensaje);

                return Integer.parseInt(scanner.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println("Debe ingresar un numero entero");
            }
        }
    }

    // LEER NUMEROS DECIMALES

    private double leerDecimal(String mensaje) {

        while (true) {

            try {

                System.out.print(mensaje);

                return Double.parseDouble(
                        scanner.nextLine().trim().replace(',', '.'));

            } catch (NumberFormatException e) {

                System.out.println("Debe ingresar un numero valido");
            }
        }
    }
}