package servicios;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import clases.Carrito;
import clases.ItemCarrito;
import clases.ItemOrden;
import clases.OrdenCompra;
import clases.Usuario;

import dao.OrdenDAO;
import dao.UsuarioDAO;

import enums.EstadoOrden;
import enums.EstadoUsuario;
import enums.Rol;

import excepciones.CarritoVacioException;
import excepciones.DatosInvalidosException;
import excepciones.OrdenNoEncontradaException;
import excepciones.ProductoNoEncontradoException;
import excepciones.StockInsuficienteException;
import excepciones.PermisoDenegadoException;

public class OrdenServicio {

    private final OrdenDAO ordenDAO;
    private final UsuarioDAO usuarioDAO;
    private final CarritoServicio carritoServicio;

    public OrdenServicio(OrdenDAO ordenDAO,
                         UsuarioDAO usuarioDAO,
                         CarritoServicio carritoServicio) {

        this.ordenDAO = ordenDAO;
        this.usuarioDAO = usuarioDAO;
        this.carritoServicio = carritoServicio;
    }

    // CONFIRMAR COMPRA

    public OrdenCompra confirmarCompra(Usuario cliente)
            throws CarritoVacioException,
                   DatosInvalidosException,
                   ProductoNoEncontradoException,
                   StockInsuficienteException,
                   PermisoDenegadoException {

        validarCliente(cliente);

        Carrito carrito =
                carritoServicio.validarCarritoParaCompra(cliente);

        List<ItemOrden> items = new ArrayList<>();

        for (ItemCarrito itemCarrito : carrito.getItems()) {

            ItemOrden itemOrden = new ItemOrden(itemCarrito);

            items.add(itemOrden);
        }

        String numero = generarNumeroOrden();

        OrdenCompra orden = new OrdenCompra(
                numero,
                cliente.getId(),
                LocalDateTime.now(),
                items,
                EstadoOrden.PENDIENTE_PAGO
        );

        ordenDAO.crearDesdeCarrito(orden);

        return orden;
    }

    // CANCELAR ORDEN

    public void cancelarOrden(Usuario usuario, String numero)
            throws OrdenNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        OrdenCompra orden = buscarPorNumero(usuario, numero);

        if (orden.getEstado() != EstadoOrden.CREADA &&
                orden.getEstado() != EstadoOrden.PENDIENTE_PAGO) {

            throw new DatosInvalidosException(
                    "No se puede cancelar una orden en estado " +
                    orden.getEstado());
        }

        ordenDAO.cancelarOrden(
                orden.getNumero(), usuario.getId());
    }

    // BUSCAR ORDEN POR NUMERO

    public OrdenCompra buscarPorNumero(
            Usuario usuario, String numero)
            throws OrdenNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        Usuario actual = validarUsuarioActivo(usuario);

        if (actual.getRol() != Rol.CLIENTE &&
                actual.getRol() != Rol.OPERADOR_VENTAS) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para consultar ordenes");
        }

        OrdenCompra orden = obtenerOrden(numero);

        if (actual.getRol() == Rol.CLIENTE &&
                orden.getClienteId() != actual.getId()) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para consultar esta orden");
        }

        return orden;
    }

    // LISTAR MIS ORDENES

    public List<OrdenCompra> listarMisOrdenes(Usuario cliente)
            throws PermisoDenegadoException {

        validarCliente(cliente);

        return ordenDAO.listarPorCliente(cliente.getId());
    }

    // LISTAR TODAS LAS ORDENES

    public List<OrdenCompra> listarTodas(Usuario operador)
            throws PermisoDenegadoException {

        validarOperador(operador);

        return ordenDAO.obtenerTodos();
    }

    // LISTAR ORDENES POR ESTADO

    public List<OrdenCompra> listarPorEstado(
            Usuario operador, EstadoOrden estado)
            throws PermisoDenegadoException,
                   DatosInvalidosException {

        validarOperador(operador);

        if (estado == null) {

            throw new DatosInvalidosException(
                    "Debe seleccionar un estado");
        }

        List<OrdenCompra> ordenes = ordenDAO.obtenerTodos();

        List<OrdenCompra> resultado = new ArrayList<>();

        for (OrdenCompra orden : ordenes) {

            if (orden.getEstado() == estado) {

                resultado.add(orden);
            }
        }

        return resultado;
    }

    // OBTENER ORDEN

    private OrdenCompra obtenerOrden(String numero)
            throws OrdenNoEncontradaException,
                   DatosInvalidosException {

        if (numero == null || numero.isBlank()) {

            throw new DatosInvalidosException(
                    "El numero de orden es obligatorio");
        }

        OrdenCompra orden = ordenDAO.buscarPorNumero(
                numero.trim().toUpperCase(Locale.ROOT));

        if (orden == null) {

            throw new OrdenNoEncontradaException(
                    "No se encontro la orden: " + numero);
        }

        return orden;
    }

    // GENERAR NUMERO UNICO DE ORDEN

    private String generarNumeroOrden() {

        return "ORD-" + UUID.randomUUID()
                .toString()
                .toUpperCase(Locale.ROOT);
    }

    // VALIDAR CLIENTE

    private void validarCliente(Usuario cliente)
            throws PermisoDenegadoException {

        Usuario actual = validarUsuarioActivo(cliente);

        if (actual.getRol() != Rol.CLIENTE) {

            throw new PermisoDenegadoException(
                    "Solamente los clientes pueden realizar compras");
        }
    }

    // VALIDAR OPERADOR DE VENTAS

    private void validarOperador(Usuario operador)
            throws PermisoDenegadoException {

        Usuario actual = validarUsuarioActivo(operador);

        if (actual.getRol() != Rol.OPERADOR_VENTAS) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para administrar ordenes");
        }
    }

    // VALIDAR USUARIO ACTIVO

    private Usuario validarUsuarioActivo(Usuario usuario)
            throws PermisoDenegadoException {

        if (usuario == null) {

            throw new PermisoDenegadoException(
                    "Debe iniciar sesion");
        }

        Usuario actual = usuarioDAO.buscarPorId(
                usuario.getId());

        if (actual == null ||
                actual.getEstado() != EstadoUsuario.ACTIVO) {

            throw new PermisoDenegadoException(
                    "El usuario no se encuentra activo");
        }

        return actual;
    }
}