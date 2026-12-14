package principal;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import clases.OrdenCompra;
import clases.Pago;
import clases.Usuario;

import excepciones.*;
import servicios.PagoServicio;

public class MenuPago {

    private final ValidacionMenu entrada;
    private final PagoServicio pagoServicio;

    public MenuPago(Scanner scanner,
                    PagoServicio pagoServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.pagoServicio = pagoServicio;
    }

    // MENU CLIENTE

    public void iniciarCliente(Usuario cliente) {

        int opcion;

        do {

            System.out.println("\n=== MIS PAGOS ===");
            System.out.println("1. Listar ordenes pendientes de pago");
            System.out.println("2. Realizar pago");
            System.out.println("3. Consultar pago");
            System.out.println("0. Volver");

            opcion = entrada.opcion(0, 1, 2, 3);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> mostrarOrdenesPendientes(cliente));

                case 2 -> entrada.ejecutar(
                        () -> realizarPago(cliente));

                case 3 -> entrada.ejecutar(
                        () -> consultarPago(cliente));
            }

        } while (opcion != 0);
    }

    // MENU OPERADOR DE VENTAS

    public void iniciarOperador(Usuario operador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE PAGOS ===");
            System.out.println("1. Listar ordenes pendientes de pago");
            System.out.println("2. Procesar pago");
            System.out.println("3. Consultar pago");
            System.out.println("4. Listar todos los pagos");
            System.out.println("0. Volver");

            opcion = entrada.opcion(0, 1, 2, 3, 4);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> mostrarOrdenesPendientes(operador));

                case 2 -> entrada.ejecutar(
                        () -> realizarPago(operador));

                case 3 -> entrada.ejecutar(
                        () -> consultarPago(operador));

                case 4 -> entrada.ejecutar(
                        () -> entrada.mostrar(
                                pagoServicio.listarPagos(operador)));
            }

        } while (opcion != 0);
    }

    // MOSTRAR ORDENES PENDIENTES

    private List<OrdenCompra> mostrarOrdenesPendientes(
            Usuario usuario)
            throws Exception {

        List<OrdenCompra> ordenes =
                pagoServicio.listarOrdenesPendientes(usuario);

        System.out.println(
                "\n=== ORDENES PENDIENTES DE PAGO ===");

        if (ordenes.isEmpty()) {

            System.out.println(
                    "No hay ordenes pendientes de pago.");

            return ordenes;
        }

        for (int i = 0; i < ordenes.size(); i++) {

            OrdenCompra orden = ordenes.get(i);

            System.out.println("\n" + (i + 1) +
                    ". Orden: " + orden.getNumero());

            System.out.println("Cliente ID: " +
                    orden.getClienteId());

            System.out.println("Fecha: " +
                    orden.getFecha());

            System.out.println("Estado: " +
                    orden.getEstado());

            System.out.println("Total de productos: $" +
                    orden.calcularTotal());

            try {

                BigDecimal total =
                        pagoServicio.consultarTotalPendiente(
                                usuario, orden.getNumero());

                System.out.println("Total a pagar: $" + total);

            } catch (DatosInvalidosException e) {

                System.out.println(
                        "Pago no disponible: " + e.getMessage());
            }

            System.out.println("------------------------------");
        }

        return ordenes;
    }

    // SELECCIONAR ORDEN PENDIENTE

    private OrdenCompra seleccionarOrdenPendiente(
            Usuario usuario)
            throws Exception {

        List<OrdenCompra> ordenes =
                mostrarOrdenesPendientes(usuario);

        if (ordenes.isEmpty()) {

            return null;
        }

        while (true) {

            int opcion = entrada.enteroEnRango(
                    "\nSeleccione una orden (0 para volver): ",
                    0,
                    ordenes.size());

            if (opcion == 0) {

                System.out.println("Operacion cancelada.");
                return null;
            }

            OrdenCompra orden = ordenes.get(opcion - 1);

            try {

                pagoServicio.consultarTotalPendiente(
                        usuario, orden.getNumero());

                return orden;

            } catch (DatosInvalidosException e) {

                entrada.mostrarError(e);

                System.out.println(
                        "Seleccione otra orden o ingrese 0 para volver.");
            }
        }
    }

    // REALIZAR PAGO

    private void realizarPago(Usuario usuario)
            throws Exception {

        OrdenCompra orden =
                seleccionarOrdenPendiente(usuario);

        if (orden == null) {

            return;
        }

        String numeroOrden = orden.getNumero();

        while (true) {

            BigDecimal total =
                    pagoServicio.consultarTotalPendiente(
                            usuario, numeroOrden);

            BigDecimal costoEnvio = total.subtract(
                    orden.calcularTotal());

            System.out.println("\n=== RESUMEN DE LA COMPRA ===");

            System.out.println("Orden: " + numeroOrden);

            entrada.mostrar(orden.getItems());

            System.out.println("Total de productos: $" +
                    orden.calcularTotal());

            System.out.println("Costo de envio: $" +
                    costoEnvio);

            System.out.println("Total a pagar: $" + total);

            System.out.println(
                    "\nLos medios de pago son simulados.");

            System.out.println(
                    "No ingrese datos bancarios reales.");

            int medioPago = seleccionarMedioPago(orden);

            if (medioPago == 0) {

                System.out.println("Operacion cancelada.");
                return;
            }

            try {

                Pago pago = procesarMedioPago(
                        usuario,
                        numeroOrden,
                        medioPago);

                if (pago == null) {

                    System.out.println("Operacion cancelada.");
                    return;
                }

                mostrarResultado(pago);

                return;

            } catch (PagoRechazadoException e) {

                entrada.mostrarError(e);

                mostrarMotivoPosible(medioPago);

                if (!entrada.confirmar(
                        "Desea volver a intentar el pago? (S/N): ")) {

                    return;
                }

                // VUELVE A MOSTRAR LOS MEDIOS DE PAGO
                // PERMITIENDO ELEGIR OTRO
            }
        }
    }

    // SELECCIONAR MEDIO DE PAGO

    private int seleccionarMedioPago(OrdenCompra orden) {

        System.out.println("\n=== MEDIOS DE PAGO ===");
        System.out.println("1. Tarjeta de credito");
        System.out.println("2. Tarjeta de debito");
        System.out.println("3. Transferencia bancaria");
        System.out.println("4. Billetera virtual");

        if (orden.requiereEnvio()) {

            System.out.println("5. Pago contra entrega");
        }

        System.out.println("0. Cancelar");

        if (orden.requiereEnvio()) {

            return entrada.opcion(0, 1, 2, 3, 4, 5);
        }

        return entrada.opcion(0, 1, 2, 3, 4);
    }

    // PROCESAR MEDIO DE PAGO

    private Pago procesarMedioPago(
            Usuario usuario,
            String numeroOrden,
            int medioPago)
            throws Exception {

        switch (medioPago) {

            // TARJETA DE CREDITO

            case 1: {

                double limite =
                        entrada.decimalNoNegativo(
                                "Limite disponible simulado: $");

                int cuotas = solicitarCuotas();

                if (!confirmarPago()) {

                    return null;
                }

                return pagoServicio.pagarConTarjetaCredito(
                        usuario,
                        numeroOrden,
                        limite,
                        cuotas);
            }

            // TARJETA DE DEBITO

            case 2: {

                double saldo =
                        entrada.decimalNoNegativo(
                                "Saldo disponible simulado: $");

                if (!confirmarPago()) {

                    return null;
                }

                return pagoServicio.pagarConTarjetaDebito(
                        usuario,
                        numeroOrden,
                        saldo);
            }

            // TRANSFERENCIA BANCARIA

            case 3: {

                double importe =
                        entrada.decimalPositivo(
                                "Importe transferido simulado: $");

                boolean acreditada =
                        entrada.confirmar(
                                "Simular transferencia acreditada? (S/N): ");

                if (!confirmarPago()) {

                    return null;
                }

                return pagoServicio.pagarConTransferencia(
                        usuario,
                        numeroOrden,
                        importe,
                        acreditada);
            }

            // BILLETERA VIRTUAL

            case 4: {

                double saldo =
                        entrada.decimalNoNegativo(
                                "Saldo disponible simulado: $");

                boolean habilitada =
                        entrada.confirmar(
                                "Simular billetera habilitada? (S/N): ");

                if (!confirmarPago()) {

                    return null;
                }

                return pagoServicio.pagarConBilleteraVirtual(
                        usuario,
                        numeroOrden,
                        saldo,
                        habilitada);
            }

            // PAGO CONTRA ENTREGA

            case 5: {

                System.out.println(
                        "El importe se abonara al recibir el pedido.");

                if (!entrada.confirmar(
                        "Confirma el pago contra entrega? (S/N): ")) {

                    return null;
                }

                return pagoServicio.registrarContraEntrega(
                        usuario, numeroOrden);
            }

            default:

                throw new DatosInvalidosException(
                        "El medio de pago seleccionado no es valido.");
        }
    }

    // CONFIRMAR PAGO

    private boolean confirmarPago() {

        return entrada.confirmar(
                "Confirma realizar el pago? (S/N): ");
    }

    // VALIDAR CUOTAS

    private int solicitarCuotas() {

        while (true) {

            int cuotas = entrada.enteroPositivo(
                    "Cantidad de cuotas (1, 3, 6 o 12): ");

            if (cuotas == 1 ||
                    cuotas == 3 ||
                    cuotas == 6 ||
                    cuotas == 12) {

                return cuotas;
            }

            System.out.println(
                    "Error: Las cuotas permitidas son 1, 3, 6 y 12.");
        }
    }

    // MOSTRAR RESULTADO

    private void mostrarResultado(Pago pago) {

        System.out.println("\n=== RESULTADO DEL PAGO ===");

        System.out.println("Orden: " +
                pago.getNumeroOrden());

        System.out.println("Medio de pago: " +
                pago.getTipo());

        System.out.println("Importe: $" +
                pago.getMonto());

        System.out.println("Estado: " +
                pago.getEstado());

        if (pago.estaAprobado()) {

            System.out.println(
                    "\nPago aprobado correctamente.");

            System.out.println(
                    "Estado de la orden: PAGADA");

            System.out.println(
                    "Puede consultar el seguimiento de su pedido.");

        } else {

            System.out.println(
                    "\nPago contra entrega registrado correctamente.");

            System.out.println(
                    "El pago quedara pendiente hasta recibir el pedido.");
        }
    }

    // MENSAJES DE PAGOS RECHAZADOS

    private void mostrarMotivoPosible(int medioPago) {

        switch (medioPago) {

            case 1 -> System.out.println(
                    "Verifique que el limite disponible de la " +
                    "tarjeta sea suficiente.");

            case 2 -> System.out.println(
                    "Verifique que el saldo disponible sea suficiente.");

            case 3 -> System.out.println(
                    "Verifique que el importe transferido coincida " +
                    "con el total y que la transferencia este acreditada.");

            case 4 -> System.out.println(
                    "Verifique el saldo disponible y que la " +
                    "billetera virtual este habilitada.");
        }
    }

    // CONSULTAR PAGO

    private void consultarPago(Usuario usuario)
            throws Exception {

        List<OrdenCompra> ordenes =
                pagoServicio.listarOrdenes(usuario);

        if (ordenes.isEmpty()) {

            System.out.println(
                    "No hay ordenes registradas.");

            return;
        }

        System.out.println("\n=== ORDENES REGISTRADAS ===");

        for (int i = 0; i < ordenes.size(); i++) {

            OrdenCompra orden = ordenes.get(i);

            System.out.println(
                    (i + 1) + ". " + orden.getNumero() +
                    " | Cliente: " + orden.getClienteId() +
                    " | Estado: " + orden.getEstado() +
                    " | Productos: $" + orden.calcularTotal());
        }

        int opcion = entrada.enteroEnRango(
                "Seleccione una orden (0 para volver): ",
                0,
                ordenes.size());

        if (opcion == 0) {

            return;
        }

        OrdenCompra orden = ordenes.get(opcion - 1);

        Pago pago = pagoServicio.consultarPago(
                usuario, orden.getNumero());

        if (pago == null) {

            System.out.println(
                    "La orden todavia no tiene un pago registrado.");

            return;
        }

        System.out.println("\n=== DETALLE DEL PAGO ===");

        System.out.println("Orden: " +
                pago.getNumeroOrden());

        System.out.println("Medio de pago: " +
                pago.getTipo());

        System.out.println("Monto: $" +
                pago.getMonto());

        System.out.println("Fecha: " +
                pago.getFecha());

        System.out.println("Estado: " +
                pago.getEstado());
    }
}