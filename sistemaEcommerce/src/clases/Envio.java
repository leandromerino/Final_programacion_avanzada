package clases;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

import enums.TipoEnvio;
import enums.EstadoEnvio;

public class Envio {

    private final String codigoSeguimiento;
    private final String numeroOrden;
    private final String direccion;
    private final String provincia;
    private final String ciudad;
    private final String codigoPostal;
    private final String pais;
    private final TipoEnvio tipo;
    private final EstadoEnvio estado;
    private final BigDecimal costo;
    private final LocalDateTime fechaCreacion;
    private final LocalDate fechaEstimada;

    public Envio(String codigoSeguimiento,
                 String numeroOrden,
                 String direccion,
                 String provincia,
                 String ciudad,
                 String codigoPostal,
                 String pais,
                 TipoEnvio tipo,
                 EstadoEnvio estado,
                 BigDecimal costo,
                 LocalDateTime fechaCreacion,
                 LocalDate fechaEstimada) {

        if (codigoSeguimiento == null ||
                codigoSeguimiento.isBlank()) {

            throw new IllegalArgumentException(
                    "Codigo de seguimiento obligatorio");
        }

        if (numeroOrden == null || numeroOrden.isBlank()) {

            throw new IllegalArgumentException(
                    "Numero de orden obligatorio");
        }

        if (direccion == null || direccion.isBlank() ||
                provincia == null || provincia.isBlank() ||
                ciudad == null || ciudad.isBlank() ||
                codigoPostal == null || codigoPostal.isBlank() ||
                pais == null || pais.isBlank()) {

            throw new IllegalArgumentException(
                    "Los datos de entrega son obligatorios");
        }

        if (tipo == null || estado == null) {

            throw new IllegalArgumentException(
                    "Tipo y estado de envio obligatorios");
        }

        if (costo == null || costo.signum() < 0) {

            throw new IllegalArgumentException(
                    "Costo de envio invalido");
        }

        BigDecimal importe = costo.setScale(
                2, RoundingMode.HALF_UP);

        if (tipo == TipoEnvio.RETIRO_SUCURSAL &&
                importe.signum() != 0) {

            throw new IllegalArgumentException(
                    "El retiro en sucursal no tiene costo");
        }

        if (fechaCreacion == null || fechaEstimada == null) {

            throw new IllegalArgumentException(
                    "Las fechas son obligatorias");
        }

        if (fechaEstimada.isBefore(
                fechaCreacion.toLocalDate())) {

            throw new IllegalArgumentException(
                    "La fecha estimada es invalida");
        }

        try {

            importe.movePointRight(2).longValueExact();

        } catch (ArithmeticException e) {

            throw new IllegalArgumentException(
                    "El costo supera el importe permitido");
        }

        this.codigoSeguimiento = codigoSeguimiento;
        this.numeroOrden = numeroOrden;
        this.direccion = direccion;
        this.provincia = provincia;
        this.ciudad = ciudad;
        this.codigoPostal = codigoPostal;
        this.pais = pais;
        this.tipo = tipo;
        this.estado = estado;
        this.costo = importe;
        this.fechaCreacion = fechaCreacion;
        this.fechaEstimada = fechaEstimada;
    }

    public String getCodigoSeguimiento() {
        return codigoSeguimiento;
    }

    public String getNumeroOrden() {
        return numeroOrden;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getProvincia() {
        return provincia;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public String getPais() {
        return pais;
    }

    public TipoEnvio getTipo() {
        return tipo;
    }

    public EstadoEnvio getEstado() {
        return estado;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDate getFechaEstimada() {
        return fechaEstimada;
    }

    // VERIFICAR SI EL ENVIO FUE ENTREGADO

    public boolean estaEntregado() {

        return estado == EstadoEnvio.ENTREGADO;
    }

    // VERIFICAR SI EL ENVIO FUE CANCELADO

    public boolean estaCancelado() {

        return estado == EstadoEnvio.CANCELADO;
    }

    @Override
    public String toString() {

        return "Seguimiento: " + codigoSeguimiento +
               " | Orden: " + numeroOrden +
               " | Tipo: " + tipo +
               " | Estado: " + estado +
               " | Direccion: " + direccion +
               " | Ciudad: " + ciudad +
               " | Provincia: " + provincia +
               " | CP: " + codigoPostal +
               " | Pais: " + pais +
               " | Costo: $" + costo +
               " | Entrega estimada: " + fechaEstimada;
    }
}