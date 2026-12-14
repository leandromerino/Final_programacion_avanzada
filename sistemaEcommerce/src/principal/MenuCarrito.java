package principal;

import java.util.Scanner;

import clases.Carrito;
import clases.ItemCarrito;
import clases.Usuario;

import excepciones.*;
import servicios.CarritoServicio;

public class MenuCarrito {

    private final ValidacionMenu entrada;
    private final CarritoServicio carritoServicio;

    public MenuCarrito(
            Scanner scanner,
            CarritoServicio carritoServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.carritoServicio = carritoServicio;
    }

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

            opcion = entrada.opcion(0, 1, 2, 3, 4, 5);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> agregarProducto(cliente));

                case 2 -> entrada.ejecutar(
                        () -> modificarCantidad(cliente));

                case 3 -> entrada.ejecutar(
                        () -> eliminarProducto(cliente));

                case 4 -> entrada.ejecutar(
                        () -> visualizarCarrito(cliente));

                case 5 -> entrada.ejecutar(
                        () -> vaciarCarrito(cliente));
            }

        } while (opcion != 0);
    }

    // AGREGAR PRODUCTO

    private void agregarProducto(Usuario cliente)
            throws Exception {

        String codigo = entrada.textoObligatorio(
                "Codigo del producto: ", "codigo");

        while (true) {

            int cantidad = entrada.enteroPositivo(
                    "Cantidad a agregar: ");

            try {

                carritoServicio.agregarProducto(
                        cliente, codigo, cantidad);

                System.out.println(
                        "Producto agregado correctamente.");

                return;

            } catch (StockInsuficienteException e) {

                entrada.mostrarError(e);

                if (!entrada.confirmar(
                        "Desea ingresar otra cantidad? (S/N): ")) {

                    return;
                }
            }
        }
    }

    // MODIFICAR CANTIDAD

    private void modificarCantidad(Usuario cliente)
            throws Exception {

        ItemCarrito item = seleccionarItem(cliente);

        String codigo = item.getProducto().getCodigo();

        System.out.println(
                "Cantidad actual: " + item.getCantidad());

        while (true) {

            int cantidad = entrada.enteroPositivo(
                    "Nueva cantidad: ");

            try {

                carritoServicio.modificarCantidad(
                        cliente, codigo, cantidad);

                System.out.println(
                        "Cantidad modificada correctamente.");

                return;

            } catch (StockInsuficienteException e) {

                entrada.mostrarError(e);

                if (!entrada.confirmar(
                        "Desea ingresar otra cantidad? (S/N): ")) {

                    return;
                }
            }
        }
    }

    // ELIMINAR PRODUCTO

    private void eliminarProducto(Usuario cliente)
            throws Exception {

        ItemCarrito item = seleccionarItem(cliente);

        if (!entrada.confirmar(
                "Confirma eliminar el producto? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        carritoServicio.eliminarProducto(
                cliente, item.getProducto().getCodigo());

        System.out.println(
                "Producto eliminado correctamente.");
    }

    // SELECCIONAR PRODUCTO DEL CARRITO

    private ItemCarrito seleccionarItem(Usuario cliente)
            throws Exception {

        Carrito carrito =
                carritoServicio.obtenerCarrito(cliente);

        if (carrito.estaVacio()) {

            throw new DatosInvalidosException(
                    "El carrito esta vacio. " +
                    "Primero debe agregar productos.");
        }

        entrada.mostrar(carrito.getItems());

        return entrada.campo(() -> {

            String codigo = entrada.textoObligatorio(
                    "Codigo del producto: ", "codigo");

            ItemCarrito item = carrito.buscarItem(codigo);

            if (item == null) {

                throw new ProductoNoEncontradoException(
                        "El producto no se encuentra en el carrito.");
            }

            return item;
        });
    }

    // VISUALIZAR CARRITO

    private void visualizarCarrito(Usuario cliente)
            throws Exception {

        Carrito carrito =
                carritoServicio.obtenerCarrito(cliente);

        if (carrito.estaVacio()) {

            System.out.println(
                    "El carrito esta vacio. Agregue productos.");

            return;
        }

        System.out.println("\n=== PRODUCTOS DEL CARRITO ===");

        entrada.mostrar(carrito.getItems());

        System.out.println("Cantidad total: " +
                carrito.calcularCantidadTotal());

        System.out.println("Subtotal: $" +
                carrito.calcularSubtotal());

        System.out.println("Total: $" +
                carrito.calcularTotal());
    }

    // VACIAR CARRITO

    private void vaciarCarrito(Usuario cliente)
            throws Exception {

        Carrito carrito =
                carritoServicio.obtenerCarrito(cliente);

        if (carrito.estaVacio()) {

            System.out.println("El carrito ya esta vacio.");
            return;
        }

        if (!entrada.confirmar(
                "Confirma vaciar todo el carrito? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        carritoServicio.vaciarCarrito(cliente);

        System.out.println("Carrito vaciado correctamente.");
    }
}