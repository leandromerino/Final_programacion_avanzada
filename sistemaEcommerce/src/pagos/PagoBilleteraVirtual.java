package pagos;

import interfaces.ProcesadorPago;

public class PagoBilleteraVirtual implements ProcesadorPago {

    private final double saldoDisponible;
    private final boolean habilitada;

    public PagoBilleteraVirtual(double saldoDisponible,
                                boolean habilitada) {

        this.saldoDisponible = saldoDisponible;
        this.habilitada = habilitada;
    }

    @Override
    public boolean procesarPago(double monto) {

        if (!Double.isFinite(monto) || monto <= 0) {

            return false;
        }

        if (!Double.isFinite(saldoDisponible)) {

            return false;
        }

        return habilitada && saldoDisponible >= monto;
    }
}