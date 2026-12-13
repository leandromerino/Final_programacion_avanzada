package dao;

import java.util.List;

import clases.EventoEstado;

import excepciones.DatosInvalidosException;
import excepciones.OrdenNoEncontradaException;
import excepciones.PermisoDenegadoException;

public interface SeguimientoDAO {

    List<EventoEstado> obtenerHistorial(
            String numeroOrden);

    void confirmarEntregaDigital(
            String numeroOrden, int operadorId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;
}