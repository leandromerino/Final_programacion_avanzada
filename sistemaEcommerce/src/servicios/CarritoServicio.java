package servicios;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

import clases.Carrito;
import clases.ItemCarrito;
import clases.Producto;
import clases.Usuario;

import dao.CarritoDAO;
import dao.ProductoDAO;
import dao.UsuarioDAO;

import enums.EstadoUsuario;
import enums.Rol;

import excepciones.DatosInvalidosException;
import excepciones.ProductoNoEncontradoException;
import excepciones.StockInsuficienteException;
import excepciones.CarritoVacioException;
import excepciones.PermisoDenegadoException;

public class CarritoServicio {

    private final CarritoDAO carritoDAO;
    private final ProductoDAO productoDAO;
    private final UsuarioDAO usuarioDAO;

    public CarritoServicio(CarritoDAO carritoDAO,
                           ProductoDAO productoDAO,
                           UsuarioDAO usuarioDAO) {

        this.carritoDAO = carritoDAO;
        this.productoDAO = productoDAO;
        this.usuarioDAO = usuarioDAO;
    }

    // AGREGAR PRODUCTO AL CARRITO

    public void agregarProducto(Usuario cliente,
            String codigo, int cantidad)
            throws DatosInvalidosException,
                   ProductoNoEncontradoException,
                   StockInsuficienteException,
                   PermisoDenegadoException {

        validarPermiso(cliente);
        validarCantidad(cantidad);

        Producto producto = obtenerProducto(codigo);

        Carrito carrito = carritoDAO.obtenerPorCliente(
                cliente.getId());

        ItemCarrito itemExistente = carrito.buscarItem(
                producto.getCodigo());

        int cantidadTotal = cantidad;

        if (itemExistente != null) {

            if (cantidad > Integer.MAX_VALUE -
                    itemExistente.getCantidad()) {

                throw new DatosInvalidosException(
                        "Se supera la cantidad maxima permitida");
            }

            cantidadTotal += itemExistente.getCantidad();
        }

        validarDisponibilidad(producto, cantidadTotal);

        BigDecimal precioUnitario = obtenerPrecioFinal(producto);

        ItemCarrito item = new ItemCarrito(
                producto, cantidadTotal, precioUnitario);

        carritoDAO.guardarItem(cliente.getId(), item);
    }

    // MODIFICAR CANTIDAD

    public void modificarCantidad(Usuario cliente,
            String codigo, int nuevaCantidad)
            throws DatosInvalidosException,
                   ProductoNoEncontradoException,
                   StockInsuficienteException,
                   PermisoDenegadoException {

        validarPermiso(cliente);
        validarCantidad(nuevaCantidad);

        Producto producto = obtenerProducto(codigo);

        Carrito carrito = carritoDAO.obtenerPorCliente(
                cliente.getId());

        ItemCarrito itemExistente = carrito.buscarItem(
                producto.getCodigo());

        if (itemExistente == null) {

            throw new ProductoNoEncontradoException(
                    "El producto no se encuentra en el carrito");
        }

        validarDisponibilidad(producto, nuevaCantidad);

        BigDecimal precioUnitario = obtenerPrecioFinal(producto);

        ItemCarrito item = new ItemCarrito(
                producto, nuevaCantidad, precioUnitario);

        carritoDAO.guardarItem(cliente.getId(), item);
    }

    // ELIMINAR PRODUCTO DEL CARRITO

    public void eliminarProducto(Usuario cliente, String codigo)
            throws DatosInvalidosException,
                   ProductoNoEncontradoException,
                   PermisoDenegadoException {

        validarPermiso(cliente);
        validarCodigo(codigo);

        boolean eliminado = carritoDAO.eliminarItem(
                cliente.getId(),
                codigo.trim().toUpperCase(Locale.ROOT));

        if (!eliminado) {

            throw new ProductoNoEncontradoException(
                    "El producto no se encuentra en el carrito");
        }
    }

    // VACIAR CARRITO

    public void vaciarCarrito(Usuario cliente)
            throws PermisoDenegadoException,
                   CarritoVacioException {

        validarPermiso(cliente);

        Carrito carrito = carritoDAO.obtenerPorCliente(
                cliente.getId());

        if (carrito.estaVacio()) {

            throw new CarritoVacioException(
                    "El carrito se encuentra vacio");
        }

        carritoDAO.vaciar(cliente.getId());
    }

    // OBTENER CARRITO

    public Carrito obtenerCarrito(Usuario cliente)
            throws PermisoDenegadoException {

        validarPermiso(cliente);

        return carritoDAO.obtenerPorCliente(cliente.getId());
    }

