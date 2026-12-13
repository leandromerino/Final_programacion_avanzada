package principal;

import java.util.List;
import java.util.Scanner;

import clases.*;
import enums.*;
import excepciones.*;

import servicios.PostCompraServicio;

public class MenuPostCompra {

    private final EntradaConsola entrada;
    private final PostCompraServicio postCompraServicio;

    public MenuPostCompra(
            Scanner scanner,
            PostCompraServicio postCompraServicio) {

        this.entrada = new EntradaConsola(scanner);
        this.postCompraServicio = postCompraServicio;
    }

    // MENU POST COMPRA

    public void iniciar(Usuario usuario) {

        boolean cliente =
                usuario.getRol() == Rol.CLIENTE;

        boolean operador =
                usuario.getRol() == Rol.OPERADOR_VENTAS;

        if (!cliente && !operador) {

            System.out.println(
                    "No tiene permisos para ingresar");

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

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:

                        validarPermiso(cliente);

                        registrarReclamo(usuario);
                        break;

                    case 2:

                        listarReclamos(usuario);
                        break;

                    case 3:

                        validarPermiso(operador);

                        gestionarReclamo(usuario);
                        break;

                    case 4:

                        validarPermiso(cliente);

                        registrarDevolucion(usuario);
                        break;

                    case 5:

                        listarDevoluciones(usuario);
                        break;

                    case 6:

                        validarPermiso(operador);

                        gestionarDevolucion(usuario);
                        break;

                    case 7:

                        validarPermiso(cliente);

                        calificarProducto(usuario);
                        break;

                    case 8:

                        consultarCalificaciones(usuario);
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

    // REGISTRAR RECLAMO

    private void registrarReclamo(Usuario cliente)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        String orden = entrada.texto(
                "Numero de orden: ");

        String motivo = entrada.texto(
                "Motivo del reclamo: ");

        Reclamo reclamo =
                postCompraServicio.registrarReclamo(
                        cliente, orden, motivo);

        System.out.println(
                "Reclamo registrado correctamente");

        System.out.println(reclamo);
    }

    // LISTAR RECLAMOS

    private void listarReclamos(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        System.out.println("\n=== RECLAMOS ===");

        entrada.mostrar(
                postCompraServicio.listarReclamos(usuario));
    }

    // GESTIONAR RECLAMO

    private void gestionarReclamo(Usuario operador)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        listarReclamos(operador);

        String numero = entrada.texto(
                "Numero de reclamo: ");

        EstadoReclamo[] estados = {
                EstadoReclamo.EN_REVISION,
                EstadoReclamo.RESUELTO,
                EstadoReclamo.RECHAZADO
        };

        EstadoReclamo nuevoEstado =
                entrada.elegir(estados);

        if (!entrada.confirmar(
                "Confirma el cambio de estado? (S/N): ")) {

            System.out.println("Operacion cancelada");
            return;
        }

        postCompraServicio.actualizarReclamo(
                operador, numero, nuevoEstado);

        System.out.println(
                "Reclamo actualizado correctamente");
    }

    // REGISTRAR DEVOLUCION

    private void registrarDevolucion(Usuario cliente)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        String orden = entrada.texto(
                "Numero de orden: ");

        String producto = entrada.texto(
                "Codigo de producto: ");

        String motivo = entrada.texto(
                "Motivo de la devolucion: ");

        System.out.println(
                "Se solicitara devolver todas las unidades " +
                "del producto dentro de la orden");

        if (!entrada.confirmar(
                "Confirma la solicitud? (S/N): ")) {

            System.out.println("Operacion cancelada");
            return;
        }

        Devolucion devolucion =
                postCompraServicio.registrarDevolucion(
                        cliente, orden, producto, motivo);

        System.out.println(
                "Devolucion registrada correctamente");

        System.out.println(devolucion);
    }

    // LISTAR DEVOLUCIONES

    private void listarDevoluciones(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        System.out.println("\n=== DEVOLUCIONES ===");

        entrada.mostrar(
                postCompraServicio.listarDevoluciones(
                        usuario));
    }

    // GESTIONAR DEVOLUCION

    private void gestionarDevolucion(Usuario operador)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        listarDevoluciones(operador);

        String numero = entrada.texto(
                "Numero de devolucion: ");

        EstadoDevolucion[] estados = {
                EstadoDevolucion.EN_REVISION,
                EstadoDevolucion.APROBADA,
                EstadoDevolucion.RECHAZADA
        };

        EstadoDevolucion nuevoEstado =
                entrada.elegir(estados);

        if (nuevoEstado == EstadoDevolucion.APROBADA) {

            System.out.println(
                    "La aprobacion restituira el stock. " +
                    "Verifique la recepcion del producto");
        }

        if (!entrada.confirmar(
                "Confirma el cambio de estado? (S/N): ")) {

            System.out.println("Operacion cancelada");
            return;
        }

        postCompraServicio.actualizarDevolucion(
                operador, numero, nuevoEstado);

        System.out.println(
                "Devolucion actualizada correctamente");

        if (nuevoEstado == EstadoDevolucion.APROBADA) {

            System.out.println(
                    "Stock restituido correctamente");
        }
    }

    // CALIFICAR PRODUCTO

    private void calificarProducto(Usuario cliente)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        String producto = entrada.texto(
                "Codigo de producto: ");

        int puntuacion = entrada.entero(
                "Puntuacion del 1 al 5: ");

        String comentario = entrada.texto(
                "Comentario: ");

        Calificacion calificacion =
                postCompraServicio.calificarProducto(
                        cliente,
                        producto,
                        puntuacion,
                        comentario);

        System.out.println(
                "Calificacion guardada correctamente");

        System.out.println(calificacion);
    }

    // CONSULTAR CALIFICACIONES

    private void consultarCalificaciones(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        String producto = entrada.texto(
                "Codigo de producto: ");

        List<Calificacion> calificaciones =
                postCompraServicio.consultarCalificaciones(
                        usuario, producto);

        if (calificaciones.isEmpty()) {

            System.out.println(
                    "No hay calificaciones para este producto");

            return;
        }

        System.out.println("\n=== CALIFICACIONES ===");

        entrada.mostrar(calificaciones);

        double promedio = calificaciones.stream()
                .mapToInt(Calificacion::puntuacion)
                .average()
                .orElse(0);

        System.out.println(
                "Cantidad de valoraciones: " +
                calificaciones.size());

        System.out.printf(
                "Puntuacion promedio: %.2f/5%n",
                promedio);
    }

    // VALIDAR PERMISO

    private void validarPermiso(boolean permitido)
            throws PermisoDenegadoException {

        if (!permitido) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para esta operacion");
        }
    }
}