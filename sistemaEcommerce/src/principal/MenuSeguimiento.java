package principal;

import java.util.List;
import java.util.Scanner;
import java.time.format.DateTimeFormatter;

import clases.*;
import enums.Rol;

import servicios.SeguimientoServicio;
import servicios.SeguimientoServicio.DetalleSeguimiento;

public class MenuSeguimiento {

    private final ValidacionMenu entrada;
    private final SeguimientoServicio seguimientoServicio;

    private final DateTimeFormatter formatoFecha =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public MenuSeguimiento(
            Scanner scanner,
            SeguimientoServicio seguimientoServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.seguimientoServicio = seguimientoServicio;
    }

    // MENU DE SEGUIMIENTO

    public void iniciar(Usuario usuario) {

        boolean operador =
                usuario.getRol() == Rol.OPERADOR_VENTAS;

        int opcion;

        do {

            System.out.println("\n=== SEGUIMIENTO DE PEDIDOS ===");

            System.out.println(
                    "1. Consultar por numero de orden");

            System.out.println(
                    "2. Consultar por codigo de seguimiento");

            if (operador) {

                System.out.println(
                        "3. Confirmar entrega digital");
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

    // CONSULTAR POR NUMERO DE ORDEN

    private void consultarPorOrden(Usuario usuario)
            throws Exception {

        List<OrdenCompra> ordenes =
                seguimientoServicio.listarOrdenes(usuario);

        OrdenCompra orden = seleccionarOrden(
                ordenes, "ORDENES DISPONIBLES");

        if (orden == null) {

            return;
        }

        DetalleSeguimiento detalle =
                seguimientoServicio.consultarPorOrden(
                        usuario, orden.getNumero());

        mostrarDetalle(detalle);
    }

    // CONSULTAR POR CODIGO DE SEGUIMIENTO

    private void consultarPorCodigo(Usuario usuario)
            throws Exception {

        List<Envio> envios =
                seguimientoServicio.listarEnvios(usuario);

        if (envios.isEmpty()) {

            System.out.println(
                    "\nNo hay envios registrados.");

            return;
        }

        System.out.println("\n=== ENVIOS DISPONIBLES ===");

        for (int i = 0; i < envios.size(); i++) {

            Envio envio = envios.get(i);

            System.out.println("\n" + (i + 1) +
                    ". Codigo: " +
                    envio.getCodigoSeguimiento());

            System.out.println("   Orden: " +
                    envio.getNumeroOrden());

            System.out.println("   Tipo: " +
                    envio.getTipo());

            System.out.println("   Estado: " +
                    envio.getEstado());

            System.out.println("   Ciudad: " +
                    envio.getCiudad());

            System.out.println("   Entrega estimada: " +
                    envio.getFechaEstimada());

            System.out.println("--------------------------------");
        }

        System.out.println("0. Volver");

        int opcion = entrada.enteroEnRango(
                "\nIngrese el numero de opcion del envio: ",
                0,
                envios.size());

        if (opcion == 0) {

            return;
        }

        Envio envio = envios.get(opcion - 1);

        DetalleSeguimiento detalle =
                seguimientoServicio.consultarPorCodigo(
                        usuario,
                        envio.getCodigoSeguimiento());

        mostrarDetalle(detalle);
    }

    // CONFIRMAR ENTREGA DIGITAL

    private void confirmarEntregaDigital(Usuario operador)
            throws Exception {

        List<OrdenCompra> ordenes =
                seguimientoServicio.listarEntregasDigitales(
                        operador);

        if (ordenes.isEmpty()) {

            System.out.println(
                    "\nNo hay entregas digitales pendientes.");

            System.out.println(
                    "Las ordenes digitales deben estar pagadas " +
                    "para poder confirmar su entrega.");

            return;
        }

        OrdenCompra orden = seleccionarOrden(
                ordenes,
                "ENTREGAS DIGITALES PENDIENTES");

        if (orden == null) {

            return;
        }

        DetalleSeguimiento detalle =
                seguimientoServicio.consultarPorOrden(
                        operador, orden.getNumero());

        mostrarDetalle(detalle);

        if (!entrada.confirmar(
                "\nConfirma la entrega digital? (S/N): ")) {

            System.out.println("Operacion cancelada.");

            return;
        }

        seguimientoServicio.confirmarEntregaDigital(
                operador, orden.getNumero());

        System.out.println(
                "\nEntrega digital confirmada correctamente.");

        System.out.println(
                "Estado de la orden: ENTREGADA");

        // MOSTRAR SEGUIMIENTO ACTUALIZADO

        DetalleSeguimiento actualizado =
                seguimientoServicio.consultarPorOrden(
                        operador, orden.getNumero());

        mostrarDetalle(actualizado);
    }

    // MOSTRAR Y SELECCIONAR ORDEN

    private OrdenCompra seleccionarOrden(
            List<OrdenCompra> ordenes,
            String titulo) {

        System.out.println("\n=== " + titulo + " ===");

        if (ordenes.isEmpty()) {

            System.out.println(
                    "No hay ordenes disponibles.");

            return null;
        }

        for (int i = 0; i < ordenes.size(); i++) {

            OrdenCompra orden = ordenes.get(i);

            System.out.println("\n" + (i + 1) +
                    ". Orden: " + orden.getNumero());

            System.out.println("   Cliente ID: " +
                    orden.getClienteId());

            System.out.println("   Fecha: " +
                    orden.getFecha().format(formatoFecha));

            System.out.println("   Estado: " +
                    orden.getEstado());

            System.out.println("   Total productos: $" +
                    orden.calcularTotal());

            System.out.println("   Tipo de entrega: " +
                    (orden.requiereEnvio()
                            ? "FISICA"
                            : "DIGITAL"));

            System.out.println("   Productos:");

            for (ItemOrden item : orden.getItems()) {

                System.out.println(
                        "   - " + item.getNombreProducto() +
                        " | Cantidad: " + item.getCantidad());
            }

            System.out.println("--------------------------------");
        }

        System.out.println("0. Volver");

        int opcion = entrada.enteroEnRango(
                "\nIngrese el numero de opcion de la orden: ",
                0,
                ordenes.size());

        if (opcion == 0) {

            return null;
        }

        return ordenes.get(opcion - 1);
    }

    // MOSTRAR DETALLE COMPLETO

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
                orden.getFecha().format(formatoFecha));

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
                    "La orden todavia no tiene un pago registrado.");

        } else {

            System.out.println("Medio de pago: " +
                    pago.getTipo());

            System.out.println("Monto: $" +
                    pago.getMonto());

            System.out.println("Estado: " +
                    pago.getEstado());

            System.out.println("Fecha: " +
                    pago.getFecha().format(formatoFecha));
        }

        // INFORMACION DEL ENVIO

        System.out.println("\n=== INFORMACION DEL ENVIO ===");

        if (envio == null) {

            if (orden.requiereEnvio()) {

                System.out.println(
                        "Todavia no se registro un envio.");

            } else {

                System.out.println(
                        "La orden contiene productos digitales.");

                System.out.println(
                        "No requiere envio fisico.");
            }

        } else {

            System.out.println("Codigo de seguimiento: " +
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

        // TOTAL DE LA COMPRA

        System.out.println("\n=== TOTAL DE LA COMPRA ===");

        if (!orden.requiereEnvio() || envio != null) {

            System.out.println("Total: $" +
                    detalle.calcularTotal());

        } else {

            System.out.println(
                    "El total final esta pendiente de definir el envio.");
        }

        // HISTORIAL DE ESTADOS

        System.out.println("\n=== HISTORIAL DE ESTADOS ===");

        if (detalle.historial().isEmpty()) {

            System.out.println(
                    "No hay movimientos registrados.");

        } else {

            entrada.mostrar(detalle.historial());
        }

        System.out.println("--------------------------------");
    }
}