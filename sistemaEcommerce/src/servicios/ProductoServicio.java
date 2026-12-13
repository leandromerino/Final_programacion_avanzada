package servicios;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import clases.Categoria;
import clases.Producto;
import clases.ProductoFisico;
import clases.ProductoDigital;
import clases.ProductoImportado;
import clases.Usuario;

import dao.ProductoDAO;
import dao.CategoriaDAO;
import dao.UsuarioDAO;

import enums.EstadoProducto;
import enums.EstadoCategoria;
import enums.EstadoUsuario;
import enums.TipoProducto;
import enums.Rol;

import excepciones.ProductoDuplicadoException;
import excepciones.ProductoNoEncontradoException;
import excepciones.CategoriaNoEncontradaException;
import excepciones.DatosInvalidosException;
import excepciones.PermisoDenegadoException;

public class ProductoServicio {

    private final ProductoDAO productoDAO;
    private final CategoriaDAO categoriaDAO;
    private final UsuarioDAO usuarioDAO;

    public ProductoServicio(ProductoDAO productoDAO,
                            CategoriaDAO categoriaDAO,
                            UsuarioDAO usuarioDAO) {

        this.productoDAO = productoDAO;
        this.categoriaDAO = categoriaDAO;
        this.usuarioDAO = usuarioDAO;
    }

    // REGISTRAR PRODUCTO

    public Producto registrar(Usuario administrador,
            String codigo, String nombre, String descripcion,
            double precio, int idCategoria, int stock,
            double peso, TipoProducto tipo)
            throws DatosInvalidosException,
                   ProductoDuplicadoException,
                   CategoriaNoEncontradaException,
                   PermisoDenegadoException {

        validarPermiso(administrador);
        validarCodigo(codigo);
        validarDatos(nombre, descripcion, precio, peso, tipo);

        codigo = codigo.trim().toUpperCase(Locale.ROOT);

        if (stock < 0) {
            throw new DatosInvalidosException(
                    "El stock no puede ser negativo");
        }

        if (productoDAO.buscarPorCodigo(codigo) != null) {
            throw new ProductoDuplicadoException(
                    "Ya existe un producto con ese codigo");
        }

        Categoria categoria = obtenerCategoriaActiva(idCategoria);

        EstadoProducto estado;

        if (stock == 0) {
            estado = EstadoProducto.SIN_STOCK;
        } else {
            estado = EstadoProducto.ACTIVO;
        }

        Producto producto;

        switch (tipo) {

            case FISICO:

                producto = new ProductoFisico(
                        codigo, nombre.trim(),
                        descripcion.trim(), precio,
                        categoria, stock, peso, estado, 0);
                break;

            case DIGITAL:

                producto = new ProductoDigital(
                        codigo, nombre.trim(),
                        descripcion.trim(), precio,
                        categoria, stock, estado, 0);
                break;

            case IMPORTADO:

                producto = new ProductoImportado(
                        codigo, nombre.trim(),
                        descripcion.trim(), precio,
                        categoria, stock, peso, estado, 0);
                break;

            default:

                throw new DatosInvalidosException(
                        "Tipo de producto invalido");
        }

        productoDAO.guardar(producto);

        return producto;
    }

    // BUSCAR PRODUCTO

    public Producto buscarPorCodigo(Usuario usuario, String codigo)
            throws ProductoNoEncontradoException,
                   PermisoDenegadoException,
                   DatosInvalidosException {

        Rol rol = validarConsulta(usuario);

        Producto producto = obtenerProducto(codigo);

        if (rol == Rol.CLIENTE &&
                !producto.validarDisponibilidad(1)) {

            throw new ProductoNoEncontradoException(
                    "El producto no se encuentra disponible");
        }

        return producto;
    }

    private Producto obtenerProducto(String codigo)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException {

        validarCodigo(codigo);

        Producto producto = productoDAO.buscarPorCodigo(
                codigo.trim().toUpperCase(Locale.ROOT));

        if (producto == null) {
            throw new ProductoNoEncontradoException(
                    "No se encontro el producto: " + codigo);
        }

        return producto;
    }

    // LISTAR PRODUCTOS

    public List<Producto> listar(Usuario usuario)
            throws PermisoDenegadoException {

        Rol rol = validarConsulta(usuario);

        List<Producto> productos = productoDAO.obtenerTodos();

        return filtrarProductos(productos, rol);
    }

    // LISTAR PRODUCTOS POR CATEGORIA

    public List<Producto> listarPorCategoria(
            Usuario usuario, int idCategoria)
            throws CategoriaNoEncontradaException,
                   PermisoDenegadoException {

        Rol rol = validarConsulta(usuario);

        Categoria categoria = categoriaDAO.buscarPorId(idCategoria);

        if (categoria == null) {
            throw new CategoriaNoEncontradaException(
                    "La categoria no existe");
        }

        List<Producto> productos =
                productoDAO.buscarPorCategoria(idCategoria);

        return filtrarProductos(productos, rol);
    }

    // FILTRAR PRODUCTOS SEGUN EL ROL

    private List<Producto> filtrarProductos(
            List<Producto> productos, Rol rol) {

        if (rol == Rol.ADMINISTRADOR) {
            return productos;
        }

        List<Producto> disponibles = new ArrayList<>();

        for (Producto producto : productos) {

            if (producto.validarDisponibilidad(1)) {
                disponibles.add(producto);
            }
        }

        return disponibles;
    }

    // MODIFICAR PRODUCTO

