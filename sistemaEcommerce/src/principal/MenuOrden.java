package principal;

import java.util.List;
import java.util.Scanner;

import clases.Carrito;
import clases.ItemCarrito;
import clases.ItemOrden;
import clases.OrdenCompra;
import clases.Usuario;

import enums.EstadoOrden;

import servicios.OrdenServicio;
import servicios.CarritoServicio;

import excepciones.CarritoVacioException;
import excepciones.DatosInvalidosException;
import excepciones.OrdenNoEncontradaException;
import excepciones.ProductoNoEncontradoException;
import excepciones.StockInsuficienteException;
import excepciones.PermisoDenegadoException;

public class MenuOrden {

    private final Scanner scanner;
    private final OrdenServicio ordenServicio;
    private final CarritoServicio carritoServicio;

    public MenuOrden(Scanner scanner,
                     OrdenServicio ordenServicio,
                     CarritoServicio carritoServicio) {

        this.scanner = scanner;
        this.ordenServicio = ordenServicio;
        this.carritoServicio = carritoServicio;
    }

    // MENU DEL CLIENTE

    public void iniciarCliente(Usuario cliente) {

        int opcion;

        do {

            System.out.println("\n=== ORDENES DE COMPRA ===");
            System.out.println("1. Confirmar compra");
            System.out.println("2. Listar mis ordenes");
            System.out.println("3. Consultar orden");
            System.out.println("4. Cancelar orden");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        confirmarCompra(cliente);
                        break;

                    case 2:
                        listarMisOrdenes(cliente);
                        break;

                    case 3:
                        consultarOrden(cliente);
                        break;

                    case 4:
                        cancelarOrden(cliente);
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcion invalida");
                }

            } catch (CarritoVacioException |
                     DatosInvalidosException |
                     OrdenNoEncontradaException |
                     ProductoNoEncontradoException |
                     StockInsuficienteException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // MENU DEL OPERADOR DE VENTAS

    public void iniciarOperador(Usuario operador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE ORDENES ===");
            System.out.println("1. Listar todas las ordenes");
            System.out.println("2. Consultar orden");
            System.out.println("3. Listar ordenes por estado");
            System.out.println("4. Cancelar orden");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        listarTodas(operador);
                        break;

                    case 2:
                        consultarOrden(operador);
                        break;

                    case 3:
                        listarPorEstado(operador);
                        break;

                    case 4:
                        cancelarOrden(operador);
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcion invalida");
                }

            } catch (DatosInvalidosException |
                     OrdenNoEncontradaException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // CONFIRMAR COMPRA

    private void confirmarCompra(Usuario cliente)
            throws CarritoVacioException,
                   DatosInvalidosException,
                   ProductoNoEncontradoException,
                   StockInsuficienteException,
                   PermisoDenegadoException {

        Carrito carrito =
                carritoServicio.validarCarritoParaCompra(cliente);

        System.out.println("\n=== RESUMEN DE COMPRA ===");

        for (ItemCarrito item : carrito.getItems()) {

            System.out.println(item);
        }

        System.out.println("--------------------------------");

        System.out.println("Cantidad total: " +
                carrito.calcularCantidadTotal());

        System.out.println("Total de productos: $" +
                carrito.calcularTotal());

        String confirmacion = leerTexto(
                "Desea confirmar la compra? (S/N): ");

        if (!confirmacion.trim().equalsIgnoreCase("S")) {

            System.out.println("Operacion cancelada");
            return;
        }

        OrdenCompra orden =
                ordenServicio.confirmarCompra(cliente);

        System.out.println("\nCompra registrada correctamente");

        mostrarDetalle(orden);

        System.out.println(
                "La orden se encuentra pendiente de pago");
    }

    // CANCELAR ORDEN

    private void cancelarOrden(Usuario usuario)
            throws OrdenNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String numero = leerTexto("Numero de orden: ");

        OrdenCompra orden =
                ordenServicio.buscarPorNumero(usuario, numero);

        mostrarDetalle(orden);

        if (orden.getEstado() != EstadoOrden.CREADA &&
                orden.getEstado() != EstadoOrden.PENDIENTE_PAGO) {

            throw new DatosInvalidosException(
                    "No se puede cancelar una orden en estado " +
                    orden.getEstado());
        }

        String confirmacion = leerTexto(
                "Confirma la cancelacion de la orden? (S/N): ");

        if (!confirmacion.trim().equalsIgnoreCase("S")) {

            System.out.println("Operacion cancelada");
            return;
        }

        ordenServicio.cancelarOrden(usuario, numero);

        System.out.println("Orden cancelada correctamente");

        System.out.println(
                "Las unidades fueron devueltas al inventario");

        System.out.println("Estado actual: " +
                EstadoOrden.CANCELADA);
    }

