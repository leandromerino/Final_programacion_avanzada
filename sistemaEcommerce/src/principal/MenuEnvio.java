package principal;

import java.math.BigDecimal;
import java.util.Scanner;

import clases.*;
import enums.*;
import excepciones.*;

import servicios.EnvioServicio;

public class MenuEnvio {

    private final EntradaConsola entrada;
    private final EnvioServicio envioServicio;

    public MenuEnvio(Scanner scanner,
                     EnvioServicio envioServicio) {

        this.entrada = new EntradaConsola(scanner);
        this.envioServicio = envioServicio;
    }

    // MENU PRINCIPAL DE ENVIOS

    public void iniciar(Usuario usuario) {

        boolean cliente =
                usuario.getRol() == Rol.CLIENTE;

        boolean logistica =
                usuario.getRol() == Rol.RESPONSABLE_LOGISTICA;

        boolean operador =
                usuario.getRol() == Rol.OPERADOR_VENTAS;

        int opcion;

        do {

            System.out.println("\n=== GESTION DE ENVIOS ===");

            if (cliente || logistica) {

                System.out.println("1. Registrar envio");
            }

            System.out.println("2. Consultar envio");
            System.out.println("3. Listar envios");

            if (logistica) {

                System.out.println("4. Actualizar estado");
            }

            if (operador) {

                System.out.println("4. Pasar a preparacion");
            }

            System.out.println("0. Volver");

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:

                        if (!cliente && !logistica) {

                            throw new PermisoDenegadoException(
                                    "No tiene permisos");
                        }

                        registrarEnvio(usuario);
                        break;

                    case 2:
                        consultarEnvio(usuario);
                        break;

                    case 3:
                        listarEnvios(usuario);
                        break;

                    case 4:

                        if (!logistica && !operador) {

                            throw new PermisoDenegadoException(
                                    "No tiene permisos");
                        }

                        actualizarEstado(usuario);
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
                     PagoRechazadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // REGISTRAR ENVIO

    private void registrarEnvio(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        String numeroOrden = entrada.texto(
                "Numero de orden: ");

        System.out.println("\n=== TIPOS DE ENVIO ===");

        System.out.println("Retiro en sucursal: $0");
        System.out.println("Estandar: $5000");
        System.out.println("Express: $10000");
        System.out.println("Internacional: $30000");

        TipoEnvio tipo = entrada.elegir(
                TipoEnvio.values());

        String direccion = entrada.texto(
                tipo == TipoEnvio.RETIRO_SUCURSAL
                    ? "Direccion de la sucursal: "
                    : "Direccion de entrega: ");

        String provincia = entrada.texto("Provincia: ");

        String ciudad = entrada.texto("Ciudad: ");

        String codigoPostal = entrada.texto(
                "Codigo postal: ");

        String pais = tipo == TipoEnvio.INTERNACIONAL
                ? entrada.texto("Pais: ")
                : "Argentina";

        if (!entrada.confirmar(
                "Confirma el envio y su costo? (S/N): ")) {

            System.out.println("Operacion cancelada");
            return;
        }

        Envio envio = envioServicio.registrar(
                usuario,
                numeroOrden,
                tipo,
                direccion,
                provincia,
                ciudad,
                codigoPostal,
                pais);

        System.out.println(
                "\nEnvio registrado correctamente");

        mostrarDetalle(envio);
    }

    // CONSULTAR ENVIO

    private void consultarEnvio(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   EnvioNoEncontradoException,
                   PermisoDenegadoException {

        String codigo = entrada.texto(
                "Codigo de seguimiento: ");

        Envio envio = envioServicio.consultar(
                usuario, codigo);

        mostrarDetalle(envio);
    }

    // LISTAR ENVIOS

    private void listarEnvios(Usuario usuario)
            throws PermisoDenegadoException {

        System.out.println("\n=== LISTADO DE ENVIOS ===");

        entrada.mostrar(envioServicio.listar(usuario));
    }

    // ACTUALIZAR ESTADO

    private void actualizarEstado(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   EnvioNoEncontradoException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        String codigo = entrada.texto(
                "Codigo de seguimiento: ");

        Envio envio = envioServicio.consultar(
                usuario, codigo);

        mostrarDetalle(envio);

        EstadoEnvio nuevoEstado;

        if (usuario.getRol() == Rol.OPERADOR_VENTAS) {

            nuevoEstado = EstadoEnvio.PREPARACION;

        } else {

            EstadoEnvio[] estadosDisponibles = {
                    EstadoEnvio.PREPARACION,
                    EstadoEnvio.DESPACHADO,
                    EstadoEnvio.EN_TRANSITO,
                    EstadoEnvio.ENTREGADO,
                    EstadoEnvio.DEMORADO
            };

            nuevoEstado = entrada.elegir(
                    estadosDisponibles);
        }

        BigDecimal importeRecibido = null;

        if (nuevoEstado == EstadoEnvio.ENTREGADO) {

            importeRecibido = entrada.importe(
                    "Importe recibido (0 si ya estaba pagado): $");
        }

        if (!entrada.confirmar(
                "Confirma el cambio de estado? (S/N): ")) {

            System.out.println("Operacion cancelada");
            return;
        }

        envioServicio.actualizarEstado(
                usuario,
                codigo,
                nuevoEstado,
                importeRecibido);

        System.out.println(
                "Estado actualizado correctamente");
    }

    // MOSTRAR DETALLE

    private void mostrarDetalle(Envio envio) {

        System.out.println("\n=== DETALLE DEL ENVIO ===");

        System.out.println("Codigo de seguimiento: " +
                envio.getCodigoSeguimiento());

        System.out.println("Orden: " +
                envio.getNumeroOrden());

        System.out.println("Tipo: " +
                envio.getTipo());

        System.out.println("Estado: " +
                envio.getEstado());

        System.out.println("Direccion: " +
                envio.getDireccion());

        System.out.println("Provincia: " +
                envio.getProvincia());

        System.out.println("Ciudad: " +
                envio.getCiudad());

        System.out.println("Codigo postal: " +
                envio.getCodigoPostal());

        System.out.println("Pais: " +
                envio.getPais());

        System.out.println("Costo: $" +
                envio.getCosto());

        System.out.println("Fecha de creacion: " +
                envio.getFechaCreacion());

        System.out.println("Entrega estimada: " +
                envio.getFechaEstimada());
    }
}