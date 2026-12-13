package dao;

import java.util.List;

import clases.OrdenCompra;

import excepciones.CarritoVacioException;
import excepciones.DatosInvalidosException;
import excepciones.StockInsuficienteException;
import excepciones.ProductoNoEncontradoException;
import excepciones.PermisoDenegadoException;
import excepciones.OrdenNoEncontradaException;

public interface OrdenDAO {

    void crearDesdeCarrito(OrdenCompra orden)
            throws CarritoVacioException,
                   DatosInvalidosException,
                   StockInsuficienteException,
                   ProductoNoEncontradoException,
                   PermisoDenegadoException;

    OrdenCompra buscarPorNumero(String numero);

    List<OrdenCompra> listarPorCliente(int clienteId);

    List<OrdenCompra> obtenerTodos();

    void cancelarOrden(String numero, int usuarioId)
            throws OrdenNoEncontradaException,
                   DatosInvalidosException,
                   PermisoDenegadoException;
}