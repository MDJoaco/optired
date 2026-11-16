package me.jdelg.generadorrutas.transporte;

import java.util.ArrayList;

public class Pasajero {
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
}
