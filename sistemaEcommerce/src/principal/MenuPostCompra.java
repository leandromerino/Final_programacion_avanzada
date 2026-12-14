package principal;

import java.util.List;
import java.util.Scanner;

import clases.*;
import enums.*;
import excepciones.*;

import servicios.PostCompraServicio;

public class MenuPostCompra {

    private final ValidacionMenu entrada;
    private final PostCompraServicio postCompraServicio;

    public MenuPostCompra(
            Scanner scanner,
            PostCompraServicio postCompraServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.postCompraServicio = postCompraServicio;
    }

    public void iniciar(Usuario usuario) {

        boolean cliente =
                usuario.getRol() == Rol.CLIENTE;

        boolean operador =
                usuario.getRol() == Rol.OPERADOR_VENTAS;

        if (!cliente && !operador) {

            System.out.println(
                    "Error: No tiene permisos para ingresar.");

            return;
        }

        int opcion;

        do {

            System.out.println("\n=== POST COMPRA ===");

            if (cliente) {

                System.out.println("1. Registrar reclamo");
            }

            System.out.println("2. Consultar reclamos");

            if (operador) {

                System.out.println("3. Gestionar reclamo");
            }

            if (cliente) {

                System.out.println("4. Solicitar devolucion");
            }

            System.out.println("5. Consultar devoluciones");

            if (operador) {

                System.out.println("6. Gestionar devolucion");
            }

            if (cliente) {

                System.out.println("7. Calificar producto");
            }

            System.out.println("8. Consultar calificaciones");
            System.out.println("0. Volver");

            opcion = cliente
                    ? entrada.opcion(0, 1, 2, 4, 5, 7, 8)
                    : entrada.opcion(0, 2, 3, 5, 6, 8);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> registrarReclamo(usuario));

                case 2 -> entrada.ejecutar(
                        () -> entrada.mostrar(
                                postCompraServicio.listarReclamos(usuario)));

                case 3 -> entrada.ejecutar(
                        () -> gestionarReclamo(usuario));

                case 4 -> entrada.ejecutar(
                        () -> registrarDevolucion(usuario));

                case 5 -> entrada.ejecutar(
                        () -> entrada.mostrar(
                                postCompraServicio.listarDevoluciones(usuario)));

                case 6 -> entrada.ejecutar(
                        () -> gestionarDevolucion(usuario));

                case 7 -> entrada.ejecutar(
                        () -> calificarProducto(usuario));

                case 8 -> entrada.ejecutar(
                        () -> consultarCalificaciones(usuario));
            }

        } while (opcion != 0);
    }

    // REGISTRAR RECLAMO

    private void registrarReclamo(Usuario cliente)
            throws Exception {

        String orden = entrada.textoObligatorio(
                "Numero de orden: ", "numero de orden");

        String motivo = entrada.textoObligatorio(
                "Motivo del reclamo: ", "motivo");

        Reclamo reclamo =
                postCompraServicio.registrarReclamo(
                        cliente, orden, motivo);

        System.out.println("Reclamo registrado correctamente.");

        System.out.println(reclamo);
    }

    // GESTIONAR RECLAMO

    private void gestionarReclamo(Usuario operador)
            throws Exception {

        List<Reclamo> reclamos =
                postCompraServicio.listarReclamos(operador);

        List<Reclamo> pendientes = reclamos.stream()
                .filter(r -> r.estado() == EstadoReclamo.ABIERTO ||
                             r.estado() == EstadoReclamo.EN_REVISION)
                .toList();

        if (pendientes.isEmpty()) {

            System.out.println(
                    "No hay reclamos pendientes de gestion.");

            return;
        }

        entrada.mostrar(pendientes);

        Reclamo reclamo = entrada.campo(() -> {

            String numero = entrada.textoObligatorio(
                    "Numero de reclamo: ", "numero de reclamo");

            return pendientes.stream()
                    .filter(r -> r.numero().equalsIgnoreCase(numero))
                    .findFirst()
                    .orElseThrow(() -> new DatosInvalidosException(
                            "El reclamo no existe o ya fue finalizado."));
        });

        System.out.println("Estado actual: " +
                reclamo.estado());

        EstadoReclamo[] estados = switch (reclamo.estado()) {

            case ABIERTO -> new EstadoReclamo[] {
                    EstadoReclamo.EN_REVISION
            };

            case EN_REVISION -> new EstadoReclamo[] {
                    EstadoReclamo.RESUELTO,
                    EstadoReclamo.RECHAZADO
            };

            default -> new EstadoReclamo[0];
        };

        EstadoReclamo nuevoEstado = entrada.elegir(estados);

        if (!entrada.confirmar(
                "Confirma el cambio de estado? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        postCompraServicio.actualizarReclamo(
                operador, reclamo.numero(), nuevoEstado);

        System.out.println(
                "Reclamo actualizado correctamente.");

        System.out.println("Nuevo estado: " + nuevoEstado);
    }

    // REGISTRAR DEVOLUCION

    private void registrarDevolucion(Usuario cliente)
            throws Exception {

        String orden = entrada.textoObligatorio(
                "Numero de orden: ", "numero de orden");

        String producto = entrada.textoObligatorio(
                "Codigo del producto: ", "codigo de producto");

        String motivo = entrada.textoObligatorio(
                "Motivo de la devolucion: ", "motivo");

        System.out.println(
                "Se devolveran todas las unidades de este " +
                "producto incluidas en la orden.");

        if (!entrada.confirmar(
                "Confirma la solicitud de devolucion? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        Devolucion devolucion =
                postCompraServicio.registrarDevolucion(
                        cliente, orden, producto, motivo);

        System.out.println(
                "Devolucion registrada correctamente.");

        System.out.println(devolucion);
    }

    // GESTIONAR DEVOLUCION

    private void gestionarDevolucion(Usuario operador)
            throws Exception {

        List<Devolucion> devoluciones =
                postCompraServicio.listarDevoluciones(operador);

        List<Devolucion> pendientes = devoluciones.stream()
                .filter(d -> d.estado() == EstadoDevolucion.SOLICITADA ||
                             d.estado() == EstadoDevolucion.EN_REVISION)
                .toList();

        if (pendientes.isEmpty()) {

            System.out.println(
                    "No hay devoluciones pendientes de gestion.");

            return;
        }

        entrada.mostrar(pendientes);

        Devolucion devolucion = entrada.campo(() -> {

            String numero = entrada.textoObligatorio(
                    "Numero de devolucion: ", "numero de devolucion");

            return pendientes.stream()
                    .filter(d -> d.numero().equalsIgnoreCase(numero))
                    .findFirst()
                    .orElseThrow(() -> new DatosInvalidosException(
                            "La devolucion no existe o ya fue finalizada."));
        });

        System.out.println("Estado actual: " +
                devolucion.estado());

        EstadoDevolucion[] estados =
                switch (devolucion.estado()) {

                    case SOLICITADA -> new EstadoDevolucion[] {
                            EstadoDevolucion.EN_REVISION
                    };

                    case EN_REVISION -> new EstadoDevolucion[] {
                            EstadoDevolucion.APROBADA,
                            EstadoDevolucion.RECHAZADA
                    };

                    default -> new EstadoDevolucion[0];
                };

        EstadoDevolucion nuevoEstado =
                entrada.elegir(estados);

        if (nuevoEstado == EstadoDevolucion.APROBADA) {

            System.out.println(
                    "La aprobacion restituira el stock.");

            if (!entrada.confirmar(
                    "El producto fue recibido y puede volver al stock? (S/N): ")) {

                System.out.println(
                        "No se aprobo la devolucion.");

                return;
            }
        }

        if (!entrada.confirmar(
                "Confirma el cambio de estado? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        postCompraServicio.actualizarDevolucion(
                operador, devolucion.numero(), nuevoEstado);

        System.out.println(
                "Devolucion actualizada correctamente.");

        System.out.println("Nuevo estado: " + nuevoEstado);

        if (nuevoEstado == EstadoDevolucion.APROBADA) {

            System.out.println("Stock restituido correctamente.");
        }
    }

    // CALIFICAR PRODUCTO

    private void calificarProducto(Usuario cliente)
            throws Exception {

        String producto = entrada.textoObligatorio(
                "Codigo del producto: ", "codigo de producto");

        int puntuacion = entrada.enteroEnRango(
                "Puntuacion del 1 al 5: ", 1, 5);

        String comentario = entrada.texto(
                "Comentario (opcional): ");

        Calificacion calificacion =
                postCompraServicio.calificarProducto(
                        cliente,
                        producto,
                        puntuacion,
                        comentario);

        System.out.println(
                "Calificacion registrada correctamente.");

        System.out.println(calificacion);
    }

    // CONSULTAR CALIFICACIONES

    private void consultarCalificaciones(Usuario usuario)
            throws Exception {

        String producto = entrada.textoObligatorio(
                "Codigo del producto: ", "codigo de producto");

        List<Calificacion> calificaciones =
                postCompraServicio.consultarCalificaciones(
                        usuario, producto);

        if (calificaciones.isEmpty()) {

            System.out.println(
                    "No hay calificaciones para ese codigo de producto.");

            return;
        }

        entrada.mostrar(calificaciones);

        double promedio = calificaciones.stream()
                .mapToInt(Calificacion::puntuacion)
                .average()
                .orElse(0);

        System.out.println("Cantidad de valoraciones: " +
                calificaciones.size());

        System.out.printf(
                "Puntuacion promedio: %.2f/5%n", promedio);
    }
}