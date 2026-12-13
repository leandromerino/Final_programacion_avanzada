package clases;

import java.time.LocalDateTime;

public record Calificacion(
        int clienteId,
        String codigoProducto,
        int puntuacion,
        String comentario,
        LocalDateTime fecha) {

    @Override
    public String toString() {

        return "Producto: " + codigoProducto +
               " | Cliente: " + clienteId +
               " | Puntuacion: " + puntuacion + "/5" +
               " | Comentario: " + comentario +
               " | Fecha: " + fecha;
    }
}