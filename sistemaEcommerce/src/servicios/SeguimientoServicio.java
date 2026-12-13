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

    // INFORMACION COMPLETA DEL SEGUIMIENTO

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
                    "La orden pertenece a otro cliente");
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
                    "El codigo de seguimiento es obligatorio");
        }

        Envio envio = envioDAO.buscarPorCodigo(
                codigoSeguimiento.trim());

        if (envio == null) {

            throw new EnvioNoEncontradoException(
                    "No se encontro el envio");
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
                    "Solo ventas puede confirmar entregas digitales");
        }

        OrdenCompra orden = obtenerOrden(numeroOrden);

        if (orden.requiereEnvio()) {

            throw new DatosInvalidosException(
                    "La orden requiere una entrega fisica");
        }

        if (orden.getEstado() != EstadoOrden.PAGADA) {

            throw new DatosInvalidosException(
                    "La orden debe estar pagada");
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

    // VALIDAR USUARIO ACTIVO

    private Usuario validarUsuario(Usuario usuario)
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

    // VALIDAR PERMISO DE CONSULTA

    private void validarPermisoConsulta(Usuario usuario)
            throws PermisoDenegadoException {

        if (!Set.of(
                Rol.CLIENTE,
                Rol.OPERADOR_VENTAS,
                Rol.RESPONSABLE_LOGISTICA
                ).contains(usuario.getRol())) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para consultar el seguimiento");
        }
    }
}