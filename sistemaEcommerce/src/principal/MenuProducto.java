package principal;

import java.util.Scanner;

import clases.*;
import enums.*;
import excepciones.*;
import servicios.ProductoServicio;
import servicios.CategoriaServicio;

public class MenuProducto {

    private final ValidacionMenu entrada;
    private final ProductoServicio productoServicio;
    private final CategoriaServicio categoriaServicio;

    public MenuProducto(
            Scanner scanner,
            ProductoServicio productoServicio,
            CategoriaServicio categoriaServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.productoServicio = productoServicio;
        this.categoriaServicio = categoriaServicio;
    }

    // MENU ADMINISTRADOR

    public void iniciar(Usuario administrador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE PRODUCTOS ===");
            System.out.println("1. Registrar producto");
            System.out.println("2. Modificar producto");
            System.out.println("3. Buscar producto");
            System.out.println("4. Listar productos");
            System.out.println("5. Listar por categoria");
            System.out.println("6. Activar producto");
            System.out.println("7. Desactivar producto");
            System.out.println("8. Suspender producto");
            System.out.println("9. Aplicar descuento");
            System.out.println("0. Volver");

            opcion = entrada.opcion(
                    0, 1, 2, 3, 4, 5, 6, 7, 8, 9);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> registrarProducto(administrador));

                case 2 -> entrada.ejecutar(
                        () -> modificarProducto(administrador));

                case 3 -> entrada.ejecutar(
                        () -> buscarProducto(administrador));

                case 4 -> entrada.ejecutar(
                        () -> entrada.mostrar(
                                productoServicio.listar(administrador)));

                case 5 -> entrada.ejecutar(
                        () -> listarPorCategoria(administrador));

                case 6 -> entrada.ejecutar(
                        () -> cambiarEstado(administrador, 6));

                case 7 -> entrada.ejecutar(
                        () -> cambiarEstado(administrador, 7));

                case 8 -> entrada.ejecutar(
                        () -> cambiarEstado(administrador, 8));

