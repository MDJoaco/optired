package me.jdelg.generadorrutas.transporte;

import me.jdelg.generadorrutas.Punto;

import java.time.LocalDateTime;

public class Viaje {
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
}
