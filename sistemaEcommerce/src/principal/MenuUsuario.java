package principal;

import java.util.Scanner;

import clases.Usuario;
import enums.Rol;

import servicios.UsuarioServicio;

import excepciones.DatosInvalidosException;
import excepciones.PermisoDenegadoException;
import excepciones.UsuarioDuplicadoException;
import excepciones.UsuarioNoEncontradoException;

public class MenuUsuario {

    private final Scanner scanner;
    private final UsuarioServicio usuarioServicio;
    private final MenuCategoria menuCategoria;
    private final MenuProducto menuProducto;
    private final MenuInventario menuInventario;
    private final MenuCarrito menuCarrito;
    private final MenuOrden menuOrden;

    public MenuUsuario(Scanner scanner,
                       UsuarioServicio usuarioServicio,
                       MenuCategoria menuCategoria,
                       MenuProducto menuProducto,
                       MenuInventario menuInventario,
                       MenuCarrito menuCarrito,
                       MenuOrden menuOrden) {

        this.scanner = scanner;
        this.usuarioServicio = usuarioServicio;
        this.menuCategoria = menuCategoria;
        this.menuProducto = menuProducto;
        this.menuInventario = menuInventario;
        this.menuCarrito = menuCarrito;
        this.menuOrden = menuOrden;
    }

    // CREAR ADMINISTRADOR INICIAL

