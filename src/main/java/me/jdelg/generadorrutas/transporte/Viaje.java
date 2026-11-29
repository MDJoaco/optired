package me.jdelg.generadorrutas.transporte;

import me.jdelg.generadorrutas.Printable;
import me.jdelg.generadorrutas.Punto;

import java.time.LocalDateTime;

public class Viaje implements Printable {
    private int id;
    private Punto inicio;
    private Punto fin;
    private LocalDateTime timestamp;
    private Motivo motivo;
    private Tarifa tarifa;

    public Viaje(int id, Punto inicio, Punto fin, LocalDateTime timestamp, Motivo motivo, Tarifa tarifa) {
        this.id = id;
        this.inicio = inicio;
        this.fin = fin;
        this.timestamp = timestamp;
        this.motivo = motivo;
        this.tarifa = tarifa;
    }

    public int id() {
        return id;
    }

    public Punto inicio() {
        return inicio;
    }

    public Punto fin() {
        return fin;
    }

    public LocalDateTime timestamp() {
        return timestamp;
    }

    public Motivo motivo() {
        return motivo;
    }

    public Tarifa tarifa() {
        return tarifa;
    }

    public String toPrintableString(Printable.Format format) {
        switch (format) {
            case HUMAN_READABLE:
                return "Viaje #%d (Tarifa %s) (Motivo %s) (%f, %f) -> (%f, %f) [%s]".formatted(
                        id,
                        tarifa.name(),
                        motivo.name(),
                        inicio.x(),
                        inicio.y(),
                        fin.x(),
                        fin.y(),
                        timestamp.toString()
                );
            case MACHINE_READABLE:
                return "%d;%f;%f;%f;%f;%s;%s".formatted(
                        id,
                        inicio.x(),
                        inicio.y(),
                        fin.x(),
                        fin.y(),
                        timestamp.toString(),
                        motivo.name(),
                        tarifa.name()
                );
            default:
                throw new IllegalArgumentException("Formato no soportado: " + format);
        }
    }
}
