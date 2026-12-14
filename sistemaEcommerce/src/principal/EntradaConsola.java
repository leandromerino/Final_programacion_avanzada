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

    // LEER TEXTO OBLIGATORIO

    public String textoObligatorio(String mensaje,
                                   String campo) {

        while (true) {

            String valor = texto(mensaje);

            if (!valor.isBlank()) {

                return valor;
            }

            System.out.println(
                    "Error: El campo " + campo +
                    " no puede estar vacio.");
        }
    }

    // LEER EMAIL

    public String email(String mensaje) {

        while (true) {

            String email = texto(mensaje);

            if (email.isBlank()) {

                System.out.println(
                        "Error: El email es obligatorio.");

            } else if (!email.matches(
                    "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

                System.out.println(
                        "Error: El formato del email es invalido.");

                System.out.println(
                        "Ejemplo: usuario@gmail.com");

            } else {

                return email;
            }
        }
    }

    // LEER CONTRASENA SIN MODIFICARLA

    public String clave(String mensaje) {

        System.out.print(mensaje);

        return scanner.nextLine();
    }

    // VALIDAR CONTRASENA

    public String claveMinima(String mensaje,
                              int minimo,
                              boolean permitirVacia) {

        while (true) {

            String contrasena = clave(mensaje);

            if (permitirVacia && contrasena.isEmpty()) {

                return null;
            }

            if (contrasena.isBlank()) {

                System.out.println(
                        "Error: La contrasena no puede estar vacia.");

            } else if (contrasena.length() < minimo) {

                System.out.println(
                        "Error: La contrasena debe tener al menos " +
                        minimo + " caracteres.");

            } else {

                return contrasena;
            }
        }
    }

    // LEER NUMERO ENTERO

    public int entero(String mensaje) {

        while (true) {

            try {

                return Integer.parseInt(texto(mensaje));

            } catch (NumberFormatException e) {

                System.out.println(
                        "Error: Debe ingresar un numero entero valido.");
            }
        }
    }

    // LEER ENTERO POSITIVO

    public int enteroPositivo(String mensaje) {

        while (true) {

            int numero = entero(mensaje);

            if (numero > 0) {

                return numero;
            }

            System.out.println(
                    "Error: El numero debe ser mayor a cero.");
        }
    }

    // LEER ENTERO NO NEGATIVO

    public int enteroNoNegativo(String mensaje) {

        while (true) {

            int numero = entero(mensaje);

            if (numero >= 0) {

                return numero;
            }

            System.out.println(
                    "Error: El numero no puede ser negativo.");
        }
    }

    // LEER ENTERO DENTRO DE UN RANGO

    public int enteroEnRango(String mensaje,
                            int minimo,
                            int maximo) {

        while (true) {

            int numero = entero(mensaje);

            if (numero >= minimo && numero <= maximo) {

                return numero;
            }

            System.out.println(
                    "Error: Debe ingresar un valor entre " +
                    minimo + " y " + maximo + ".");
        }
    }

    // LEER NUMERO DECIMAL

    public double decimal(String mensaje) {

        while (true) {

            try {

                double valor = Double.parseDouble(
                        texto(mensaje).replace(',', '.'));

                if (Double.isFinite(valor)) {

                    return valor;
                }

            } catch (NumberFormatException e) {

                // Volver a solicitar el valor
            }

            System.out.println(
                    "Error: Debe ingresar un numero decimal valido.");
        }
    }

    // LEER DECIMAL POSITIVO

    public double decimalPositivo(String mensaje) {

        while (true) {

            double valor = decimal(mensaje);

            if (valor > 0) {

                return valor;
            }

            System.out.println(
                    "Error: El valor debe ser mayor a cero.");
        }
    }

    // LEER DECIMAL NO NEGATIVO

    public double decimalNoNegativo(String mensaje) {

        while (true) {

            double valor = decimal(mensaje);

            if (valor >= 0) {

                return valor;
            }

            System.out.println(
                    "Error: El valor no puede ser negativo.");
        }
    }

    // LEER DESCUENTO

    public double descuento(String mensaje) {

        while (true) {

            double valor = decimal(mensaje);

            if (valor >= 0 && valor < 100) {

                return valor;
            }

            System.out.println(
                    "Error: El descuento debe ser mayor o igual a 0 " +
                    "y menor a 100.");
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

                System.out.println(
                        "Error: El importe no puede ser negativo.");

            } catch (NumberFormatException e) {

                System.out.println(
                        "Error: Debe ingresar un importe valido.");
            }
        }
    }

    // LEER IMPORTE POSITIVO

    public BigDecimal importePositivo(String mensaje) {

        while (true) {

            BigDecimal valor = importe(mensaje);

            if (valor.signum() > 0) {

                return valor;
            }

            System.out.println(
                    "Error: El importe debe ser mayor a cero.");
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

            System.out.println(
                    "Error: Debe ingresar S o N.");
        }
    }

    // SELECCIONAR OPCION DE UN ENUM

    public <T extends Enum<T>> T elegir(T[] valores)
            throws DatosInvalidosException {

        if (valores == null || valores.length == 0) {

            throw new DatosInvalidosException(
                    "No hay opciones disponibles.");
        }

        for (int i = 0; i < valores.length; i++) {

            System.out.println(
                    (i + 1) + ". " + valores[i]);
        }

        int opcion = enteroEnRango(
                "Seleccione una opcion: ",
                1,
                valores.length);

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

            System.out.println("No hay registros.");
        }
    }

    // MOSTRAR MENSAJE DE ERROR

    public void mostrarError(Throwable error) {

        String mensaje = error.getMessage();

        if (mensaje == null || mensaje.isBlank()) {

            mensaje = "No se pudo realizar la operacion (" +
                      error.getClass().getSimpleName() + ").";
        }

        System.out.println("\nError: " + mensaje);
    }
}