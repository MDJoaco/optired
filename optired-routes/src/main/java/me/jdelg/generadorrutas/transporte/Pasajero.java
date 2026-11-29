package me.jdelg.generadorrutas.transporte;

import java.util.ArrayList;

import me.jdelg.generadorrutas.Printable;

public class Pasajero implements Printable {
    private final String nombre;
    private final ArrayList<Viaje> viajes;

    public Pasajero(String nombre) {
        this.nombre = nombre;
        this.viajes = new ArrayList<>();
    }

    public String nombre() {
        return nombre;
    }

    public ArrayList<Viaje> viajes() {
        return new ArrayList<>(viajes);
    }

    public void registrarViaje(Viaje viaje) {
        viajes.add(viaje);
    }

    @Override
    public String toPrintableString(Printable.Format format) {
        switch (format) {
            case HUMAN_READABLE:
                return "Pasajero: %s, %d viajes".formatted(nombre, viajes.size());
            case MACHINE_READABLE:
                return "%s;[%s]".formatted(
                    nombre,
                    viajes.stream()
                        .map(v -> String.valueOf(v.id()))
                        .reduce((a, b) -> a + "," + b)
                        .orElse("")
                );
            default:
                throw new RuntimeException("Formato no soportado: " + format);
        }
    }
}
