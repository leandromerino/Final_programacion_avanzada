package pagos;

import interfaces.ProcesadorPago;

public class PagoTarjetaDebito implements ProcesadorPago {

    private final double saldoDisponible;

    public PagoTarjetaDebito(double saldoDisponible) {

        this.saldoDisponible = saldoDisponible;
    }

    @Override
    public boolean procesarPago(double monto) {

        if (!Double.isFinite(monto) || monto <= 0) {

            return false;
        }

        if (!Double.isFinite(saldoDisponible)) {

            return false;
        }

        return saldoDisponible >= monto;
    }
}