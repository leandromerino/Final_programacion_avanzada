package clases;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import enums.EstadoOrden;
import enums.TipoProducto;

public class OrdenCompra {

    private final String numero;
    private final int clienteId;
    private final LocalDateTime fecha;
    private final List<ItemOrden> items;
    private final EstadoOrden estado;

    public OrdenCompra(String numero,
                       int clienteId,
                       LocalDateTime fecha,
                       List<ItemOrden> items,
                       EstadoOrden estado) {

        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException(
                    "Numero de orden obligatorio");
        }

        if (clienteId <= 0) {
            throw new IllegalArgumentException(
                    "Cliente invalido");
        }

        if (fecha == null || estado == null) {
            throw new IllegalArgumentException(
                    "Fecha y estado obligatorios");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "La orden debe contener productos");
        }

        this.numero = numero;
        this.clienteId = clienteId;
        this.fecha = fecha;
        this.items = new ArrayList<>(List.copyOf(items));
        this.estado = estado;
    }

    public String getNumero() {
        return numero;
    }

    public int getClienteId() {
        return clienteId;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public List<ItemOrden> getItems() {
        return List.copyOf(items);
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    // CALCULAR CANTIDAD TOTAL

    public long calcularCantidadTotal() {

        long cantidad = 0;

        for (ItemOrden item : items) {

            cantidad += item.getCantidad();
        }

        return cantidad;
    }

    // CALCULAR TOTAL

    public BigDecimal calcularTotal() {

        BigDecimal total = new BigDecimal("0.00");

        for (ItemOrden item : items) {

            total = total.add(item.calcularSubtotal());
        }

        return total;
    }

    // CALCULAR PESO TOTAL

    public double calcularPesoTotal() {

        double peso = 0;

        for (ItemOrden item : items) {

            peso += item.calcularPesoTotal();
        }

        return peso;
    }

    // VALIDAR SI REQUIERE ENVIO FISICO

    public boolean requiereEnvio() {

        for (ItemOrden item : items) {

            if (item.getTipoProducto() != TipoProducto.DIGITAL) {

                return true;
            }
        }

        return false;
    }

    @Override
    public String toString() {

        return "Orden: " + numero +
               " | Cliente ID: " + clienteId +
               " | Fecha: " + fecha +
               " | Estado: " + estado +
               " | Cantidad: " + calcularCantidadTotal() +
               " | Total: $" + calcularTotal();
    }
}