    // CALCULAR SUBTOTAL

    public BigDecimal calcularSubtotal(Usuario cliente)
            throws PermisoDenegadoException {

        Carrito carrito = obtenerCarrito(cliente);

        return carrito.calcularSubtotal();
    }

    // CALCULAR TOTAL

    public BigDecimal calcularTotal(Usuario cliente)
            throws PermisoDenegadoException {

        Carrito carrito = obtenerCarrito(cliente);

        return carrito.calcularTotal();
    }

    // VALIDAR CARRITO PARA LA COMPRA

    public Carrito validarCarritoParaCompra(Usuario cliente)
            throws PermisoDenegadoException,
                   CarritoVacioException,
                   DatosInvalidosException,
                   ProductoNoEncontradoException,
                   StockInsuficienteException {

        Carrito carrito = obtenerCarrito(cliente);

        if (carrito.estaVacio()) {

            throw new CarritoVacioException(
                    "No se puede realizar una compra con el carrito vacio");
        }

        for (ItemCarrito item : carrito.getItems()) {

            Producto producto = obtenerProducto(
                    item.getProducto().getCodigo());

            validarDisponibilidad(
                    producto, item.getCantidad());

            BigDecimal precioActual = obtenerPrecioFinal(producto);

            if (precioActual.compareTo(
                    item.getPrecioUnitario()) != 0) {

                throw new DatosInvalidosException(
                        "El precio del producto " +
                        producto.getCodigo() +
                        " cambio. Actualice su cantidad en el carrito");
            }
        }

        return carrito;
    }

    // OBTENER PRODUCTO

    private Producto obtenerProducto(String codigo)
            throws DatosInvalidosException,
                   ProductoNoEncontradoException {

        validarCodigo(codigo);

        Producto producto = productoDAO.buscarPorCodigo(
                codigo.trim().toUpperCase(Locale.ROOT));

        if (producto == null) {

            throw new ProductoNoEncontradoException(
                    "No se encontro el producto: " + codigo);
        }

        return producto;
    }

    // OBTENER PRECIO FINAL

    private BigDecimal obtenerPrecioFinal(Producto producto)
            throws DatosInvalidosException {

        double precioFinal = producto.calcularPrecioFinal();

        if (!Double.isFinite(precioFinal) ||
                precioFinal <= 0) {

            throw new DatosInvalidosException(
                    "El precio final del producto es invalido");
        }

        BigDecimal precio = BigDecimal.valueOf(precioFinal)
                .setScale(2, RoundingMode.HALF_UP);

        if (precio.signum() <= 0) {

            throw new DatosInvalidosException(
                    "El precio final debe ser mayor a cero");
        }

        try {

            precio.movePointRight(2).longValueExact();

        } catch (ArithmeticException e) {

            throw new DatosInvalidosException(
                    "El precio supera el importe permitido");
        }

        return precio;
    }

    // VALIDAR DISPONIBILIDAD

    private void validarDisponibilidad(
            Producto producto, int cantidad)
            throws StockInsuficienteException,
                   DatosInvalidosException {

        if (cantidad > producto.getStock()) {

            throw new StockInsuficienteException(
                    "Stock insuficiente para el producto " +
                    producto.getCodigo() +
                    ". Disponible: " + producto.getStock());
        }

        if (!producto.validarDisponibilidad(cantidad)) {

            throw new DatosInvalidosException(
                    "El producto no se encuentra disponible para la venta");
        }
    }

    // VALIDAR CANTIDAD

    private void validarCantidad(int cantidad)
            throws DatosInvalidosException {

        if (cantidad <= 0) {

            throw new DatosInvalidosException(
                    "La cantidad debe ser mayor a cero");
        }
    }

    // VALIDAR CODIGO

    private void validarCodigo(String codigo)
            throws DatosInvalidosException {

        if (codigo == null || codigo.isBlank()) {

            throw new DatosInvalidosException(
                    "El codigo del producto es obligatorio");
        }
    }

    // VALIDAR PERMISOS

    private void validarPermiso(Usuario cliente)
            throws PermisoDenegadoException {

        if (cliente == null) {

            throw new PermisoDenegadoException(
                    "Debe iniciar sesion");
        }

        Usuario actual = usuarioDAO.buscarPorId(
                cliente.getId());

        if (actual == null ||
                actual.getRol() != Rol.CLIENTE ||
                actual.getEstado() != EstadoUsuario.ACTIVO) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para gestionar el carrito");
        }
    }
}