package servicios;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import clases.MovimientoInventario;
import clases.Producto;
import clases.Usuario;

import dao.InventarioDAO;
import dao.ProductoDAO;
import dao.UsuarioDAO;

import enums.TipoMovimientoInventario;
import enums.EstadoUsuario;
import enums.Rol;

import excepciones.DatosInvalidosException;
import excepciones.ProductoNoEncontradoException;
import excepciones.StockInsuficienteException;
import excepciones.PermisoDenegadoException;

public class InventarioServicio {

    private final InventarioDAO inventarioDAO;
    private final ProductoDAO productoDAO;
    private final UsuarioDAO usuarioDAO;

    public InventarioServicio(InventarioDAO inventarioDAO,
                              ProductoDAO productoDAO,
                              UsuarioDAO usuarioDAO) {

        this.inventarioDAO = inventarioDAO;
        this.productoDAO = productoDAO;
        this.usuarioDAO = usuarioDAO;
    }

    // INGRESAR STOCK

    public void ingresarStock(Usuario administrador,
            String codigo, int cantidad, String motivo)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        validarPermiso(administrador);
        validarCantidad(cantidad);
        validarMotivo(motivo);

        Producto producto = obtenerProducto(codigo);

        int stockAnterior = producto.getStock();

        if (cantidad > Integer.MAX_VALUE - stockAnterior) {

            throw new DatosInvalidosException(
                    "Se supera la cantidad maxima de stock");
        }

        int stockNuevo = stockAnterior + cantidad;

        registrarMovimiento(
                producto,
                TipoMovimientoInventario.INGRESO,
                stockNuevo,
                motivo);
    }

    // EGRESAR STOCK

    public void egresarStock(Usuario administrador,
            String codigo, int cantidad, String motivo)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   StockInsuficienteException,
                   PermisoDenegadoException {

        validarPermiso(administrador);
        validarCantidad(cantidad);
        validarMotivo(motivo);

        Producto producto = obtenerProducto(codigo);

        int stockAnterior = producto.getStock();

        if (cantidad > stockAnterior) {

            throw new StockInsuficienteException(
                    "Stock insuficiente. Disponible: " +
                    stockAnterior);
        }

        int stockNuevo = stockAnterior - cantidad;

        registrarMovimiento(
                producto,
                TipoMovimientoInventario.EGRESO,
                stockNuevo,
                motivo);
    }

    // AJUSTAR STOCK

    public void ajustarStock(Usuario administrador,
            String codigo, int stockNuevo, String motivo)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        validarPermiso(administrador);
        validarMotivo(motivo);

        if (stockNuevo < 0) {

            throw new DatosInvalidosException(
                    "El stock no puede ser negativo");
        }

        Producto producto = obtenerProducto(codigo);

        if (stockNuevo == producto.getStock()) {

            throw new DatosInvalidosException(
                    "El stock no presenta cambios");
        }

        registrarMovimiento(
                producto,
                TipoMovimientoInventario.AJUSTE,
                stockNuevo,
                motivo);
    }

    // CONSULTAR STOCK

    public int consultarStock(Usuario administrador,
                              String codigo)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        Producto producto = obtenerProducto(codigo);

        return producto.getStock();
    }

    // LISTAR STOCK DE TODOS LOS PRODUCTOS

    public List<Producto> listarStock(Usuario administrador)
            throws PermisoDenegadoException {

        validarPermiso(administrador);

        return productoDAO.obtenerTodos();
    }

    // CONSULTAR HISTORIAL POR PRODUCTO

    public List<MovimientoInventario> obtenerHistorial(
            Usuario administrador, String codigo)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        Producto producto = obtenerProducto(codigo);

        return inventarioDAO.obtenerHistorial(
                producto.getCodigo());
    }

    // CONSULTAR TODOS LOS MOVIMIENTOS

    public List<MovimientoInventario> obtenerTodosMovimientos(
            Usuario administrador)
            throws PermisoDenegadoException {

        validarPermiso(administrador);

        return inventarioDAO.obtenerTodos();
    }

    // REGISTRAR MOVIMIENTO

    private void registrarMovimiento(Producto producto,
            TipoMovimientoInventario tipo,
            int stockNuevo, String motivo)
            throws DatosInvalidosException {

        MovimientoInventario movimiento =
                new MovimientoInventario(
                        0,
                        producto.getCodigo(),
                        tipo,
                        producto.getStock(),
                        stockNuevo,
                        LocalDateTime.now(),
                        motivo.trim()
                );

        boolean actualizado =
                inventarioDAO.actualizarStockYRegistrarMovimiento(
                        movimiento);

        if (!actualizado) {

            throw new DatosInvalidosException(
                    "El stock fue modificado. Intente nuevamente");
        }
    }

    // OBTENER PRODUCTO

    private Producto obtenerProducto(String codigo)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException {

        if (codigo == null || codigo.isBlank()) {

            throw new DatosInvalidosException(
                    "El codigo del producto es obligatorio");
        }

        Producto producto = productoDAO.buscarPorCodigo(
                codigo.trim().toUpperCase(Locale.ROOT));

        if (producto == null) {

            throw new ProductoNoEncontradoException(
                    "No se encontro el producto: " + codigo);
        }

        return producto;
    }

    // VALIDAR CANTIDAD

    private void validarCantidad(int cantidad)
            throws DatosInvalidosException {

        if (cantidad <= 0) {

            throw new DatosInvalidosException(
                    "La cantidad debe ser mayor a cero");
        }
    }

    // VALIDAR MOTIVO

    private void validarMotivo(String motivo)
            throws DatosInvalidosException {

        if (motivo == null || motivo.isBlank()) {

            throw new DatosInvalidosException(
                    "El motivo del movimiento es obligatorio");
        }
    }

    // VALIDAR PERMISOS

    private void validarPermiso(Usuario administrador)
            throws PermisoDenegadoException {

        if (administrador == null) {

            throw new PermisoDenegadoException(
                    "Debe iniciar sesion");
        }

        Usuario actual = usuarioDAO.buscarPorId(
                administrador.getId());

        if (actual == null ||
                actual.getRol() != Rol.ADMINISTRADOR ||
                actual.getEstado() != EstadoUsuario.ACTIVO) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para gestionar inventario");
        }
    }
}