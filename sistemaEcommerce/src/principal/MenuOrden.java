package principal;

import java.util.List;
import java.util.Scanner;

import clases.Carrito;
import clases.OrdenCompra;
import clases.Usuario;

import enums.EstadoOrden;
import excepciones.*;

import servicios.OrdenServicio;
import servicios.CarritoServicio;

public class MenuOrden {

    private final ValidacionMenu entrada;
    private final OrdenServicio ordenServicio;
    private final CarritoServicio carritoServicio;

    public MenuOrden(
            Scanner scanner,
            OrdenServicio ordenServicio,
            CarritoServicio carritoServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.ordenServicio = ordenServicio;
        this.carritoServicio = carritoServicio;
    }

    // MENU CLIENTE

    public void iniciarCliente(Usuario cliente) {

        int opcion;

        do {

            System.out.println("\n=== MIS ORDENES ===");
            System.out.println("1. Confirmar compra");
            System.out.println("2. Listar mis ordenes");
            System.out.println("3. Consultar orden");
            System.out.println("4. Cancelar orden");
            System.out.println("0. Volver");

            opcion = entrada.opcion(0, 1, 2, 3, 4);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> confirmarCompra(cliente));

                case 2 -> entrada.ejecutar(
                        () -> mostrarOrdenes(
                                ordenServicio.listarMisOrdenes(cliente)));

                case 3 -> entrada.ejecutar(
                        () -> consultarOrden(cliente));

                case 4 -> entrada.ejecutar(
                        () -> cancelarOrden(cliente));
            }

        } while (opcion != 0);
    }

    // MENU OPERADOR

    public void iniciarOperador(Usuario operador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE ORDENES ===");
            System.out.println("1. Listar todas las ordenes");
            System.out.println("2. Consultar orden");
            System.out.println("3. Listar ordenes por estado");
            System.out.println("4. Cancelar orden");
            System.out.println("0. Volver");

            opcion = entrada.opcion(0, 1, 2, 3, 4);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> mostrarOrdenes(
                                ordenServicio.listarTodas(operador)));

                case 2 -> entrada.ejecutar(
                        () -> consultarOrden(operador));

                case 3 -> entrada.ejecutar(
                        () -> listarPorEstado(operador));

                case 4 -> entrada.ejecutar(
                        () -> cancelarOrden(operador));
            }

        } while (opcion != 0);
    }

    // CONFIRMAR COMPRA

    private void confirmarCompra(Usuario cliente)
            throws Exception {

        Carrito carrito;

        try {

            carrito = carritoServicio.validarCarritoParaCompra(
                    cliente);

        } catch (CarritoVacioException |
                 StockInsuficienteException |
                 ProductoNoEncontradoException |
                 DatosInvalidosException e) {

            entrada.mostrarError(e);

            System.out.println(
                    "Ingrese al carrito y corrija los productos " +
                    "antes de confirmar la compra.");

            return;
        }

        System.out.println("\n=== RESUMEN DE COMPRA ===");

        entrada.mostrar(carrito.getItems());

        System.out.println("Total de productos: $" +
                carrito.calcularTotal());

        if (!entrada.confirmar(
                "Confirma la compra? (S/N): ")) {

            System.out.println("Compra cancelada.");
            return;
        }

        OrdenCompra orden =
                ordenServicio.confirmarCompra(cliente);

        System.out.println(
                "Orden generada correctamente.");

        mostrarDetalle(orden);

        if (orden.requiereEnvio()) {

            System.out.println(
                    "Debe registrar el envio antes de realizar el pago.");

        } else {

            System.out.println(
                    "La orden no requiere envio fisico.");
        }
    }

    // SELECCIONAR ORDEN EXISTENTE

    private OrdenCompra seleccionarOrden(Usuario usuario)
            throws Exception {

        return entrada.campo(() -> {

            String numero = entrada.textoObligatorio(
                    "Numero de orden: ", "numero de orden");

            return ordenServicio.buscarPorNumero(
                    usuario, numero);
        });
    }

    // CONSULTAR ORDEN

    private void consultarOrden(Usuario usuario)
            throws Exception {

        mostrarDetalle(seleccionarOrden(usuario));
    }

    // CANCELAR ORDEN

    private void cancelarOrden(Usuario usuario)
            throws Exception {

        OrdenCompra orden = entrada.campo(() -> {

            String numero = entrada.textoObligatorio(
                    "Numero de orden: ", "numero de orden");

            OrdenCompra encontrada =
                    ordenServicio.buscarPorNumero(usuario, numero);

            if (encontrada.getEstado() != EstadoOrden.CREADA &&
                    encontrada.getEstado() != EstadoOrden.PENDIENTE_PAGO) {

                throw new DatosInvalidosException(
                        "La orden no puede cancelarse porque se " +
                        "encuentra en estado " + encontrada.getEstado() +
                        ". Solo se permiten cancelar ordenes pendientes.");
            }

            return encontrada;
        });

        mostrarDetalle(orden);

        if (!entrada.confirmar(
                "Confirma cancelar la orden? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        ordenServicio.cancelarOrden(
                usuario, orden.getNumero());

        System.out.println("Orden cancelada correctamente.");
        System.out.println("El stock fue restituido.");
    }

    // LISTAR POR ESTADO

    private void listarPorEstado(Usuario operador)
            throws Exception {

        EstadoOrden estado = entrada.elegir(
                EstadoOrden.values());

        mostrarOrdenes(
                ordenServicio.listarPorEstado(operador, estado));
    }

    // MOSTRAR ORDENES

    private void mostrarOrdenes(List<OrdenCompra> ordenes) {

        if (ordenes.isEmpty()) {

            System.out.println("No hay ordenes para mostrar.");
            return;
        }

        entrada.mostrar(ordenes);
    }

    // MOSTRAR DETALLE

    private void mostrarDetalle(OrdenCompra orden) {

        System.out.println("\n=== DETALLE DE LA ORDEN ===");

        System.out.println("Numero: " +
                orden.getNumero());

        System.out.println("Cliente ID: " +
                orden.getClienteId());

        System.out.println("Fecha: " +
                orden.getFecha());

        System.out.println("Estado: " +
                orden.getEstado());

        System.out.println("\n=== PRODUCTOS ===");

        entrada.mostrar(orden.getItems());

        System.out.println("Cantidad total: " +
                orden.calcularCantidadTotal());

        System.out.println("Peso total: " +
                orden.calcularPesoTotal() + " kg");

        System.out.println("Requiere envio: " +
                (orden.requiereEnvio() ? "Si" : "No"));

        System.out.println("Total de productos: $" +
                orden.calcularTotal());
    }
}