package principal;

import java.util.Arrays;
import java.util.Scanner;

import excepciones.*;

public class ValidacionMenu extends EntradaConsola {

    public ValidacionMenu(Scanner scanner) {
        super(scanner);
    }

    @FunctionalInterface
    public interface Accion {

        void ejecutar() throws Exception;
    }

    @FunctionalInterface
    public interface Consulta<T> {

        T ejecutar() throws Exception;
    }

    // CANCELACION VOLUNTARIA DE UNA OPERACION

    private static class OperacionCancelada
            extends RuntimeException {

        private static final long serialVersionUID = 1L;
    }

    // VALIDAR OPCIONES DEL MENU

    public int opcion(int... opcionesPermitidas) {

        while (true) {

            int opcion = entero("Seleccione una opcion: ");

            boolean valida = Arrays.stream(opcionesPermitidas)
                    .anyMatch(valor -> valor == opcion);

            if (valida) {
                return opcion;
            }

            System.out.println(
                    "Error: La opcion ingresada no es valida.");

            System.out.println(
                    "Seleccione una de las opciones del menu.");
        }
    }

    // EJECUTAR OPERACION CON MANEJO DE ERRORES

    public void ejecutar(Accion accion) {

        while (true) {

            try {

                accion.ejecutar();
                return;

            } catch (OperacionCancelada e) {

                System.out.println("Operacion cancelada.");
                return;

            } catch (Exception e) {

                mostrarError(e);

                if (!esRecuperable(e)) {
                    return;
                }

                if (!confirmar(
                        "Desea volver a intentarlo? (S/N): ")) {

                    return;
                }
            }
        }
    }

    // REINTENTAR SOLAMENTE EL DATO INCORRECTO

    public <T> T campo(Consulta<T> consulta)
            throws Exception {

        while (true) {

            try {

                return consulta.ejecutar();

            } catch (Exception e) {

                if (!esRecuperable(e)) {
                    throw e;
                }

                mostrarError(e);

                if (!confirmar(
                        "Desea corregir el dato y reintentar? (S/N): ")) {

                    throw new OperacionCancelada();
                }
            }
        }
    }

    // IDENTIFICAR ERRORES QUE PUEDEN CORREGIRSE

    private boolean esRecuperable(Exception e) {

        return e instanceof DatosInvalidosException
                || e instanceof UsuarioDuplicadoException
                || e instanceof UsuarioNoEncontradoException
                || e instanceof ProductoDuplicadoException
                || e instanceof ProductoNoEncontradoException
                || e instanceof CategoriaDuplicadaException
                || e instanceof CategoriaNoEncontradaException
                || e instanceof StockInsuficienteException
                || e instanceof PagoRechazadoException
                || e instanceof OrdenNoEncontradaException
                || e instanceof EnvioNoEncontradoException;
    }
}