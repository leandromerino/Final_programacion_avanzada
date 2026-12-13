package clases;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Carrito {

    private final int clienteId;
    private final List<ItemCarrito> items;

    public Carrito(int clienteId, List<ItemCarrito> items) {

        this.clienteId = clienteId;
        this.items = new ArrayList<>(items);
    }

    public int getClienteId() {
        return clienteId;
    }

    public List<ItemCarrito> getItems() {
        return List.copyOf(items);
    }

    public boolean estaVacio() {

        return items.isEmpty();
    }

    public ItemCarrito buscarItem(String codigoProducto) {

        for (ItemCarrito item : items) {

            if (item.getProducto().getCodigo()
                    .equalsIgnoreCase(codigoProducto)) {

                return item;
            }
        }

        return null;
    }

    public long calcularCantidadTotal() {

        long cantidad = 0;

        for (ItemCarrito item : items) {

            cantidad += item.getCantidad();
        }

        return cantidad;
    }

    public BigDecimal calcularSubtotal() {

        BigDecimal subtotal = new BigDecimal("0.00");

        for (ItemCarrito item : items) {

            subtotal = subtotal.add(item.calcularSubtotal());
        }

        return subtotal;
    }

    public BigDecimal calcularTotal() {

        return calcularSubtotal();
    }

    @Override
    public String toString() {

        return "Cliente ID: " + clienteId +
               " | Cantidad de productos: " +
                    calcularCantidadTotal() +
               " | Total: $" + calcularTotal();
    }
}