    public void modificar(Usuario administrador,
            String codigo, String nombre,
            String descripcion, double precio,
            int idCategoria, double peso)
            throws ProductoNoEncontradoException,
                   CategoriaNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        Producto producto = obtenerProducto(codigo);

        validarDatos(nombre, descripcion, precio,
                peso, producto.getTipo());

        Categoria categoria = obtenerCategoriaActiva(idCategoria);

        producto.setNombre(nombre.trim());
        producto.setDescripcion(descripcion.trim());
        producto.setPrecio(precio);
        producto.setCategoria(categoria);
        producto.setPeso(peso);

        productoDAO.actualizar(producto);
    }

    // ACTIVAR PRODUCTO

    public void activar(Usuario administrador, String codigo)
            throws ProductoNoEncontradoException,
                   CategoriaNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        Producto producto = obtenerProducto(codigo);

        obtenerCategoriaActiva(producto.getCategoria().getId());

        if (producto.getStock() > 0) {

            producto.setEstado(EstadoProducto.ACTIVO);

        } else {

            producto.setEstado(EstadoProducto.SIN_STOCK);
        }

        productoDAO.actualizar(producto);
    }

    // DESACTIVAR PRODUCTO

    public void desactivar(Usuario administrador, String codigo)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        Producto producto = obtenerProducto(codigo);

        producto.setEstado(EstadoProducto.INACTIVO);

        productoDAO.actualizar(producto);
    }

    // SUSPENDER PRODUCTO

    public void suspender(Usuario administrador, String codigo)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        Producto producto = obtenerProducto(codigo);

        producto.setEstado(EstadoProducto.SUSPENDIDO);

        productoDAO.actualizar(producto);
    }

    // APLICAR DESCUENTO

    public void aplicarDescuento(Usuario administrador,
            String codigo, double porcentaje)
            throws ProductoNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        Producto producto = obtenerProducto(codigo);

        if (!Double.isFinite(porcentaje) ||
                porcentaje < 0 || porcentaje >= 100) {

            throw new DatosInvalidosException(
                    "El descuento debe ser mayor o igual a 0 y menor a 100");
        }

        producto.aplicarDescuento(porcentaje);

        productoDAO.actualizar(producto);
    }

    // OBTENER CATEGORIA ACTIVA

    private Categoria obtenerCategoriaActiva(int idCategoria)
            throws CategoriaNoEncontradaException,
                   DatosInvalidosException {

        Categoria categoria =
                categoriaDAO.buscarPorId(idCategoria);

        if (categoria == null) {
            throw new CategoriaNoEncontradaException(
                    "No se encontro la categoria");
        }

        if (categoria.getEstado() != EstadoCategoria.ACTIVA) {
            throw new DatosInvalidosException(
                    "La categoria se encuentra inactiva");
        }

        return categoria;
    }

    // VALIDAR CODIGO

    private void validarCodigo(String codigo)
            throws DatosInvalidosException {

        if (codigo == null || codigo.isBlank()) {
            throw new DatosInvalidosException(
                    "El codigo es obligatorio");
        }
    }

    // VALIDAR DATOS

    private void validarDatos(String nombre,
            String descripcion, double precio,
            double peso, TipoProducto tipo)
            throws DatosInvalidosException {

        if (nombre == null || nombre.isBlank()) {
            throw new DatosInvalidosException(
                    "El nombre es obligatorio");
        }

        if (descripcion == null || descripcion.isBlank()) {
            throw new DatosInvalidosException(
                    "La descripcion es obligatoria");
        }

        if (!Double.isFinite(precio) || precio <= 0) {
            throw new DatosInvalidosException(
                    "El precio debe ser mayor a cero");
        }

        if (!Double.isFinite(peso) || peso < 0) {
            throw new DatosInvalidosException(
                    "El peso no puede ser negativo");
        }

        if (tipo == null) {
            throw new DatosInvalidosException(
                    "Debe seleccionar un tipo de producto");
        }

        if (tipo == TipoProducto.DIGITAL && peso != 0) {
            throw new DatosInvalidosException(
                    "Un producto digital debe tener peso cero");
        }

        if (tipo != TipoProducto.DIGITAL && peso <= 0) {
            throw new DatosInvalidosException(
                    "El peso debe ser mayor a cero");
        }
    }

    // VALIDAR PERMISOS DE ADMINISTRACION

    private void validarPermiso(Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = validarUsuarioActivo(usuario);

        if (actual.getRol() != Rol.ADMINISTRADOR) {
            throw new PermisoDenegadoException(
                    "No tiene permisos para gestionar productos");
        }
    }

    // VALIDAR PERMISOS DE CONSULTA

    private Rol validarConsulta(Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = validarUsuarioActivo(usuario);

        if (actual.getRol() != Rol.ADMINISTRADOR &&
                actual.getRol() != Rol.CLIENTE) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para consultar productos");
        }

        return actual.getRol();
    }

    // VALIDAR USUARIO ACTIVO

    private Usuario validarUsuarioActivo(Usuario usuario)
            throws PermisoDenegadoException {

        if (usuario == null) {
            throw new PermisoDenegadoException(
                    "Debe iniciar sesion");
        }

        Usuario actual = usuarioDAO.buscarPorId(usuario.getId());

        if (actual == null ||
                actual.getEstado() != EstadoUsuario.ACTIVO) {

            throw new PermisoDenegadoException(
                    "El usuario no se encuentra activo");
        }

        return actual;
    }
}