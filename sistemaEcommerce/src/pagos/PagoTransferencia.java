package pagos;

import java.math.BigDecimal;
import interfaces.ProcesadorPago;

public class PagoTransferencia implements ProcesadorPago {

    private final double importeTransferido;
    private final boolean acreditada;

    public PagoTransferencia(double importeTransferido,
                             boolean acreditada) {

        this.importeTransferido = importeTransferido;
        this.acreditada = acreditada;
    }

    @Override
    public boolean procesarPago(double monto) {

        if (!Double.isFinite(monto) || monto <= 0) {

            return false;
        }

        if (!Double.isFinite(importeTransferido) ||
                importeTransferido <= 0) {

            return false;
        }

        return acreditada &&
                BigDecimal.valueOf(importeTransferido)
                        .compareTo(BigDecimal.valueOf(monto)) == 0;
    }
}