package clases;

import java.time.LocalDateTime;

import enums.EstadoDevolucion;

public record Devolucion(
        String numero,
        int clienteId,
        String numeroOrden,
        String codigoProducto,
        int cantidad,
        String motivo,
        LocalDateTime fecha,
        EstadoDevolucion estado) {

    @Override
    public String toString() {

        return "Devolucion: " + numero +
               " | Cliente: " + clienteId +
               " | Orden: " + numeroOrden +
               " | Producto: " + codigoProducto +
               " | Cantidad: " + cantidad +
               " | Motivo: " + motivo +
               " | Fecha: " + fecha +
               " | Estado: " + estado;
    }
}