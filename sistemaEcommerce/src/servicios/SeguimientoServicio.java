package servicios;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import clases.*;
import dao.*;
import enums.*;
import excepciones.*;

public class SeguimientoServicio {

    private final SeguimientoDAO seguimientoDAO;
    private final OrdenDAO ordenDAO;
    private final EnvioDAO envioDAO;
    private final PagoDAO pagoDAO;
    private final UsuarioDAO usuarioDAO;

    public SeguimientoServicio(
            SeguimientoDAO seguimientoDAO,
            OrdenDAO ordenDAO,
            EnvioDAO envioDAO,
            PagoDAO pagoDAO,
            UsuarioDAO usuarioDAO) {

        this.seguimientoDAO = seguimientoDAO;
        this.ordenDAO = ordenDAO;
        this.envioDAO = envioDAO;
        this.pagoDAO = pagoDAO;
        this.usuarioDAO = usuarioDAO;
    }

    // DETALLE COMPLETO DEL SEGUIMIENTO

    public record DetalleSeguimiento(
            OrdenCompra orden,
            Envio envio,
            Pago pago,
            List<EventoEstado> historial) {

        public DetalleSeguimiento {

            historial = List.copyOf(historial);
        }

        public BigDecimal calcularTotal() {

            BigDecimal costoEnvio = envio == null
                    ? BigDecimal.ZERO
                    : envio.getCosto();

            return orden.calcularTotal().add(costoEnvio);
        }
    }

    // LISTAR ORDENES DISPONIBLES

    public List<OrdenCompra> listarOrdenes(Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = validarUsuario(usuario);

        validarPermisoConsulta(actual);

        if (actual.getRol() == Rol.CLIENTE) {

            return ordenDAO.listarPorCliente(actual.getId());
        }

        return ordenDAO.obtenerTodos();
    }

    // LISTAR ENVIOS DISPONIBLES

    public List<Envio> listarEnvios(Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = validarUsuario(usuario);

        validarPermisoConsulta(actual);

        if (actual.getRol() == Rol.CLIENTE) {

            return envioDAO.listarPorCliente(actual.getId());
        }

        return envioDAO.obtenerTodos();
    }

    // LISTAR ENTREGAS DIGITALES PENDIENTES

    public List<OrdenCompra> listarEntregasDigitales(
            Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = validarUsuario(usuario);

        if (actual.getRol() != Rol.OPERADOR_VENTAS) {

            throw new PermisoDenegadoException(
                    "Solo ventas puede confirmar entregas digitales.");
        }

        return ordenDAO.obtenerTodos()
                .stream()
                .filter(orden -> !orden.getItems().isEmpty())
                .filter(orden -> !orden.requiereEnvio())
                .filter(orden ->
                        orden.getEstado() == EstadoOrden.PAGADA)
                .filter(orden ->
                        envioDAO.buscarPorOrden(
                                orden.getNumero()) == null)
                .filter(orden -> {

                    Pago pago = pagoDAO.buscarPorOrden(
                            orden.getNumero());

                    return pago != null &&
                           pago.estaAprobado() &&
                           pago.getMonto().compareTo(
                                   orden.calcularTotal()) == 0;
                })
                .toList();
    }

    // CONSULTAR POR NUMERO DE ORDEN

    public DetalleSeguimiento consultarPorOrden(
            Usuario usuario, String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        Usuario actual = validarUsuario(usuario);

        validarPermisoConsulta(actual);

        OrdenCompra orden = obtenerOrden(numeroOrden);

        if (actual.getRol() == Rol.CLIENTE &&
                orden.getClienteId() != actual.getId()) {

            throw new PermisoDenegadoException(
                    "La orden pertenece a otro cliente.");
        }

        Envio envio = envioDAO.buscarPorOrden(
                orden.getNumero());

        Pago pago = pagoDAO.buscarPorOrden(
                orden.getNumero());

        List<EventoEstado> historial =
                seguimientoDAO.obtenerHistorial(
                        orden.getNumero());

        return new DetalleSeguimiento(
                orden, envio, pago, historial);
    }

    // CONSULTAR POR CODIGO DE SEGUIMIENTO

    public DetalleSeguimiento consultarPorCodigo(
            Usuario usuario, String codigoSeguimiento)
            throws DatosInvalidosException,
                   EnvioNoEncontradoException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        Usuario actual = validarUsuario(usuario);

        validarPermisoConsulta(actual);

        if (codigoSeguimiento == null ||
                codigoSeguimiento.isBlank()) {

            throw new DatosInvalidosException(
                    "El codigo de seguimiento es obligatorio.");
        }

        Envio envio = envioDAO.buscarPorCodigo(
                codigoSeguimiento.trim());

        if (envio == null) {

            throw new EnvioNoEncontradoException(
                    "No se encontro el envio ingresado.");
        }

        return consultarPorOrden(
                actual, envio.getNumeroOrden());
    }

    // CONFIRMAR ENTREGA DIGITAL

    public void confirmarEntregaDigital(
            Usuario usuario, String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        Usuario actual = validarUsuario(usuario);

        if (actual.getRol() != Rol.OPERADOR_VENTAS) {

            throw new PermisoDenegadoException(
                    "Solo ventas puede confirmar entregas digitales.");
        }

        OrdenCompra orden = obtenerOrden(numeroOrden);

        if (orden.getItems().isEmpty()) {

            throw new DatosInvalidosException(
                    "La orden no contiene productos.");
        }

        if (orden.requiereEnvio() ||
                envioDAO.buscarPorOrden(orden.getNumero()) != null) {

            throw new DatosInvalidosException(
                    "La orden requiere una gestion de entrega fisica.");
        }

        if (orden.getEstado() == EstadoOrden.ENTREGADA) {

            throw new DatosInvalidosException(
                    "La entrega digital ya fue confirmada.");
        }

        if (orden.getEstado() != EstadoOrden.PAGADA) {

            throw new DatosInvalidosException(
                    "La orden debe encontrarse en estado PAGADA.");
        }

        Pago pago = pagoDAO.buscarPorOrden(
                orden.getNumero());

        if (pago == null || !pago.estaAprobado()) {

            throw new DatosInvalidosException(
                    "La orden no tiene un pago aprobado.");
        }

        if (pago.getMonto().compareTo(
                orden.calcularTotal()) != 0) {

            throw new DatosInvalidosException(
                    "El importe del pago no coincide con la orden.");
        }

        seguimientoDAO.confirmarEntregaDigital(
                orden.getNumero(), actual.getId());
    }

    // OBTENER ORDEN

    private OrdenCompra obtenerOrden(String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException {

        if (numeroOrden == null ||
                numeroOrden.isBlank()) {

            throw new DatosInvalidosException(
                    "El numero de orden es obligatorio.");
        }

        OrdenCompra orden = ordenDAO.buscarPorNumero(
                numeroOrden.trim());

        if (orden == null) {

            throw new OrdenNoEncontradaException(
                    "No existe una orden con el numero ingresado.");
        }

        return orden;
    }

    // VALIDAR USUARIO ACTIVO

    private Usuario validarUsuario(Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = usuario == null
                ? null
                : usuarioDAO.buscarPorId(usuario.getId());

        if (actual == null ||
                actual.getEstado() != EstadoUsuario.ACTIVO) {

            throw new PermisoDenegadoException(
                    "El usuario no se encuentra habilitado.");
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
                    "No tiene permisos para consultar el seguimiento.");
        }
    }
}