                case 9 -> entrada.ejecutar(
                        () -> aplicarDescuento(administrador));
            }

        } while (opcion != 0);
    }

    // MENU CONSULTA CLIENTE

    public void iniciarConsulta(Usuario cliente) {

        int opcion;

        do {

            System.out.println("\n=== CONSULTAR PRODUCTOS ===");
            System.out.println("1. Listar productos disponibles");
            System.out.println("2. Buscar producto");
            System.out.println("3. Listar por categoria");
            System.out.println("0. Volver");

            opcion = entrada.opcion(0, 1, 2, 3);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> entrada.mostrar(
                                productoServicio.listar(cliente)));

                case 2 -> entrada.ejecutar(
                        () -> buscarProducto(cliente));

                case 3 -> entrada.ejecutar(
                        () -> listarPorCategoria(cliente));
            }

        } while (opcion != 0);
    }

    // REGISTRAR PRODUCTO

    private void registrarProducto(Usuario administrador)
            throws Exception {

        System.out.println("\n=== REGISTRAR PRODUCTO ===");

        String codigo = entrada.campo(() -> {

            String valor = entrada.textoObligatorio(
                    "Codigo: ", "codigo");

            boolean existe = productoServicio
                    .listar(administrador)
                    .stream()
                    .anyMatch(p ->
                            p.getCodigo().equalsIgnoreCase(valor));

            if (existe) {

                throw new ProductoDuplicadoException(
                        "Ya existe un producto con el codigo " +
                        valor + ".");
            }

            return valor;
        });

        String nombre = entrada.textoObligatorio(
                "Nombre: ", "nombre");

        String descripcion = entrada.textoObligatorio(
                "Descripcion: ", "descripcion");

        double precio = entrada.decimalPositivo(
                "Precio: $");

        int idCategoria = seleccionarCategoria(
                administrador);

        int stock = entrada.enteroNoNegativo(
                "Stock inicial: ");

        System.out.println("\n=== TIPO DE PRODUCTO ===");

        TipoProducto tipo = entrada.elegir(
                TipoProducto.values());

        double peso = tipo == TipoProducto.DIGITAL
                ? 0
                : entrada.decimalNoNegativo(
                        "Peso en kg: ");

        if (tipo == TipoProducto.DIGITAL) {

            System.out.println(
                    "El producto digital no requiere peso.");
        }

        if (!entrada.confirmar(
                "Confirma el registro? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        productoServicio.registrar(
                administrador,
                codigo,
                nombre,
                descripcion,
                precio,
                idCategoria,
                stock,
                peso,
                tipo);

        System.out.println(
                "Producto registrado correctamente.");
    }

    // MODIFICAR PRODUCTO

    private void modificarProducto(Usuario administrador)
            throws Exception {

        Producto producto = seleccionarProducto(
                administrador);

        System.out.println(producto.mostrarInformacion());

        String nombre = entrada.textoObligatorio(
                "Nuevo nombre: ", "nombre");

        String descripcion = entrada.textoObligatorio(
                "Nueva descripcion: ", "descripcion");

        double precio = entrada.decimalPositivo(
                "Nuevo precio: $");

        int idCategoria = seleccionarCategoria(
                administrador);

        double peso = producto.getTipo() == TipoProducto.DIGITAL
                ? 0
                : entrada.decimalNoNegativo(
                        "Nuevo peso en kg: ");

        productoServicio.modificar(
                administrador,
                producto.getCodigo(),
                nombre,
                descripcion,
                precio,
                idCategoria,
                peso);

        System.out.println(
                "Producto modificado correctamente.");
    }

    // SELECCIONAR PRODUCTO EXISTENTE

    private Producto seleccionarProducto(Usuario usuario)
            throws Exception {

        return entrada.campo(() -> {

            String codigo = entrada.textoObligatorio(
                    "Codigo del producto: ", "codigo");

            Producto producto = productoServicio.buscarPorCodigo(
                    usuario, codigo);

            if (producto == null) {

                throw new ProductoNoEncontradoException(
                        "No existe un producto con el codigo " +
                        codigo + ".");
            }

            return producto;
        });
    }

    // SELECCIONAR CATEGORIA ACTIVA

    private int seleccionarCategoria(Usuario administrador)
            throws Exception {

        var categorias = categoriaServicio
                .listar(administrador)
                .stream()
                .filter(c -> c.getEstado() == EstadoCategoria.ACTIVA)
                .toList();

        if (categorias.isEmpty()) {

            throw new DatosInvalidosException(
                    "No hay categorias activas. " +
                    "Debe registrar o activar una categoria.");
        }

        System.out.println("\n=== CATEGORIAS DISPONIBLES ===");

        entrada.mostrar(categorias);

        return entrada.campo(() -> {

            int id = entrada.enteroPositivo(
                    "ID de la categoria: ");

            Categoria categoria =
                    categoriaServicio.buscarPorId(administrador, id);

            if (categoria == null) {

                throw new CategoriaNoEncontradaException(
                        "La categoria ingresada no existe.");
            }

            if (categoria.getEstado() != EstadoCategoria.ACTIVA) {

                throw new DatosInvalidosException(
                        "La categoria seleccionada no esta activa.");
            }

            return categoria.getId();
        });
    }

    // BUSCAR PRODUCTO

    private void buscarProducto(Usuario usuario)
            throws Exception {

        Producto producto = seleccionarProducto(usuario);

        System.out.println(producto.mostrarInformacion());
    }

    // LISTAR POR CATEGORIA

    private void listarPorCategoria(Usuario usuario)
            throws Exception {

        if (usuario.getRol() == Rol.ADMINISTRADOR) {

            entrada.mostrar(
                    categoriaServicio.listar(usuario));
        }

        int id = entrada.campo(() -> {

            int valor = entrada.enteroPositivo(
                    "ID de la categoria: ");

            productoServicio.listarPorCategoria(usuario, valor);

            return valor;
        });

        entrada.mostrar(
                productoServicio.listarPorCategoria(usuario, id));
    }

    // CAMBIAR ESTADO

    private void cambiarEstado(
            Usuario administrador, int operacion)
            throws Exception {

        Producto producto = seleccionarProducto(
                administrador);

        System.out.println("Estado actual: " +
                producto.getEstado());

        if (operacion == 6 && producto.getStock() <= 0) {

            throw new DatosInvalidosException(
                    "No puede activar un producto sin stock. " +
                    "Primero debe ingresar stock desde Inventario.");
        }

        if (operacion == 6 &&
                producto.getEstado() == EstadoProducto.ACTIVO ||
            operacion == 7 &&
                producto.getEstado() == EstadoProducto.INACTIVO ||
            operacion == 8 &&
                producto.getEstado() == EstadoProducto.SUSPENDIDO) {

            throw new DatosInvalidosException(
                    "El producto ya se encuentra en ese estado.");
        }

        if (!entrada.confirmar(
                "Confirma el cambio de estado? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        switch (operacion) {

            case 6 -> productoServicio.activar(
                    administrador, producto.getCodigo());

            case 7 -> productoServicio.desactivar(
                    administrador, producto.getCodigo());

            case 8 -> productoServicio.suspender(
                    administrador, producto.getCodigo());
        }

        System.out.println(
                "Estado del producto actualizado correctamente.");
    }

    // APLICAR DESCUENTO

    private void aplicarDescuento(Usuario administrador)
            throws Exception {

        Producto producto = seleccionarProducto(
                administrador);

        System.out.println("Descuento actual: " +
                producto.getDescuento() + "%");

        double descuento = entrada.descuento(
                "Nuevo descuento (%): ");

        productoServicio.aplicarDescuento(
                administrador,
                producto.getCodigo(),
                descuento);

        System.out.println("Descuento aplicado correctamente.");

        Producto actualizado = productoServicio.buscarPorCodigo(
                administrador, producto.getCodigo());

        System.out.println("Precio final: $" +
                actualizado.calcularPrecioFinal());
    }
}