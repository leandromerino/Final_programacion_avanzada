package principal;

import java.math.BigDecimal;
import java.util.Scanner;

import clases.Envio;
import clases.Usuario;

import enums.*;
import excepciones.*;
import servicios.EnvioServicio;

public class MenuEnvio {

    private final ValidacionMenu entrada;
    private final EnvioServicio envioServicio;

    public MenuEnvio(
            Scanner scanner,
            EnvioServicio envioServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.envioServicio = envioServicio;
    }

    public void iniciar(Usuario usuario) {

        boolean cliente =
                usuario.getRol() == Rol.CLIENTE;

        boolean operador =
                usuario.getRol() == Rol.OPERADOR_VENTAS;

        boolean logistica =
                usuario.getRol() == Rol.RESPONSABLE_LOGISTICA;

        if (!cliente && !operador && !logistica) {

            System.out.println(
                    "Error: No tiene permisos para gestionar envios.");

            return;
        }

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

            } else if (operador) {

                System.out.println("4. Pasar a preparacion");
            }

            System.out.println("0. Volver");

            if (cliente) {

                opcion = entrada.opcion(0, 1, 2, 3);

            } else if (operador) {

                opcion = entrada.opcion(0, 2, 3, 4);

            } else {

                opcion = entrada.opcion(0, 1, 2, 3, 4);
            }

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> registrarEnvio(usuario));

                case 2 -> entrada.ejecutar(
                        () -> mostrarDetalle(
                                seleccionarEnvio(usuario)));

                case 3 -> entrada.ejecutar(
                        () -> entrada.mostrar(
                                envioServicio.listar(usuario)));

                case 4 -> entrada.ejecutar(
                        () -> actualizarEstado(usuario));
            }

        } while (opcion != 0);
    }

    // REGISTRAR ENVIO

    private void registrarEnvio(Usuario usuario)
            throws Exception {

        String numeroOrden = entrada.textoObligatorio(
                "Numero de orden: ", "numero de orden");

        System.out.println("\n=== TIPOS DE ENVIO ===");
        System.out.println("Retiro en sucursal: $0");
        System.out.println("Estandar: $5000");
        System.out.println("Express: $10000");
        System.out.println("Internacional: $30000");

        TipoEnvio tipo = entrada.elegir(
                TipoEnvio.values());

        String direccion = entrada.textoObligatorio(
                tipo == TipoEnvio.RETIRO_SUCURSAL
                        ? "Direccion de la sucursal: "
                        : "Direccion de entrega: ",
                "direccion");

        String provincia = entrada.textoObligatorio(
                "Provincia: ", "provincia");

        String ciudad = entrada.textoObligatorio(
                "Ciudad: ", "ciudad");

        String codigoPostal = entrada.textoObligatorio(
                "Codigo postal: ", "codigo postal");

        String pais = tipo == TipoEnvio.INTERNACIONAL
                ? solicitarPaisInternacional()
                : "Argentina";

        if (!entrada.confirmar(
                "Confirma el envio y su costo? (S/N): ")) {

            System.out.println("Operacion cancelada.");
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

        System.out.println("Envio registrado correctamente.");

        mostrarDetalle(envio);
    }

    // VALIDAR PAIS INTERNACIONAL

    private String solicitarPaisInternacional() {

        while (true) {

            String pais = entrada.textoObligatorio(
                    "Pais de destino: ", "pais");

            if (!pais.equalsIgnoreCase("Argentina")) {

                return pais;
            }

            System.out.println(
                    "Error: Un envio internacional debe tener " +
                    "un pais de destino distinto de Argentina.");
        }
    }

    // SELECCIONAR ENVIO

    private Envio seleccionarEnvio(Usuario usuario)
            throws Exception {

        return entrada.campo(() -> {

            String codigo = entrada.textoObligatorio(
                    "Codigo de seguimiento: ",
                    "codigo de seguimiento");

            return envioServicio.consultar(usuario, codigo);
        });
    }

    // ACTUALIZAR ESTADO

    private void actualizarEstado(Usuario usuario)
            throws Exception {

        Envio envio = seleccionarEnvio(usuario);

        mostrarDetalle(envio);

        EstadoEnvio nuevoEstado;

        if (usuario.getRol() == Rol.OPERADOR_VENTAS) {

            if (envio.getEstado() != EstadoEnvio.PENDIENTE) {

                throw new DatosInvalidosException(
                        "Solo los envios pendientes pueden " +
                        "pasar a preparacion.");
            }

            nuevoEstado = EstadoEnvio.PREPARACION;

        } else {

            EstadoEnvio[] permitidos =
                    obtenerEstadosPermitidos(envio);

            if (permitidos.length == 0) {

                System.out.println(
                        "El envio se encuentra en un estado final " +
                        "y no puede modificarse.");

                return;
            }

            System.out.println("\n=== ESTADOS PERMITIDOS ===");

            nuevoEstado = entrada.elegir(permitidos);
        }

        while (true) {

            BigDecimal importeRecibido = null;

            if (nuevoEstado == EstadoEnvio.ENTREGADO) {

                importeRecibido = entrada.importe(
                        "Importe recibido (0 si ya estaba pagado): $");
            }

            if (!entrada.confirmar(
                    "Confirma el cambio de estado? (S/N): ")) {

                System.out.println("Operacion cancelada.");
                return;
            }

            try {

                envioServicio.actualizarEstado(
                        usuario,
                        envio.getCodigoSeguimiento(),
                        nuevoEstado,
                        importeRecibido);

                System.out.println(
                        "Estado actualizado correctamente.");

                return;

            } catch (PagoRechazadoException e) {

                entrada.mostrarError(e);

                System.out.println(
                        "Verifique el importe del pago contra entrega.");

                if (!entrada.confirmar(
                        "Desea ingresar nuevamente el importe? (S/N): ")) {

                    return;
                }
            }
        }
    }

    // ESTADOS PERMITIDOS SEGUN EL ENVIO

    private EstadoEnvio[] obtenerEstadosPermitidos(Envio envio) {

        return switch (envio.getEstado()) {

            case PENDIENTE -> new EstadoEnvio[] {
                    EstadoEnvio.PREPARACION
            };

            case PREPARACION -> envio.getTipo() ==
                    TipoEnvio.RETIRO_SUCURSAL

                    ? new EstadoEnvio[] {
                            EstadoEnvio.ENTREGADO
                    }

                    : new EstadoEnvio[] {
                            EstadoEnvio.DESPACHADO
                    };

            case DESPACHADO -> new EstadoEnvio[] {
                    EstadoEnvio.EN_TRANSITO
            };

            case EN_TRANSITO -> new EstadoEnvio[] {
                    EstadoEnvio.ENTREGADO,
                    EstadoEnvio.DEMORADO
            };

            case DEMORADO -> new EstadoEnvio[] {
                    EstadoEnvio.EN_TRANSITO,
                    EstadoEnvio.ENTREGADO
            };

            default -> new EstadoEnvio[0];
        };
    }

    // MOSTRAR DETALLE

    private void mostrarDetalle(Envio envio) {

        System.out.println("\n=== DETALLE DEL ENVIO ===");

        System.out.println("Codigo: " +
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