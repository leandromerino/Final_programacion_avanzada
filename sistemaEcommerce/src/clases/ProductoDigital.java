package clases;

import enums.EstadoProducto;
import enums.TipoProducto;

public class ProductoDigital extends Producto {

    private static final double DESCUENTO_DIGITAL = 5;

    public ProductoDigital(String codigo, String nombre,
            String descripcion, double precio,
            Categoria categoria, int stock,
            EstadoProducto estado, double descuento) {

        super(codigo, nombre, descripcion, precio,
                categoria, stock, 0, estado, descuento);
    }

    @Override
    public double calcularPrecioFinal() {

        double precioFinal = calcularPrecioConDescuento();

        return precioFinal -
                (precioFinal * DESCUENTO_DIGITAL / 100);
    }

    @Override
    public TipoProducto getTipo() {

        return TipoProducto.DIGITAL;
    }
}