package principal;

import java.util.Scanner;

import clases.Usuario;
import enums.Rol;

import servicios.UsuarioServicio;
import excepciones.*;

public class MenuUsuario {

    private final EntradaConsola entrada;

    private final UsuarioServicio usuarioServicio;

    private final MenuRol menuRol;
    private final MenuCategoria menuCategoria;
    private final MenuProducto menuProducto;
    private final MenuInventario menuInventario;
    private final MenuCarrito menuCarrito;
    private final MenuOrden menuOrden;
    private final MenuPago menuPago;
    private final MenuEnvio menuEnvio;
    private final MenuSeguimiento menuSeguimiento;
    private final MenuPostCompra menuPostCompra;
    private final MenuReporte menuReporte;

    public MenuUsuario(
            Scanner scanner,
            UsuarioServicio usuarioServicio,
            MenuCategoria menuCategoria,
            MenuProducto menuProducto,
            MenuInventario menuInventario,
            MenuCarrito menuCarrito,
            MenuOrden menuOrden,
            MenuPago menuPago,
            MenuEnvio menuEnvio,
            MenuSeguimiento menuSeguimiento,
            MenuPostCompra menuPostCompra,
            MenuReporte menuReporte) {

        this.entrada = new EntradaConsola(scanner);

        this.usuarioServicio = usuarioServicio;
        this.menuRol = new MenuRol(scanner, usuarioServicio);
        this.menuCategoria = menuCategoria;
        this.menuProducto = menuProducto;
        this.menuInventario = menuInventario;
        this.menuCarrito = menuCarrito;
        this.menuOrden = menuOrden;
        this.menuPago = menuPago;
        this.menuEnvio = menuEnvio;
        this.menuSeguimiento = menuSeguimiento;
        this.menuPostCompra = menuPostCompra;
        this.menuReporte = menuReporte;
    }

    // CREAR ADMINISTRADOR INICIAL

    public void crearAdministradorInicial() {

        boolean creado = false;

        while (!creado) {

            System.out.println(
                    "\n=== ADMINISTRADOR INICIAL ===");

            try {

                String nombre = entrada.texto("Nombre: ");
                String apellido = entrada.texto("Apellido: ");
                String email = entrada.texto("Email: ");
                String contrasena = entrada.clave("Contrasena: ");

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
            System.out.println("13. Salir (tambien 0)");

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

            switch (opcion) {

                case 1:
                    iniciarSesion();
                    break;

                case 0:
                case 13:
                    System.out.println("Hasta luego");
                    break;

                default:
                    System.out.println("Opcion invalida");
            }

        } while (opcion != 0 && opcion != 13);
    }

    // INICIAR SESION

    private void iniciarSesion() {

        try {

            System.out.println("\n=== INICIO DE SESION ===");

            String email = entrada.texto("Email: ");

            String contrasena = entrada.clave(
                    "Contrasena: ");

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
                    menuResponsableLogistica(usuario);
                    break;
            }

        } catch (DatosInvalidosException |
                 PermisoDenegadoException |
                 IllegalStateException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    // MENU ADMINISTRADOR

    private void menuAdministrador(Usuario administrador) {

        int opcion;

        do {

            System.out.println("\n=== MENU ADMINISTRADOR ===");
            System.out.println("1. Gestion de usuarios");
            System.out.println("2. Gestion de roles");
            System.out.println("3. Gestion de productos");
            System.out.println("4. Gestion de categorias");
            System.out.println("5. Gestion de inventario");
            System.out.println("12. Reportes");
            System.out.println("0. Cerrar sesion");

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

            switch (opcion) {

                case 1:
                    gestionarUsuarios(administrador);
                    break;

                case 2:
                    menuRol.iniciar(administrador);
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

                case 12:
                    menuReporte.iniciar(administrador);
                    break;

                case 0:
                    System.out.println("Sesion cerrada");
                    break;

                default:
                    System.out.println("Opcion invalida");
            }

        } while (opcion != 0);
    }

    // MENU CLIENTE

    private void menuCliente(Usuario cliente) {

        int opcion;

        do {

            System.out.println("\n=== MENU CLIENTE ===");
            System.out.println("3. Consultar productos");
            System.out.println("6. Carrito de compras");
            System.out.println("7. Ordenes de compra");
            System.out.println("8. Consultar pagos");
            System.out.println("9. Gestion de envios");
            System.out.println("10. Seguimiento de pedidos");
            System.out.println("11. Post compra");
            System.out.println("0. Cerrar sesion");

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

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

                case 8:
                    menuPago.iniciarCliente(cliente);
                    break;

                case 9:
                    menuEnvio.iniciar(cliente);
                    break;

                case 10:
                    menuSeguimiento.iniciar(cliente);
                    break;

                case 11:
                    menuPostCompra.iniciar(cliente);
                    break;

                case 0:
                    System.out.println("Sesion cerrada");
                    break;

                default:
                    System.out.println("Opcion invalida");
            }

        } while (opcion != 0);
    }

    // MENU OPERADOR DE VENTAS

    private void menuOperadorVentas(Usuario operador) {

        int opcion;

        do {

            System.out.println(
                    "\n=== MENU OPERADOR DE VENTAS ===");

            System.out.println("7. Gestion de ordenes");
            System.out.println("8. Procesamiento de pagos");
            System.out.println("9. Preparacion de pedidos");
            System.out.println("10. Seguimiento de pedidos");
            System.out.println("11. Reclamos y devoluciones");
            System.out.println("0. Cerrar sesion");

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

            switch (opcion) {

                case 7:
                    menuOrden.iniciarOperador(operador);
                    break;

                case 8:
                    menuPago.iniciarOperador(operador);
                    break;

                case 9:
                    menuEnvio.iniciar(operador);
                    break;

                case 10:
                    menuSeguimiento.iniciar(operador);
                    break;

                case 11:
                    menuPostCompra.iniciar(operador);
                    break;

                case 0:
                    System.out.println("Sesion cerrada");
                    break;

                default:
                    System.out.println("Opcion invalida");
            }

        } while (opcion != 0);
    }

    // MENU RESPONSABLE DE LOGISTICA

    private void menuResponsableLogistica(
            Usuario responsable) {

        int opcion;

        do {

            System.out.println(
                    "\n=== MENU RESPONSABLE DE LOGISTICA ===");

            System.out.println("9. Gestion de envios");
            System.out.println("10. Seguimiento de pedidos");
            System.out.println("0. Cerrar sesion");

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

            switch (opcion) {

                case 9:
                    menuEnvio.iniciar(responsable);
                    break;

                case 10:
                    menuSeguimiento.iniciar(responsable);
                    break;

                case 0:
                    System.out.println("Sesion cerrada");
                    break;

                default:
                    System.out.println("Opcion invalida");
            }

        } while (opcion != 0);
    }

    // GESTION DE USUARIOS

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

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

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

        String nombre = entrada.texto("Nombre: ");
        String apellido = entrada.texto("Apellido: ");
        String email = entrada.texto("Email: ");
        String contrasena = entrada.clave("Contrasena: ");

        Rol rol = seleccionarRol();

        usuarioServicio.registrar(
                administrador,
                nombre,
                apellido,
                email,
                contrasena,
                rol);

        System.out.println(
                "Usuario registrado correctamente");
    }

