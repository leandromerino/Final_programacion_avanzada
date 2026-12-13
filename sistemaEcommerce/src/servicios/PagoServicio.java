package servicios;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    public PagoServicio(PagoDAO pagoDAO,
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
            Usuario operador, String numeroOrden,
            double limiteDisponible, int cuotas)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        ProcesadorPago procesador =
                new PagoTarjetaCredito(limiteDisponible, cuotas);

        return procesarPago(
                operador, numeroOrden,
                TipoPago.TARJETA_CREDITO, procesador);
    }

    // TARJETA DE DEBITO

    public Pago pagarConTarjetaDebito(
            Usuario operador, String numeroOrden,
            double saldoDisponible)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        ProcesadorPago procesador =
                new PagoTarjetaDebito(saldoDisponible);

        return procesarPago(
                operador, numeroOrden,
                TipoPago.TARJETA_DEBITO, procesador);
    }

    // TRANSFERENCIA BANCARIA

    public Pago pagarConTransferencia(
            Usuario operador, String numeroOrden,
            double importeTransferido, boolean acreditada)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        ProcesadorPago procesador =
                new PagoTransferencia(
                        importeTransferido, acreditada);

        return procesarPago(
                operador, numeroOrden,
                TipoPago.TRANSFERENCIA_BANCARIA, procesador);
    }

    // BILLETERA VIRTUAL

    public Pago pagarConBilleteraVirtual(
            Usuario operador, String numeroOrden,
            double saldoDisponible, boolean habilitada)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        ProcesadorPago procesador =
                new PagoBilleteraVirtual(
                        saldoDisponible, habilitada);

        return procesarPago(
                operador, numeroOrden,
                TipoPago.BILLETERA_VIRTUAL, procesador);
    }

    // PAGO CONTRA ENTREGA

    public Pago registrarContraEntrega(
            Usuario operador, String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        OrdenCompra orden = obtenerOrdenPendiente(
                operador, numeroOrden);

        if (!orden.requiereEnvio()) {

            throw new DatosInvalidosException(
                    "El pago contra entrega requiere productos fisicos");
        }

        Pago pago = new Pago(
                orden.getNumero(),
                TipoPago.CONTRA_ENTREGA,
                calcularTotal(orden),
                LocalDateTime.now(),
                EstadoPago.PENDIENTE
        );

        pagoDAO.registrarResultado(
                pago, operador.getId());

        return pago;
    }

    // PROCESAR PAGO MEDIANTE STRATEGY

    private Pago procesarPago(
            Usuario operador,
            String numeroOrden,
            TipoPago tipoPago,
            ProcesadorPago procesador)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException,
                   PagoRechazadoException {

        OrdenCompra orden = obtenerOrdenPendiente(
                operador, numeroOrden);

        BigDecimal monto = calcularTotal(orden);

        double importe = monto.doubleValue();

        if (!Double.isFinite(importe) ||
                importe <= 0 ||
                BigDecimal.valueOf(importe)
                          .compareTo(monto) != 0) {

            throw new DatosInvalidosException(
                    "El importe no puede procesarse correctamente");
        }

        boolean aprobado = procesador.procesarPago(importe);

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
                pago, operador.getId());

        if (!aprobado) {

            throw new PagoRechazadoException(
                    "Pago rechazado. Puede intentar nuevamente");
        }

        return pago;
    }

    // CALCULAR TOTAL CON ENVIO

    private BigDecimal calcularTotal(OrdenCompra orden)
            throws DatosInvalidosException {

        Envio envio = envioDAO.buscarPorOrden(
                orden.getNumero());

        if (orden.requiereEnvio() &&
                (envio == null || envio.estaCancelado())) {

            throw new DatosInvalidosException(
                    "Debe registrar un envio antes de pagar");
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
                    "El total supera el importe permitido");
        }

        return total;
    }

    // CONSULTAR TOTAL A PAGAR

    public BigDecimal consultarTotal(
            Usuario usuario, String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        OrdenCompra orden = ordenServicio.buscarPorNumero(
                usuario, numeroOrden);

        return calcularTotal(orden);
    }

    // CONSULTAR PAGO

    public Pago consultarPago(
            Usuario usuario, String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        OrdenCompra orden = ordenServicio.buscarPorNumero(
                usuario, numeroOrden);

        return pagoDAO.buscarPorOrden(
                orden.getNumero());
    }

    // LISTAR PAGOS

    public List<Pago> listarPagos(Usuario operador)
            throws PermisoDenegadoException {

        validarOperador(operador);

        return pagoDAO.obtenerTodos();
    }

    // OBTENER ORDEN PENDIENTE

    private OrdenCompra obtenerOrdenPendiente(
            Usuario operador, String numeroOrden)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        validarOperador(operador);

        OrdenCompra orden = ordenServicio.buscarPorNumero(
                operador, numeroOrden);

        if (orden.getEstado() != EstadoOrden.CREADA &&
                orden.getEstado() != EstadoOrden.PENDIENTE_PAGO) {

            throw new DatosInvalidosException(
                    "La orden no se encuentra pendiente de pago");
        }

        Pago pago = pagoDAO.buscarPorOrden(
                orden.getNumero());

        if (pago != null &&
                pago.getEstado() != EstadoPago.RECHAZADO) {

            throw new DatosInvalidosException(
                    "La orden ya tiene un pago registrado");
        }

        return orden;
    }

    // VALIDAR OPERADOR

    private void validarOperador(Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = usuario == null
                ? null
                : usuarioDAO.buscarPorId(usuario.getId());

        if (actual == null ||
                actual.getRol() != Rol.OPERADOR_VENTAS ||
                actual.getEstado() != EstadoUsuario.ACTIVO) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para procesar pagos");
        }
    }
}