package clases;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ItemCarrito {

    private final Producto producto;
    private final int cantidad;
    private final BigDecimal precioUnitario;

    public ItemCarrito(Producto producto, int cantidad,
                       BigDecimal precioUnitario) {

        if (producto == null) {
            throw new IllegalArgumentException("Producto obligatorio");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException("Cantidad invalida");
        }

        if (precioUnitario == null) {
            throw new IllegalArgumentException("Precio obligatorio");
        }

        BigDecimal precio = precioUnitario.setScale(
                2, RoundingMode.HALF_UP);

        if (precio.signum() <= 0) {
            throw new IllegalArgumentException("Precio invalido");
        }

        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precio;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public BigDecimal calcularSubtotal() {

        return precioUnitario.multiply(
                BigDecimal.valueOf(cantidad));
    }

    @Override
    public String toString() {

        return "Codigo: " + producto.getCodigo() +
               " | Producto: " + producto.getNombre() +
               " | Cantidad: " + cantidad +
               " | Precio unitario: $" + precioUnitario +
               " | Subtotal: $" + calcularSubtotal();
    }
}