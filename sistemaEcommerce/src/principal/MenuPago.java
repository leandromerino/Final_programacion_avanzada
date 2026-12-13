package principal;

import java.util.Scanner;

import clases.Pago;
import clases.Usuario;

import excepciones.*;
import servicios.PagoServicio;

public class MenuPago {

    private final EntradaConsola entrada;
    private final PagoServicio pagoServicio;

    public MenuPago(Scanner scanner,
                    PagoServicio pagoServicio) {

        this.entrada = new EntradaConsola(scanner);
        this.pagoServicio = pagoServicio;
    }

    // MENU OPERADOR DE VENTAS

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

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

            try {

                if (opcion >= 1 && opcion <= 5) {

                    procesarPago(operador, opcion);

                } else if (opcion == 6) {

                    consultarPago(operador);

                } else if (opcion == 7) {

                    entrada.mostrar(
                            pagoServicio.listarPagos(operador));

                } else if (opcion != 0) {

                    System.out.println("Opcion invalida");
                }

            } catch (DatosInvalidosException |
                     OrdenNoEncontradaException |
                     PermisoDenegadoException |
                     PagoRechazadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // PROCESAR PAGO

    private void procesarPago(Usuario operador, int opcion)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        String numeroOrden = entrada.texto(
                "Numero de orden: ");

        System.out.println("Total a pagar: $" +
                pagoServicio.consultarTotal(
                        operador, numeroOrden));

        Pago pago = switch (opcion) {

            case 1 -> pagoServicio.pagarConTarjetaCredito(
                    operador,
                    numeroOrden,
                    entrada.importe(
                            "Limite disponible: $").doubleValue(),
                    entrada.entero("Cuotas (1, 3, 6, 12): "));

            case 2 -> pagoServicio.pagarConTarjetaDebito(
                    operador,
                    numeroOrden,
                    entrada.importe(
                            "Saldo disponible: $").doubleValue());

            case 3 -> pagoServicio.pagarConTransferencia(
                    operador,
                    numeroOrden,
                    entrada.importe(
                            "Importe transferido: $").doubleValue(),
                    entrada.confirmar(
                            "Transferencia acreditada? (S/N): "));

            case 4 -> pagoServicio.pagarConBilleteraVirtual(
                    operador,
                    numeroOrden,
                    entrada.importe(
                            "Saldo disponible: $").doubleValue(),
                    entrada.confirmar(
                            "Billetera habilitada? (S/N): "));

            case 5 -> entrada.confirmar(
                    "Confirmar pago contra entrega? (S/N): ")
                        ? pagoServicio.registrarContraEntrega(
                                operador, numeroOrden)
                        : null;

            default -> throw new DatosInvalidosException(
                    "Medio de pago invalido");
        };

        if (pago != null) {

            if (pago.estaAprobado()) {

                System.out.println(
                        "Pago aprobado correctamente");

                System.out.println(
                        "Estado de la orden: PAGADA");

            } else {

                System.out.println(
                        "Pago contra entrega pendiente");
            }

            System.out.println(pago);

        } else {

            System.out.println("Operacion cancelada");
        }
    }

    // MENU CLIENTE

    public void iniciarCliente(Usuario cliente) {

        int opcion;

        do {

            System.out.println("\n=== MIS PAGOS ===");
            System.out.println("1. Consultar pago");
            System.out.println("0. Volver");

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        consultarPago(cliente);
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

    // CONSULTAR PAGO

    private void consultarPago(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        String numeroOrden = entrada.texto(
                "Numero de orden: ");

        Pago pago = pagoServicio.consultarPago(
                usuario, numeroOrden);

        if (pago == null) {

            System.out.println(
                    "La orden no tiene un pago registrado");

        } else {

            System.out.println(pago);
        }
    }
}