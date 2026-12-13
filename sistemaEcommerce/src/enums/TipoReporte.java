package enums;

public enum TipoReporte {

    TOTAL_USUARIOS("Cantidad total de usuarios"),
    TOTAL_CLIENTES("Cantidad de clientes"),
    TOTAL_PRODUCTOS("Cantidad de productos"),
    PRODUCTOS_POR_CATEGORIA("Productos por categoria"),
    PRODUCTOS_SIN_STOCK("Productos sin stock"),
    PRODUCTOS_MAS_VENDIDOS("Productos mas vendidos"),
    ORDENES_GENERADAS("Ordenes generadas"),
    ORDENES_POR_ESTADO("Ordenes por estado"),
    RECAUDACION_TOTAL("Recaudacion total"),
    RECAUDACION_POR_METODO("Recaudacion por metodo de pago"),
    CLIENTES_CON_MAS_COMPRAS("Clientes con mas compras"),
    RECLAMOS_ABIERTOS("Reclamos abiertos"),
    RECLAMOS_RESUELTOS("Reclamos resueltos"),
    ENVIOS_PENDIENTES("Envios pendientes"),
    ENVIOS_ENTREGADOS("Envios entregados");

    private final String descripcion;

    TipoReporte(String descripcion) {

        this.descripcion = descripcion;
    }

    public String getDescripcion() {

        return descripcion;
    }

    @Override
    public String toString() {

        return descripcion;
    }
}