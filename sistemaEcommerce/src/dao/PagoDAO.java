package dao;

import java.util.List;

import clases.Pago;

import excepciones.DatosInvalidosException;
import excepciones.OrdenNoEncontradaException;
import excepciones.PermisoDenegadoException;

public interface PagoDAO {

    void registrarResultado(Pago pago, int operadorId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;

    Pago buscarPorOrden(String numeroOrden);

    List<Pago> obtenerTodos();
}