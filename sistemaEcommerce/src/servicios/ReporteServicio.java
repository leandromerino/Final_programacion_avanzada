package servicios;

import clases.Reporte;
import clases.Usuario;

import dao.ReporteDAO;
import dao.UsuarioDAO;

import enums.EstadoUsuario;
import enums.Rol;
import enums.TipoReporte;

import excepciones.DatosInvalidosException;
import excepciones.PermisoDenegadoException;

public class ReporteServicio {

    private final ReporteDAO reporteDAO;
    private final UsuarioDAO usuarioDAO;

    public ReporteServicio(
            ReporteDAO reporteDAO,
            UsuarioDAO usuarioDAO) {

        this.reporteDAO = reporteDAO;
        this.usuarioDAO = usuarioDAO;
    }

    // GENERAR REPORTE

    public Reporte generarReporte(
            Usuario administrador,
            TipoReporte tipo)
            throws DatosInvalidosException,
                   PermisoDenegadoException {

        Usuario actual = validarAdministrador(
                administrador);

        if (tipo == null) {

            throw new DatosInvalidosException(
                    "Debe seleccionar un reporte");
        }

        return reporteDAO.generarReporte(
                tipo, actual.getId());
    }

    // VALIDAR ADMINISTRADOR

    private Usuario validarAdministrador(
            Usuario usuario)
            throws PermisoDenegadoException {

        Usuario actual = usuario == null
                ? null
                : usuarioDAO.buscarPorId(usuario.getId());

        if (actual == null ||
                actual.getEstado() != EstadoUsuario.ACTIVO ||
                actual.getRol() != Rol.ADMINISTRADOR) {

            throw new PermisoDenegadoException(
                    "No tiene permisos para generar reportes");
        }

        return actual;
    }
}