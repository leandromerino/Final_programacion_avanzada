package clases;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EventoEstado {

    private final int id;
    private final String numeroOrden;
    private final String origen;
    private final String estado;
    private final LocalDateTime fecha;

    public EventoEstado(int id,
                        String numeroOrden,
                        String origen,
                        String estado,
                        LocalDateTime fecha) {

        this.id = id;
        this.numeroOrden = numeroOrden;
        this.origen = origen;
        this.estado = estado;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public String getNumeroOrden() {
        return numeroOrden;
    }

    public String getOrigen() {
        return origen;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    @Override
    public String toString() {

        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        return fecha.format(formato) +
               " | " + origen +
               " | " + estado;
    }
}