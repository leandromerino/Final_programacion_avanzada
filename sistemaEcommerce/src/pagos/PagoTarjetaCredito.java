package pagos;

import interfaces.ProcesadorPago;

public class PagoTarjetaCredito implements ProcesadorPago {

    private final double limiteDisponible;
    private final int cuotas;

    public PagoTarjetaCredito(double limiteDisponible,
                              int cuotas) {

        this.limiteDisponible = limiteDisponible;
        this.cuotas = cuotas;
    }

    @Override
    public boolean procesarPago(double monto) {

        if (!Double.isFinite(monto) || monto <= 0) {

            return false;
        }

        if (!Double.isFinite(limiteDisponible) ||
                limiteDisponible < monto) {

            return false;
        }

        if (cuotas != 1 && cuotas != 3 &&
                cuotas != 6 && cuotas != 12) {

            return false;
        }

        return true;
    }

    public int getCuotas() {

        return cuotas;
    }
}