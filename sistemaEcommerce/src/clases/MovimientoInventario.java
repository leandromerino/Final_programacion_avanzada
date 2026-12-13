package clases;

import java.time.LocalDateTime;
import enums.TipoMovimientoInventario;

public class MovimientoInventario {

    private final int id;
    private final String codigoProducto;
    private final TipoMovimientoInventario tipo;
    private final int stockAnterior;
    private final int stockNuevo;
    private final LocalDateTime fecha;
    private final String motivo;

    public MovimientoInventario(int id,
            String codigoProducto,
            TipoMovimientoInventario tipo,
            int stockAnterior, int stockNuevo,
            LocalDateTime fecha, String motivo) {

        this.id = id;
        this.codigoProducto = codigoProducto;
        this.tipo = tipo;
        this.stockAnterior = stockAnterior;
        this.stockNuevo = stockNuevo;
        this.fecha = fecha;
        this.motivo = motivo;
    }

    public int getId() {
        return id;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public TipoMovimientoInventario getTipo() {
        return tipo;
    }

    public int getStockAnterior() {
        return stockAnterior;
    }

    public int getStockNuevo() {
        return stockNuevo;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getMotivo() {
        return motivo;
    }

    public int getCantidad() {
        return stockNuevo - stockAnterior;
    }

    @Override
    public String toString() {

        return "ID: " + id +
               " | Producto: " + codigoProducto +
               " | Tipo: " + tipo +
               " | Cantidad: " + getCantidad() +
               " | Stock anterior: " + stockAnterior +
               " | Stock nuevo: " + stockNuevo +
               " | Fecha: " + fecha +
               " | Motivo: " + motivo;
    }
}