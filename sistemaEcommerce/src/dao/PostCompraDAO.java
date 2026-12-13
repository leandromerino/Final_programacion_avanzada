package dao;

import java.util.List;

import clases.Reclamo;
import clases.Devolucion;
import clases.Calificacion;

import enums.EstadoReclamo;
import enums.EstadoDevolucion;

import excepciones.*;

public interface PostCompraDAO {

    // RECLAMOS

    Reclamo registrarReclamo(
            int clienteId, String numero,
            String numeroOrden, String motivo)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;

    List<Reclamo> listarReclamos(int usuarioId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;

    void actualizarEstadoReclamo(
            int operadorId, String numero,
            EstadoReclamo nuevoEstado)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;

    // DEVOLUCIONES

    Devolucion registrarDevolucion(
            int clienteId, String numero,
            String numeroOrden, String codigoProducto,
            String motivo)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;

    List<Devolucion> listarDevoluciones(int usuarioId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;

    void actualizarEstadoDevolucion(
            int operadorId, String numero,
            EstadoDevolucion nuevoEstado)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;

    // CALIFICACIONES

    Calificacion guardarCalificacion(
            int clienteId, String codigoProducto,
            int puntuacion, String comentario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;

    List<Calificacion> consultarCalificaciones(
            int usuarioId, String codigoProducto)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;
}