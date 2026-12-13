package clases;

import enums.EstadoProducto;
import enums.EstadoCategoria;
import enums.TipoProducto;
import interfaces.Calculable;
import interfaces.Mostrable;
import interfaces.Descontable;

public abstract class Producto implements Calculable,
        Mostrable, Descontable {

    private String codigo;
    private String nombre;
    private String descripcion;
    private double precio;
    private Categoria categoria;
    private int stock;
    private double peso;
    private EstadoProducto estado;
    private double descuento;

    public Producto(String codigo, String nombre,
            String descripcion, double precio,
            Categoria categoria, int stock,
            double peso, EstadoProducto estado,
            double descuento) {

        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.categoria = categoria;
        this.stock = stock;
        this.peso = peso;
        this.estado = estado;
        this.descuento = descuento;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public EstadoProducto getEstado() {
        return estado;
    }

    public void setEstado(EstadoProducto estado) {
        this.estado = estado;
    }

    public double getDescuento() {
        return descuento;
    }

    public void setDescuento(double descuento) {
        aplicarDescuento(descuento);
    }

    // VALIDAR DISPONIBILIDAD

    public boolean validarDisponibilidad(int cantidad) {

        return cantidad > 0 &&
               stock >= cantidad &&
               estado == EstadoProducto.ACTIVO &&
               categoria != null &&
               categoria.getEstado() == EstadoCategoria.ACTIVA;
    }

    // APLICAR DESCUENTO

    @Override
    public void aplicarDescuento(double porcentaje) {

        if (!Double.isFinite(porcentaje) ||
                porcentaje < 0 || porcentaje >= 100) {

            throw new IllegalArgumentException(
                    "Porcentaje de descuento invalido");
        }

        this.descuento = porcentaje;
    }

    protected double calcularPrecioConDescuento() {

        return precio - (precio * descuento / 100);
    }

    // METODOS ABSTRACTOS

    @Override
    public abstract double calcularPrecioFinal();

    public abstract TipoProducto getTipo();

    // MOSTRAR INFORMACION

    @Override
    public String mostrarInformacion() {

        return "Codigo: " + codigo +
               " | Nombre: " + nombre +
               " | Descripcion: " + descripcion +
               " | Tipo: " + getTipo() +
               " | Categoria: " + categoria.getNombre() +
               " | Precio base: $" + precio +
               " | Descuento: " + descuento + "%" +
               " | Precio final: $" +
                    String.format("%.2f", calcularPrecioFinal()) +
               " | Stock: " + stock +
               " | Peso: " + peso + " kg" +
               " | Estado: " + estado;
    }

    @Override
    public String toString() {

        return mostrarInformacion();
    }
}