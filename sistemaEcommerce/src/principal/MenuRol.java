package principal;

import java.util.List;
import java.util.Scanner;

import clases.Usuario;
import enums.Rol;

import servicios.UsuarioServicio;
import excepciones.*;

public class MenuRol {

    private final EntradaConsola entrada;
    private final UsuarioServicio usuarioServicio;

    public MenuRol(Scanner scanner,
                   UsuarioServicio usuarioServicio) {

        this.entrada = new EntradaConsola(scanner);
        this.usuarioServicio = usuarioServicio;
    }

    // MENU DE ROLES

    public void iniciar(Usuario administrador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE ROLES ===");
            System.out.println("1. Listar roles disponibles");
            System.out.println("2. Consultar permisos de un rol");
            System.out.println("3. Listar usuarios por rol");
            System.out.println("4. Cambiar rol de un usuario");
            System.out.println("0. Volver");

            opcion = entrada.entero(
                    "Seleccione una opcion: ");

            try {

                switch (opcion) {

                    case 1:
                        listarRoles(administrador);
                        break;

                    case 2:
                        consultarPermisos(administrador);
                        break;

                    case 3:
                        listarUsuariosPorRol(administrador);
                        break;

                    case 4:
                        cambiarRol(administrador);
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcion invalida");
                }

            } catch (DatosInvalidosException |
                     UsuarioNoEncontradoException |
                     UsuarioDuplicadoException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // LISTAR ROLES DISPONIBLES

    private void listarRoles(Usuario administrador)
            throws PermisoDenegadoException {

        List<Usuario> usuarios =
                usuarioServicio.listar(administrador);

        System.out.println("\n=== ROLES DISPONIBLES ===");

        for (Rol rol : Rol.values()) {

            long cantidad = usuarios.stream()
                    .filter(usuario -> usuario.getRol() == rol)
                    .count();

            System.out.println(
                    rol + " | Usuarios asignados: " + cantidad);
        }
    }

    // CONSULTAR PERMISOS

    private void consultarPermisos(Usuario administrador)
            throws PermisoDenegadoException,
                   DatosInvalidosException {

        usuarioServicio.listar(administrador);

        System.out.println("\n=== SELECCIONAR ROL ===");

        Rol rol = entrada.elegir(Rol.values());

        System.out.println("\n=== PERMISOS DE " + rol + " ===");

        switch (rol) {

            case CLIENTE:

                System.out.println("- Consultar productos");
                System.out.println("- Administrar carrito");
                System.out.println("- Realizar compras");
                System.out.println("- Consultar ordenes");
                System.out.println("- Consultar pagos");
                System.out.println("- Registrar y consultar envios propios");
                System.out.println("- Consultar seguimiento");
                System.out.println("- Generar reclamos");
                System.out.println("- Solicitar devoluciones");
                System.out.println("- Calificar productos");

                break;

            case ADMINISTRADOR:

                System.out.println("- Gestionar usuarios");
                System.out.println("- Gestionar roles");
                System.out.println("- Gestionar productos");
                System.out.println("- Gestionar categorias");
                System.out.println("- Gestionar inventario");
                System.out.println("- Consultar reportes");

                break;

            case OPERADOR_VENTAS:

                System.out.println("- Administrar ordenes");
                System.out.println("- Procesar y confirmar pagos");
                System.out.println("- Preparar pedidos");
                System.out.println("- Consultar envios");
                System.out.println("- Consultar seguimiento");
                System.out.println("- Confirmar entregas digitales");
                System.out.println("- Gestionar reclamos");
                System.out.println("- Gestionar devoluciones");

                break;

            case RESPONSABLE_LOGISTICA:

                System.out.println("- Registrar envios");
                System.out.println("- Consultar envios");
                System.out.println("- Gestionar estados de entrega");
                System.out.println("- Consultar seguimiento");
                System.out.println("- Confirmar pagos contra entrega");

                break;
        }
    }

    // LISTAR USUARIOS POR ROL

    private void listarUsuariosPorRol(Usuario administrador)
            throws PermisoDenegadoException,
                   DatosInvalidosException {

        List<Usuario> usuarios =
                usuarioServicio.listar(administrador);

        System.out.println("\n=== SELECCIONAR ROL ===");

        Rol rol = entrada.elegir(Rol.values());

        List<Usuario> resultado = usuarios.stream()
                .filter(usuario -> usuario.getRol() == rol)
                .toList();

        System.out.println("\n=== USUARIOS CON ROL " + rol + " ===");

        entrada.mostrar(resultado);

        System.out.println(
                "Cantidad de usuarios: " + resultado.size());
    }

    // CAMBIAR ROL DE UN USUARIO

    private void cambiarRol(Usuario administrador)
            throws DatosInvalidosException,
                   UsuarioNoEncontradoException,
                   UsuarioDuplicadoException,
                   PermisoDenegadoException {

        System.out.println("\n=== LISTADO DE USUARIOS ===");

        entrada.mostrar(
                usuarioServicio.listar(administrador));

        int id = entrada.entero("ID del usuario: ");

        Usuario usuario = usuarioServicio.buscarPorId(
                administrador, id);

        if (usuario.getId() == administrador.getId()) {

            throw new PermisoDenegadoException(
                    "No puede modificar su propio rol");
        }

        System.out.println("\nUsuario: " +
                usuario.getNombre() + " " +
                usuario.getApellido());

        System.out.println("Rol actual: " +
                usuario.getRol());

        System.out.println("\n=== SELECCIONAR NUEVO ROL ===");

        Rol nuevoRol = entrada.elegir(Rol.values());

        if (usuario.getRol() == nuevoRol) {

            throw new DatosInvalidosException(
                    "El usuario ya tiene ese rol asignado");
        }

        if (!entrada.confirmar(
                "Confirma el cambio de rol? (S/N): ")) {

            System.out.println("Operacion cancelada");
            return;
        }

        usuarioServicio.modificar(
                administrador,
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                null,
                nuevoRol);

        System.out.println(
                "\nRol actualizado correctamente");

        System.out.println(
                "Nuevo rol: " + nuevoRol);
    }
}