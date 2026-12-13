package dao;

import clases.Reporte;
import enums.TipoReporte;

import excepciones.DatosInvalidosException;
import excepciones.PermisoDenegadoException;

public interface ReporteDAO {

    Reporte generarReporte(
            TipoReporte tipo, int administradorId)
            throws DatosInvalidosException,
                   PermisoDenegadoException;
}