package principal;

import java.math.BigDecimal;
import java.util.Scanner;

import clases.Pago;
import clases.Usuario;

import excepciones.*;
import servicios.PagoServicio;

public class MenuPago {

    private final ValidacionMenu entrada;
    private final PagoServicio pagoServicio;

    public MenuPago(
            Scanner scanner,
            PagoServicio pagoServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.pagoServicio = pagoServicio;
    }

    // MENU OPERADOR

    public void iniciarOperador(Usuario operador) {

        int opcion;

        do {

            System.out.println("\n=== PROCESAMIENTO DE PAGOS ===");
            System.out.println("1. Tarjeta de credito");
            System.out.println("2. Tarjeta de debito");
            System.out.println("3. Transferencia bancaria");
            System.out.println("4. Billetera virtual");
            System.out.println("5. Pago contra entrega");
            System.out.println("6. Consultar pago");
            System.out.println("7. Listar todos los pagos");
            System.out.println("0. Volver");

            opcion = entrada.opcion(0, 1, 2, 3, 4, 5, 6, 7);

            if (opcion >= 1 && opcion <= 5) {

                final int medioPago = opcion;

                entrada.ejecutar(
                        () -> procesarPago(operador, medioPago));

            } else if (opcion == 6) {

                entrada.ejecutar(
                        () -> consultarPago(operador));

            } else if (opcion == 7) {

                entrada.ejecutar(
                        () -> entrada.mostrar(
                                pagoServicio.listarPagos(operador)));
            }

        } while (opcion != 0);
    }

    // PROCESAR PAGO

    private void procesarPago(
            Usuario operador, int opcion)
            throws Exception {

        String numeroOrden = entrada.campo(() -> {

            String numero = entrada.textoObligatorio(
                    "Numero de orden: ", "numero de orden");

            pagoServicio.consultarTotal(operador, numero);

            Pago existente = pagoServicio.consultarPago(
                    operador, numero);

            if (existente != null &&
                    existente.getEstado() != enums.EstadoPago.RECHAZADO) {

                throw new DatosInvalidosException(
                        "La orden ya tiene un pago registrado con estado " +
                        existente.getEstado() + ".");
            }

            return numero;
        });

        BigDecimal total = pagoServicio.consultarTotal(
                operador, numeroOrden);

        System.out.println("Total a pagar: $" + total);

        while (true) {

            try {

                Pago pago = switch (opcion) {

                    case 1 -> pagoServicio.pagarConTarjetaCredito(
                            operador,
                            numeroOrden,
                            entrada.decimalNoNegativo(
                                    "Limite disponible: $"),
                            solicitarCuotas());

                    case 2 -> pagoServicio.pagarConTarjetaDebito(
                            operador,
                            numeroOrden,
                            entrada.decimalNoNegativo(
                                    "Saldo disponible: $"));

                    case 3 -> pagoServicio.pagarConTransferencia(
                            operador,
                            numeroOrden,
                            entrada.decimalPositivo(
                                    "Importe transferido: $"),
                            entrada.confirmar(
                                    "Transferencia acreditada? (S/N): "));

                    case 4 -> pagoServicio.pagarConBilleteraVirtual(
                            operador,
                            numeroOrden,
                            entrada.decimalNoNegativo(
                                    "Saldo disponible: $"),
                            entrada.confirmar(
                                    "Billetera habilitada? (S/N): "));

                    case 5 -> entrada.confirmar(
                            "Confirma el pago contra entrega? (S/N): ")
                                ? pagoServicio.registrarContraEntrega(
                                        operador, numeroOrden)
                                : null;

                    default -> throw new DatosInvalidosException(
                            "Medio de pago invalido.");
                };

                if (pago == null) {

                    System.out.println("Operacion cancelada.");
                    return;
                }

                if (pago.estaAprobado()) {

                    System.out.println("Pago aprobado correctamente.");
                    System.out.println("Estado de la orden: PAGADA");

                } else {

                    System.out.println(
                            "Pago contra entrega pendiente.");
                }

                System.out.println(pago);

                return;

            } catch (PagoRechazadoException e) {

                entrada.mostrarError(e);

                mostrarMotivoPosible(opcion);

                if (!entrada.confirmar(
                        "Desea volver a intentar el pago? (S/N): ")) {

                    return;
                }
            }
        }
    }

    // VALIDAR CUOTAS

    private int solicitarCuotas() {

        while (true) {

            int cuotas = entrada.enteroPositivo(
                    "Cantidad de cuotas (1, 3, 6 o 12): ");

            if (cuotas == 1 || cuotas == 3 ||
                    cuotas == 6 || cuotas == 12) {

                return cuotas;
            }

            System.out.println(
                    "Error: Las cuotas permitidas son 1, 3, 6 y 12.");
        }
    }

    // MENSAJES SEGUN EL MEDIO DE PAGO

    private void mostrarMotivoPosible(int opcion) {

        switch (opcion) {

            case 1 -> System.out.println(
                    "Verifique que el limite de la tarjeta sea " +
                    "suficiente para cubrir el importe.");

            case 2 -> System.out.println(
                    "Verifique que el saldo disponible sea suficiente.");

            case 3 -> System.out.println(
                    "Verifique el importe transferido y que la " +
                    "transferencia este acreditada.");

            case 4 -> System.out.println(
                    "Verifique el saldo y que la billetera " +
                    "virtual este habilitada.");
        }
    }

    // MENU CLIENTE

    public void iniciarCliente(Usuario cliente) {

        int opcion;

        do {

            System.out.println("\n=== MIS PAGOS ===");
            System.out.println("1. Consultar pago");
            System.out.println("0. Volver");

            opcion = entrada.opcion(0, 1);

            if (opcion == 1) {

                entrada.ejecutar(
                        () -> consultarPago(cliente));
            }

        } while (opcion != 0);
    }

    // CONSULTAR PAGO

    private void consultarPago(Usuario usuario)
            throws Exception {

        Pago pago = entrada.campo(() -> {

            String numero = entrada.textoObligatorio(
                    "Numero de orden: ", "numero de orden");

            return pagoServicio.consultarPago(
                    usuario, numero);
        });

        if (pago == null) {

            System.out.println(
                    "La orden todavia no tiene un pago registrado.");

        } else {

            System.out.println(pago);
        }
    }
}