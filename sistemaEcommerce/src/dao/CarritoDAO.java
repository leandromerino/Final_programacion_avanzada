package dao;

import clases.Carrito;
import clases.ItemCarrito;

public interface CarritoDAO {

    Carrito obtenerPorCliente(int clienteId);

    void guardarItem(int clienteId, ItemCarrito item);

    boolean eliminarItem(int clienteId, String codigoProducto);

    void vaciar(int clienteId);
}