    // LISTAR MIS ORDENES

    private void listarMisOrdenes(Usuario cliente)
            throws PermisoDenegadoException {

        List<OrdenCompra> ordenes =
                ordenServicio.listarMisOrdenes(cliente);

        mostrarOrdenes(ordenes);
    }

    // LISTAR TODAS LAS ORDENES

    private void listarTodas(Usuario operador)
            throws PermisoDenegadoException {

        List<OrdenCompra> ordenes =
                ordenServicio.listarTodas(operador);

        mostrarOrdenes(ordenes);
    }

    // CONSULTAR ORDEN

    private void consultarOrden(Usuario usuario)
            throws OrdenNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        String numero = leerTexto("Numero de orden: ");

        OrdenCompra orden =
                ordenServicio.buscarPorNumero(usuario, numero);

        mostrarDetalle(orden);
    }

    // LISTAR ORDENES POR ESTADO

    private void listarPorEstado(Usuario operador)
            throws DatosInvalidosException,
                   PermisoDenegadoException {

        EstadoOrden estado = seleccionarEstado();

        List<OrdenCompra> ordenes =
                ordenServicio.listarPorEstado(operador, estado);

        mostrarOrdenes(ordenes);
    }

    // SELECCIONAR ESTADO

    private EstadoOrden seleccionarEstado()
            throws DatosInvalidosException {

        EstadoOrden[] estados = EstadoOrden.values();

        System.out.println("\n=== ESTADOS DE ORDEN ===");

        for (int i = 0; i < estados.length; i++) {

            System.out.println(
                    (i + 1) + ". " + estados[i]);
        }

        int opcion = leerEntero("Seleccione un estado: ");

        if (opcion < 1 || opcion > estados.length) {

            throw new DatosInvalidosException(
                    "Estado invalido");
        }

        return estados[opcion - 1];
    }

    // MOSTRAR LISTADO DE ORDENES

    private void mostrarOrdenes(List<OrdenCompra> ordenes) {

        System.out.println("\n=== LISTADO DE ORDENES ===");

        if (ordenes.isEmpty()) {

            System.out.println("No hay ordenes para mostrar");
            return;
        }

        for (OrdenCompra orden : ordenes) {

            System.out.println(orden);
        }
    }

    // MOSTRAR DETALLE DE ORDEN

    private void mostrarDetalle(OrdenCompra orden) {

        System.out.println("\n=== DETALLE DE ORDEN ===");

        System.out.println("Numero: " + orden.getNumero());

        System.out.println("Cliente ID: " +
                orden.getClienteId());

        System.out.println("Fecha: " + orden.getFecha());

        System.out.println("Estado: " + orden.getEstado());

        System.out.println("\n=== PRODUCTOS ===");

        for (ItemOrden item : orden.getItems()) {

            System.out.println(item);
        }

        System.out.println("--------------------------------");

        System.out.println("Cantidad total: " +
                orden.calcularCantidadTotal());

        System.out.println("Peso total: " +
                String.format("%.2f", orden.calcularPesoTotal()) +
                " kg");

        System.out.println("Requiere envio: " +
                (orden.requiereEnvio() ? "SI" : "NO"));

        System.out.println("Total de productos: $" +
                orden.calcularTotal());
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