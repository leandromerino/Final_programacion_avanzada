package principal;

import java.util.List;
import java.util.Scanner;

import clases.Usuario;
import enums.Rol;
import excepciones.*;
import servicios.UsuarioServicio;

public class MenuRol {

    private final ValidacionMenu entrada;
    private final UsuarioServicio usuarioServicio;

    public MenuRol(Scanner scanner,
                   UsuarioServicio usuarioServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.usuarioServicio = usuarioServicio;
    }

    public void iniciar(Usuario administrador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE ROLES ===");
            System.out.println("1. Listar roles disponibles");
            System.out.println("2. Consultar permisos de un rol");
            System.out.println("3. Listar usuarios por rol");
            System.out.println("4. Cambiar rol de un usuario");
            System.out.println("0. Volver");

            opcion = entrada.opcion(0, 1, 2, 3, 4);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> listarRoles(administrador));

                case 2 -> entrada.ejecutar(
                        () -> consultarPermisos(administrador));

                case 3 -> entrada.ejecutar(
                        () -> listarUsuariosPorRol(administrador));

                case 4 -> entrada.ejecutar(
                        () -> cambiarRol(administrador));
            }

        } while (opcion != 0);
    }

    private void listarRoles(Usuario administrador)
            throws Exception {

        List<Usuario> usuarios =
                usuarioServicio.listar(administrador);

        for (Rol rol : Rol.values()) {

            long cantidad = usuarios.stream()
                    .filter(u -> u.getRol() == rol)
                    .count();

            System.out.println(
                    rol + " | Usuarios asignados: " + cantidad);
        }
    }

    private void consultarPermisos(Usuario administrador)
            throws Exception {

        usuarioServicio.listar(administrador);

        Rol rol = entrada.elegir(Rol.values());

        System.out.println("\n=== PERMISOS DE " + rol + " ===");

        switch (rol) {

            case CLIENTE -> {

                System.out.println("- Consultar productos");
                System.out.println("- Administrar carrito");
                System.out.println("- Realizar compras");
                System.out.println("- Consultar ordenes y pagos propios");
                System.out.println("- Registrar y consultar envios propios");
                System.out.println("- Consultar seguimiento");
                System.out.println("- Generar reclamos");
                System.out.println("- Solicitar devoluciones");
                System.out.println("- Calificar productos");
                System.out.println("- Consultar calificaciones");
            }

            case ADMINISTRADOR -> {

                System.out.println("- Gestionar usuarios");
                System.out.println("- Gestionar roles");
                System.out.println("- Gestionar productos");
                System.out.println("- Gestionar categorias");
                System.out.println("- Gestionar inventario");
                System.out.println("- Consultar reportes");
            }

            case OPERADOR_VENTAS -> {

                System.out.println("- Administrar ordenes");
                System.out.println("- Procesar y confirmar pagos");
                System.out.println("- Preparar pedidos");
                System.out.println("- Consultar envios");
                System.out.println("- Consultar seguimiento");
                System.out.println("- Confirmar entregas digitales");
                System.out.println("- Gestionar reclamos y devoluciones");
                System.out.println("- Consultar calificaciones");
            }

            case RESPONSABLE_LOGISTICA -> {

                System.out.println("- Registrar envios");
                System.out.println("- Consultar envios");
                System.out.println("- Gestionar estados de entrega");
                System.out.println("- Consultar seguimiento");
                System.out.println("- Confirmar pagos contra entrega");
            }
        }
    }

    private void listarUsuariosPorRol(Usuario administrador)
            throws Exception {

        Rol rol = entrada.elegir(Rol.values());

        List<Usuario> usuarios =
                usuarioServicio.listar(administrador)
                        .stream()
                        .filter(u -> u.getRol() == rol)
                        .toList();

        entrada.mostrar(usuarios);

        System.out.println(
                "Cantidad de usuarios: " + usuarios.size());
    }

    private void cambiarRol(Usuario administrador)
            throws Exception {

        entrada.mostrar(
                usuarioServicio.listar(administrador));

        Usuario usuario = entrada.campo(() -> {

            int id = entrada.enteroPositivo(
                    "ID del usuario: ");

            Usuario encontrado = usuarioServicio.buscarPorId(
                    administrador, id);

            if (encontrado.getId() == administrador.getId()) {

                throw new DatosInvalidosException(
                        "No puede modificar su propio rol.");
            }

            return encontrado;
        });

        System.out.println(usuario);
        System.out.println("Rol actual: " + usuario.getRol());

        Rol nuevoRol = entrada.campo(() -> {

            Rol seleccionado = entrada.elegir(Rol.values());

            if (seleccionado == usuario.getRol()) {

                throw new DatosInvalidosException(
                        "El usuario ya tiene ese rol asignado.");
            }

            return seleccionado;
        });

        if (!entrada.confirmar(
                "Confirma el cambio de rol? (S/N): ")) {

            System.out.println("Operacion cancelada.");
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

        System.out.println("Rol actualizado correctamente.");
        System.out.println("Nuevo rol: " + nuevoRol);
    }
}