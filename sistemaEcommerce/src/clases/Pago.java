package clases;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import enums.TipoPago;
import enums.EstadoPago;

public class Pago {

    private final String numeroOrden;
    private final TipoPago tipo;
    private final BigDecimal monto;
    private final LocalDateTime fecha;
    private final EstadoPago estado;

    public Pago(String numeroOrden,
                TipoPago tipo,
                BigDecimal monto,
                LocalDateTime fecha,
                EstadoPago estado) {

        if (numeroOrden == null || numeroOrden.isBlank()) {

            throw new IllegalArgumentException(
                    "Numero de orden obligatorio");
        }

        if (tipo == null || fecha == null || estado == null) {

            throw new IllegalArgumentException(
                    "Tipo, fecha y estado obligatorios");
        }

        if (monto == null) {

            throw new IllegalArgumentException(
                    "Monto obligatorio");
        }

        BigDecimal importe = monto.setScale(
                2, RoundingMode.HALF_UP);

        if (importe.signum() <= 0) {

            throw new IllegalArgumentException(
                    "El monto debe ser mayor a cero");
        }

        try {

            importe.movePointRight(2).longValueExact();

        } catch (ArithmeticException e) {

            throw new IllegalArgumentException(
                    "El monto supera el importe permitido");
        }

        if (estado == EstadoPago.PENDIENTE &&
                tipo != TipoPago.CONTRA_ENTREGA) {

            throw new IllegalArgumentException(
                    "Solo el pago contra entrega puede quedar pendiente");
        }

        this.numeroOrden = numeroOrden;
        this.tipo = tipo;
        this.monto = importe;
        this.fecha = fecha;
        this.estado = estado;
    }

    public String getNumeroOrden() {
        return numeroOrden;
    }

    public TipoPago getTipo() {
        return tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public EstadoPago getEstado() {
        return estado;
    }

    // VERIFICAR SI EL PAGO FUE APROBADO

    public boolean estaAprobado() {

        return estado == EstadoPago.APROBADO;
    }

    @Override
    public String toString() {

        return "Orden: " + numeroOrden +
               " | Medio de pago: " + tipo +
               " | Monto: $" + monto +
               " | Fecha: " + fecha +
               " | Estado: " + estado;
    }
}