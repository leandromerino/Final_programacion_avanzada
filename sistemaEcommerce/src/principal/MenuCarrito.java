package principal;

import java.util.List;
import java.util.Scanner;

import clases.Carrito;
import clases.ItemCarrito;
import clases.Producto;
import clases.Usuario;

import excepciones.*;
import servicios.CarritoServicio;
import servicios.ProductoServicio;

public class MenuCarrito {

    private final ValidacionMenu entrada;
    private final CarritoServicio carritoServicio;
    private final ProductoServicio productoServicio;

    public MenuCarrito(
            Scanner scanner,
            CarritoServicio carritoServicio,
            ProductoServicio productoServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.carritoServicio = carritoServicio;
        this.productoServicio = productoServicio;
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

        Producto producto = seleccionarProducto(cliente);

        if (producto == null) {
            return;
        }

        String codigo = producto.getCodigo();

        Carrito carrito =
                carritoServicio.obtenerCarrito(cliente);

        ItemCarrito item = carrito.buscarItem(codigo);

        int cantidadActual = item == null
                ? 0
                : item.getCantidad();

        int disponible = producto.getStock() - cantidadActual;

        System.out.println("\nProducto seleccionado: " +
                producto.getNombre());

        System.out.printf("Precio unitario: $%.2f%n",
                producto.calcularPrecioFinal());

        System.out.println("Stock disponible: " +
                producto.getStock());

        System.out.println("Unidades en el carrito: " +
                cantidadActual);

        if (disponible <= 0) {

            System.out.println(
                    "Error: Ya tiene todas las unidades disponibles " +
                    "de este producto en el carrito.");

            return;
        }

        System.out.println("Puede agregar hasta: " +
                disponible + " unidades.");

        int cantidad = entrada.enteroEnRango(
                "Cantidad a agregar (0 para cancelar): ",
                0,
                disponible);

        if (cantidad == 0) {

            System.out.println("Operacion cancelada.");
            return;
        }

        carritoServicio.agregarProducto(
                cliente, codigo, cantidad);

        System.out.println(
                "Producto agregado correctamente.");
    }

    // MOSTRAR PRODUCTOS DISPONIBLES

    private List<Producto> mostrarProductos(Usuario cliente)
            throws Exception {

        List<Producto> productos =
                productoServicio.listar(cliente)
                        .stream()
                        .filter(p -> p.validarDisponibilidad(1))
                        .toList();

        if (productos.isEmpty()) {

            System.out.println(
                    "No hay productos disponibles para comprar.");

            return productos;
        }

        System.out.println("\n=== PRODUCTOS DISPONIBLES ===");

        System.out.printf(
                "%-15s %-25s %15s %10s%n",
                "Codigo",
                "Producto",
                "Precio",
                "Stock");

        System.out.println("-".repeat(68));

        for (Producto producto : productos) {

            System.out.printf(
                    "%-15s %-25s $%14.2f %10d%n",
                    producto.getCodigo(),
                    producto.getNombre(),
                    producto.calcularPrecioFinal(),
                    producto.getStock());
        }

        return productos;
    }

    // SELECCIONAR PRODUCTO

    private Producto seleccionarProducto(Usuario cliente)
            throws Exception {

        List<Producto> productos =
                mostrarProductos(cliente);

        if (productos.isEmpty()) {
            return null;
        }

        while (true) {

            String codigo = entrada.textoObligatorio(
                    "\nCodigo del producto (0 para cancelar): ",
                    "codigo");

            Producto producto = productos.stream()
                    .filter(p -> p.getCodigo()
                            .equalsIgnoreCase(codigo))
                    .findFirst()
                    .orElse(null);

            if (producto != null) {

                return producto;
            }

            if (codigo.equals("0")) {

                System.out.println("Operacion cancelada.");
                return null;
            }

            System.out.println(
                    "Error: El codigo ingresado no corresponde " +
                    "a un producto disponible.");

            System.out.println(
                    "Ingrese nuevamente el codigo.");
        }
    }

    // MODIFICAR CANTIDAD

    private void modificarCantidad(Usuario cliente)
            throws Exception {

        ItemCarrito item = seleccionarItem(cliente);

        if (item == null) {
            return;
        }

        String codigo = item.getProducto().getCodigo();

        Producto producto =
                productoServicio.buscarPorCodigo(cliente, codigo);

        System.out.println("Producto: " +
                producto.getNombre());

        System.out.println("Cantidad actual: " +
                item.getCantidad());

        System.out.println("Stock disponible: " +
                producto.getStock());

        int cantidad = entrada.enteroEnRango(
                "Nueva cantidad (0 para cancelar): ",
                0,
                producto.getStock());

        if (cantidad == 0) {

            System.out.println("Operacion cancelada.");
            return;
        }

        if (cantidad == item.getCantidad()) {

            System.out.println(
                    "La cantidad ingresada es igual a la actual.");

            return;
        }

        carritoServicio.modificarCantidad(
                cliente, codigo, cantidad);

        System.out.println(
                "Cantidad modificada correctamente.");
    }

    // ELIMINAR PRODUCTO

    private void eliminarProducto(Usuario cliente)
            throws Exception {

        ItemCarrito item = seleccionarItem(cliente);

        if (item == null) {
            return;
        }

        System.out.println("Producto seleccionado: " +
                item.getProducto().getNombre());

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

            System.out.println(
                    "El carrito esta vacio. Primero debe agregar productos.");

            return null;
        }

        System.out.println("\n=== PRODUCTOS DEL CARRITO ===");

        entrada.mostrar(carrito.getItems());

        while (true) {

            String codigo = entrada.textoObligatorio(
                    "Codigo del producto (0 para cancelar): ",
                    "codigo");

            ItemCarrito item = carrito.buscarItem(codigo);

            if (item != null) {

                return item;
            }

            if (codigo.equals("0")) {

                System.out.println("Operacion cancelada.");
                return null;
            }

            System.out.println(
                    "Error: El producto no se encuentra en el carrito.");

            System.out.println(
                    "Ingrese nuevamente el codigo.");
        }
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