package dao;

import java.math.BigDecimal;
import java.util.List;

import clases.Envio;
import enums.EstadoEnvio;

import excepciones.DatosInvalidosException;
import excepciones.OrdenNoEncontradaException;
import excepciones.EnvioNoEncontradoException;
import excepciones.PermisoDenegadoException;
import excepciones.PagoRechazadoException;

public interface EnvioDAO {

    void registrar(Envio envio, int usuarioId)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException;

    Envio buscarPorCodigo(String codigoSeguimiento);

    Envio buscarPorOrden(String numeroOrden);

    List<Envio> listarPorCliente(int clienteId);

    List<Envio> obtenerTodos();

    void actualizarEstado(String codigoSeguimiento,
                          EstadoEnvio nuevoEstado,
                          int responsableId,
                          BigDecimal importeRecibido)
            throws EnvioNoEncontradoException,
                   DatosInvalidosException,
                   PermisoDenegadoException,
                   PagoRechazadoException;
}