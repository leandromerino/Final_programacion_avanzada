package clases;

import java.util.List;

public record Reporte(
        String titulo,
        List<String> columnas,
        List<List<String>> filas) {

    public Reporte {

        columnas = List.copyOf(columnas);

        filas = filas.stream()
                .map(fila -> List.copyOf(fila))
                .toList();
    }

    public boolean estaVacio() {

        return filas.isEmpty();
    }

    public int cantidadRegistros() {

        return filas.size();
    }
}