    public void crearAdministradorInicial() {

        boolean creado = false;

        while (!creado) {

            System.out.println(
                    "\n=== CREAR ADMINISTRADOR INICIAL ===");

            try {

                String nombre = leerTexto("Nombre: ");
                String apellido = leerTexto("Apellido: ");
                String email = leerTexto("Email: ");
                String contrasena = leerTexto("Contraseña: ");

                usuarioServicio.crearAdministradorInicial(
                        nombre, apellido, email, contrasena);

                System.out.println(
                        "Administrador creado correctamente");

                creado = true;

            } catch (DatosInvalidosException |
                     UsuarioDuplicadoException |
                     PermisoDenegadoException e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // MENU DE INICIO

    public void iniciar() {

        int opcion;

        do {

            System.out.println("\n=== SISTEMA E-COMMERCE ===");
            System.out.println("1. Iniciar sesion");
            System.out.println("0. Salir");

            opcion = leerEntero("Seleccione una opcion: ");

            switch (opcion) {

                case 1:
                    iniciarSesion();
                    break;

                case 0:
                    System.out.println("Hasta luego");
                    break;

                default:
                    System.out.println("Opcion invalida");
            }

        } while (opcion != 0);
    }

    // INICIAR SESION

    private void iniciarSesion() {

        try {

            System.out.println("\n=== INICIO DE SESION ===");

            String email = leerTexto("Email: ");
            String contrasena = leerTexto("Contraseña: ");

            Usuario usuario = usuarioServicio.iniciarSesion(
                    email, contrasena);

            System.out.println(
                    "Bienvenido " + usuario.getNombre());

            System.out.println("Rol: " + usuario.getRol());

            switch (usuario.getRol()) {

                case ADMINISTRADOR:
                    menuAdministrador(usuario);
                    break;

                case CLIENTE:
                    menuCliente(usuario);
                    break;

                case OPERADOR_VENTAS:
                    menuOperadorVentas(usuario);
                    break;

                case RESPONSABLE_LOGISTICA:
                    System.out.println(
                            "Menu de logistica pendiente de desarrollo");
                    break;
            }

        } catch (DatosInvalidosException |
                 PermisoDenegadoException |
                 IllegalStateException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    // MENU DEL ADMINISTRADOR

    private void menuAdministrador(Usuario administrador) {

        int opcion;

        do {

            System.out.println("\n=== MENU ADMINISTRADOR ===");
            System.out.println("1. Gestion de usuarios");
            System.out.println("3. Gestion de productos");
            System.out.println("4. Gestion de categorias");
            System.out.println("5. Gestion de inventario");
            System.out.println("0. Cerrar sesion");

            opcion = leerEntero("Seleccione una opcion: ");

            switch (opcion) {

                case 1:
                    gestionarUsuarios(administrador);
                    break;

                case 3:
                    menuProducto.iniciar(administrador);
                    break;

                case 4:
                    menuCategoria.iniciar(administrador);
                    break;

                case 5:
                    menuInventario.iniciar(administrador);
                    break;

                case 0:
                    System.out.println("Sesion cerrada");
                    break;

                default:
                    System.out.println("Opcion invalida");
            }

        } while (opcion != 0);
    }

    // MENU DEL CLIENTE

    private void menuCliente(Usuario cliente) {

        int opcion;

        do {

            System.out.println("\n=== MENU CLIENTE ===");
            System.out.println("3. Consultar productos");
            System.out.println("6. Carrito de compras");
            System.out.println("7. Ordenes de compra");
            System.out.println("0. Cerrar sesion");

            opcion = leerEntero("Seleccione una opcion: ");

            switch (opcion) {

                case 3:
                    menuProducto.iniciarConsulta(cliente);
                    break;

                case 6:
                    menuCarrito.iniciar(cliente);
                    break;

                case 7:
                    menuOrden.iniciarCliente(cliente);
                    break;

                case 0:
                    System.out.println("Sesion cerrada");
                    break;

                default:
                    System.out.println("Opcion invalida");
            }

        } while (opcion != 0);
    }

    // MENU DEL OPERADOR DE VENTAS

    private void menuOperadorVentas(Usuario operador) {

        int opcion;

        do {

            System.out.println("\n=== MENU OPERADOR DE VENTAS ===");
            System.out.println("7. Gestion de ordenes");
            System.out.println("0. Cerrar sesion");

            opcion = leerEntero("Seleccione una opcion: ");

            switch (opcion) {

                case 7:
                    menuOrden.iniciarOperador(operador);
                    break;

                case 0:
                    System.out.println("Sesion cerrada");
                    break;

                default:
                    System.out.println("Opcion invalida");
            }

        } while (opcion != 0);
    }

    // MENU DE GESTION DE USUARIOS

    private void gestionarUsuarios(Usuario administrador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE USUARIOS ===");
            System.out.println("1. Registrar usuario");
            System.out.println("2. Modificar usuario");
            System.out.println("3. Eliminar usuario");
            System.out.println("4. Buscar usuario");
            System.out.println("5. Listar usuarios");
            System.out.println("6. Activar usuario");
            System.out.println("7. Desactivar usuario");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        registrarUsuario(administrador);
                        break;

                    case 2:
                        modificarUsuario(administrador);
                        break;

                    case 3:
                        eliminarUsuario(administrador);
                        break;

                    case 4:
                        buscarUsuario(administrador);
                        break;

                    case 5:
                        listarUsuarios(administrador);
                        break;

                    case 6:
                        activarUsuario(administrador);
                        break;

                    case 7:
                        desactivarUsuario(administrador);
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcion invalida");
                }

            } catch (DatosInvalidosException |
                     UsuarioDuplicadoException |
                     UsuarioNoEncontradoException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // REGISTRAR USUARIO

    private void registrarUsuario(Usuario administrador)
            throws DatosInvalidosException,
                   UsuarioDuplicadoException,
                   PermisoDenegadoException {

        String nombre = leerTexto("Nombre: ");
        String apellido = leerTexto("Apellido: ");
        String email = leerTexto("Email: ");
        String contrasena = leerTexto("Contraseña: ");

        Rol rol = seleccionarRol();

        usuarioServicio.registrar(
                administrador, nombre, apellido,
                email, contrasena, rol);

        System.out.println(
                "Usuario registrado correctamente");
    }

    // MODIFICAR USUARIO

    private void modificarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   DatosInvalidosException,
                   UsuarioDuplicadoException,
                   PermisoDenegadoException {

        int id = leerEntero("ID del usuario: ");

        Usuario usuario = usuarioServicio.buscarPorId(
                administrador, id);

        System.out.println(usuario);

        String nombre = leerTexto("Nuevo nombre: ");
        String apellido = leerTexto("Nuevo apellido: ");
        String email = leerTexto("Nuevo email: ");

        String contrasena = leerTexto(
                "Nueva contraseña (Enter para mantener la actual): ");

        if (contrasena.isEmpty()) {

            contrasena = null;
        }

        Rol rol = seleccionarRol();

        usuarioServicio.modificar(
                administrador, id, nombre, apellido,
                email, contrasena, rol);

        System.out.println(
                "Usuario modificado correctamente");
    }

    // ELIMINAR USUARIO

    private void eliminarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   PermisoDenegadoException {

        int id = leerEntero("ID del usuario: ");

        String confirmacion = leerTexto(
                "Confirma la eliminacion? (S/N): ");

        if (confirmacion.equalsIgnoreCase("S")) {

            usuarioServicio.eliminar(administrador, id);

            System.out.println(
                    "Usuario eliminado correctamente");

        } else {

            System.out.println("Operacion cancelada");
        }
    }

    // BUSCAR USUARIO

    private void buscarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   PermisoDenegadoException {

        int id = leerEntero("ID del usuario: ");

        Usuario usuario = usuarioServicio.buscarPorId(
                administrador, id);

        System.out.println(usuario);
    }

    // LISTAR USUARIOS

    private void listarUsuarios(Usuario administrador)
            throws PermisoDenegadoException {

        System.out.println("\n=== LISTADO DE USUARIOS ===");

        for (Usuario usuario :
                usuarioServicio.listar(administrador)) {

            System.out.println(usuario);
        }
    }

    // ACTIVAR USUARIO

    private void activarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   PermisoDenegadoException {

        int id = leerEntero("ID del usuario: ");

        usuarioServicio.activar(administrador, id);

        System.out.println(
                "Usuario activado correctamente");
    }

    // DESACTIVAR USUARIO

    private void desactivarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   PermisoDenegadoException {

        int id = leerEntero("ID del usuario: ");

        usuarioServicio.desactivar(administrador, id);

        System.out.println(
                "Usuario desactivado correctamente");
    }

    // SELECCIONAR ROL

    private Rol seleccionarRol() throws DatosInvalidosException {

        System.out.println("\n=== SELECCIONAR ROL ===");
        System.out.println("1. Cliente");
        System.out.println("2. Administrador");
        System.out.println("3. Operador de ventas");
        System.out.println("4. Responsable de logistica");

        int opcion = leerEntero("Seleccione un rol: ");

        switch (opcion) {

            case 1:
                return Rol.CLIENTE;

            case 2:
                return Rol.ADMINISTRADOR;

            case 3:
                return Rol.OPERADOR_VENTAS;

            case 4:
                return Rol.RESPONSABLE_LOGISTICA;

            default:
                throw new DatosInvalidosException(
                        "Rol invalido");
        }
    }

    // LEER TEXTO

    private String leerTexto(String mensaje) {

        System.out.print(mensaje);

        return scanner.nextLine();
    }

    // LEER NUMEROS

    private int leerEntero(String mensaje) {

        while (true) {

            try {

                System.out.print(mensaje);

                return Integer.parseInt(
                        scanner.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println(
                        "Debe ingresar un numero valido");
            }
        }
    }
}