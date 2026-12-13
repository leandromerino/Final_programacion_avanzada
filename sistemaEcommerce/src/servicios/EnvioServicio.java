package servicios;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import clases.*;
import dao.*;
import enums.*;
import excepciones.*;

public class EnvioServicio {

    private final EnvioDAO envioDAO;
    private final OrdenDAO ordenDAO;
    private final UsuarioDAO usuarioDAO;

    public EnvioServicio(EnvioDAO envioDAO,
                         OrdenDAO ordenDAO,
                         UsuarioDAO usuarioDAO) {

        this.envioDAO = envioDAO;
        this.ordenDAO = ordenDAO;
        this.usuarioDAO = usuarioDAO;
    }

    // REGISTRAR ENVIO

    public Envio registrar(Usuario usuario,
                          String numeroOrden,
                          TipoEnvio tipo,
                          String direccion,
                          String provincia,
                          String ciudad,
                          String codigoPostal,
                          String pais)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        Usuario actual = validarUsuarioActivo(usuario);

        if (actual.getRol() != Rol.CLIENTE &&
                actual.getRol() != Rol.RESPONSABLE_LOGISTICA) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para registrar envios");
        }

        OrdenCompra orden = obtenerOrden(numeroOrden);

        if (actual.getRol() == Rol.CLIENTE &&
                orden.getClienteId() != actual.getId()) {

            throw new PermisoDenegadoException(
                    "La orden pertenece a otro cliente");
        }

        if (!orden.requiereEnvio()) {

            throw new DatosInvalidosException(
                    "La orden no requiere envio");
        }

        if (tipo == null || pais == null || pais.isBlank()) {

            throw new DatosInvalidosException(
                    "El tipo de envio y el pais son obligatorios");
        }

        boolean argentina =
                pais.trim().equalsIgnoreCase("Argentina");

        if (tipo == TipoEnvio.INTERNACIONAL && argentina ||
                tipo != TipoEnvio.INTERNACIONAL && !argentina) {

            throw new DatosInvalidosException(
                    "El tipo de envio no coincide con el pais");
        }

        BigDecimal costo = calcularCosto(tipo);

        int dias = calcularDiasEntrega(tipo);

        LocalDateTime fecha = LocalDateTime.now();

        Envio envio;

        try {

            envio = new Envio(
                    generarCodigoSeguimiento(),
                    orden.getNumero(),
                    direccion,
                    provincia,
                    ciudad,
                    codigoPostal,
                    pais.trim(),
                    tipo,
                    EstadoEnvio.PENDIENTE,
                    costo,
                    fecha,
                    fecha.toLocalDate().plusDays(dias)
            );

        } catch (IllegalArgumentException e) {

            throw new DatosInvalidosException(e.getMessage());
        }

        envioDAO.registrar(envio, actual.getId());

        return envio;
    }

    // CALCULAR COSTO

    private BigDecimal calcularCosto(TipoEnvio tipo) {

        return switch (tipo) {

            case RETIRO_SUCURSAL -> BigDecimal.ZERO;
            case ESTANDAR -> BigDecimal.valueOf(5000);
            case EXPRESS -> BigDecimal.valueOf(10000);
            case INTERNACIONAL -> BigDecimal.valueOf(30000);
        };
    }

    // CALCULAR DIAS DE ENTREGA

    private int calcularDiasEntrega(TipoEnvio tipo) {

        return switch (tipo) {

            case RETIRO_SUCURSAL -> 1;
            case ESTANDAR -> 5;
            case EXPRESS -> 2;
            case INTERNACIONAL -> 15;
        };
    }

    // CONSULTAR ENVIO

    public Envio consultar(Usuario usuario,
                          String codigoSeguimiento)
            throws PermisoDenegadoException,
                   DatosInvalidosException,
                   EnvioNoEncontradoException,
                   OrdenNoEncontradaException {

        Usuario actual = validarUsuarioActivo(usuario);

        validarPermisoConsulta(actual);

        if (codigoSeguimiento == null ||
                codigoSeguimiento.isBlank()) {

            throw new DatosInvalidosException(
                    "El codigo de seguimiento es obligatorio");
        }

        Envio envio = envioDAO.buscarPorCodigo(
                codigoSeguimiento.trim());

        if (envio == null) {

            throw new EnvioNoEncontradoException(
                    "No se encontro el envio");
        }

        if (actual.getRol() == Rol.CLIENTE &&
                obtenerOrden(envio.getNumeroOrden())
                        .getClienteId() != actual.getId()) {

            throw new PermisoDenegadoException(
                    "El envio pertenece a otro cliente");
        }

        return envio;
    }

    // LISTAR ENVIOS

    public List<Envio> listar(Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = validarUsuarioActivo(usuario);

        validarPermisoConsulta(actual);

        if (actual.getRol() == Rol.CLIENTE) {

            return envioDAO.listarPorCliente(
                    actual.getId());
        }

        return envioDAO.obtenerTodos();
    }

    // ACTUALIZAR ESTADO

    public void actualizarEstado(
            Usuario usuario,
            String codigoSeguimiento,
            EstadoEnvio nuevoEstado,
            BigDecimal importeRecibido)
            throws PermisoDenegadoException,
                   EnvioNoEncontradoException,
                   DatosInvalidosException,
                   PagoRechazadoException {

        Usuario actual = validarUsuarioActivo(usuario);

        if (actual.getRol() != Rol.RESPONSABLE_LOGISTICA &&
                !(actual.getRol() == Rol.OPERADOR_VENTAS &&
                  nuevoEstado == EstadoEnvio.PREPARACION)) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para actualizar el envio");
        }

        envioDAO.actualizarEstado(
                codigoSeguimiento == null
                        ? null : codigoSeguimiento.trim(),
                nuevoEstado,
                actual.getId(),
                importeRecibido);
    }

    // OBTENER ORDEN

    private OrdenCompra obtenerOrden(String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException {

        if (numeroOrden == null || numeroOrden.isBlank()) {

            throw new DatosInvalidosException(
                    "El numero de orden es obligatorio");
        }

        OrdenCompra orden = ordenDAO.buscarPorNumero(
                numeroOrden.trim());

        if (orden == null) {

            throw new OrdenNoEncontradaException(
                    "No se encontro la orden");
        }

        return orden;
    }

    // GENERAR CODIGO DE SEGUIMIENTO

    private String generarCodigoSeguimiento() {

        return "ENV-" + UUID.randomUUID()
                .toString()
                .toUpperCase(Locale.ROOT);
    }

    // VALIDAR USUARIO ACTIVO

    private Usuario validarUsuarioActivo(Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = usuario == null
                ? null
                : usuarioDAO.buscarPorId(usuario.getId());

        if (actual == null ||
                actual.getEstado() != EstadoUsuario.ACTIVO) {

            throw new PermisoDenegadoException(
                    "El usuario no se encuentra habilitado");
        }

        return actual;
    }

    // VALIDAR PERMISOS DE CONSULTA

    private void validarPermisoConsulta(Usuario usuario)
            throws PermisoDenegadoException {

        if (!Set.of(
                Rol.CLIENTE,
                Rol.OPERADOR_VENTAS,
                Rol.RESPONSABLE_LOGISTICA
                ).contains(usuario.getRol())) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para consultar envios");
        }
    }
}