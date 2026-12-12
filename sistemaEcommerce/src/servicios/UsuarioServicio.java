package servicios;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import clases.Usuario;
import dao.UsuarioDAO;
import enums.EstadoUsuario;
import enums.Rol;
import excepciones.DatosInvalidosException;
import excepciones.PermisoDenegadoException;
import excepciones.UsuarioDuplicadoException;
import excepciones.UsuarioNoEncontradoException;

public class UsuarioServicio {

    private final UsuarioDAO usuarioDAO;

    public UsuarioServicio(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    // CREAR ADMINISTRADOR INICIAL

    public Usuario crearAdministradorInicial(String nombre,
            String apellido, String email, String contrasena)
            throws DatosInvalidosException, UsuarioDuplicadoException,
                   PermisoDenegadoException {

        if (!usuarioDAO.obtenerTodos().isEmpty()) {
            throw new PermisoDenegadoException(
                    "El sistema ya tiene usuarios registrados");
        }

        return crearUsuario(nombre, apellido, email,
                contrasena, Rol.ADMINISTRADOR);
    }

    // REGISTRAR USUARIO

    public Usuario registrar(Usuario administrador, String nombre,
            String apellido, String email, String contrasena, Rol rol)
            throws DatosInvalidosException, UsuarioDuplicadoException,
                   PermisoDenegadoException {

        validarPermiso(administrador);

        return crearUsuario(nombre, apellido, email, contrasena, rol);
    }

    private Usuario crearUsuario(String nombre, String apellido,
            String email, String contrasena, Rol rol)
            throws DatosInvalidosException, UsuarioDuplicadoException {

        validarDatos(nombre, apellido, email, rol);
        validarContrasena(contrasena);

        email = email.trim().toLowerCase(Locale.ROOT);

        if (usuarioDAO.buscarPorEmail(email) != null) {
            throw new UsuarioDuplicadoException(
                    "El email ya se encuentra registrado");
        }

        Usuario usuario = new Usuario(
                0,
                nombre.trim(),
                apellido.trim(),
                email,
                SeguridadContrasenia.generarHash(contrasena),
                LocalDate.now(),
                EstadoUsuario.ACTIVO,
                rol
        );

        usuarioDAO.guardar(usuario);

        return usuario;
    }

    // BUSCAR USUARIO

    public Usuario buscarPorId(Usuario administrador, int id)
            throws UsuarioNoEncontradoException, PermisoDenegadoException {

        validarPermiso(administrador);

        return obtenerUsuario(id);
    }

    private Usuario obtenerUsuario(int id)
            throws UsuarioNoEncontradoException {

        Usuario usuario = usuarioDAO.buscarPorId(id);

        if (usuario == null) {
            throw new UsuarioNoEncontradoException(
                    "No se encontro el usuario con ID: " + id);
        }

        return usuario;
    }

    // LISTAR USUARIOS

    public List<Usuario> listar(Usuario administrador)
            throws PermisoDenegadoException {

        validarPermiso(administrador);

        return usuarioDAO.obtenerTodos();
    }

    // MODIFICAR USUARIO

    public void modificar(Usuario administrador, int id,
            String nombre, String apellido, String email,
            String contrasena, Rol rol)
            throws UsuarioNoEncontradoException, DatosInvalidosException,
                   UsuarioDuplicadoException, PermisoDenegadoException {

        validarPermiso(administrador);

        Usuario usuario = obtenerUsuario(id);

        validarDatos(nombre, apellido, email, rol);

        email = email.trim().toLowerCase(Locale.ROOT);

        Usuario existente = usuarioDAO.buscarPorEmail(email);

        if (existente != null && existente.getId() != id) {
            throw new UsuarioDuplicadoException(
                    "El email pertenece a otro usuario");
        }

        if (administrador.getId() == id && rol != Rol.ADMINISTRADOR) {
            throw new PermisoDenegadoException(
                    "No puede quitarse su propio rol de administrador");
        }

        if (contrasena != null) {
            validarContrasena(contrasena);

            usuario.setContrasena(
                    SeguridadContrasenia.generarHash(contrasena));
        }

        usuario.setNombre(nombre.trim());
        usuario.setApellido(apellido.trim());
        usuario.setEmail(email);
        usuario.setRol(rol);

        usuarioDAO.actualizar(usuario);
    }

    // ELIMINAR USUARIO

    public void eliminar(Usuario administrador, int id)
            throws UsuarioNoEncontradoException, PermisoDenegadoException {

        validarPermiso(administrador);

        obtenerUsuario(id);

        if (administrador.getId() == id) {
            throw new PermisoDenegadoException(
                    "No puede eliminar su propio usuario");
        }

        usuarioDAO.eliminar(id);
    }

    // ACTIVAR USUARIO

    public void activar(Usuario administrador, int id)
            throws UsuarioNoEncontradoException, PermisoDenegadoException {

        validarPermiso(administrador);

        Usuario usuario = obtenerUsuario(id);

        usuario.activar();

        usuarioDAO.actualizar(usuario);
    }

    // DESACTIVAR USUARIO

    public void desactivar(Usuario administrador, int id)
            throws UsuarioNoEncontradoException, PermisoDenegadoException {

        validarPermiso(administrador);

        if (administrador.getId() == id) {
            throw new PermisoDenegadoException(
                    "No puede desactivar su propio usuario");
        }

        Usuario usuario = obtenerUsuario(id);

        usuario.desactivar();

        usuarioDAO.actualizar(usuario);
    }

    // INICIAR SESION

    public Usuario iniciarSesion(String email, String contrasena)
            throws DatosInvalidosException, PermisoDenegadoException {

        if (email == null || email.isBlank() ||
                contrasena == null || contrasena.isBlank()) {

            throw new DatosInvalidosException(
                    "Debe ingresar email y contraseña");
        }

        Usuario usuario = usuarioDAO.buscarPorEmail(
                email.trim().toLowerCase(Locale.ROOT));

        if (usuario == null || !SeguridadContrasenia.verificar(
                contrasena, usuario.getContrasena())) {

            throw new DatosInvalidosException(
                    "Email o contraseña incorrectos");
        }

        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            throw new PermisoDenegadoException(
                    "El usuario se encuentra inactivo");
        }

        return usuario;
    }

