package clases;

import java.math.BigDecimal;
import java.math.RoundingMode;

import enums.TipoProducto;

public class ItemOrden {

    private final String codigoProducto;
    private final String nombreProducto;
    private final TipoProducto tipoProducto;
    private final int cantidad;
    private final BigDecimal precioUnitario;
    private final double pesoUnitario;

    public ItemOrden(String codigoProducto,
                     String nombreProducto,
                     TipoProducto tipoProducto,
                     int cantidad,
                     BigDecimal precioUnitario,
                     double pesoUnitario) {

        if (codigoProducto == null || codigoProducto.isBlank()) {
            throw new IllegalArgumentException(
                    "Codigo de producto obligatorio");
        }

        if (nombreProducto == null || nombreProducto.isBlank()) {
            throw new IllegalArgumentException(
                    "Nombre de producto obligatorio");
        }

        if (tipoProducto == null) {
            throw new IllegalArgumentException(
                    "Tipo de producto obligatorio");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "Cantidad invalida");
        }

        if (precioUnitario == null) {
            throw new IllegalArgumentException(
                    "Precio obligatorio");
        }

        BigDecimal precio = precioUnitario.setScale(
                2, RoundingMode.HALF_UP);

        if (precio.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Precio invalido");
        }

        if (!Double.isFinite(pesoUnitario) || pesoUnitario < 0) {
            throw new IllegalArgumentException(
                    "Peso invalido");
        }

        this.codigoProducto = codigoProducto;
        this.nombreProducto = nombreProducto;
        this.tipoProducto = tipoProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precio;
        this.pesoUnitario = pesoUnitario;
    }

    // CONSTRUCTOR A PARTIR DE UN ITEM DEL CARRITO

    public ItemOrden(ItemCarrito item) {

        this(
                item.getProducto().getCodigo(),
                item.getProducto().getNombre(),
                item.getProducto().getTipo(),
                item.getCantidad(),
                item.getPrecioUnitario(),
                item.getProducto().getPeso()
        );
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public TipoProducto getTipoProducto() {
        return tipoProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public double getPesoUnitario() {
        return pesoUnitario;
    }

    // CALCULAR SUBTOTAL

    public BigDecimal calcularSubtotal() {

        return precioUnitario.multiply(
                BigDecimal.valueOf(cantidad));
    }

    // CALCULAR PESO TOTAL

    public double calcularPesoTotal() {

        return pesoUnitario * cantidad;
    }

    @Override
    public String toString() {

        return "Codigo: " + codigoProducto +
               " | Producto: " + nombreProducto +
               " | Tipo: " + tipoProducto +
               " | Cantidad: " + cantidad +
               " | Precio unitario: $" + precioUnitario +
               " | Subtotal: $" + calcularSubtotal();
    }
}