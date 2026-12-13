package clases;

import enums.EstadoProducto;
import enums.TipoProducto;

public class ProductoImportado extends Producto {

    private static final double RECARGO_IMPORTACION = 15;

    public ProductoImportado(String codigo, String nombre,
            String descripcion, double precio,
            Categoria categoria, int stock,
            double peso, EstadoProducto estado,
            double descuento) {

        super(codigo, nombre, descripcion, precio,
                categoria, stock, peso, estado, descuento);
    }

    @Override
    public double calcularPrecioFinal() {

        double precioFinal = calcularPrecioConDescuento();

        return precioFinal +
                (precioFinal * RECARGO_IMPORTACION / 100);
    }

    @Override
    public TipoProducto getTipo() {

        return TipoProducto.IMPORTADO;
    }
}