    // MODIFICAR USUARIO

    private void modificarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   DatosInvalidosException,
                   UsuarioDuplicadoException,
                   PermisoDenegadoException {

        int id = entrada.entero("ID del usuario: ");

        Usuario usuario = usuarioServicio.buscarPorId(
                administrador, id);

        System.out.println(usuario);

        String nombre = entrada.texto("Nuevo nombre: ");
        String apellido = entrada.texto("Nuevo apellido: ");
        String email = entrada.texto("Nuevo email: ");

        String contrasena = entrada.clave(
                "Nueva contrasena (Enter para conservar): ");

        if (contrasena.isEmpty()) {

            contrasena = null;
        }

        Rol rol = seleccionarRol();

        usuarioServicio.modificar(
                administrador,
                id,
                nombre,
                apellido,
                email,
                contrasena,
                rol);

        System.out.println(
                "Usuario modificado correctamente");
    }

    // ELIMINAR USUARIO

    private void eliminarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   PermisoDenegadoException {

        int id = entrada.entero("ID del usuario: ");

        if (entrada.confirmar(
                "Confirma la eliminacion? (S/N): ")) {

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

        int id = entrada.entero("ID del usuario: ");

        System.out.println(
                usuarioServicio.buscarPorId(administrador, id));
    }

    // LISTAR USUARIOS

    private void listarUsuarios(Usuario administrador)
            throws PermisoDenegadoException {

        System.out.println("\n=== LISTADO DE USUARIOS ===");

        entrada.mostrar(
                usuarioServicio.listar(administrador));
    }

    // ACTIVAR USUARIO

    private void activarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   PermisoDenegadoException {

        int id = entrada.entero("ID del usuario: ");

        usuarioServicio.activar(administrador, id);

        System.out.println(
                "Usuario activado correctamente");
    }

    // DESACTIVAR USUARIO

    private void desactivarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   PermisoDenegadoException {

        int id = entrada.entero("ID del usuario: ");

        usuarioServicio.desactivar(administrador, id);

        System.out.println(
                "Usuario desactivado correctamente");
    }

    // SELECCIONAR ROL

    private Rol seleccionarRol()
            throws DatosInvalidosException {

        System.out.println("\n=== SELECCIONAR ROL ===");

        return entrada.elegir(Rol.values());
    }
}