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

        while (true) {

            System.out.println(
                    "\n=== ADMINISTRADOR INICIAL ===");

            try {

                String nombre = entrada.textoObligatorio(
                        "Nombre: ", "nombre");

                String apellido = entrada.textoObligatorio(
                        "Apellido: ", "apellido");

                String email = entrada.email("Email: ");

                String contrasena = entrada.claveMinima(
                        "Contrasena: ", 8, false);

                usuarioServicio.crearAdministradorInicial(
                        nombre, apellido, email, contrasena);

                System.out.println(
                        "Administrador creado correctamente.");

                return;

            } catch (DatosInvalidosException |
                     UsuarioDuplicadoException e) {

                entrada.mostrarError(e);

                System.out.println(
                        "Vuelva a ingresar los datos.");

            } catch (PermisoDenegadoException e) {

                entrada.mostrarError(e);

                return;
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
                    System.out.println("Hasta luego.");
                    break;

                default:
                    System.out.println(
                            "Error: Opcion invalida. " +
                            "Seleccione una opcion del menu.");
            }

        } while (opcion != 0 && opcion != 13);
    }

    // INICIAR SESION

    private void iniciarSesion() {

        while (true) {

            try {

                System.out.println("\n=== INICIO DE SESION ===");

                String email = entrada.email("Email: ");

                String contrasena = entrada.clave(
                        "Contrasena: ");

                if (contrasena.isBlank()) {

                    throw new DatosInvalidosException(
                            "La contrasena no puede estar vacia.");
                }

                Usuario usuario = usuarioServicio.iniciarSesion(
                        email, contrasena);

                System.out.println(
                        "\nSesion iniciada correctamente.");

                System.out.println(
                        "Bienvenido " + usuario.getNombre());

                System.out.println(
                        "Rol: " + usuario.getRol());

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

                return;

            } catch (DatosInvalidosException |
                     PermisoDenegadoException e) {

                entrada.mostrarError(e);

                if (!entrada.confirmar(
                        "Desea volver a intentarlo? (S/N): ")) {

                    return;
                }

            } catch (IllegalStateException e) {

                entrada.mostrarError(e);

                return;
            }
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
                    System.out.println("Sesion cerrada.");
                    break;

                default:
                    System.out.println(
                            "Error: Opcion invalida. " +
                            "Seleccione una opcion del menu.");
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
                    System.out.println("Sesion cerrada.");
                    break;

                default:
                    System.out.println(
                            "Error: Opcion invalida. " +
                            "Seleccione una opcion del menu.");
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
                    System.out.println("Sesion cerrada.");
                    break;

                default:
                    System.out.println(
                            "Error: Opcion invalida. " +
                            "Seleccione una opcion del menu.");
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
                    System.out.println("Sesion cerrada.");
                    break;

                default:
                    System.out.println(
                            "Error: Opcion invalida. " +
                            "Seleccione una opcion del menu.");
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

            opcion = entrada.enteroEnRango(
                    "Seleccione una opcion: ", 0, 7);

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
                }

            } catch (DatosInvalidosException |
                     UsuarioDuplicadoException |
                     UsuarioNoEncontradoException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                entrada.mostrarError(e);
            }

        } while (opcion != 0);
    }

    // REGISTRAR USUARIO

    private void registrarUsuario(Usuario administrador)
            throws DatosInvalidosException,
                   UsuarioDuplicadoException,
                   PermisoDenegadoException {

        while (true) {

            System.out.println("\n=== REGISTRAR USUARIO ===");

            try {

                String nombre = entrada.textoObligatorio(
                        "Nombre: ", "nombre");

                String apellido = entrada.textoObligatorio(
                        "Apellido: ", "apellido");

                String email = solicitarEmailDisponible(
                        administrador, 0);

                String contrasena = entrada.claveMinima(
                        "Contrasena (minimo 8 caracteres): ",
                        8,
                        false);

                Rol rol = seleccionarRol();

                usuarioServicio.registrar(
                        administrador,
                        nombre,
                        apellido,
                        email,
                        contrasena,
                        rol);

                System.out.println(
                        "\nUsuario registrado correctamente.");

                return;

            } catch (DatosInvalidosException |
                     UsuarioDuplicadoException e) {

                entrada.mostrarError(e);

                if (!entrada.confirmar(
                        "Desea volver a intentarlo? (S/N): ")) {

                    return;
                }
            }
        }
    }

    // MODIFICAR USUARIO

    private void modificarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   DatosInvalidosException,
                   UsuarioDuplicadoException,
                   PermisoDenegadoException {

        System.out.println("\n=== MODIFICAR USUARIO ===");

        Usuario usuario = seleccionarUsuario(administrador);

        if (usuario == null) {

            return;
        }

        while (true) {

            try {

                System.out.println(usuario);

                String nombre = entrada.textoObligatorio(
                        "Nuevo nombre: ", "nombre");

                String apellido = entrada.textoObligatorio(
                        "Nuevo apellido: ", "apellido");

                String email = solicitarEmailDisponible(
                        administrador, usuario.getId());

                String contrasena = entrada.claveMinima(
                        "Nueva contrasena (Enter para conservar): ",
                        8,
                        true);

                Rol rol;

                if (usuario.getId() == administrador.getId()) {

                    rol = usuario.getRol();

                    System.out.println(
                            "Se conservara su rol de administrador.");

                } else {

                    rol = seleccionarRol();
                }

                usuarioServicio.modificar(
                        administrador,
                        usuario.getId(),
                        nombre,
                        apellido,
                        email,
                        contrasena,
                        rol);

                System.out.println(
                        "\nUsuario modificado correctamente.");

                return;

            } catch (DatosInvalidosException |
                     UsuarioDuplicadoException e) {

                entrada.mostrarError(e);

                if (!entrada.confirmar(
                        "Desea volver a intentarlo? (S/N): ")) {

                    return;
                }
            }
        }
    }

    // VALIDAR EMAIL DISPONIBLE

    private String solicitarEmailDisponible(
            Usuario administrador,
            int idUsuarioActual)
            throws PermisoDenegadoException {

        while (true) {

            String email = entrada.email("Email: ");

            boolean existe = usuarioServicio.listar(administrador)
                    .stream()
                    .anyMatch(usuario ->
                            usuario.getId() != idUsuarioActual &&
                            usuario.getEmail().equalsIgnoreCase(email));

            if (!existe) {

                return email;
            }

            System.out.println(
                    "Error: El email ingresado ya esta registrado.");

            System.out.println(
                    "Ingrese un email diferente.");
        }
    }

    // SELECCIONAR USUARIO Y VALIDAR ID

    private Usuario seleccionarUsuario(
            Usuario administrador)
            throws PermisoDenegadoException {

        while (true) {

            int id = entrada.enteroNoNegativo(
                    "ID del usuario (0 para cancelar): ");

            if (id == 0) {

                System.out.println("Operacion cancelada.");

                return null;
            }

            try {

                return usuarioServicio.buscarPorId(
                        administrador, id);

            } catch (UsuarioNoEncontradoException e) {

                System.out.println(
                        "Error: No existe un usuario con ID " + id + ".");

                System.out.println(
                        "Ingrese nuevamente el ID.");
            }
        }
    }

    // ELIMINAR USUARIO

    private void eliminarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   PermisoDenegadoException {

        System.out.println("\n=== ELIMINAR USUARIO ===");

        Usuario usuario = seleccionarUsuario(administrador);

        if (usuario == null) {

            return;
        }

        System.out.println(usuario);

        if (entrada.confirmar(
                "Confirma la eliminacion? (S/N): ")) {

            usuarioServicio.eliminar(
                    administrador, usuario.getId());

            System.out.println(
                    "Usuario eliminado correctamente.");

        } else {

            System.out.println("Operacion cancelada.");
        }
    }

    // BUSCAR USUARIO

    private void buscarUsuario(Usuario administrador)
            throws PermisoDenegadoException {

        System.out.println("\n=== BUSCAR USUARIO ===");

        Usuario usuario = seleccionarUsuario(administrador);

        if (usuario != null) {

            System.out.println(usuario);
        }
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

        System.out.println("\n=== ACTIVAR USUARIO ===");

        Usuario usuario = seleccionarUsuario(administrador);

        if (usuario == null) {

            return;
        }

        usuarioServicio.activar(
                administrador, usuario.getId());

        System.out.println(
                "Usuario activado correctamente.");
    }

    // DESACTIVAR USUARIO

    private void desactivarUsuario(Usuario administrador)
            throws UsuarioNoEncontradoException,
                   PermisoDenegadoException {

        System.out.println("\n=== DESACTIVAR USUARIO ===");

        Usuario usuario = seleccionarUsuario(administrador);

        if (usuario == null) {

            return;
        }

        usuarioServicio.desactivar(
                administrador, usuario.getId());

        System.out.println(
                "Usuario desactivado correctamente.");
    }

    // SELECCIONAR ROL

    private Rol seleccionarRol()
            throws DatosInvalidosException {

        System.out.println("\n=== SELECCIONAR ROL ===");

        return entrada.elegir(Rol.values());
    }
}