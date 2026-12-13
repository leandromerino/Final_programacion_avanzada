package principal;

import java.util.Scanner;

import clases.Carrito;
import clases.ItemCarrito;
import clases.Usuario;

import servicios.CarritoServicio;

import excepciones.DatosInvalidosException;
import excepciones.ProductoNoEncontradoException;
import excepciones.StockInsuficienteException;
import excepciones.CarritoVacioException;
import excepciones.PermisoDenegadoException;

public class MenuCarrito {

    private final Scanner scanner;
    private final CarritoServicio carritoServicio;

    public MenuCarrito(Scanner scanner,
                       CarritoServicio carritoServicio) {

        this.scanner = scanner;
        this.carritoServicio = carritoServicio;
    }

    // MENU DEL CARRITO

    public void iniciar(Usuario cliente) {

        int opcion;

        do {

            System.out.println("\n=== CARRITO DE COMPRAS ===");
            System.out.println("1. Agregar producto");
            System.out.println("2. Modificar cantidad");
            System.out.println("3. Eliminar producto");
            System.out.println("4. Visualizar carrito");
            System.out.println("5. Vaciar carrito");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        agregarProducto(cliente);
                        break;

                    case 2:
                        modificarCantidad(cliente);
                        break;

                    case 3:
                        eliminarProducto(cliente);
                        break;

                    case 4:
                        visualizarCarrito(cliente);
                        break;

                    case 5:
                        vaciarCarrito(cliente);
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcion invalida");
                }

            } catch (DatosInvalidosException |
                     ProductoNoEncontradoException |
                     StockInsuficienteException |
                     CarritoVacioException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // AGREGAR PRODUCTO

    private void agregarProducto(Usuario cliente)
            throws DatosInvalidosException,
                   ProductoNoEncontradoException,
                   StockInsuficienteException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");
        int cantidad = leerEntero("Cantidad: ");

        carritoServicio.agregarProducto(
                cliente, codigo, cantidad);

        System.out.println(
                "Producto agregado correctamente");

        visualizarCarrito(cliente);
    }

    // MODIFICAR CANTIDAD

    private void modificarCantidad(Usuario cliente)
            throws DatosInvalidosException,
                   ProductoNoEncontradoException,
                   StockInsuficienteException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        int nuevaCantidad = leerEntero("Nueva cantidad: ");

        carritoServicio.modificarCantidad(
                cliente, codigo, nuevaCantidad);

        System.out.println(
                "Cantidad modificada correctamente");

        visualizarCarrito(cliente);
    }

    // ELIMINAR PRODUCTO

    private void eliminarProducto(Usuario cliente)
            throws DatosInvalidosException,
                   ProductoNoEncontradoException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        carritoServicio.eliminarProducto(cliente, codigo);

        System.out.println(
                "Producto eliminado del carrito");

        visualizarCarrito(cliente);
    }

    // VISUALIZAR CARRITO

    private void visualizarCarrito(Usuario cliente)
            throws PermisoDenegadoException {

        Carrito carrito =
                carritoServicio.obtenerCarrito(cliente);

        System.out.println("\n=== MI CARRITO ===");

        if (carrito.estaVacio()) {

            System.out.println("El carrito se encuentra vacio");
            return;
        }

        for (ItemCarrito item : carrito.getItems()) {

            System.out.println(item);

            if (!item.getProducto().validarDisponibilidad(
                    item.getCantidad())) {

                System.out.println(
                        "Advertencia: producto no disponible " +
                        "o stock insuficiente");
            }
        }

        System.out.println("--------------------------------");

        System.out.println("Cantidad total: " +
                carrito.calcularCantidadTotal());

        System.out.println("Subtotal: $" +
                carrito.calcularSubtotal());

        System.out.println("Total: $" +
                carrito.calcularTotal());
    }

    // VACIAR CARRITO

    private void vaciarCarrito(Usuario cliente)
            throws PermisoDenegadoException,
                   CarritoVacioException {

        String confirmacion = leerTexto(
                "Desea vaciar el carrito? (S/N): ");

        if (confirmacion.equalsIgnoreCase("S")) {

            carritoServicio.vaciarCarrito(cliente);

            System.out.println(
                    "Carrito vaciado correctamente");

        } else {

            System.out.println("Operacion cancelada");
        }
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

                return Integer.parseInt(
                        scanner.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println(
                        "Debe ingresar un numero valido");
            }
        }
    }
}