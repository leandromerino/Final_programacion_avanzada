package dao;

import java.util.List;
import clases.MovimientoInventario;

public interface InventarioDAO {

    boolean actualizarStockYRegistrarMovimiento(
            MovimientoInventario movimiento);

    List<MovimientoInventario> obtenerHistorial(
            String codigoProducto);

    List<MovimientoInventario> obtenerTodos();
}