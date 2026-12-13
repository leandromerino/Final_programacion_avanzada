package principal;

import java.util.Scanner;

import clases.*;
import enums.Rol;
import excepciones.*;

import servicios.SeguimientoServicio;
import servicios.SeguimientoServicio.DetalleSeguimiento;

public class MenuSeguimiento {

    private final EntradaConsola entrada;
    private final SeguimientoServicio seguimientoServicio;

    public MenuSeguimiento(
            Scanner scanner,
            SeguimientoServicio seguimientoServicio) {

        this.entrada = new EntradaConsola(scanner);
        this.seguimientoServicio = seguimientoServicio;
    }

    // MENU DE SEGUIMIENTO

    public void iniciar(Usuario usuario) {

        boolean operador =
                usuario.getRol() == Rol.OPERADOR_VENTAS;

        int opcion;

        do {

            System.out.println(
                    "\n=== SEGUIMIENTO DE PEDIDOS ===");

            System.out.println(
                    "1. Consultar por numero de orden");

            System.out.println(
                    "2. Consultar por codigo de seguimiento");

            if (operador) {

                System.out.println(
                        "3. Confirmar entrega digital");
            }

            System.out.println("0. Volver");

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        consultarPorOrden(usuario);
                        break;

                    case 2:
                        consultarPorCodigo(usuario);
                        break;

                    case 3:

                        if (!operador) {

                            throw new PermisoDenegadoException(
                                    "No tiene permisos");
                        }

                        confirmarEntregaDigital(usuario);
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcion invalida");
                }

            } catch (DatosInvalidosException |
                     OrdenNoEncontradaException |
                     EnvioNoEncontradoException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // CONSULTAR POR NUMERO DE ORDEN

    private void consultarPorOrden(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        String numeroOrden = entrada.texto(
                "Numero de orden: ");

        DetalleSeguimiento detalle =
                seguimientoServicio.consultarPorOrden(
                        usuario, numeroOrden);

        mostrarDetalle(detalle);
    }

    // CONSULTAR POR CODIGO DE SEGUIMIENTO

    private void consultarPorCodigo(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   EnvioNoEncontradoException,
                   PermisoDenegadoException {

        String codigo = entrada.texto(
                "Codigo de seguimiento: ");

        DetalleSeguimiento detalle =
                seguimientoServicio.consultarPorCodigo(
                        usuario, codigo);

        mostrarDetalle(detalle);
    }

    // CONFIRMAR ENTREGA DIGITAL

    private void confirmarEntregaDigital(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        String numeroOrden = entrada.texto(
                "Numero de orden: ");

        DetalleSeguimiento detalle =
                seguimientoServicio.consultarPorOrden(
                        usuario, numeroOrden);

        mostrarDetalle(detalle);

        if (!entrada.confirmar(
                "Confirma la entrega digital? (S/N): ")) {

            System.out.println("Operacion cancelada");
            return;
        }

        seguimientoServicio.confirmarEntregaDigital(
                usuario, numeroOrden);

        System.out.println(
                "Entrega digital confirmada correctamente");

        System.out.println(
                "Estado de la orden: ENTREGADA");
    }

    // MOSTRAR INFORMACION COMPLETA

    private void mostrarDetalle(DetalleSeguimiento detalle) {

        OrdenCompra orden = detalle.orden();
        Envio envio = detalle.envio();
        Pago pago = detalle.pago();

        // INFORMACION DE LA ORDEN

        System.out.println("\n=== INFORMACION DE LA ORDEN ===");

        System.out.println("Numero: " +
                orden.getNumero());

        System.out.println("Cliente ID: " +
                orden.getClienteId());

        System.out.println("Fecha: " +
                orden.getFecha());

        System.out.println("Estado: " +
                orden.getEstado());

        // PRODUCTOS

        System.out.println("\n=== PRODUCTOS ===");

        entrada.mostrar(orden.getItems());

        System.out.println("Total de productos: $" +
                orden.calcularTotal());

        // INFORMACION DEL PAGO

        System.out.println("\n=== INFORMACION DEL PAGO ===");

        if (pago == null) {

            System.out.println(
                    "No hay un pago registrado");

        } else {

            System.out.println("Medio: " +
                    pago.getTipo());

            System.out.println("Monto: $" +
                    pago.getMonto());

            System.out.println("Estado: " +
                    pago.getEstado());

            System.out.println("Fecha: " +
                    pago.getFecha());
        }

        // INFORMACION DEL ENVIO

        System.out.println("\n=== INFORMACION DEL ENVIO ===");

        if (envio == null) {

            if (orden.requiereEnvio()) {

                System.out.println(
                        "Todavia no se registro el envio");

            } else {

                System.out.println(
                        "La compra no requiere envio fisico");
            }

        } else {

            System.out.println("Codigo: " +
                    envio.getCodigoSeguimiento());

            System.out.println("Tipo: " +
                    envio.getTipo());

            System.out.println("Estado: " +
                    envio.getEstado());

            System.out.println("Direccion: " +
                    envio.getDireccion());

            System.out.println("Ciudad: " +
                    envio.getCiudad());

            System.out.println("Provincia: " +
                    envio.getProvincia());

            System.out.println("Codigo postal: " +
                    envio.getCodigoPostal());

            System.out.println("Pais: " +
                    envio.getPais());

            System.out.println("Costo: $" +
                    envio.getCosto());

            System.out.println("Fecha estimada: " +
                    envio.getFechaEstimada());
        }

        if (!orden.requiereEnvio() || envio != null) {

            System.out.println("\nTotal de la compra: $" +
                    detalle.calcularTotal());

        } else {

            System.out.println(
                    "\nTotal final pendiente de definir el envio");
        }

        // HISTORIAL

        System.out.println("\n=== HISTORIAL DE ESTADOS ===");

        entrada.mostrar(detalle.historial());
    }
}