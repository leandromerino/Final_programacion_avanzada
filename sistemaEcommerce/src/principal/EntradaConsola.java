package principal;

import java.math.BigDecimal;
import java.util.Scanner;

import excepciones.DatosInvalidosException;

public class EntradaConsola {

    private final Scanner scanner;

    public EntradaConsola(Scanner scanner) {

        this.scanner = scanner;
    }

    // LEER TEXTO

    public String texto(String mensaje) {

        System.out.print(mensaje);

        return scanner.nextLine().trim();
    }

    // LEER CONTRASEÑA

    public String clave(String mensaje) {

        System.out.print(mensaje);

        return scanner.nextLine();
    }

    // LEER ENTERO

    public int entero(String mensaje) {

        while (true) {

            try {

                return Integer.parseInt(texto(mensaje));

            } catch (NumberFormatException e) {

                System.out.println(
                        "Ingrese un numero entero valido");
            }
        }
    }

    // LEER IMPORTE

    public BigDecimal importe(String mensaje) {

        while (true) {

            try {

                BigDecimal valor = new BigDecimal(
                        texto(mensaje).replace(',', '.'));

                if (valor.signum() >= 0) {

                    return valor;
                }

            } catch (NumberFormatException e) {

                // Solicitar nuevamente el importe
            }

            System.out.println("Importe invalido");
        }
    }

    // LEER CONFIRMACION

    public boolean confirmar(String mensaje) {

        while (true) {

            String respuesta = texto(mensaje);

            if (respuesta.equalsIgnoreCase("S")) {

                return true;
            }

            if (respuesta.equalsIgnoreCase("N")) {

                return false;
            }

            System.out.println("Ingrese S o N");
        }
    }

    // SELECCIONAR ENUM

    public <T extends Enum<T>> T elegir(T[] valores)
            throws DatosInvalidosException {

        for (int i = 0; i < valores.length; i++) {

            System.out.println(
                    (i + 1) + ". " + valores[i]);
        }

        int opcion = entero("Seleccione una opcion: ");

        if (opcion < 1 || opcion > valores.length) {

            throw new DatosInvalidosException(
                    "Opcion invalida");
        }

        return valores[opcion - 1];
    }

    // MOSTRAR COLECCION

    public void mostrar(Iterable<?> elementos) {

        boolean vacio = true;

        for (Object elemento : elementos) {

            System.out.println(elemento);

            vacio = false;
        }

        if (vacio) {

            System.out.println("No hay registros");
        }
    }
}