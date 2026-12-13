package principal;

import java.util.List;
import java.util.Scanner;

import clases.MovimientoInventario;
import clases.Producto;
import clases.Usuario;

import servicios.InventarioServicio;

import excepciones.DatosInvalidosException;
import excepciones.ProductoNoEncontradoException;
import excepciones.StockInsuficienteException;
import excepciones.PermisoDenegadoException;

public class MenuInventario {

    private final Scanner scanner;
    private final InventarioServicio inventarioServicio;

    public MenuInventario(Scanner scanner,
                          InventarioServicio inventarioServicio) {

        this.scanner = scanner;
        this.inventarioServicio = inventarioServicio;
    }

    // MENU DE INVENTARIO

    public void iniciar(Usuario administrador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE INVENTARIO ===");
            System.out.println("1. Ingresar stock");
            System.out.println("2. Egresar stock");
            System.out.println("3. Ajustar stock");
            System.out.println("4. Consultar stock");
            System.out.println("5. Listar stock de productos");
            System.out.println("6. Historial por producto");
            System.out.println("7. Historial completo");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        ingresarStock(administrador);
                        break;

                    case 2:
                        egresarStock(administrador);
                        break;

                    case 3:
                        ajustarStock(administrador);
                        break;

                    case 4:
                        consultarStock(administrador);
                        break;

                    case 5:
                        listarStock(administrador);
                        break;

                    case 6:
                        historialPorProducto(administrador);
                        break;

                    case 7:
                        historialCompleto(administrador);
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcion invalida");
                }

            } catch (DatosInvalidosException |
                     ProductoNoEncontradoException |
                     StockInsuficienteException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // INGRESAR STOCK

    private void ingresarStock(Usuario administrador)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");
        int cantidad = leerEntero("Cantidad a ingresar: ");
        String motivo = leerTexto("Motivo: ");

        inventarioServicio.ingresarStock(
                administrador, codigo, cantidad, motivo);

        System.out.println("Ingreso registrado correctamente");

        mostrarStockActual(administrador, codigo);
    }

    // EGRESAR STOCK

    private void egresarStock(Usuario administrador)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   StockInsuficienteException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");
        int cantidad = leerEntero("Cantidad a egresar: ");
        String motivo = leerTexto("Motivo: ");

        inventarioServicio.egresarStock(
                administrador, codigo, cantidad, motivo);

        System.out.println("Egreso registrado correctamente");

        mostrarStockActual(administrador, codigo);
    }

    // AJUSTAR STOCK

    private void ajustarStock(Usuario administrador)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        mostrarStockActual(administrador, codigo);

        int stockNuevo = leerEntero("Nuevo stock: ");
        String motivo = leerTexto("Motivo del ajuste: ");

        inventarioServicio.ajustarStock(
                administrador, codigo, stockNuevo, motivo);

        System.out.println("Ajuste registrado correctamente");

        mostrarStockActual(administrador, codigo);
    }

    // CONSULTAR STOCK

    private void consultarStock(Usuario administrador)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        mostrarStockActual(administrador, codigo);
    }

    // MOSTRAR STOCK ACTUAL

    private void mostrarStockActual(Usuario administrador,
                                    String codigo)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        int stock = inventarioServicio.consultarStock(
                administrador, codigo);

        System.out.println("Stock actual: " + stock + " unidades");
    }

    // LISTAR STOCK DE PRODUCTOS

    private void listarStock(Usuario administrador)
            throws PermisoDenegadoException {

        System.out.println("\n=== STOCK DE PRODUCTOS ===");

        List<Producto> productos =
                inventarioServicio.listarStock(administrador);

        if (productos.isEmpty()) {

            System.out.println("No hay productos registrados");
            return;
        }

        for (Producto producto : productos) {

            System.out.println(
                    "Codigo: " + producto.getCodigo() +
                    " | Nombre: " + producto.getNombre() +
                    " | Stock: " + producto.getStock() +
                    " | Estado: " + producto.getEstado());
        }
    }

    // HISTORIAL POR PRODUCTO

    private void historialPorProducto(Usuario administrador)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String codigo = leerTexto("Codigo del producto: ");

        List<MovimientoInventario> movimientos =
                inventarioServicio.obtenerHistorial(
                        administrador, codigo);

        mostrarMovimientos(movimientos);
    }

    // HISTORIAL COMPLETO

    private void historialCompleto(Usuario administrador)
            throws PermisoDenegadoException {

        List<MovimientoInventario> movimientos =
                inventarioServicio.obtenerTodosMovimientos(
                        administrador);

        mostrarMovimientos(movimientos);
    }

    // MOSTRAR MOVIMIENTOS

    private void mostrarMovimientos(
            List<MovimientoInventario> movimientos) {

        System.out.println("\n=== HISTORIAL DE INVENTARIO ===");

        if (movimientos.isEmpty()) {

            System.out.println("No hay movimientos registrados");
            return;
        }

        for (MovimientoInventario movimiento : movimientos) {

            System.out.println(movimiento);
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

                return Integer.parseInt(scanner.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println("Debe ingresar un numero valido");
            }
        }
    }
}