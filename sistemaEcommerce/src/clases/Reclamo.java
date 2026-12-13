package clases;

import java.time.LocalDateTime;

import enums.EstadoReclamo;

public record Reclamo(
        String numero,
        int clienteId,
        String numeroOrden,
        String motivo,
        LocalDateTime fecha,
        EstadoReclamo estado) {

    @Override
    public String toString() {

        return "Reclamo: " + numero +
               " | Cliente: " + clienteId +
               " | Orden: " + numeroOrden +
               " | Motivo: " + motivo +
               " | Fecha: " + fecha +
               " | Estado: " + estado;
    }
}