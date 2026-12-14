package servicios;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

import clases.*;
import dao.*;
import enums.*;
import excepciones.*;

import interfaces.ProcesadorPago;
import pagos.*;

public class PagoServicio {

    private final PagoDAO pagoDAO;
    private final UsuarioDAO usuarioDAO;
    private final OrdenServicio ordenServicio;
    private final EnvioDAO envioDAO;

    public PagoServicio(
            PagoDAO pagoDAO,
            UsuarioDAO usuarioDAO,
            OrdenServicio ordenServicio,
            EnvioDAO envioDAO) {

        this.pagoDAO = pagoDAO;
        this.usuarioDAO = usuarioDAO;
        this.ordenServicio = ordenServicio;
        this.envioDAO = envioDAO;
    }

    // TARJETA DE CREDITO

    public Pago pagarConTarjetaCredito(
            Usuario usuario,
            String numeroOrden,
            double limiteDisponible,
            int cuotas)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        ProcesadorPago procesador =
                new PagoTarjetaCredito(limiteDisponible, cuotas);

        return procesarPago(
                usuario,
                numeroOrden,
                TipoPago.TARJETA_CREDITO,
                procesador);
    }

    // TARJETA DE DEBITO

    public Pago pagarConTarjetaDebito(
            Usuario usuario,
            String numeroOrden,
            double saldoDisponible)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        ProcesadorPago procesador =
                new PagoTarjetaDebito(saldoDisponible);

        return procesarPago(
                usuario,
                numeroOrden,
                TipoPago.TARJETA_DEBITO,
                procesador);
    }

    // TRANSFERENCIA BANCARIA

    public Pago pagarConTransferencia(
            Usuario usuario,
            String numeroOrden,
            double importeTransferido,
            boolean acreditada)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        ProcesadorPago procesador =
                new PagoTransferencia(
                        importeTransferido, acreditada);

        return procesarPago(
                usuario,
                numeroOrden,
                TipoPago.TRANSFERENCIA_BANCARIA,
                procesador);
    }

    // BILLETERA VIRTUAL

    public Pago pagarConBilleteraVirtual(
            Usuario usuario,
            String numeroOrden,
            double saldoDisponible,
            boolean habilitada)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        ProcesadorPago procesador =
                new PagoBilleteraVirtual(
                        saldoDisponible, habilitada);

        return procesarPago(
                usuario,
                numeroOrden,
                TipoPago.BILLETERA_VIRTUAL,
                procesador);
    }

    // REGISTRAR PAGO CONTRA ENTREGA

    public Pago registrarContraEntrega(
            Usuario usuario,
            String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        OrdenCompra orden = obtenerOrdenPendiente(
                usuario, numeroOrden);

        if (!orden.requiereEnvio()) {

            throw new DatosInvalidosException(
                    "El pago contra entrega solo esta disponible " +
                    "para compras con envio fisico.");
        }

        Pago pago = new Pago(
                orden.getNumero(),
                TipoPago.CONTRA_ENTREGA,
                calcularTotal(orden, true),
                LocalDateTime.now(),
                EstadoPago.PENDIENTE
        );

        pagoDAO.registrarResultado(
                pago, usuario.getId());

        return pago;
    }

    // PROCESAR PAGO MEDIANTE STRATEGY

    private Pago procesarPago(
            Usuario usuario,
            String numeroOrden,
            TipoPago tipoPago,
            ProcesadorPago procesador)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        OrdenCompra orden = obtenerOrdenPendiente(
                usuario, numeroOrden);

        BigDecimal monto = calcularTotal(orden, true);

        double importe = monto.doubleValue();

        if (!Double.isFinite(importe) ||
                importe <= 0 ||
                BigDecimal.valueOf(importe)
                        .compareTo(monto) != 0) {

            throw new DatosInvalidosException(
                    "El importe no puede procesarse correctamente.");
        }

        // POLIMORFISMO

        boolean aprobado =
                procesador.procesarPago(importe);

        Pago pago = new Pago(
                orden.getNumero(),
                tipoPago,
                monto,
                LocalDateTime.now(),
                aprobado
                        ? EstadoPago.APROBADO
                        : EstadoPago.RECHAZADO
        );

        pagoDAO.registrarResultado(
                pago, usuario.getId());

        if (!aprobado) {

            throw new PagoRechazadoException(
                    "El pago fue rechazado. " +
                    "Verifique los datos del medio de pago " +
                    "y vuelva a intentarlo.");
        }

        return pago;
    }

    // CALCULAR TOTAL CON ENVIO

    private BigDecimal calcularTotal(
            OrdenCompra orden,
            boolean paraPagar)
            throws DatosInvalidosException {

        Envio envio = envioDAO.buscarPorOrden(
                orden.getNumero());

        if (orden.requiereEnvio()) {

            if (envio == null) {

                throw new DatosInvalidosException(
                        "La orden todavia no tiene un envio registrado. " +
                        "Ingrese al modulo de envios antes de pagar.");
            }

            if (envio.estaCancelado()) {

                throw new DatosInvalidosException(
                        "El envio asociado a la orden esta cancelado.");
            }

            if (paraPagar &&
                    envio.getEstado() != EstadoEnvio.PENDIENTE) {

                throw new DatosInvalidosException(
                        "El envio no se encuentra pendiente.");
            }
        }

        BigDecimal costoEnvio = envio == null
                ? BigDecimal.ZERO
                : envio.getCosto();

        BigDecimal total = orden.calcularTotal()
                .add(costoEnvio);

        try {

            total.movePointRight(2).longValueExact();

        } catch (ArithmeticException e) {

            throw new DatosInvalidosException(
                    "El importe total supera el limite permitido.");
        }

        return total;
    }

    // CONSULTAR TOTAL DE UNA ORDEN

    public BigDecimal consultarTotal(
            Usuario usuario,
            String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        validarUsuarioPago(usuario);

        OrdenCompra orden =
                ordenServicio.buscarPorNumero(
                        usuario, numeroOrden);

        return calcularTotal(orden, false);
    }

    // CONSULTAR TOTAL PENDIENTE DE PAGO

    public BigDecimal consultarTotalPendiente(
            Usuario usuario,
            String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        OrdenCompra orden = obtenerOrdenPendiente(
                usuario, numeroOrden);

        return calcularTotal(orden, true);
    }

    // CONSULTAR PAGO

    public Pago consultarPago(
            Usuario usuario,
            String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        validarUsuarioPago(usuario);

        OrdenCompra orden =
                ordenServicio.buscarPorNumero(
                        usuario, numeroOrden);

        return pagoDAO.buscarPorOrden(
                orden.getNumero());
    }

    // LISTAR TODOS LOS PAGOS

    public List<Pago> listarPagos(Usuario operador)
            throws PermisoDenegadoException {

        Usuario actual = validarUsuarioPago(operador);

        if (actual.getRol() != Rol.OPERADOR_VENTAS) {

            throw new PermisoDenegadoException(
                    "Solo el operador de ventas puede " +
                    "consultar todos los pagos.");
        }

        return pagoDAO.obtenerTodos();
    }

    // LISTAR ORDENES SEGUN EL ROL

    public List<OrdenCompra> listarOrdenes(Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = validarUsuarioPago(usuario);

        if (actual.getRol() == Rol.CLIENTE) {

            return ordenServicio.listarMisOrdenes(actual);
        }

        return ordenServicio.listarTodas(actual);
    }

    // LISTAR ORDENES PENDIENTES DE PAGO

    public List<OrdenCompra> listarOrdenesPendientes(
            Usuario usuario)
            throws PermisoDenegadoException {

        List<OrdenCompra> ordenes =
                listarOrdenes(usuario);

        List<OrdenCompra> pendientes =
                new ArrayList<>();

        for (OrdenCompra orden : ordenes) {

            if (orden.getEstado() != EstadoOrden.CREADA &&
                    orden.getEstado() != EstadoOrden.PENDIENTE_PAGO) {

                continue;
            }

            Pago pago = pagoDAO.buscarPorOrden(
                    orden.getNumero());

            if (pago == null ||
                    pago.getEstado() == EstadoPago.RECHAZADO) {

                pendientes.add(orden);
            }
        }

        return pendientes;
    }

    // OBTENER ORDEN PENDIENTE

    private OrdenCompra obtenerOrdenPendiente(
            Usuario usuario,
            String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        Usuario actual = validarUsuarioPago(usuario);

        OrdenCompra orden =
                ordenServicio.buscarPorNumero(
                        actual, numeroOrden);

        if (actual.getRol() == Rol.CLIENTE &&
                orden.getClienteId() != actual.getId()) {

            throw new PermisoDenegadoException(
                    "No puede pagar una orden de otro cliente.");
        }

        if (orden.getEstado() != EstadoOrden.CREADA &&
                orden.getEstado() != EstadoOrden.PENDIENTE_PAGO) {

            throw new DatosInvalidosException(
                    "La orden no puede pagarse porque se encuentra " +
                    "en estado " + orden.getEstado() + ".");
        }

        Pago pago = pagoDAO.buscarPorOrden(
                orden.getNumero());

        if (pago != null &&
                pago.getEstado() != EstadoPago.RECHAZADO) {

            throw new DatosInvalidosException(
                    "La orden ya tiene un pago registrado " +
                    "con estado " + pago.getEstado() + ".");
        }

        return orden;
    }

    // VALIDAR USUARIO HABILITADO PARA PAGAR

    private Usuario validarUsuarioPago(Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = usuario == null
                ? null
                : usuarioDAO.buscarPorId(usuario.getId());

        if (actual == null ||
                actual.getEstado() != EstadoUsuario.ACTIVO) {

            throw new PermisoDenegadoException(
                    "El usuario no se encuentra habilitado.");
        }

        if (actual.getRol() != Rol.CLIENTE &&
                actual.getRol() != Rol.OPERADOR_VENTAS) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para realizar pagos.");
        }

        return actual;
    }
}