    // VALIDAR DATOS

    private void validarDatos(String nombre, String apellido,
            String email, Rol rol) throws DatosInvalidosException {

        if (nombre == null || nombre.isBlank()) {
            throw new DatosInvalidosException(
                    "El nombre es obligatorio");
        }

        if (apellido == null || apellido.isBlank()) {
            throw new DatosInvalidosException(
                    "El apellido es obligatorio");
        }

        if (email == null || !email.trim().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new DatosInvalidosException("Email invalido");
        }

        if (rol == null) {
            throw new DatosInvalidosException(
                    "Debe seleccionar un rol");
        }
    }

    // VALIDAR CONTRASEÑA

    private void validarContrasena(String contrasena)
            throws DatosInvalidosException {

        if (contrasena == null || contrasena.isBlank()
                || contrasena.length() < 8) {

            throw new DatosInvalidosException(
                    "La contraseña debe tener al menos 8 caracteres");
        }
    }

    // VALIDAR PERMISOS

    private void validarPermiso(Usuario administrador)
            throws PermisoDenegadoException {

        if (administrador == null) {
            throw new PermisoDenegadoException(
                    "Debe iniciar sesion");
        }

        Usuario actual = usuarioDAO.buscarPorId(administrador.getId());

        if (actual == null ||
                actual.getRol() != Rol.ADMINISTRADOR ||
                actual.getEstado() != EstadoUsuario.ACTIVO) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para realizar esta operacion");
        }
    }
}