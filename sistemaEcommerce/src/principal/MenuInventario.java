package principal;

import java.util.Scanner;

import clases.Usuario;
import excepciones.DatosInvalidosException;
import excepciones.StockInsuficienteException;

import servicios.InventarioServicio;

public class MenuInventario {

    private final ValidacionMenu entrada;
    private final InventarioServicio inventarioServicio;

    public MenuInventario(
            Scanner scanner,
            InventarioServicio inventarioServicio) {

        this.entrada = new ValidacionMenu(scanner);
        this.inventarioServicio = inventarioServicio;
    }

    public void iniciar(Usuario administrador) {

        int opcion;

        do {

            System.out.println("\n=== GESTION DE INVENTARIO ===");
            System.out.println("1. Ingresar stock");
            System.out.println("2. Egresar stock");
            System.out.println("3. Ajustar stock");
            System.out.println("4. Consultar stock");
            System.out.println("5. Listar stock");
            System.out.println("6. Historial de un producto");
            System.out.println("7. Historial general");
            System.out.println("0. Volver");

            opcion = entrada.opcion(0, 1, 2, 3, 4, 5, 6, 7);

            switch (opcion) {

                case 1 -> entrada.ejecutar(
                        () -> ingresarStock(administrador));

                case 2 -> entrada.ejecutar(
                        () -> egresarStock(administrador));

                case 3 -> entrada.ejecutar(
                        () -> ajustarStock(administrador));

                case 4 -> entrada.ejecutar(
                        () -> consultarStock(administrador));

                case 5 -> entrada.ejecutar(
                        () -> entrada.mostrar(
                                inventarioServicio.listarStock(
                                        administrador)));

                case 6 -> entrada.ejecutar(
                        () -> consultarHistorial(administrador));

                case 7 -> entrada.ejecutar(
                        () -> entrada.mostrar(
                                inventarioServicio.obtenerTodosMovimientos(
                                        administrador)));
            }

        } while (opcion != 0);
    }

    // SELECCIONAR PRODUCTO

    private String seleccionarCodigo(Usuario administrador)
            throws Exception {

        return entrada.campo(() -> {

            String codigo = entrada.textoObligatorio(
                    "Codigo del producto: ", "codigo");

            inventarioServicio.consultarStock(
                    administrador, codigo);

            return codigo;
        });
    }

    // INGRESAR STOCK

    private void ingresarStock(Usuario administrador)
            throws Exception {

        String codigo = seleccionarCodigo(administrador);

        int stock = inventarioServicio.consultarStock(
                administrador, codigo);

        System.out.println("Stock actual: " + stock);

        int cantidad = entrada.campo(() -> {

            int valor = entrada.enteroPositivo(
                    "Cantidad a ingresar: ");

            if ((long) stock + valor > Integer.MAX_VALUE) {

                throw new DatosInvalidosException(
                        "La cantidad supera el limite de stock permitido.");
            }

            return valor;
        });

        String motivo = entrada.textoObligatorio(
                "Motivo del ingreso: ", "motivo");

        inventarioServicio.ingresarStock(
                administrador, codigo, cantidad, motivo);

        mostrarResultado(administrador, codigo);
    }

    // EGRESAR STOCK

    private void egresarStock(Usuario administrador)
            throws Exception {

        String codigo = seleccionarCodigo(administrador);

        int stock = inventarioServicio.consultarStock(
                administrador, codigo);

        System.out.println("Stock disponible: " + stock);

        if (stock == 0) {

            throw new StockInsuficienteException(
                    "El producto no tiene stock disponible.");
        }

        int cantidad = entrada.enteroEnRango(
                "Cantidad a retirar: ", 1, stock);

        String motivo = entrada.textoObligatorio(
                "Motivo del egreso: ", "motivo");

        inventarioServicio.egresarStock(
                administrador, codigo, cantidad, motivo);

        mostrarResultado(administrador, codigo);
    }

    // AJUSTAR STOCK

    private void ajustarStock(Usuario administrador)
            throws Exception {

        String codigo = seleccionarCodigo(administrador);

        int stock = inventarioServicio.consultarStock(
                administrador, codigo);

        System.out.println("Stock actual: " + stock);

        int nuevoStock = entrada.campo(() -> {

            int valor = entrada.enteroNoNegativo(
                    "Nuevo stock: ");

            if (valor == stock) {

                throw new DatosInvalidosException(
                        "El nuevo stock no puede ser igual al actual.");
            }

            return valor;
        });

        String motivo = entrada.textoObligatorio(
                "Motivo del ajuste: ", "motivo");

        if (!entrada.confirmar(
                "Confirma el ajuste? (S/N): ")) {

            System.out.println("Operacion cancelada.");
            return;
        }

        inventarioServicio.ajustarStock(
                administrador, codigo, nuevoStock, motivo);

        mostrarResultado(administrador, codigo);
    }

    // CONSULTAR STOCK

    private void consultarStock(Usuario administrador)
            throws Exception {

        String codigo = seleccionarCodigo(administrador);

        int stock = inventarioServicio.consultarStock(
                administrador, codigo);

        System.out.println("Stock disponible: " + stock);
    }

    // CONSULTAR HISTORIAL

    private void consultarHistorial(Usuario administrador)
            throws Exception {

        String codigo = seleccionarCodigo(administrador);

        entrada.mostrar(
                inventarioServicio.obtenerHistorial(
                        administrador, codigo));
    }

    // MOSTRAR RESULTADO

    private void mostrarResultado(
            Usuario administrador, String codigo)
            throws Exception {

        System.out.println(
                "Movimiento registrado correctamente.");

        System.out.println("Stock actualizado: " +
                inventarioServicio.consultarStock(
                        administrador, codigo));
    }
}