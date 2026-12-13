package principal;

import java.util.List;
import java.util.Scanner;

import clases.Reporte;
import clases.Usuario;

import enums.TipoReporte;

import excepciones.DatosInvalidosException;
import excepciones.PermisoDenegadoException;

import servicios.ReporteServicio;

public class MenuReporte {

    private final EntradaConsola entrada;
    private final ReporteServicio reporteServicio;

    public MenuReporte(
            Scanner scanner,
            ReporteServicio reporteServicio) {

        this.entrada = new EntradaConsola(scanner);
        this.reporteServicio = reporteServicio;
    }

    // MENU DE REPORTES

    public void iniciar(Usuario administrador) {

        TipoReporte[] reportes = TipoReporte.values();

        int opcion;

        do {

            System.out.println("\n=== REPORTES ===");

            for (int i = 0; i < reportes.length; i++) {

                System.out.println(
                        (i + 1) + ". " +
                        reportes[i].getDescripcion());
            }

            System.out.println("0. Volver");

            opcion = entrada.entero(
                    "Seleccione un reporte: ");

            if (opcion == 0) {

                break;
            }

            try {

                if (opcion < 1 ||
                        opcion > reportes.length) {

                    throw new DatosInvalidosException(
                            "Opcion invalida");
                }

                TipoReporte tipo = reportes[opcion - 1];

                Reporte reporte =
                        reporteServicio.generarReporte(
                                administrador, tipo);

                mostrarReporte(reporte);

            } catch (DatosInvalidosException |
                     PermisoDenegadoException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // MOSTRAR REPORTE

    private void mostrarReporte(Reporte reporte) {

        System.out.println(
                "\n=== " + reporte.titulo().toUpperCase() +
                " ===");

        if (reporte.estaVacio()) {

            System.out.println("No hay registros");
            return;
        }

        List<String> columnas = reporte.columnas();

        List<List<String>> filas = reporte.filas();

        int[] anchos = new int[columnas.size()];

        // CALCULAR ANCHO DE COLUMNAS

        for (int i = 0; i < columnas.size(); i++) {

            anchos[i] = columnas.get(i).length();
        }

        for (List<String> fila : filas) {

            for (int i = 0; i < fila.size(); i++) {

                anchos[i] = Math.max(
                        anchos[i],
                        fila.get(i).length());
            }
        }

        // MOSTRAR ENCABEZADO

        imprimirFila(columnas, anchos);

        int longitud = 1;

        for (int ancho : anchos) {

            longitud += ancho + 3;
        }

        System.out.println("-".repeat(longitud));

        // MOSTRAR REGISTROS

        for (List<String> fila : filas) {

            imprimirFila(fila, anchos);
        }

        System.out.println(
                "\nRegistros del reporte: " +
                reporte.cantidadRegistros());
    }

    // IMPRIMIR FILA

    private void imprimirFila(
            List<String> valores, int[] anchos) {

        for (int i = 0; i < valores.size(); i++) {

            System.out.printf(
                    "| %-" + Math.max(1, anchos[i]) +
                    "s ", valores.get(i));
        }

        System.out.println("|");
    }
}