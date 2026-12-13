package clases;

import enums.EstadoProducto;
import enums.TipoProducto;

public class ProductoFisico extends Producto {

    public ProductoFisico(String codigo, String nombre,
            String descripcion, double precio,
            Categoria categoria, int stock,
            double peso, EstadoProducto estado,
            double descuento) {

        super(codigo, nombre, descripcion, precio,
                categoria, stock, peso, estado, descuento);
    }

    @Override
    public double calcularPrecioFinal() {

        return calcularPrecioConDescuento();
    }

    @Override
    public TipoProducto getTipo() {

        return TipoProducto.FISICO;
    }
}