package servicios;

import java.util.List;

import clases.Categoria;
import clases.Usuario;
import dao.CategoriaDAO;
import dao.UsuarioDAO;
import enums.EstadoCategoria;
import enums.EstadoUsuario;
import enums.Rol;
import excepciones.CategoriaDuplicadaException;
import excepciones.CategoriaNoEncontradaException;
import excepciones.DatosInvalidosException;
import excepciones.PermisoDenegadoException;

public class CategoriaServicio {

    private final CategoriaDAO categoriaDAO;
    private final UsuarioDAO usuarioDAO;

    public CategoriaServicio(CategoriaDAO categoriaDAO,
                             UsuarioDAO usuarioDAO) {
        this.categoriaDAO = categoriaDAO;
        this.usuarioDAO = usuarioDAO;
    }

    // REGISTRAR CATEGORIA

    public Categoria registrar(Usuario administrador,
            String nombre, String descripcion)
            throws DatosInvalidosException,
                   CategoriaDuplicadaException,
                   PermisoDenegadoException {

        validarPermiso(administrador);
        validarDatos(nombre, descripcion);

        nombre = nombre.trim();
        descripcion = descripcion.trim();

        if (categoriaDAO.buscarPorNombre(nombre) != null) {
            throw new CategoriaDuplicadaException(
                    "La categoria ya existe");
        }

        Categoria categoria = new Categoria(
                0,
                nombre,
                descripcion,
                EstadoCategoria.ACTIVA
        );

        categoriaDAO.guardar(categoria);

        return categoria;
    }

    // BUSCAR CATEGORIA

    public Categoria buscarPorId(Usuario administrador, int id)
            throws CategoriaNoEncontradaException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        return obtenerCategoria(id);
    }

    private Categoria obtenerCategoria(int id)
            throws CategoriaNoEncontradaException {

        Categoria categoria = categoriaDAO.buscarPorId(id);

        if (categoria == null) {
            throw new CategoriaNoEncontradaException(
                    "No se encontro la categoria con ID: " + id);
        }

        return categoria;
    }

    // LISTAR CATEGORIAS

    public List<Categoria> listar(Usuario administrador)
            throws PermisoDenegadoException {

        validarPermiso(administrador);

        return categoriaDAO.obtenerTodos();
    }

    // MODIFICAR CATEGORIA

    public void modificar(Usuario administrador, int id,
            String nombre, String descripcion)
            throws CategoriaNoEncontradaException,
                   CategoriaDuplicadaException,
                   DatosInvalidosException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        Categoria categoria = obtenerCategoria(id);

        validarDatos(nombre, descripcion);

        nombre = nombre.trim();
        descripcion = descripcion.trim();

        Categoria existente = categoriaDAO.buscarPorNombre(nombre);

        if (existente != null && existente.getId() != id) {
            throw new CategoriaDuplicadaException(
                    "El nombre pertenece a otra categoria");
        }

        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);

        categoriaDAO.actualizar(categoria);
    }

    // ACTIVAR CATEGORIA

    public void activar(Usuario administrador, int id)
            throws CategoriaNoEncontradaException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        Categoria categoria = obtenerCategoria(id);

        categoria.activar();

        categoriaDAO.actualizar(categoria);
    }

    // DESACTIVAR CATEGORIA

    public void desactivar(Usuario administrador, int id)
            throws CategoriaNoEncontradaException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        Categoria categoria = obtenerCategoria(id);

        categoria.desactivar();

        categoriaDAO.actualizar(categoria);
    }

    // VALIDAR DATOS

    private void validarDatos(String nombre, String descripcion)
            throws DatosInvalidosException {

        if (nombre == null || nombre.isBlank()) {
            throw new DatosInvalidosException(
                    "El nombre es obligatorio");
        }

        if (descripcion == null || descripcion.isBlank()) {
            throw new DatosInvalidosException(
                    "La descripcion es obligatoria");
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
                    "No tiene permisos para gestionar categorias");
        }
    }
}