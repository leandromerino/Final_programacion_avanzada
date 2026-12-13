package servicios;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import clases.*;
import dao.PostCompraDAO;
import enums.*;
import excepciones.*;

public class PostCompraServicio {

    private final PostCompraDAO postCompraDAO;

    public PostCompraServicio(
            PostCompraDAO postCompraDAO) {

        this.postCompraDAO = postCompraDAO;
    }

    // REGISTRAR RECLAMO

    public Reclamo registrarReclamo(
            Usuario cliente,
            String numeroOrden,
            String motivo)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return postCompraDAO.registrarReclamo(
                obtenerId(cliente),
                generarNumero("REC"),
                validarCodigo(numeroOrden),
                validarTexto(motivo, "Motivo"));
    }

    // LISTAR RECLAMOS

    public List<Reclamo> listarReclamos(Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return postCompraDAO.listarReclamos(
                obtenerId(usuario));
    }

    // ACTUALIZAR RECLAMO

    public void actualizarReclamo(
            Usuario operador,
            String numero,
            EstadoReclamo estado)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        if (estado == null) {

            throw new DatosInvalidosException(
                    "El estado es obligatorio");
        }

        postCompraDAO.actualizarEstadoReclamo(
                obtenerId(operador),
                validarCodigo(numero),
                estado);
    }

    // REGISTRAR DEVOLUCION

    public Devolucion registrarDevolucion(
            Usuario cliente,
            String numeroOrden,
            String codigoProducto,
            String motivo)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return postCompraDAO.registrarDevolucion(
                obtenerId(cliente),
                generarNumero("DEV"),
                validarCodigo(numeroOrden),
                validarCodigo(codigoProducto),
                validarTexto(motivo, "Motivo"));
    }

    // LISTAR DEVOLUCIONES

    public List<Devolucion> listarDevoluciones(
            Usuario usuario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return postCompraDAO.listarDevoluciones(
                obtenerId(usuario));
    }

    // ACTUALIZAR DEVOLUCION

    public void actualizarDevolucion(
            Usuario operador,
            String numero,
            EstadoDevolucion estado)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        if (estado == null) {

            throw new DatosInvalidosException(
                    "El estado es obligatorio");
        }

        postCompraDAO.actualizarEstadoDevolucion(
                obtenerId(operador),
                validarCodigo(numero),
                estado);
    }

    // CALIFICAR PRODUCTO

    public Calificacion calificarProducto(
            Usuario cliente,
            String codigoProducto,
            int puntuacion,
            String comentario)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        if (puntuacion < 1 || puntuacion > 5) {

            throw new DatosInvalidosException(
                    "La puntuacion debe estar entre 1 y 5");
        }

        if (comentario == null) {

            comentario = "";
        }

        return postCompraDAO.guardarCalificacion(
                obtenerId(cliente),
                validarCodigo(codigoProducto),
                puntuacion,
                comentario.trim());
    }

    // CONSULTAR CALIFICACIONES

    public List<Calificacion> consultarCalificaciones(
            Usuario usuario,
            String codigoProducto)
            throws DatosInvalidosException,
                   OrdenNoEncontradaException,
                   PermisoDenegadoException {

        return postCompraDAO.consultarCalificaciones(
                obtenerId(usuario),
                validarCodigo(codigoProducto));
    }

    // GENERAR NUMERO IDENTIFICADOR

    private String generarNumero(String prefijo) {

        return prefijo + "-" +
                UUID.randomUUID()
                    .toString()
                    .toUpperCase(Locale.ROOT);
    }

    // VALIDAR CODIGO

    private String validarCodigo(String codigo)
            throws DatosInvalidosException {

        return validarTexto(codigo, "Codigo")
                .toUpperCase(Locale.ROOT);
    }

    // VALIDAR TEXTO OBLIGATORIO

    private String validarTexto(
            String valor, String campo)
            throws DatosInvalidosException {

        if (valor == null || valor.isBlank()) {

            throw new DatosInvalidosException(
                    campo + " obligatorio");
        }

        return valor.trim();
    }

    // OBTENER ID DEL USUARIO

    private int obtenerId(Usuario usuario)
            throws PermisoDenegadoException {

        if (usuario == null) {

            throw new PermisoDenegadoException(
                    "Debe iniciar sesion");
        }

        return usuario.getId();
    }
}