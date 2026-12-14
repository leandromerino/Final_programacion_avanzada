package principal;

import java.util.Scanner;

import clases.*;
import enums.EstadoOrden;
import enums.Rol;
import excepciones.DatosInvalidosException;

import servicios.SeguimientoServicio;
import servicios.SeguimientoServicio.DetalleSeguimiento;

public class MenuSeguimiento {

    private final ValidacionMenu entrada;
    private final SeguimientoServicio seguimientoServicio;

    public MenuSeguimiento(
            Scanner scanner,
            SeguimientoServicio seguimientoServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.seguimientoServicio = seguimientoServicio;
    }

    public void iniciar(Usuario usuario) {

        boolean operador =
                usuario.getRol() == Rol.OPERADOR_VENTAS;

        int opcion;

        do {

            System.out.println("\n=== SEGUIMIENTO DE PEDIDOS ===");
            System.out.println("1. Consultar por numero de orden");
            System.out.println("2. Consultar por codigo de seguimiento");

            if (operador) {

                System.out.println("3. Confirmar entrega digital");
            }

            System.out.println("0. Volver");

            opcion = operador
                    ? entrada.opcion(0, 1, 2, 3)
                    : entrada.opcion(0, 1, 2);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> consultarPorOrden(usuario));

                case 2 -> entrada.ejecutar(
                        () -> consultarPorCodigo(usuario));

                case 3 -> entrada.ejecutar(
                        () -> confirmarEntregaDigital(usuario));
            }

        } while (opcion != 0);
    }

    // CONSULTAR POR ORDEN

    private void consultarPorOrden(Usuario usuario)
            throws Exception {

        DetalleSeguimiento detalle = entrada.campo(() -> {

            String numero = entrada.textoObligatorio(
                    "Numero de orden: ", "numero de orden");

            return seguimientoServicio.consultarPorOrden(
                    usuario, numero);
        });

        mostrarDetalle(detalle);
    }

    // CONSULTAR POR CODIGO

    private void consultarPorCodigo(Usuario usuario)
            throws Exception {

        DetalleSeguimiento detalle = entrada.campo(() -> {

            String codigo = entrada.textoObligatorio(
                    "Codigo de seguimiento: ",
                    "codigo de seguimiento");

            return seguimientoServicio.consultarPorCodigo(
                    usuario, codigo);
        });

        mostrarDetalle(detalle);
    }

    // CONFIRMAR ENTREGA DIGITAL

    private void confirmarEntregaDigital(Usuario operador)
            throws Exception {

        DetalleSeguimiento detalle = entrada.campo(() -> {

            String numero = entrada.textoObligatorio(
                    "Numero de orden: ", "numero de orden");

            DetalleSeguimiento encontrado =
                    seguimientoServicio.consultarPorOrden(
                            operador, numero);

            OrdenCompra orden = encontrado.orden();

            if (orden.requiereEnvio()) {

                throw new DatosInvalidosException(
                        "Esta orden contiene productos fisicos. " +
                        "Debe confirmarse desde el modulo de envios.");
            }

            if (orden.getEstado() == EstadoOrden.ENTREGADA) {

                throw new DatosInvalidosException(
                        "La entrega digital ya fue confirmada.");
            }

            if (orden.getEstado() != EstadoOrden.PAGADA) {

                throw new DatosInvalidosException(
                        "La orden debe encontrarse en estado PAGADA.");
            }

            if (encontrado.pago() == null ||
                    !encontrado.pago().estaAprobado()) {

                throw new DatosInvalidosException(
                        "La orden no tiene un pago aprobado.");
            }

            return encontrado;
        });

        mostrarDetalle(detalle);

        if (!entrada.confirmar(
                "Confirma la entrega digital? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        seguimientoServicio.confirmarEntregaDigital(
                operador, detalle.orden().getNumero());

        System.out.println(
                "Entrega digital confirmada correctamente.");

        System.out.println(
                "Estado de la orden: ENTREGADA");
    }

    // MOSTRAR DETALLE COMPLETO

    private void mostrarDetalle(DetalleSeguimiento detalle) {

        OrdenCompra orden = detalle.orden();
        Envio envio = detalle.envio();
        Pago pago = detalle.pago();

        System.out.println("\n=== INFORMACION DE LA ORDEN ===");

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

        System.out.println("Total de productos: $" +
                orden.calcularTotal());

        System.out.println("\n=== INFORMACION DEL PAGO ===");

        if (pago == null) {

            System.out.println(
                    "La orden todavia no tiene un pago registrado.");

        } else {

            System.out.println("Medio: " + pago.getTipo());
            System.out.println("Monto: $" + pago.getMonto());
            System.out.println("Estado: " + pago.getEstado());
            System.out.println("Fecha: " + pago.getFecha());
        }

        System.out.println("\n=== INFORMACION DEL ENVIO ===");

        if (envio == null) {

            if (orden.requiereEnvio()) {

                System.out.println(
                        "Todavia no se registro un envio.");

            } else {

                System.out.println(
                        "La orden no requiere envio fisico.");
            }

        } else {

            System.out.println("Codigo: " +
                    envio.getCodigoSeguimiento());

            System.out.println("Tipo: " + envio.getTipo());
            System.out.println("Estado: " + envio.getEstado());
            System.out.println("Direccion: " + envio.getDireccion());
            System.out.println("Ciudad: " + envio.getCiudad());
            System.out.println("Provincia: " + envio.getProvincia());
            System.out.println("Codigo postal: " + envio.getCodigoPostal());
            System.out.println("Pais: " + envio.getPais());
            System.out.println("Costo: $" + envio.getCosto());

            System.out.println("Fecha estimada: " +
                    envio.getFechaEstimada());
        }

        if (!orden.requiereEnvio() || envio != null) {

            System.out.println("Total de la compra: $" +
                    detalle.calcularTotal());

        } else {

            System.out.println(
                    "El total final esta pendiente de definir el envio.");
        }

        System.out.println("\n=== HISTORIAL DE ESTADOS ===");

        if (detalle.historial().isEmpty()) {

            System.out.println(
                    "No hay movimientos registrados en el historial.");

        } else {

            entrada.mostrar(detalle.historial());
        }
    }
}