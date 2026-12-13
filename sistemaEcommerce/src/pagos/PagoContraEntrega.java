package pagos;

import java.math.BigDecimal;
import interfaces.ProcesadorPago;

public class PagoContraEntrega implements ProcesadorPago {

    private final boolean entregaConfirmada;
    private final double importeRecibido;

    public PagoContraEntrega(boolean entregaConfirmada,
                            double importeRecibido) {

        this.entregaConfirmada = entregaConfirmada;
        this.importeRecibido = importeRecibido;
    }

    @Override
    public boolean procesarPago(double monto) {

        if (!Double.isFinite(monto) || monto <= 0) {

            return false;
        }

        if (!Double.isFinite(importeRecibido)) {

            return false;
        }

        return entregaConfirmada &&
                BigDecimal.valueOf(importeRecibido)
                        .compareTo(BigDecimal.valueOf(monto)) == 0;
    }
}